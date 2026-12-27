package com.northfield.boothtally.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStoreFile
import com.northfield.boothtally.domain.TenderType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap

data class UserPrefsSnapshot(
    val selectedTender: TenderType = TenderType.CASH,
    val useDynamicColor: Boolean = false,
    val debugProPreview: Boolean = false,
    val hasSubsEntitlement: Boolean = false,
    val hasLifetimeEntitlement: Boolean = false,
    val lastAiAdvice: String = "",
    val lastSyncedEpochMs: Long = 0L,
)

class PreferencesRepository(private val context: Context) {

    private val dataStore: DataStore<Preferences> = getOrCreateStore(context.applicationContext)

    private object Keys {
        val selectedTender = stringPreferencesKey("selected_tender")
        val useDynamicColor = booleanPreferencesKey("use_dynamic_color")
        val debugProPreview = booleanPreferencesKey("debug_pro_preview")
        val hasSubsEntitlement = booleanPreferencesKey("has_subs_entitlement")
        val hasLifetimeEntitlement = booleanPreferencesKey("has_lifetime_entitlement")
        val lastAiAdvice = stringPreferencesKey("last_ai_advice")
        val lastSyncedEpochMs = longPreferencesKey("last_synced_epoch_ms")
    }

    val prefsFlow: Flow<UserPrefsSnapshot> = dataStore.data.map { prefs ->
        UserPrefsSnapshot(
            selectedTender = TenderType.entries.firstOrNull {
                it.name == prefs[Keys.selectedTender]
            } ?: TenderType.CASH,
            useDynamicColor = prefs[Keys.useDynamicColor] ?: false,
            debugProPreview = prefs[Keys.debugProPreview] ?: false,
            hasSubsEntitlement = prefs[Keys.hasSubsEntitlement] ?: false,
            hasLifetimeEntitlement = prefs[Keys.hasLifetimeEntitlement] ?: false,
            lastAiAdvice = prefs[Keys.lastAiAdvice] ?: "",
            lastSyncedEpochMs = prefs[Keys.lastSyncedEpochMs] ?: 0L,
        )
    }

    suspend fun getSnapshot(): UserPrefsSnapshot = withContext(Dispatchers.IO) {
        prefsFlow.first()
    }

    suspend fun setSelectedTender(tender: TenderType) = withContext(Dispatchers.IO) {
        dataStore.edit { it[Keys.selectedTender] = tender.name }
    }

    suspend fun setUseDynamicColor(enabled: Boolean) = withContext(Dispatchers.IO) {
        dataStore.edit { it[Keys.useDynamicColor] = enabled }
    }

    suspend fun setDebugProPreview(enabled: Boolean) = withContext(Dispatchers.IO) {
        dataStore.edit { it[Keys.debugProPreview] = enabled }
    }

    suspend fun setBillingEntitlements(hasSubs: Boolean, hasLifetime: Boolean) = withContext(Dispatchers.IO) {
        dataStore.edit {
            it[Keys.hasSubsEntitlement] = hasSubs
            it[Keys.hasLifetimeEntitlement] = hasLifetime
        }
    }

    suspend fun setLastAiAdvice(advice: String) = withContext(Dispatchers.IO) {
        dataStore.edit { it[Keys.lastAiAdvice] = advice }
    }

    suspend fun setLastSyncedEpochMs(epochMs: Long) = withContext(Dispatchers.IO) {
        dataStore.edit { it[Keys.lastSyncedEpochMs] = epochMs }
    }

    companion object {
        private val storesByPath = ConcurrentHashMap<String, DataStore<Preferences>>()

        private fun getOrCreateStore(appContext: Context): DataStore<Preferences> {
            val file = appContext.preferencesDataStoreFile("booth_tally_prefs")
            return storesByPath.computeIfAbsent(file.canonicalPath) {
                PreferenceDataStoreFactory.create(produceFile = { file })
            }
        }
    }
}
