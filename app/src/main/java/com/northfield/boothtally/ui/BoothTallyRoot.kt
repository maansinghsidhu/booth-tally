package com.northfield.boothtally.ui

import android.app.Activity
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.northfield.boothtally.R
import com.northfield.boothtally.data.export.SeasonPdfExporter
import com.northfield.boothtally.domain.CsvSanitizer
import com.northfield.boothtally.ui.components.CompactMarketTopBar
import com.northfield.boothtally.ui.components.LiveBreakevenRibbon
import com.northfield.boothtally.ui.modals.CustomSaleDialog
import com.northfield.boothtally.ui.modals.DeleteSkuDialog
import com.northfield.boothtally.ui.modals.FairEditorSheet
import com.northfield.boothtally.ui.modals.PaywallSheet
import com.northfield.boothtally.ui.modals.SkuEditorSheet
import com.northfield.boothtally.ui.modals.SwitchFairDialog
import com.northfield.boothtally.ui.screens.BreakevenScreen
import com.northfield.boothtally.ui.screens.SettingsActions
import com.northfield.boothtally.ui.screens.SettingsAndProScreen
import com.northfield.boothtally.ui.screens.StockAndFairActions
import com.northfield.boothtally.ui.screens.StockAndFairScreen
import com.northfield.boothtally.ui.screens.TapPadScreen
import com.northfield.boothtally.ui.theme.BoothTallyTheme

private const val PRIVACY_POLICY_URL =
    "https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#booth-tally"

private data class ModalControllerState(
    val showPaywall: Boolean = false,
    val showCustomSaleDialog: Boolean = false,
    val showSwitchFairDialog: Boolean = false,
    val editingSkuId: String? = null,
    val showAddSkuSheet: Boolean = false,
    val editingFairId: String? = null,
    val showNewFairSheet: Boolean = false,
    val skuPendingDeleteId: String? = null,
)

private val ModalStateSaver = listSaver<ModalControllerState, Any?>(
    save = { state ->
        listOf(
            state.showPaywall,
            state.showCustomSaleDialog,
            state.showSwitchFairDialog,
            state.editingSkuId,
            state.showAddSkuSheet,
            state.editingFairId,
            state.showNewFairSheet,
            state.skuPendingDeleteId,
        )
    },
    restore = { list ->
        ModalControllerState(
            showPaywall = list[0] as Boolean,
            showCustomSaleDialog = list[1] as Boolean,
            showSwitchFairDialog = list[2] as Boolean,
            editingSkuId = list[3] as String?,
            showAddSkuSheet = list[4] as Boolean,
            editingFairId = list[5] as String?,
            showNewFairSheet = list[6] as Boolean,
            skuPendingDeleteId = list[7] as String?,
        )
    },
)

private fun readBytesWithLimit(
    inputStream: java.io.InputStream,
    maxBytes: Int,
): ByteArray {
    val buffer = ByteArray(8192)
    val out = java.io.ByteArrayOutputStream()
    while (out.size() < maxBytes) {
        val toRead = minOf(buffer.size, maxBytes - out.size())
        val read = inputStream.read(buffer, 0, toRead)
        if (read == -1) break
        out.write(buffer, 0, read)
    }
    return out.toByteArray()
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun BoothTallyRoot(
    viewModel: BoothTallyViewModel,
    initialTab: BoothTab = BoothTab.TAP_PAD,
    triggerExportOnLaunch: Boolean = false,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val activity = context as? Activity
    val snackbarHostState = remember { SnackbarHostState() }

    var selectedTab by rememberSaveable { mutableStateOf(initialTab) }
    var modals by rememberSaveable(stateSaver = ModalStateSaver) {
        mutableStateOf(ModalControllerState())
    }
    var selectedPhotoUri by rememberSaveable { mutableStateOf<Uri?>(null) }
    var pendingJsonBackup by rememberSaveable { mutableStateOf<String?>(null) }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) selectedPhotoUri = uri
    }
    val jsonExportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        val payload = pendingJsonBackup
        pendingJsonBackup = null
        if (uri != null && payload != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { it.write(payload.toByteArray(Charsets.UTF_8)) }
            }
        }
    }
    val jsonImportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.use {
                    readBytesWithLimit(it, CsvSanitizer.MAX_IMPORT_BYTES + 1)
                }
            }.getOrNull()?.let(viewModel::importBackupBytes)
        }
    }

    LaunchedEffect(triggerExportOnLaunch) {
        if (triggerExportOnLaunch) selectedTab = BoothTab.BREAKEVEN
    }

    BoothEventsEffect(
        viewModel = viewModel,
        state = state,
        snackbarHostState = snackbarHostState,
        onSaveJson = { payload ->
            pendingJsonBackup = payload
            jsonExportLauncher.launch("boothtally-backup.json")
        },
    )

    BoothTallyTheme(useDynamicColor = state.prefs.useDynamicColor) {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .semantics { testTagsAsResourceId = true },
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                if (selectedTab == BoothTab.TAP_PAD) {
                    LiveBreakevenRibbon(
                        summary = state.activeSummary,
                        selectedTender = state.prefs.selectedTender,
                        onSelectTender = viewModel::selectTender,
                        onOpenBreakeven = { selectedTab = BoothTab.BREAKEVEN },
                    )
                } else {
                    CompactMarketTopBar(summary = state.activeSummary)
                }
            },
            bottomBar = { BoothBottomBar(selectedTab = selectedTab, onSelectTab = { selectedTab = it }) },
        ) { innerPadding ->
            BoothTabContent(
                selectedTab = selectedTab,
                state = state,
                viewModel = viewModel,
                activity = activity,
                selectedPhotoUri = selectedPhotoUri,
                onPickPhoto = {
                    photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
                onImportJson = { jsonImportLauncher.launch(arrayOf("application/json", "*/*")) },
                onUpdateModals = { modals = it(modals) },
                modifier = Modifier.padding(innerPadding),
            )
        }

        BoothModalsHost(
            modals = modals,
            state = state,
            viewModel = viewModel,
            activity = activity,
            onUpdateModals = { modals = it(modals) },
        )
    }
}

@Composable
private fun BoothEventsEffect(
    viewModel: BoothTallyViewModel,
    state: BoothUiState,
    snackbarHostState: SnackbarHostState,
    onSaveJson: (String) -> Unit,
) {
    val context = LocalContext.current
    LaunchedEffect(viewModel) {
        viewModel.uiEvents.collect { event ->
            when (event) {
                is BoothUiEvent.ShareFile -> {
                    val share = SeasonPdfExporter.buildShareIntent(event.uri, event.mimeType, event.subject)
                    runCatching { context.startActivity(Intent.createChooser(share, event.subject)) }
                }
                is BoothUiEvent.SharePlainText -> {
                    val share = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, event.subject)
                        putExtra(Intent.EXTRA_TEXT, event.text)
                    }
                    runCatching { context.startActivity(Intent.createChooser(share, event.subject)) }
                }
                is BoothUiEvent.SaveJsonBackup -> onSaveJson(event.jsonPayload)
            }
        }
    }
    LaunchedEffect(state.exportMessage, state.errorMessage) {
        val msg = state.errorMessage ?: state.exportMessage?.let { context.getString(R.string.export_success, it) }
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessages()
        }
    }
}

@Composable
private fun BoothBottomBar(
    selectedTab: BoothTab,
    onSelectTab: (BoothTab) -> Unit,
) {
    NavigationBar {
        NavigationBarItem(
            selected = selectedTab == BoothTab.TAP_PAD,
            onClick = { onSelectTab(BoothTab.TAP_PAD) },
            icon = { Icon(Icons.Rounded.GridView, contentDescription = null) },
            label = {
                Text(
                    stringResource(R.string.nav_tap_pad),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            },
            modifier = Modifier.testTag("nav_tap_pad"),
        )
        NavigationBarItem(
            selected = selectedTab == BoothTab.BREAKEVEN,
            onClick = { onSelectTab(BoothTab.BREAKEVEN) },
            icon = { Icon(Icons.AutoMirrored.Rounded.TrendingUp, contentDescription = null) },
            label = {
                Text(
                    stringResource(R.string.nav_breakeven),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            },
            modifier = Modifier.testTag("nav_breakeven"),
        )
        NavigationBarItem(
            selected = selectedTab == BoothTab.STOCK_FAIR,
            onClick = { onSelectTab(BoothTab.STOCK_FAIR) },
            icon = { Icon(Icons.Rounded.Inventory2, contentDescription = null) },
            label = {
                Text(
                    stringResource(R.string.nav_stock_fair),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            },
            modifier = Modifier.testTag("nav_stock_fair"),
        )
        NavigationBarItem(
            selected = selectedTab == BoothTab.SETTINGS,
            onClick = { onSelectTab(BoothTab.SETTINGS) },
            icon = { Icon(Icons.Rounded.Settings, contentDescription = null) },
            label = {
                Text(
                    stringResource(R.string.nav_settings),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            },
            modifier = Modifier.testTag("nav_settings"),
        )
    }
}

@Composable
private fun BoothTabContent(
    selectedTab: BoothTab,
    state: BoothUiState,
    viewModel: BoothTallyViewModel,
    activity: Activity?,
    selectedPhotoUri: Uri?,
    onPickPhoto: () -> Unit,
    onImportJson: () -> Unit,
    onUpdateModals: ((ModalControllerState) -> ModalControllerState) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    when (selectedTab) {
        BoothTab.TAP_PAD -> TapPadScreen(
            skus = state.filteredSkus,
            summary = state.activeSummary,
            searchQuery = state.skuSearchQuery,
            lastTapSale = state.lastTapSale,
            onSearchChange = viewModel::updateSkuSearch,
            onTapSku = viewModel::tapSkuSale,
            onUndoLastTap = viewModel::undoLastTap,
            onOpenCustomSale = { onUpdateModals { it.copy(showCustomSaleDialog = true) } },
            onOpenAddSku = { onUpdateModals { it.copy(showAddSkuSheet = true) } },
            modifier = modifier,
        )
        BoothTab.BREAKEVEN -> BreakevenScreen(
            summary = state.activeSummary,
            seasonSummary = state.seasonSummary,
            appTier = state.appTier,
            onExportCsv = viewModel::exportActiveCsv,
            onExportPlainText = viewModel::exportPlainTextSummary,
            onExportSeasonPdf = viewModel::exportSeasonPdf,
            onOpenPaywall = { onUpdateModals { it.copy(showPaywall = true) } },
            modifier = modifier,
        )
        BoothTab.STOCK_FAIR -> StockAndFairScreen(
            activeEvent = state.activeEvent,
            skus = state.activeSkus,
            appTier = state.appTier,
            lastAiAdvice = state.prefs.lastAiAdvice,
            isAdvisorLoading = state.isAdvisorLoading,
            selectedBoothPhotoUri = selectedPhotoUri,
            actions = StockAndFairActions(
                onEditFair = {
                    val activeId = state.activeEvent?.id
                    onUpdateModals { it.copy(editingFairId = activeId) }
                },
                onNewFair = { onUpdateModals { it.copy(showNewFairSheet = true) } },
                onSwitchFair = { onUpdateModals { it.copy(showSwitchFairDialog = true) } },
                onAddSku = { onUpdateModals { it.copy(showAddSkuSheet = true) } },
                onEditSku = { sku -> onUpdateModals { it.copy(editingSkuId = sku.id) } },
                onRestockSku = { viewModel.restockSku(it.id, 5) },
                onRequestDeleteSku = { sku -> onUpdateModals { it.copy(skuPendingDeleteId = sku.id) } },
                onPickBoothPhoto = onPickPhoto,
                onRunAiAdvisor = { viewModel.runAiRestockAdvisor(selectedPhotoUri) },
                onOpenPaywall = { onUpdateModals { it.copy(showPaywall = true) } },
            ),
            modifier = modifier,
        )
        BoothTab.SETTINGS -> SettingsAndProScreen(
            appTier = state.appTier,
            prefs = state.prefs,
            cloudState = state.cloudState,
            actions = SettingsActions(
                onOpenPaywall = { onUpdateModals { it.copy(showPaywall = true) } },
                onToggleDebugPro = viewModel::setDebugProPreview,
                onToggleDynamicColor = viewModel::setUseDynamicColor,
                onSignInGoogle = { activity?.let(viewModel::signInWithGoogle) },
                onSignOut = viewModel::signOut,
                onSyncNow = viewModel::syncCloudNow,
                onExportJsonBackup = viewModel::requestJsonBackupExport,
                onImportJsonBackup = onImportJson,
                onOpenPrivacyPolicy = {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(PRIVACY_POLICY_URL))
                    runCatching { context.startActivity(intent) }
                },
            ),
            modifier = modifier,
        )
    }
}

@Composable
private fun BoothModalsHost(
    modals: ModalControllerState,
    state: BoothUiState,
    viewModel: BoothTallyViewModel,
    activity: Activity?,
    onUpdateModals: ((ModalControllerState) -> ModalControllerState) -> Unit,
) {
    if (modals.showPaywall) {
        PaywallSheet(
            billingState = state.billingState,
            onSelectPlan = { productId -> activity?.let { viewModel.launchPurchase(it, productId) } },
            onRestorePurchases = viewModel::restorePurchases,
            onDismiss = { onUpdateModals { it.copy(showPaywall = false) } },
        )
    }
    if (modals.showCustomSaleDialog) {
        CustomSaleDialog(
            onSave = { label, price, cogs ->
                viewModel.recordCustomSale(label, price, cogs)
                onUpdateModals { it.copy(showCustomSaleDialog = false) }
            },
            onDismiss = { onUpdateModals { it.copy(showCustomSaleDialog = false) } },
        )
    }
    if (modals.showSwitchFairDialog) {
        SwitchFairDialog(
            events = state.events,
            onSelectEvent = { id ->
                viewModel.activateEvent(id)
                onUpdateModals { it.copy(showSwitchFairDialog = false) }
            },
            onDismiss = { onUpdateModals { it.copy(showSwitchFairDialog = false) } },
        )
    }
    val currentEventId = state.activeEvent?.id
    val editingSku = state.activeSkus.find { it.id == modals.editingSkuId }
    if ((modals.showAddSkuSheet || editingSku != null) && currentEventId != null) {
        SkuEditorSheet(
            eventId = currentEventId,
            existingSku = editingSku,
            nextSortOrder = state.activeSkus.size,
            onSave = { saved ->
                viewModel.saveSku(saved)
                onUpdateModals { it.copy(showAddSkuSheet = false, editingSkuId = null) }
            },
            onDismiss = { onUpdateModals { it.copy(showAddSkuSheet = false, editingSkuId = null) } },
        )
    }
    val editingFair = state.events.find { it.id == modals.editingFairId }
    if (modals.showNewFairSheet || editingFair != null) {
        FairEditorSheet(
            existingEvent = editingFair,
            onSave = { saved ->
                viewModel.saveEvent(saved, activate = true)
                onUpdateModals { it.copy(showNewFairSheet = false, editingFairId = null) }
            },
            onDismiss = { onUpdateModals { it.copy(showNewFairSheet = false, editingFairId = null) } },
        )
    }
    state.activeSkus.find { it.id == modals.skuPendingDeleteId }?.let { target ->
        DeleteSkuDialog(
            sku = target,
            onConfirm = {
                viewModel.archiveSku(target.id)
                onUpdateModals { it.copy(skuPendingDeleteId = null) }
            },
            onDismiss = { onUpdateModals { it.copy(skuPendingDeleteId = null) } },
        )
    }
}
