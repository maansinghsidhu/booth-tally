package com.northfield.boothtally.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.northfield.boothtally.R
import com.northfield.boothtally.domain.BreakevenZone
import com.northfield.boothtally.domain.MarketPnlEngine
import com.northfield.boothtally.domain.MarketPnlSummary
import com.northfield.boothtally.domain.TenderType
import com.northfield.boothtally.ui.theme.BoothMonoLargeStyle
import com.northfield.boothtally.ui.theme.LocalBoothExtendedColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LiveBreakevenRibbon(
    summary: MarketPnlSummary?,
    selectedTender: TenderType,
    onSelectTender: (TenderType) -> Unit,
    onOpenBreakeven: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extended = LocalBoothExtendedColors.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        border = BorderStroke(1.dp, extended.cardBorder),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = summary?.event?.name ?: stringResource(R.string.app_name),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("text_active_fair_name"),
                    )
                    Text(
                        text = stringResource(R.string.tap_pad_offline_badge),
                        style = MaterialTheme.typography.bodySmall,
                        color = extended.profitAccent,
                    )
                }
                Surface(
                    onClick = onOpenBreakeven,
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.testTag("btn_ribbon_breakeven"),
                ) {
                    val zoneRes = when (summary?.breakevenZone) {
                        BreakevenZone.NET_PROFIT_ZONE -> R.string.ribbon_profit_zone
                        BreakevenZone.COGS_RECOVERY -> R.string.ribbon_cogs_covered
                        else -> R.string.ribbon_fee_covered
                    }
                    Text(
                        text = stringResource(zoneRes),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.ribbon_gross_sales),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = MarketPnlEngine.formatCurrency(summary?.grossSalesCents ?: 0L),
                        style = BoothMonoLargeStyle,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.testTag("text_ribbon_gross"),
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    val inProfit = (summary?.remainingToBreakevenCents ?: 1L) <= 0L
                    Text(
                        text = stringResource(
                            if (inProfit) R.string.ribbon_net_profit else R.string.ribbon_to_breakeven,
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    val amountText = if (inProfit) {
                        MarketPnlEngine.formatCurrency(summary?.netBoothProfitCents ?: 0L)
                    } else {
                        MarketPnlEngine.formatCurrency(summary?.remainingToBreakevenCents ?: 0L)
                    }
                    Text(
                        text = amountText,
                        style = BoothMonoLargeStyle,
                        color = if (inProfit) extended.profitAccent else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.testTag("text_ribbon_breakeven"),
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { (summary?.gaugeProgress ?: 0f).coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = if (summary?.breakevenZone == BreakevenZone.NET_PROFIT_ZONE) {
                    extended.profitAccent
                } else {
                    MaterialTheme.colorScheme.primary
                },
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
            )

            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                TenderChip(
                    label = stringResource(R.string.tender_cash),
                    selected = selectedTender == TenderType.CASH,
                    tag = "chip_tender_cash",
                    onClick = { onSelectTender(TenderType.CASH) },
                )
                TenderChip(
                    label = stringResource(R.string.tender_card),
                    selected = selectedTender == TenderType.CARD,
                    tag = "chip_tender_card",
                    onClick = { onSelectTender(TenderType.CARD) },
                )
                TenderChip(
                    label = stringResource(R.string.tender_venmo),
                    selected = selectedTender == TenderType.VENMO_QR,
                    tag = "chip_tender_venmo",
                    onClick = { onSelectTender(TenderType.VENMO_QR) },
                )
            }
        }
    }
}

@Composable
fun CompactMarketTopBar(
    summary: MarketPnlSummary?,
    modifier: Modifier = Modifier,
) {
    val extended = LocalBoothExtendedColors.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        border = BorderStroke(1.dp, extended.cardBorder),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = summary?.event?.name ?: stringResource(R.string.app_name),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = MarketPnlEngine.formatCurrency(summary?.grossSalesCents ?: 0L),
                style = BoothMonoLargeStyle,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Composable
private fun TenderChip(
    label: String,
    selected: Boolean,
    tag: String,
    onClick: () -> Unit,
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(text = label, maxLines = 1) },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ),
        modifier = Modifier.testTag(tag),
    )
}
