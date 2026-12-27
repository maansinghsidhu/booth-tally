package com.northfield.boothtally.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AttachMoney
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.northfield.boothtally.R
import com.northfield.boothtally.domain.BoothSaleLog
import com.northfield.boothtally.domain.MakerSku
import com.northfield.boothtally.domain.MarketPnlEngine
import com.northfield.boothtally.domain.MarketPnlSummary
import com.northfield.boothtally.ui.theme.BoothMonoLargeStyle
import com.northfield.boothtally.ui.theme.BoothMonoSmallStyle
import com.northfield.boothtally.ui.theme.LocalBoothExtendedColors

@Composable
fun TapPadScreen(
    skus: List<MakerSku>,
    summary: MarketPnlSummary?,
    searchQuery: String,
    lastTapSale: BoothSaleLog?,
    onSearchChange: (String) -> Unit,
    onTapSku: (MakerSku) -> Unit,
    onUndoLastTap: () -> Unit,
    onOpenCustomSale: () -> Unit,
    onOpenAddSku: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    val soldCountBySku = summary?.skuStats?.associate { it.sku.id to it.unitsSold }.orEmpty()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
    ) {
        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                singleLine = true,
                placeholder = { Text(stringResource(R.string.tap_pad_search_hint)) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = stringResource(R.string.action_close),
                            )
                        }
                    }
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("input_sku_search"),
            )

            FilledTonalButton(
                onClick = onOpenCustomSale,
                modifier = Modifier
                    .heightIn(min = 52.dp)
                    .testTag("btn_custom_sale"),
            ) {
                Icon(Icons.Rounded.AttachMoney, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = stringResource(R.string.tap_pad_quick_sale),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        if (lastTapSale != null) {
            Spacer(modifier = Modifier.height(8.dp))
            UndoLastSaleBanner(
                sale = lastTapSale,
                onUndo = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onUndoLastTap()
                },
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (skus.isEmpty()) {
            EmptyTapBoardCard(onAddSku = onOpenAddSku)
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 156.dp),
                contentPadding = PaddingValues(bottom = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("sku_grid"),
            ) {
                items(skus, key = { it.id }) { sku ->
                    SkuTapTile(
                        sku = sku,
                        soldCount = soldCountBySku[sku.id] ?: 0,
                        onTap = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onTapSku(sku)
                        },
                    )
                }
                item(span = { GridItemSpan(maxLineSpan) }) {
                    TextButton(
                        onClick = onOpenAddSku,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("btn_add_sku_tile"),
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.tap_pad_add_sku))
                    }
                }
            }
        }
    }
}

@Composable
private fun SkuTapTile(
    sku: MakerSku,
    soldCount: Int,
    onTap: () -> Unit,
) {
    val extended = LocalBoothExtendedColors.current
    val isSoldOut = sku.currentStock <= 0
    val isLowStock = !isSoldOut && sku.currentStock <= sku.lowStockThreshold
    val accent = Color(sku.accentColorHex)

    Surface(
        onClick = onTap,
        shape = RoundedCornerShape(18.dp),
        color = if (isSoldOut) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.5.dp, if (isLowStock) extended.warningAccent else extended.cardBorder),
        tonalElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 122.dp)
            .testTag("sku_tile_${sku.id}"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = accent.copy(alpha = 0.14f),
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .padding(end = 6.dp),
                ) {
                    Text(
                        text = sku.skuCode,
                        style = BoothMonoSmallStyle,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                }

                val stockText = if (isSoldOut) {
                    stringResource(R.string.tap_pad_sold_out)
                } else {
                    stringResource(R.string.tap_pad_stock_left, sku.currentStock)
                }
                val stockColor = when {
                    isSoldOut -> MaterialTheme.colorScheme.error
                    isLowStock -> extended.warningAccent
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                }
                Text(
                    text = stockText,
                    style = BoothMonoSmallStyle,
                    color = stockColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("sku_stock_${sku.id}"),
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = sku.name,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (sku.variantLabel.isNotBlank()) {
                Text(
                    text = sku.variantLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom,
            ) {
                Text(
                    text = MarketPnlEngine.formatCurrency(sku.retailPriceCents),
                    style = BoothMonoLargeStyle,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = stringResource(R.string.tap_pad_sold_count, soldCount),
                    style = BoothMonoSmallStyle,
                    color = extended.profitAccent,
                    modifier = Modifier.testTag("sku_sold_${sku.id}"),
                )
            }
        }
    }
}

@Composable
private fun UndoLastSaleBanner(
    sale: BoothSaleLog,
    onUndo: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.secondaryContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(
                    R.string.tap_pad_recent_sale,
                    "${sale.skuNameSnapshot} (${MarketPnlEngine.formatCurrency(sale.unitPriceCents)})",
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            TextButton(
                onClick = onUndo,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                ),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("btn_undo_last_sale"),
            ) {
                Icon(Icons.AutoMirrored.Rounded.Undo, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(stringResource(R.string.tap_pad_undo_last))
            }
        }
    }
}

@Composable
private fun EmptyTapBoardCard(onAddSku: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(vertical = 24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, LocalBoothExtendedColors.current.cardBorder),
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = stringResource(R.string.tap_pad_empty_title),
                    style = MaterialTheme.typography.titleMedium,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.tap_pad_empty_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = onAddSku,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_empty_add_sku"),
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.tap_pad_add_sku))
                }
            }
        }
    }
}
