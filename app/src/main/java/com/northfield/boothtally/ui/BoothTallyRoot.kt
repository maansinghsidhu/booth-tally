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
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.TrendingUp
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.northfield.boothtally.R
import com.northfield.boothtally.data.export.SeasonPdfExporter
import com.northfield.boothtally.domain.MakerSku
import com.northfield.boothtally.domain.MarketEvent
import com.northfield.boothtally.ui.components.LiveBreakevenRibbon
import com.northfield.boothtally.ui.modals.CustomSaleDialog
import com.northfield.boothtally.ui.modals.DeleteSkuDialog
import com.northfield.boothtally.ui.modals.FairEditorSheet
import com.northfield.boothtally.ui.modals.PaywallSheet
import com.northfield.boothtally.ui.modals.SkuEditorSheet
import com.northfield.boothtally.ui.modals.SwitchFairDialog
import com.northfield.boothtally.ui.screens.BreakevenScreen
import com.northfield.boothtally.ui.screens.SettingsAndProScreen
import com.northfield.boothtally.ui.screens.StockAndFairScreen
import com.northfield.boothtally.ui.screens.TapPadScreen
import com.northfield.boothtally.ui.theme.BoothTallyTheme

enum class BoothTab {
    TAP_PAD,
    BREAKEVEN,
    STOCK_FAIR,
    SETTINGS,
}

private const val PRIVACY_POLICY_URL =
    "https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#booth-tally"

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
    var showPaywall by rememberSaveable { mutableStateOf(false) }
    var showCustomSaleDialog by rememberSaveable { mutableStateOf(false) }
    var showSwitchFairDialog by rememberSaveable { mutableStateOf(false) }
    var editingSku by remember { mutableStateOf<MakerSku?>(null) }
    var showAddSkuSheet by rememberSaveable { mutableStateOf(false) }
    var editingFair by remember { mutableStateOf<MarketEvent?>(null) }
    var showNewFairSheet by rememberSaveable { mutableStateOf(false) }
    var skuPendingDelete by remember { mutableStateOf<MakerSku?>(null) }
    var selectedPhotoUri by remember { mutableStateOf<Uri?>(null) }
    var pendingJsonBackup by remember { mutableStateOf<String?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) selectedPhotoUri = uri
    }

    val createJsonBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        val payload = pendingJsonBackup
        pendingJsonBackup = null
        if (uri != null && payload != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(payload.toByteArray(Charsets.UTF_8))
                }
            }
        }
    }

    val openJsonBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.use { input ->
                    input.readBytes()
                }
            }.getOrNull()?.let { bytes ->
                viewModel.importBackupBytes(bytes)
            }
        }
    }

    LaunchedEffect(triggerExportOnLaunch) {
        if (triggerExportOnLaunch) {
            selectedTab = BoothTab.BREAKEVEN
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.uiEvents.collect { event ->
            when (event) {
                is BoothUiEvent.ShareFile -> {
                    val share = SeasonPdfExporter.buildShareIntent(
                        uri = event.uri,
                        mimeType = event.mimeType,
                        subject = event.subject,
                    )
                    runCatching {
                        context.startActivity(Intent.createChooser(share, event.subject))
                    }
                }
                is BoothUiEvent.SharePlainText -> {
                    val share = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, event.subject)
                        putExtra(Intent.EXTRA_TEXT, event.text)
                    }
                    runCatching {
                        context.startActivity(Intent.createChooser(share, event.subject))
                    }
                }
                is BoothUiEvent.SaveJsonBackup -> {
                    pendingJsonBackup = event.jsonPayload
                    createJsonBackupLauncher.launch("boothtally-backup.json")
                }
            }
        }
    }

    LaunchedEffect(state.exportMessage, state.errorMessage) {
        val msg = state.errorMessage ?: state.exportMessage?.let {
            context.getString(R.string.export_success, it)
        }
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessages()
        }
    }

    BoothTallyTheme(useDynamicColor = state.prefs.useDynamicColor) {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .semantics { testTagsAsResourceId = true },
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                LiveBreakevenRibbon(
                    summary = state.activeSummary,
                    selectedTender = state.prefs.selectedTender,
                    onSelectTender = viewModel::selectTender,
                    onOpenBreakeven = { selectedTab = BoothTab.BREAKEVEN },
                )
            },
            bottomBar = {
                NavigationBar {
                    NavigationBarItem(
                        selected = selectedTab == BoothTab.TAP_PAD,
                        onClick = { selectedTab = BoothTab.TAP_PAD },
                        icon = { Icon(Icons.Rounded.GridView, contentDescription = null) },
                        label = { Text(stringResource(R.string.nav_tap_pad), maxLines = 1) },
                        modifier = Modifier.testTag("nav_tap_pad"),
                    )
                    NavigationBarItem(
                        selected = selectedTab == BoothTab.BREAKEVEN,
                        onClick = { selectedTab = BoothTab.BREAKEVEN },
                        icon = { Icon(Icons.Rounded.TrendingUp, contentDescription = null) },
                        label = { Text(stringResource(R.string.nav_breakeven), maxLines = 1) },
                        modifier = Modifier.testTag("nav_breakeven"),
                    )
                    NavigationBarItem(
                        selected = selectedTab == BoothTab.STOCK_FAIR,
                        onClick = { selectedTab = BoothTab.STOCK_FAIR },
                        icon = { Icon(Icons.Rounded.Inventory2, contentDescription = null) },
                        label = { Text(stringResource(R.string.nav_stock_fair), maxLines = 1) },
                        modifier = Modifier.testTag("nav_stock_fair"),
                    )
                    NavigationBarItem(
                        selected = selectedTab == BoothTab.SETTINGS,
                        onClick = { selectedTab = BoothTab.SETTINGS },
                        icon = { Icon(Icons.Rounded.Settings, contentDescription = null) },
                        label = { Text(stringResource(R.string.nav_settings), maxLines = 1) },
                        modifier = Modifier.testTag("nav_settings"),
                    )
                }
            },
        ) { innerPadding ->
            when (selectedTab) {
                BoothTab.TAP_PAD -> TapPadScreen(
                    skus = state.filteredSkus,
                    summary = state.activeSummary,
                    searchQuery = state.skuSearchQuery,
                    lastTapSale = state.lastTapSale,
                    onSearchChange = viewModel::updateSkuSearch,
                    onTapSku = viewModel::tapSkuSale,
                    onUndoLastTap = viewModel::undoLastTap,
                    onOpenCustomSale = { showCustomSaleDialog = true },
                    onOpenAddSku = { showAddSkuSheet = true },
                    modifier = Modifier.padding(innerPadding),
                )
                BoothTab.BREAKEVEN -> BreakevenScreen(
                    summary = state.activeSummary,
                    seasonSummary = state.seasonSummary,
                    appTier = state.appTier,
                    onExportCsv = viewModel::exportActiveCsv,
                    onExportPlainText = viewModel::exportPlainTextSummary,
                    onExportSeasonPdf = viewModel::exportSeasonPdf,
                    onOpenPaywall = { showPaywall = true },
                    modifier = Modifier.padding(innerPadding),
                )
                BoothTab.STOCK_FAIR -> StockAndFairScreen(
                    activeEvent = state.activeEvent,
                    skus = state.activeSkus,
                    appTier = state.appTier,
                    lastAiAdvice = state.prefs.lastAiAdvice,
                    isAdvisorLoading = state.isAdvisorLoading,
                    selectedBoothPhotoUri = selectedPhotoUri,
                    onEditFair = { editingFair = state.activeEvent },
                    onNewFair = { showNewFairSheet = true },
                    onSwitchFair = { showSwitchFairDialog = true },
                    onAddSku = { showAddSkuSheet = true },
                    onEditSku = { editingSku = it },
                    onRestockSku = { viewModel.restockSku(it.id, 5) },
                    onRequestDeleteSku = { skuPendingDelete = it },
                    onPickBoothPhoto = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                        )
                    },
                    onRunAiAdvisor = { viewModel.runAiRestockAdvisor(selectedPhotoUri) },
                    onOpenPaywall = { showPaywall = true },
                    modifier = Modifier.padding(innerPadding),
                )
                BoothTab.SETTINGS -> SettingsAndProScreen(
                    appTier = state.appTier,
                    prefs = state.prefs,
                    cloudState = state.cloudState,
                    onOpenPaywall = { showPaywall = true },
                    onToggleDebugPro = viewModel::setDebugProPreview,
                    onToggleDynamicColor = viewModel::setUseDynamicColor,
                    onSignInGoogle = { activity?.let(viewModel::signInWithGoogle) },
                    onSignOut = viewModel::signOut,
                    onSyncNow = viewModel::syncCloudNow,
                    onExportJsonBackup = viewModel::requestJsonBackupExport,
                    onImportJsonBackup = {
                        openJsonBackupLauncher.launch(arrayOf("application/json", "*/*"))
                    },
                    onOpenPrivacyPolicy = {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(PRIVACY_POLICY_URL))
                        runCatching { context.startActivity(intent) }
                    },
                    modifier = Modifier.padding(innerPadding),
                )
            }
        }

        if (showPaywall) {
            PaywallSheet(
                billingState = state.billingState,
                onSelectPlan = { productId -> activity?.let { viewModel.launchPurchase(it, productId) } },
                onRestorePurchases = viewModel::restorePurchases,
                onDismiss = { showPaywall = false },
            )
        }

        if (showCustomSaleDialog) {
            CustomSaleDialog(
                onSave = { label, price, cogs ->
                    viewModel.recordCustomSale(label, price, cogs)
                    showCustomSaleDialog = false
                },
                onDismiss = { showCustomSaleDialog = false },
            )
        }

        if (showSwitchFairDialog) {
            SwitchFairDialog(
                events = state.events,
                onSelectEvent = { id ->
                    viewModel.activateEvent(id)
                    showSwitchFairDialog = false
                },
                onDismiss = { showSwitchFairDialog = false },
            )
        }

        val currentEventId = state.activeEvent?.id
        if ((showAddSkuSheet || editingSku != null) && currentEventId != null) {
            SkuEditorSheet(
                eventId = currentEventId,
                existingSku = editingSku,
                nextSortOrder = state.activeSkus.size,
                onSave = { saved ->
                    viewModel.saveSku(saved)
                    showAddSkuSheet = false
                    editingSku = null
                },
                onDismiss = {
                    showAddSkuSheet = false
                    editingSku = null
                },
            )
        }

        if (showNewFairSheet || editingFair != null) {
            FairEditorSheet(
                existingEvent = editingFair,
                onSave = { saved ->
                    viewModel.saveEvent(saved, activate = true)
                    showNewFairSheet = false
                    editingFair = null
                },
                onDismiss = {
                    showNewFairSheet = false
                    editingFair = null
                },
            )
        }

        skuPendingDelete?.let { target ->
            DeleteSkuDialog(
                sku = target,
                onConfirm = {
                    viewModel.archiveSku(target.id)
                    skuPendingDelete = null
                },
                onDismiss = { skuPendingDelete = null },
            )
        }
    }
}
