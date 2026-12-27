package com.northfield.boothtally

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp")
class BoothTallyUiTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun tapSkuUpdatesGrossAndUndoRestoresThenBreakevenAndProPreviewWork() {
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("sku_tile_sku-stoneware-mug")
                .fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithTag("text_ribbon_gross").assertTextContains("$0.00")
        composeRule.onNodeWithTag("sku_tile_sku-stoneware-mug").performClick()

        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("btn_undo_last_sale")
                .fetchSemanticsNodes().isNotEmpty() &&
                composeRule.onAllNodesWithText("17 left", substring = true, useUnmergedTree = true)
                    .fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("text_ribbon_gross").assertTextContains("$34.00")
        composeRule.onNodeWithTag("sku_stock_sku-stoneware-mug", useUnmergedTree = true)
            .assertTextContains("17 left")

        composeRule.onNodeWithTag("btn_undo_last_sale").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("btn_undo_last_sale")
                .fetchSemanticsNodes().isEmpty()
        }
        composeRule.onNodeWithTag("text_ribbon_gross").assertTextContains("$0.00")

        composeRule.onNodeWithTag("nav_breakeven").performClick()
        composeRule.onNodeWithTag("text_breakeven_zone").assertIsDisplayed()
        composeRule.onNodeWithTag("breakeven_list")
            .performScrollToNode(hasTestTag("text_net_booth_profit"))
        composeRule.onNodeWithTag("text_net_booth_profit").assertIsDisplayed()

        composeRule.onNodeWithTag("nav_settings").performClick()
        composeRule.onNodeWithTag("settings_list")
            .performScrollToNode(hasTestTag("switch_debug_pro_preview"))
        composeRule.onNodeWithTag("switch_debug_pro_preview").performClick()
        composeRule.onNodeWithTag("settings_list")
            .performScrollToNode(hasTestTag("text_pro_tier_status"))
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("Pro Active", substring = true)
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("text_pro_tier_status").assertTextContains("Pro Active")
    }
}
