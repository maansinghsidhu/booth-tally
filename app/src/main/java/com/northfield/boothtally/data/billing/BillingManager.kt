package com.northfield.boothtally.data.billing

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import com.northfield.boothtally.data.local.PreferencesRepository
import com.northfield.boothtally.domain.AppTier
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class BillingCatalogItem(
    val productId: String,
    val isSubscription: Boolean,
    val formattedPrice: String?,
    val productDetails: ProductDetails? = null,
)

data class BillingUiState(
    val isConnected: Boolean = false,
    val hasPendingPurchase: Boolean = false,
    val statusMessage: String? = null,
    val monthly: BillingCatalogItem = BillingCatalogItem(BillingManager.PRODUCT_MONTHLY, true, null),
    val yearly: BillingCatalogItem = BillingCatalogItem(BillingManager.PRODUCT_YEARLY, true, null),
    val lifetime: BillingCatalogItem = BillingCatalogItem(BillingManager.PRODUCT_LIFETIME, false, null),
)

class BillingManager(
    context: Context,
    private val preferencesRepository: PreferencesRepository,
) : PurchasesUpdatedListener {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val mutableBillingState = MutableStateFlow(BillingUiState())
    val billingState: StateFlow<BillingUiState> = mutableBillingState.asStateFlow()

    val appTier: StateFlow<AppTier> = preferencesRepository.prefsFlow
        .combine(mutableBillingState) { prefs, _ ->
            if (prefs.hasSubsEntitlement || prefs.hasLifetimeEntitlement || prefs.debugProPreview) {
                AppTier.PRO
            } else {
                AppTier.FREE
            }
        }
        .stateIn(scope, SharingStarted.Eagerly, AppTier.FREE)

    private val billingClient: BillingClient = BillingClient.newBuilder(context.applicationContext)
        .setListener(this)
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .build(),
        )
        .enableAutoServiceReconnection()
        .build()

    @Volatile
    private var hasSubsOwned = false

    @Volatile
    private var hasLifetimeOwned = false

    fun startConnectionAndRefresh() {
        if (billingClient.isReady) {
            queryCatalog()
            refreshPurchases()
            return
        }
        billingClient.startConnection(
            object : BillingClientStateListener {
                override fun onBillingSetupFinished(billingResult: BillingResult) {
                    val connected = billingResult.responseCode == BillingClient.BillingResponseCode.OK
                    mutableBillingState.value = mutableBillingState.value.copy(isConnected = connected)
                    if (connected) {
                        queryCatalog()
                        refreshPurchases()
                    }
                }

                override fun onBillingServiceDisconnected() {
                    mutableBillingState.value = mutableBillingState.value.copy(isConnected = false)
                }
            },
        )
    }

    fun refreshPurchases() {
        if (!billingClient.isReady) return

        val subsParams = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.SUBS)
            .build()
        billingClient.queryPurchasesAsync(subsParams) { result, purchases ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                processPurchases(purchases, isSubsQuery = true)
            }
        }

        val inAppParams = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.INAPP)
            .build()
        billingClient.queryPurchasesAsync(inAppParams) { result, purchases ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                processPurchases(purchases, isSubsQuery = false)
            }
        }
    }

    private fun queryCatalog() {
        val subsList = listOf(PRODUCT_MONTHLY, PRODUCT_YEARLY).map { id ->
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(id)
                .setProductType(BillingClient.ProductType.SUBS)
                .build()
        }
        billingClient.queryProductDetailsAsync(
            QueryProductDetailsParams.newBuilder().setProductList(subsList).build(),
        ) { result, productDetailsResult ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                val list = productDetailsResult.productDetailsList
                val monthlyDetails = list.firstOrNull { it.productId == PRODUCT_MONTHLY }
                val yearlyDetails = list.firstOrNull { it.productId == PRODUCT_YEARLY }
                mutableBillingState.value = mutableBillingState.value.copy(
                    monthly = BillingCatalogItem(
                        productId = PRODUCT_MONTHLY,
                        isSubscription = true,
                        formattedPrice = monthlyDetails?.subscriptionOfferDetails
                            ?.firstOrNull()?.pricingPhases?.pricingPhaseList?.firstOrNull()?.formattedPrice,
                        productDetails = monthlyDetails,
                    ),
                    yearly = BillingCatalogItem(
                        productId = PRODUCT_YEARLY,
                        isSubscription = true,
                        formattedPrice = yearlyDetails?.subscriptionOfferDetails
                            ?.firstOrNull()?.pricingPhases?.pricingPhaseList?.firstOrNull()?.formattedPrice,
                        productDetails = yearlyDetails,
                    ),
                )
            }
        }

        val inAppList = listOf(
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(PRODUCT_LIFETIME)
                .setProductType(BillingClient.ProductType.INAPP)
                .build(),
        )
        billingClient.queryProductDetailsAsync(
            QueryProductDetailsParams.newBuilder().setProductList(inAppList).build(),
        ) { result, productDetailsResult ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                val lifetimeDetails = productDetailsResult.productDetailsList
                    .firstOrNull { it.productId == PRODUCT_LIFETIME }
                mutableBillingState.value = mutableBillingState.value.copy(
                    lifetime = BillingCatalogItem(
                        productId = PRODUCT_LIFETIME,
                        isSubscription = false,
                        formattedPrice = lifetimeDetails?.oneTimePurchaseOfferDetails?.formattedPrice,
                        productDetails = lifetimeDetails,
                    ),
                )
            }
        }
    }

    fun launchPurchase(activity: Activity, productId: String) {
        val state = mutableBillingState.value
        val item = when (productId) {
            PRODUCT_MONTHLY -> state.monthly
            PRODUCT_YEARLY -> state.yearly
            else -> state.lifetime
        }
        val details = item.productDetails
        if (!billingClient.isReady || details == null) {
            mutableBillingState.value = state.copy(
                statusMessage = "Google Play Billing unavailable offline. Use Debug Pro Preview in Settings to test.",
            )
            return
        }

        val offerToken = if (item.isSubscription) {
            details.subscriptionOfferDetails?.firstOrNull()?.offerToken
        } else {
            details.oneTimePurchaseOfferDetailsList?.firstOrNull()?.offerToken
        }

        val productParams = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(details)
            .apply {
                if (!offerToken.isNullOrBlank()) {
                    setOfferToken(offerToken)
                }
            }
            .build()

        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productParams))
            .build()

        val result = billingClient.launchBillingFlow(activity, flowParams)
        if (result.responseCode != BillingClient.BillingResponseCode.OK) {
            mutableBillingState.value = mutableBillingState.value.copy(
                statusMessage = result.debugMessage.ifBlank { "Unable to launch Google Play checkout." },
            )
        }
    }

    override fun onPurchasesUpdated(billingResult: BillingResult, purchases: MutableList<Purchase>?) {
        when (billingResult.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                if (!purchases.isNullOrEmpty()) {
                    val subs = purchases.filter { p ->
                        p.products.any { it == PRODUCT_MONTHLY || it == PRODUCT_YEARLY }
                    }
                    val inApps = purchases.filter { p -> p.products.contains(PRODUCT_LIFETIME) }
                    if (subs.isNotEmpty()) processPurchases(subs, isSubsQuery = true)
                    if (inApps.isNotEmpty()) processPurchases(inApps, isSubsQuery = false)
                }
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                mutableBillingState.value = mutableBillingState.value.copy(statusMessage = null)
            }
            else -> {
                val msg = billingResult.debugMessage.ifBlank {
                    "Billing error ${billingResult.responseCode}"
                }
                mutableBillingState.value = mutableBillingState.value.copy(statusMessage = msg)
            }
        }
    }

    private fun processPurchases(purchases: List<Purchase>, isSubsQuery: Boolean) {
        var ownedInCategory = false
        var pendingFound = false

        for (purchase in purchases) {
            when (purchase.purchaseState) {
                Purchase.PurchaseState.PURCHASED -> {
                    ownedInCategory = true
                    if (!purchase.isAcknowledged) {
                        val ackParams = AcknowledgePurchaseParams.newBuilder()
                            .setPurchaseToken(purchase.purchaseToken)
                            .build()
                        billingClient.acknowledgePurchase(ackParams) { }
                    }
                }
                Purchase.PurchaseState.PENDING -> {
                    pendingFound = true
                }
                else -> Unit
            }
        }

        if (isSubsQuery) {
            hasSubsOwned = ownedInCategory
        } else {
            hasLifetimeOwned = ownedInCategory
        }

        mutableBillingState.value = mutableBillingState.value.copy(hasPendingPurchase = pendingFound)
        scope.launch(Dispatchers.IO) {
            preferencesRepository.setBillingEntitlements(
                hasSubs = hasSubsOwned,
                hasLifetime = hasLifetimeOwned,
            )
        }
    }

    companion object {
        const val PRODUCT_MONTHLY = "boothtally_pro_monthly"
        const val PRODUCT_YEARLY = "boothtally_pro_yearly"
        const val PRODUCT_LIFETIME = "boothtally_pro_lifetime"
    }
}
