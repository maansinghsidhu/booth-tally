package com.northfield.boothtally.data.sync

import android.app.Activity
import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.northfield.boothtally.BuildConfig
import com.northfield.boothtally.domain.BoothBackupSnapshot
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

data class CloudAuthState(
    val isFirebaseConfigured: Boolean = false,
    val signedInEmail: String? = null,
    val uid: String? = null,
    val isSyncing: Boolean = false,
    val lastSyncMessage: String? = null,
)

class BoothCloudSyncService(private val context: Context) {

    private val mutableState = MutableStateFlow(CloudAuthState())
    val state: StateFlow<CloudAuthState> = mutableState.asStateFlow()

    private val json = Json { encodeDefaults = true }

    fun refreshAuthState() {
        val configured = isFirebaseReady()
        val user = if (configured) getTenantAuth()?.currentUser else null
        mutableState.value = mutableState.value.copy(
            isFirebaseConfigured = configured,
            signedInEmail = user?.email,
            uid = user?.uid,
        )
    }

    suspend fun signInWithGoogle(activity: Activity): Result<String> {
        if (!isFirebaseReady()) {
            return Result.failure(IllegalStateException("Firebase not configured in preview build."))
        }
        val webClientIdRes = context.resources.getIdentifier(
            "default_web_client_id",
            "string",
            context.packageName,
        )
        if (webClientIdRes == 0) {
            return Result.failure(IllegalStateException("Missing OAuth client ID configuration."))
        }
        val serverClientId = context.getString(webClientIdRes)

        return runCatching {
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(serverClientId)
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()
            val credentialManager = CredentialManager.create(activity)
            val result = credentialManager.getCredential(activity, request)
            val credential = result.credential
            if (credential !is CustomCredential ||
                credential.type != GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                error("Unsupported credential type")
            }
            val googleCred = GoogleIdTokenCredential.createFrom(credential.data)
            val firebaseCred = GoogleAuthProvider.getCredential(googleCred.idToken, null)
            val auth = getTenantAuth() ?: error("Auth unavailable")
            val authResult = auth.signInWithCredential(firebaseCred).await()
            val user = authResult.user ?: error("Sign-in returned no user")
            mutableState.value = mutableState.value.copy(
                isFirebaseConfigured = true,
                signedInEmail = user.email ?: user.uid,
                uid = user.uid,
                lastSyncMessage = "Signed in as ${user.email ?: user.uid}",
            )
            user.email ?: user.uid
        }.onFailure { err ->
            mutableState.value = mutableState.value.copy(
                lastSyncMessage = err.message ?: "Google Sign-In failed",
            )
        }
    }

    fun signOut() {
        getTenantAuth()?.signOut()
        mutableState.value = mutableState.value.copy(
            signedInEmail = null,
            uid = null,
            lastSyncMessage = null,
        )
    }

    suspend fun syncSnapshot(
        snapshot: BoothBackupSnapshot,
        aiAdvice: String,
    ): Result<Long> = withContext(Dispatchers.IO) {
        if (!isFirebaseReady()) {
            return@withContext Result.failure(IllegalStateException("Cloud sync unavailable in offline preview."))
        }
        val auth = getTenantAuth() ?: return@withContext Result.failure(IllegalStateException("Auth unavailable"))
        val uid = auth.currentUser?.uid
            ?: return@withContext Result.failure(IllegalStateException("Sign in with Google first."))
        val db = getNamedFirestore()
            ?: return@withContext Result.failure(IllegalStateException("Firestore unavailable"))

        mutableState.value = mutableState.value.copy(isSyncing = true, lastSyncMessage = null)
        val result = runCatching {
            val now = System.currentTimeMillis()
            val userRoot = db.collection("users").document(uid)

            for (event in snapshot.events) {
                userRoot.collection("records").document("market_events")
                    .collection("items").document(event.id)
                    .set(
                        mapOf(
                            "id" to event.id,
                            "name" to event.name,
                            "location" to event.location,
                            "boothFeeCents" to event.boothFeeCents,
                            "travelExpenseCents" to event.travelExpenseCents,
                            "isActive" to event.isActive,
                            "updatedAtEpochMs" to event.updatedAtEpochMs,
                        ),
                        SetOptions.merge(),
                    ).await()
            }

            for (sku in snapshot.skus) {
                userRoot.collection("records").document("maker_skus")
                    .collection("items").document(sku.id)
                    .set(
                        mapOf(
                            "id" to sku.id,
                            "eventId" to sku.eventId,
                            "name" to sku.name,
                            "skuCode" to sku.skuCode,
                            "retailPriceCents" to sku.retailPriceCents,
                            "cogsCents" to sku.cogsCents,
                            "currentStock" to sku.currentStock,
                            "updatedAtEpochMs" to sku.updatedAtEpochMs,
                        ),
                        SetOptions.merge(),
                    ).await()
            }

            for (sale in snapshot.sales.take(250)) {
                userRoot.collection("records").document("booth_sales_logs")
                    .collection("items").document(sale.id)
                    .set(
                        mapOf(
                            "id" to sale.id,
                            "eventId" to sale.eventId,
                            "skuId" to sale.skuId,
                            "quantity" to sale.quantity,
                            "unitPriceCents" to sale.unitPriceCents,
                            "tenderType" to sale.tenderType.name,
                            "isVoided" to sale.isVoided,
                            "timestampEpochMs" to sale.timestampEpochMs,
                        ),
                        SetOptions.merge(),
                    ).await()
            }

            userRoot.collection("backups").document("latest_snapshot")
                .set(
                    mapOf(
                        "exportedAtEpochMs" to now,
                        "payloadJson" to json.encodeToString(BoothBackupSnapshot.serializer(), snapshot),
                    ),
                    SetOptions.merge(),
                ).await()

            if (aiAdvice.isNotBlank()) {
                userRoot.collection("ai_history").document("latest_advisory")
                    .set(
                        mapOf(
                            "updatedAtEpochMs" to now,
                            "advice" to aiAdvice,
                        ),
                        SetOptions.merge(),
                    ).await()
            }

            now
        }

        mutableState.value = mutableState.value.copy(
            isSyncing = false,
            lastSyncMessage = if (result.isSuccess) {
                "Cloud sync complete"
            } else {
                result.exceptionOrNull()?.message ?: "Sync failed"
            },
        )
        result
    }

    private fun isFirebaseReady(): Boolean =
        runCatching { FirebaseApp.getApps(context).isNotEmpty() }.getOrDefault(false)

    private fun getTenantAuth(): FirebaseAuth? = runCatching {
        FirebaseAuth.getInstance().apply {
            setTenantId(BuildConfig.FIREBASE_TENANT_ID)
        }
    }.getOrNull()

    private fun getNamedFirestore(): FirebaseFirestore? = runCatching {
        FirebaseFirestore.getInstance(FirebaseApp.getInstance(), BuildConfig.FIRESTORE_DATABASE_ID)
    }.getOrNull()
}
