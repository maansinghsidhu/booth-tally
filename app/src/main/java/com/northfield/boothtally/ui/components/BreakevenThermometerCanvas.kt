package com.northfield.boothtally.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.northfield.boothtally.R
import com.northfield.boothtally.domain.BreakevenZone
import com.northfield.boothtally.domain.MarketPnlEngine
import com.northfield.boothtally.domain.MarketPnlSummary
import com.northfield.boothtally.ui.theme.BoothMonoMediumStyle
import com.northfield.boothtally.ui.theme.LocalBoothExtendedColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BreakevenThermometerCanvas(
    summary: MarketPnlSummary,
    modifier: Modifier = Modifier,
) {
    val extended = LocalBoothExtendedColors.current
    val animatedProgress by animateFloatAsState(
        targetValue = summary.gaugeProgress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 420),
        label = "breakeven_progress",
    )

    val zoneLabel = when (summary.breakevenZone) {
        BreakevenZone.FEE_UNCOVERED -> stringResource(R.string.gauge_zone_fee)
        BreakevenZone.COGS_RECOVERY -> stringResource(R.string.gauge_zone_cogs)
        BreakevenZone.NET_PROFIT_ZONE -> stringResource(R.string.gauge_zone_profit)
    }

    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val feeColor = MaterialTheme.colorScheme.primary
    val cogsColor = extended.warningAccent
    val profitColor = extended.profitAccent
    val tickColor = MaterialTheme.colorScheme.onSurface
    val cardBorder = extended.cardBorder
    val gaugeDescription = "$zoneLabel: ${MarketPnlEngine.formatCurrency(summary.netBoothProfitCents)}"

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, cardBorder),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.gauge_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = zoneLabel,
                style = MaterialTheme.typography.bodySmall,
                color = when (summary.breakevenZone) {
                    BreakevenZone.FEE_UNCOVERED -> feeColor
                    BreakevenZone.COGS_RECOVERY -> cogsColor
                    BreakevenZone.NET_PROFIT_ZONE -> profitColor
                },
                modifier = Modifier.testTag("text_breakeven_zone"),
            )
            Spacer(modifier = Modifier.height(14.dp))

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .semantics { contentDescription = gaugeDescription },
            ) {
                val barTop = size.height * 0.28f
                val barHeight = size.height * 0.44f
                val corner = CornerRadius(barHeight / 2f, barHeight / 2f)

                drawRoundRect(
                    color = trackColor,
                    topLeft = Offset(0f, barTop),
                    size = Size(size.width, barHeight),
                    cornerRadius = corner,
                )

                val fillWidth = (size.width * animatedProgress).coerceAtLeast(0f)
                if (fillWidth > 0f) {
                    val brush = Brush.horizontalGradient(
                        colors = listOf(feeColor, cogsColor, profitColor),
                        startX = 0f,
                        endX = size.width,
                    )
                    drawRoundRect(
                        brush = brush,
                        topLeft = Offset(0f, barTop),
                        size = Size(fillWidth, barHeight),
                        cornerRadius = corner,
                    )
                }

                val feeX = size.width * summary.feeMilestoneRatio
                val cogsX = size.width * summary.cogsMilestoneRatio
                for (tickX in listOf(feeX, cogsX)) {
                    drawLine(
                        color = tickColor.copy(alpha = 0.72f),
                        start = Offset(tickX, barTop - 8f),
                        end = Offset(tickX, barTop + barHeight + 8f),
                        strokeWidth = 3.5f,
                    )
                }

                val bulbX = fillWidth.coerceIn(barHeight / 2f, size.width - barHeight / 2f)
                val bulbColor = when (summary.breakevenZone) {
                    BreakevenZone.FEE_UNCOVERED -> feeColor
                    BreakevenZone.COGS_RECOVERY -> cogsColor
                    BreakevenZone.NET_PROFIT_ZONE -> profitColor
                }
                drawCircle(
                    color = bulbColor,
                    radius = barHeight * 0.65f,
                    center = Offset(bulbX, barTop + barHeight / 2f),
                )
                drawCircle(
                    color = trackColor,
                    radius = barHeight * 0.25f,
                    center = Offset(bulbX, barTop + barHeight / 2f),
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = "${stringResource(R.string.gauge_milestone_fee)} " +
                        MarketPnlEngine.formatCurrency(summary.fixedCostsCents),
                    style = BoothMonoMediumStyle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "${stringResource(R.string.gauge_milestone_cogs)} " +
                        MarketPnlEngine.formatCurrency(summary.totalCostTargetCents),
                    style = BoothMonoMediumStyle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = stringResource(R.string.gauge_milestone_profit),
                    style = BoothMonoMediumStyle,
                    color = profitColor,
                )
            }
        }
    }
}
