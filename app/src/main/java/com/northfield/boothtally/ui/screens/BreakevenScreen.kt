package com.northfield.boothtally.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.northfield.boothtally.R
import com.northfield.boothtally.domain.AppTier
import com.northfield.boothtally.domain.MarketPnlEngine
import com.northfield.boothtally.domain.MarketPnlSummary
import com.northfield.boothtally.domain.SeasonPnlSummary
import com.northfield.boothtally.domain.SkuVelocityStat
import com.northfield.boothtally.ui.components.BreakevenThermometerCanvas
import com.northfield.boothtally.ui.theme.BoothMonoLargeStyle
import com.northfield.boothtally.ui.theme.BoothMonoMediumStyle
import com.northfield.boothtally.ui.theme.BoothMonoSmallStyle
import com.northfield.boothtally.ui.theme.LocalBoothExtendedColors
import java.util.Locale

@Composable
fun BreakevenScreen(
    summary: MarketPnlSummary?,
    seasonSummary: SeasonPnlSummary?,
    appTier: AppTier,
    onExportCsv: () -> Unit,
    onExportPlainText: () -> Unit,
    onExportSeasonPdf: () -> Unit,
    onOpenPaywall: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (summary == null) return
    val extended = LocalBoothExtendedColors.current

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            BreakevenThermometerCanvas(summary = summary)
        }

        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, extended.cardBorder),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = stringResource(R.string.pnl_breakdown_title),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    PnlLineRow(
                        label = stringResource(R.string.pnl_gross_sales, summary.totalTapCount),
                        value = MarketPnlEngine.formatCurrency(summary.grossSalesCents),
                        valueColor = MaterialTheme.colorScheme.primary,
                    )
                    PnlLineRow(
                        label = stringResource(R.string.pnl_item_cogs),
                        value = "-${MarketPnlEngine.formatCurrency(summary.totalCogsCents)}",
                    )
                    PnlLineRow(
                        label = stringResource(R.string.pnl_booth_fee),
                        value = "-${MarketPnlEngine.formatCurrency(summary.event.boothFeeCents)}",
                    )
                    PnlLineRow(
                        label = stringResource(R.string.pnl_travel_expense),
                        value = "-${MarketPnlEngine.formatCurrency(summary.event.travelExpenseCents)}",
                    )
                    PnlLineRow(
                        label = stringResource(R.string.pnl_card_fees),
                        value = "-${MarketPnlEngine.formatCurrency(summary.cardProcessingFeesCents)}",
                    )

                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(R.string.pnl_net_profit),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            text = MarketPnlEngine.formatCurrency(summary.netBoothProfitCents),
                            style = BoothMonoLargeStyle,
                            color = if (summary.netBoothProfitCents >= 0L) {
                                extended.profitAccent
                            } else {
                                MaterialTheme.colorScheme.error
                            },
                            modifier = Modifier.testTag("text_net_booth_profit"),
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    PnlLineRow(
                        label = stringResource(
                            R.string.pnl_est_sales_tax,
                            MarketPnlEngine.formatBpsAsPercent(summary.event.salesTaxRateBps),
                        ),
                        value = MarketPnlEngine.formatCurrency(summary.estimatedSalesTaxCents),
                    )
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, extended.cardBorder),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = stringResource(R.string.tender_split_title),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    PnlLineRow(
                        label = "${stringResource(R.string.tender_cash)} (${summary.cashTapCount})",
                        value = MarketPnlEngine.formatCurrency(summary.cashSalesCents),
                    )
                    PnlLineRow(
                        label = "${stringResource(R.string.tender_card)} (${summary.cardTapCount})",
                        value = MarketPnlEngine.formatCurrency(summary.cardSalesCents),
                    )
                    PnlLineRow(
                        label = "${stringResource(R.string.tender_venmo)} (${summary.venmoTapCount})",
                        value = MarketPnlEngine.formatCurrency(summary.venmoSalesCents),
                    )
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, extended.cardBorder),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = stringResource(R.string.export_section_title),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Button(
                        onClick = onExportCsv,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("btn_export_csv"),
                    ) {
                        Icon(Icons.Rounded.FileDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.export_csv_button))
                    }
                    OutlinedButton(
                        onClick = onExportPlainText,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("btn_export_text"),
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.export_text_button))
                    }
                    OutlinedButton(
                        onClick = {
                            if (appTier == AppTier.PRO) onExportSeasonPdf() else onOpenPaywall()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("btn_export_season_pdf"),
                    ) {
                        Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.export_pdf_button))
                    }
                }
            }
        }

        if (appTier == AppTier.PRO && seasonSummary != null) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = stringResource(R.string.season_summary_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        PnlLineRow(
                            label = stringResource(R.string.ribbon_gross_sales),
                            value = MarketPnlEngine.formatCurrency(seasonSummary.totalGrossSalesCents),
                            labelColor = MaterialTheme.colorScheme.onSecondaryContainer,
                            valueColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                        PnlLineRow(
                            label = stringResource(R.string.pnl_net_profit),
                            value = MarketPnlEngine.formatCurrency(seasonSummary.totalNetProfitCents),
                            labelColor = MaterialTheme.colorScheme.onSecondaryContainer,
                            valueColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                    }
                }
            }
        }

        item {
            Text(
                text = stringResource(R.string.velocity_title),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 4.dp),
            )
        }

        if (summary.skuStats.all { it.unitsSold == 0 }) {
            item {
                Text(
                    text = stringResource(R.string.velocity_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            items(summary.skuStats, key = { it.sku.id }) { stat ->
                VelocityStatRow(stat = stat)
            }
        }
    }
}

@Composable
private fun PnlLineRow(
    label: String,
    value: String,
    labelColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    valueColor: Color = MaterialTheme.colorScheme.onSurface,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = labelColor,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = value,
            style = BoothMonoMediumStyle,
            color = valueColor,
        )
    }
}

@Composable
private fun VelocityStatRow(stat: SkuVelocityStat) {
    val extended = LocalBoothExtendedColors.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, extended.cardBorder),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stat.sku.name,
                    style = MaterialTheme.typography.titleSmall,
                )
                Text(
                    text = stringResource(R.string.velocity_sell_through, stat.sellThroughPercent),
                    style = BoothMonoSmallStyle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = MarketPnlEngine.formatCurrency(stat.revenueCents),
                    style = BoothMonoMediumStyle,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = stringResource(
                        R.string.velocity_rate,
                        String.format(Locale.US, "%.1f", stat.unitsPerHour),
                    ),
                    style = BoothMonoSmallStyle,
                    color = extended.profitAccent,
                )
            }
        }
    }
}
