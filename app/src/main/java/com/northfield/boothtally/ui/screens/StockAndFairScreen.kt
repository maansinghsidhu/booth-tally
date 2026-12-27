package com.northfield.boothtally.ui.screens

import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.northfield.boothtally.R
import com.northfield.boothtally.domain.AppTier
import com.northfield.boothtally.domain.MakerSku
import com.northfield.boothtally.domain.MarketEvent
import com.northfield.boothtally.domain.MarketPnlEngine
import com.northfield.boothtally.ui.theme.BoothMonoMediumStyle
import com.northfield.boothtally.ui.theme.BoothMonoSmallStyle
import com.northfield.boothtally.ui.theme.LocalBoothExtendedColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StockAndFairScreen(
    activeEvent: MarketEvent?,
    skus: List<MakerSku>,
    appTier: AppTier,
    lastAiAdvice: String,
    isAdvisorLoading: Boolean,
    selectedBoothPhotoUri: Uri?,
    onEditFair: () -> Unit,
    onNewFair: () -> Unit,
    onSwitchFair: () -> Unit,
    onAddSku: () -> Unit,
    onEditSku: (MakerSku) -> Unit,
    onRestockSku: (MakerSku) -> Unit,
    onRequestDeleteSku: (MakerSku) -> Unit,
    onPickBoothPhoto: () -> Unit,
    onRunAiAdvisor: () -> Unit,
    onOpenPaywall: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extended = LocalBoothExtendedColors.current

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (activeEvent != null) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, extended.cardBorder),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Rounded.Storefront,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.fair_section_title),
                                style = MaterialTheme.typography.titleMedium,
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(text = activeEvent.name, style = MaterialTheme.typography.titleLarge)
                        Text(
                            text = activeEvent.location,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "${stringResource(R.string.fair_booth_fee_label)}: " +
                                "${MarketPnlEngine.formatCurrency(activeEvent.boothFeeCents)} · " +
                                "${stringResource(R.string.fair_travel_label)}: " +
                                MarketPnlEngine.formatCurrency(activeEvent.travelExpenseCents),
                            style = BoothMonoSmallStyle,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            FilledTonalButton(
                                onClick = onEditFair,
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("btn_edit_fair_costs"),
                            ) {
                                Text(stringResource(R.string.fair_edit_costs))
                            }
                            OutlinedButton(
                                onClick = onSwitchFair,
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("btn_switch_fair"),
                            ) {
                                Text(stringResource(R.string.fair_switch_button))
                            }
                            OutlinedButton(
                                onClick = onNewFair,
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("btn_new_fair"),
                            ) {
                                Text(stringResource(R.string.fair_new_button))
                            }
                        }
                    }
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f)),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.ai_advisor_title),
                                style = MaterialTheme.typography.titleMedium,
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                        ) {
                            Text(
                                text = stringResource(R.string.ai_pro_badge),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.ai_advisor_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedButton(
                            onClick = {
                                if (appTier == AppTier.PRO) onPickBoothPhoto() else onOpenPaywall()
                            },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("btn_pick_booth_photo"),
                        ) {
                            Icon(Icons.Rounded.PhotoCamera, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(
                                    if (selectedBoothPhotoUri != null) {
                                        R.string.ai_photo_attached
                                    } else {
                                        R.string.ai_pick_photo
                                    },
                                ),
                            )
                        }

                        Button(
                            enabled = !isAdvisorLoading,
                            onClick = {
                                if (appTier == AppTier.PRO) onRunAiAdvisor() else onOpenPaywall()
                            },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("btn_run_ai_advisor"),
                        ) {
                            if (isAdvisorLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(stringResource(R.string.ai_running))
                            } else {
                                Text(stringResource(R.string.ai_run_analysis))
                            }
                        }
                    }

                    if (lastAiAdvice.isNotBlank()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                        ) {
                            Text(
                                text = lastAiAdvice,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier
                                    .padding(12.dp)
                                    .testTag("text_ai_advisor_result"),
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = stringResource(R.string.ai_offline_mode_note),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.sku_catalog_title),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f),
                )
                FilledTonalButton(
                    onClick = onAddSku,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_inventory_add_sku"),
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(stringResource(R.string.tap_pad_add_sku))
                }
            }
        }

        items(skus, key = { it.id }) { sku ->
            InventorySkuCard(
                sku = sku,
                onRestock = { onRestockSku(sku) },
                onEdit = { onEditSku(sku) },
                onDelete = { onRequestDeleteSku(sku) },
            )
        }
    }
}

@Composable
private fun InventorySkuCard(
    sku: MakerSku,
    onRestock: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val extended = LocalBoothExtendedColors.current
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, extended.cardBorder),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = sku.name, style = MaterialTheme.typography.titleSmall)
                    val subtitle = buildString {
                        append(sku.skuCode)
                        if (sku.variantLabel.isNotBlank()) {
                            append(" · ")
                            append(sku.variantLabel)
                        }
                    }
                    Text(
                        text = subtitle,
                        style = BoothMonoSmallStyle,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Text(
                    text = MarketPnlEngine.formatCurrency(sku.retailPriceCents),
                    style = BoothMonoMediumStyle,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "${stringResource(R.string.tap_pad_stock_left, sku.currentStock)} · " +
                        "COGS ${MarketPnlEngine.formatCurrency(sku.cogsCents)}",
                    style = BoothMonoSmallStyle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(
                        onClick = onRestock,
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Text(stringResource(R.string.sku_restock_plus_five))
                    }
                    IconButton(onClick = onEdit, modifier = Modifier.size(48.dp)) {
                        Icon(
                            Icons.Rounded.Edit,
                            contentDescription = stringResource(R.string.action_save),
                        )
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(48.dp)) {
                        Icon(
                            Icons.Rounded.DeleteOutline,
                            contentDescription = stringResource(R.string.action_delete),
                        )
                    }
                }
            }
        }
    }
}
