package com.northfield.boothtally

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.northfield.boothtally.ui.BoothTab
import com.northfield.boothtally.ui.BoothTallyRoot
import com.northfield.boothtally.ui.BoothTallyViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: BoothTallyViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        lifecycle.addObserver(
            LifecycleEventObserver { _, event ->
                if (event == Lifecycle.Event.ON_RESUME) {
                    viewModel.onResumeLifecycle()
                }
            },
        )

        val action = intent?.action
        val initialTab = when (action) {
            ACTION_BREAKEVEN, ACTION_EXPORT_LEDGER -> BoothTab.BREAKEVEN
            else -> BoothTab.TAP_PAD
        }
        val triggerExport = action == ACTION_EXPORT_LEDGER

        setContent {
            BoothTallyRoot(
                viewModel = viewModel,
                initialTab = initialTab,
                triggerExportOnLaunch = triggerExport,
            )
        }
    }

    companion object {
        const val ACTION_TAP_PAD = "com.northfield.boothtally.ACTION_TAP_PAD"
        const val ACTION_BREAKEVEN = "com.northfield.boothtally.ACTION_BREAKEVEN"
        const val ACTION_EXPORT_LEDGER = "com.northfield.boothtally.ACTION_EXPORT_LEDGER"
    }
}
