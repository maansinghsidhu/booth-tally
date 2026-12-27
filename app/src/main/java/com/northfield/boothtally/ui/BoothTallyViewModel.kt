package com.northfield.boothtally.ui

import android.app.Activity
import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.northfield.boothtally.data.BoothRepository
import com.northfield.boothtally.data.ai.BoothAiAdvisorService
import com.northfield.boothtally.data.billing.BillingManager
import com.northfield.boothtally.data.billing.BillingUiState
import com.northfield.boothtally.data.export.SeasonPdfExporter
import com.northfield.boothtally.data.local.UserPrefsSnapshot
import com.northfield.boothtally.data.sync.BoothCloudSyncService
import com.northfield.boothtally.data.sync.CloudAuthState
import com.northfield.boothtally.domain.AppTier
import com.northfield.boothtally.domain.BoothSaleLog
import com.northfield.boothtally.domain.CsvSanitizer
import com.northfield.boothtally.domain.ImportValidationResult
import com.northfield.boothtally.domain.MakerSku
import com.northfield.boothtally.domain.MarketEvent
import com.northfield.boothtally.domain.MarketPnlEngine
import com.northfield.boothtally.domain.MarketPnlSummary
import com.northfield.boothtally.domain.SeasonPnlSummary
import com.northfield.boothtally.domain.TenderType
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class BoothUiState(
    val isLoading: Boolean = true,
    val events: List<MarketEvent> = emptyList(),
    val activeEvent: MarketEvent? = null,
    val activeSkus: List<MakerSku> = emptyList(),
    val filteredSkus: List<MakerSku> = emptyList(),
    val activeSales: List<BoothSaleLog> = emptyList(),
    val activeSummary: MarketPnlSummary? = null,
    val seasonSummary: SeasonPnlSummary? = null,
    val prefs: UserPrefsSnapshot = UserPrefsSnapshot(),
    val appTier: AppTier = AppTier.FREE,
    val billingState: BillingUiState = BillingUiState(),
    val cloudState: CloudAuthState = CloudAuthState(),
    val skuSearchQuery: String = "",
    val lastTapSale: BoothSaleLog? = null,
    val isAdvisorLoading: Boolean = false,
    val lastAiUsedLive: Boolean = false,
    val exportMessage: String? = null,
    val errorMessage: String? = null,
)

sealed interface BoothUiEvent {
    data class ShareFile(val uri: Uri, val mimeType: String, val subject: String) : BoothUiEvent
    data class SharePlainText(val subject: String, val text: String) : BoothUiEvent
    data class SaveJsonBackup(val jsonPayload: String) : BoothUiEvent
}

private data class TransientUiState(
    val skuSearchQuery: String = "",
    val lastTapSale: BoothSaleLog? = null,
    val isAdvisorLoading: Boolean = false,
    val lastAiUsedLive: Boolean = false,
    val exportMessage: String? = null,
    val errorMessage: String? = null,
)

class BoothTallyViewModel @JvmOverloads constructor(
    application: Application,
    private val repository: BoothRepository = BoothRepository(application),
    private val billingManager: BillingManager = BillingManager(application, repository.preferencesRepository),
    private val aiAdvisor: BoothAiAdvisorService = BoothAiAdvisorService(application),
    private val cloudSync: BoothCloudSyncService = BoothCloudSyncService(application),
) : AndroidViewModel(application) {

    private val transientState = MutableStateFlow(TransientUiState())
    private val mutableEvents = MutableSharedFlow<BoothUiEvent>(extraBufferCapacity = 8)
    val uiEvents: SharedFlow<BoothUiEvent> = mutableEvents.asSharedFlow()

    private val coreDataFlow = combine(
        repository.eventsFlow,
        repository.skusFlow,
        repository.salesFlow,
        repository.preferencesRepository.prefsFlow,
    ) { events, skus, sales, prefs ->
        CoreDataSnapshot(events, skus, sales, prefs)
    }

    val uiState: StateFlow<BoothUiState> = combine(
        coreDataFlow,
        billingManager.appTier,
        billingManager.billingState,
        cloudSync.state,
        transientState,
    ) { core, tier, billing, cloud, transient ->
        val activeEvent = core.events.firstOrNull { it.isActive } ?: core.events.firstOrNull()
        val activeSkus = if (activeEvent != null) {
            core.skus.filter { it.eventId == activeEvent.id && !it.isArchived }
        } else {
            emptyList()
        }
        val q = transient.skuSearchQuery.trim()
        val filtered = if (q.isEmpty()) {
            activeSkus
        } else {
            activeSkus.filter {
                it.name.contains(q, ignoreCase = true) ||
                    it.skuCode.contains(q, ignoreCase = true) ||
                    it.variantLabel.contains(q, ignoreCase = true)
            }
        }
        val activeSales = if (activeEvent != null) {
            core.sales.filter { it.eventId == activeEvent.id }
        } else {
            emptyList()
        }
        val activeSummary = activeEvent?.let {
            MarketPnlEngine.computeEventSummary(it, core.skus, core.sales)
        }
        val seasonSummary = if (core.events.isNotEmpty()) {
            MarketPnlEngine.computeSeasonSummary(core.events, core.skus, core.sales)
        } else {
            null
        }
        BoothUiState(
            isLoading = false,
            events = core.events,
            activeEvent = activeEvent,
            activeSkus = activeSkus,
            filteredSkus = filtered,
            activeSales = activeSales,
            activeSummary = activeSummary,
            seasonSummary = seasonSummary,
            prefs = core.prefs,
            appTier = tier,
            billingState = billing,
            cloudState = cloud,
            skuSearchQuery = transient.skuSearchQuery,
            lastTapSale = transient.lastTapSale,
            isAdvisorLoading = transient.isAdvisorLoading,
            lastAiUsedLive = transient.lastAiUsedLive,
            exportMessage = transient.exportMessage,
            errorMessage = transient.errorMessage,
        )
    }.stateIn(viewModelScope, SharingStarted.Eagerly, BoothUiState())

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            billingManager.startConnectionAndRefresh()
            cloudSync.refreshAuthState()
        }
    }

    fun onResumeLifecycle() {
        billingManager.refreshPurchases()
        cloudSync.refreshAuthState()
    }

    fun selectTender(tender: TenderType) {
        viewModelScope.launch {
            repository.preferencesRepository.setSelectedTender(tender)
        }
    }

    fun updateSkuSearch(query: String) {
        transientState.value = transientState.value.copy(skuSearchQuery = query)
    }

    fun tapSkuSale(sku: MakerSku) {
        val state = uiState.value
        val event = state.activeEvent ?: return
        val tender = state.prefs.selectedTender
        viewModelScope.launch {
            val recorded = repository.recordSkuSale(event, sku, tender, quantity = 1)
            transientState.value = transientState.value.copy(lastTapSale = recorded)
        }
    }

    fun recordCustomSale(label: String, priceCents: Long, cogsCents: Long) {
        val state = uiState.value
        val event = state.activeEvent ?: return
        val tender = state.prefs.selectedTender
        viewModelScope.launch {
            val recorded = repository.recordCustomSale(event, label, priceCents, cogsCents, tender)
            transientState.value = transientState.value.copy(lastTapSale = recorded)
        }
    }

    fun undoLastTap() {
        val last = transientState.value.lastTapSale ?: return
        viewModelScope.launch {
            repository.undoSale(last)
            transientState.value = transientState.value.copy(lastTapSale = null)
        }
    }

    fun saveEvent(event: MarketEvent, activate: Boolean) {
        viewModelScope.launch {
            repository.saveEvent(event, activate)
        }
    }

    fun activateEvent(eventId: String) {
        viewModelScope.launch {
            repository.activateEvent(eventId)
            transientState.value = transientState.value.copy(lastTapSale = null)
        }
    }

    fun saveSku(sku: MakerSku) {
        viewModelScope.launch {
            repository.saveSku(sku)
        }
    }

    fun restockSku(skuId: String, delta: Int) {
        viewModelScope.launch {
            repository.restockSku(skuId, delta)
        }
    }

    fun archiveSku(skuId: String) {
        viewModelScope.launch {
            repository.archiveSku(skuId)
        }
    }

    fun exportActiveCsv() {
        val state = uiState.value
        val event = state.activeEvent ?: return
        val summary = state.activeSummary ?: return
        viewModelScope.launch {
            runCatching {
                val csv = CsvSanitizer.buildEventLedgerCsv(event, summary, state.activeSales)
                val safeSlug = event.name.lowercase().replace(Regex("[^a-z0-9]+"), "-").trim('-')
                val fileName = "boothtally-${safeSlug.ifBlank { "market" }}.csv"
                val uri = SeasonPdfExporter.writeTextFileToCache(getApplication(), fileName, csv)
                transientState.value = transientState.value.copy(exportMessage = fileName)
                mutableEvents.emit(
                    BoothUiEvent.ShareFile(uri, "text/csv", "${event.name} CSV Ledger"),
                )
            }.onFailure { err ->
                transientState.value = transientState.value.copy(errorMessage = err.message ?: "Export failed")
            }
        }
    }

    fun exportPlainTextSummary() {
        val state = uiState.value
        val event = state.activeEvent ?: return
        val summary = state.activeSummary ?: return
        viewModelScope.launch {
            val text = CsvSanitizer.buildPlainTextSettlement(event, summary)
            transientState.value = transientState.value.copy(exportMessage = "${event.name} summary")
            mutableEvents.emit(BoothUiEvent.SharePlainText("${event.name} Settlement", text))
        }
    }

    fun exportSeasonPdf() {
        val state = uiState.value
        val season = state.seasonSummary ?: return
        viewModelScope.launch {
            runCatching {
                val snapshot = repository.buildBackupSnapshot()
                val summaries = snapshot.events.map { ev ->
                    MarketPnlEngine.computeEventSummary(ev, snapshot.skus, snapshot.sales)
                }
                val uri = SeasonPdfExporter.writeSeasonPdfToCache(getApplication(), season, summaries)
                transientState.value = transientState.value.copy(exportMessage = "boothtally-season-pnl.pdf")
                mutableEvents.emit(
                    BoothUiEvent.ShareFile(uri, "application/pdf", "BoothTally Season P&L Report"),
                )
            }.onFailure { err ->
                transientState.value = transientState.value.copy(errorMessage = err.message ?: "PDF export failed")
            }
        }
    }

    fun runAiRestockAdvisor(photoUri: Uri?) {
        val summary = uiState.value.activeSummary ?: return
        viewModelScope.launch {
            transientState.value = transientState.value.copy(isAdvisorLoading = true)
            val result = aiAdvisor.generateRestockAndPricingAdvice(summary, photoUri)
            repository.preferencesRepository.setLastAiAdvice(result.text)
            transientState.value = transientState.value.copy(
                isAdvisorLoading = false,
                lastAiUsedLive = result.usedLiveGemini,
            )
        }
    }

    fun setUseDynamicColor(enabled: Boolean) {
        viewModelScope.launch {
            repository.preferencesRepository.setUseDynamicColor(enabled)
        }
    }

    fun setDebugProPreview(enabled: Boolean) {
        viewModelScope.launch {
            repository.preferencesRepository.setDebugProPreview(enabled)
        }
    }

    fun launchPurchase(activity: Activity, productId: String) {
        billingManager.launchPurchase(activity, productId)
    }

    fun restorePurchases() {
        billingManager.startConnectionAndRefresh()
        billingManager.refreshPurchases()
    }

    fun signInWithGoogle(activity: Activity) {
        viewModelScope.launch {
            cloudSync.signInWithGoogle(activity)
        }
    }

    fun signOut() {
        cloudSync.signOut()
    }

    fun syncCloudNow() {
        viewModelScope.launch {
            val snapshot = repository.buildBackupSnapshot()
            val advice = uiState.value.prefs.lastAiAdvice
            val res = cloudSync.syncSnapshot(snapshot, advice)
            res.onSuccess { ts ->
                repository.preferencesRepository.setLastSyncedEpochMs(ts)
            }
        }
    }

    fun requestJsonBackupExport() {
        viewModelScope.launch {
            val json = repository.encodeBackupJson()
            mutableEvents.emit(BoothUiEvent.SaveJsonBackup(json))
        }
    }

    fun importBackupBytes(rawBytes: ByteArray) {
        viewModelScope.launch {
            when (val res = CsvSanitizer.validateImportPayload(rawBytes)) {
                is ImportValidationResult.Valid -> {
                    runCatching {
                        repository.importBackupSnapshot(res.snapshot)
                    }.onSuccess {
                        transientState.value = transientState.value.copy(
                            exportMessage = "${res.snapshot.events.size} fair(s) imported",
                        )
                    }.onFailure { err ->
                        transientState.value = transientState.value.copy(
                            errorMessage = err.message ?: "Import failed",
                        )
                    }
                }
                is ImportValidationResult.Invalid -> {
                    transientState.value = transientState.value.copy(errorMessage = res.reason)
                }
            }
        }
    }

    fun clearMessages() {
        transientState.value = transientState.value.copy(exportMessage = null, errorMessage = null)
    }

    private data class CoreDataSnapshot(
        val events: List<MarketEvent>,
        val skus: List<MakerSku>,
        val sales: List<BoothSaleLog>,
        val prefs: UserPrefsSnapshot,
    )
}
