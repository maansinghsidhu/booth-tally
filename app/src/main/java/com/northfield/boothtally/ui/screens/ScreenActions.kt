package com.northfield.boothtally.ui.screens

import com.northfield.boothtally.domain.MakerSku

data class StockAndFairActions(
    val onEditFair: () -> Unit,
    val onNewFair: () -> Unit,
    val onSwitchFair: () -> Unit,
    val onAddSku: () -> Unit,
    val onEditSku: (MakerSku) -> Unit,
    val onRestockSku: (MakerSku) -> Unit,
    val onRequestDeleteSku: (MakerSku) -> Unit,
    val onPickBoothPhoto: () -> Unit,
    val onRunAiAdvisor: () -> Unit,
    val onOpenPaywall: () -> Unit,
)

data class SettingsActions(
    val onOpenPaywall: () -> Unit,
    val onToggleDebugPro: (Boolean) -> Unit,
    val onToggleDynamicColor: (Boolean) -> Unit,
    val onSignInGoogle: () -> Unit,
    val onSignOut: () -> Unit,
    val onSyncNow: () -> Unit,
    val onExportJsonBackup: () -> Unit,
    val onImportJsonBackup: () -> Unit,
    val onOpenPrivacyPolicy: () -> Unit,
)
