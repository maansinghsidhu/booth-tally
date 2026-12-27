package com.northfield.boothtally.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.northfield.boothtally.MainActivity
import com.northfield.boothtally.R
import com.northfield.boothtally.data.local.BoothTallyDatabase
import com.northfield.boothtally.data.local.toDomain
import com.northfield.boothtally.domain.MarketPnlEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class BoothGlanceWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val widgetData = withContext(Dispatchers.IO) {
            val dao = BoothTallyDatabase.getInstance(context).boothDao()
            val events = dao.getAllEventsOnce().map { it.toDomain() }
            val active = events.firstOrNull { it.isActive } ?: events.firstOrNull()
            if (active == null) {
                null
            } else {
                val skus = dao.getAllSkusOnce().map { it.toDomain() }
                val sales = dao.getAllSalesOnce().map { it.toDomain() }
                MarketPnlEngine.computeEventSummary(active, skus, sales)
            }
        }

        provideContent {
            GlanceTheme {
                BoothWidgetContent(context = context, summary = widgetData)
            }
        }
    }
}

@Composable
private fun BoothWidgetContent(
    context: Context,
    summary: com.northfield.boothtally.domain.MarketPnlSummary?,
) {
    val openLabel = context.getString(R.string.widget_tap_to_open)
    val grossTitle = context.getString(R.string.widget_gross_label)
    val breakevenTitle = if (summary != null && summary.remainingToBreakevenCents <= 0L) {
        context.getString(R.string.widget_net_profit)
    } else {
        context.getString(R.string.widget_to_breakeven)
    }

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(GlanceTheme.colors.surface)
            .clickable(actionStartActivity<MainActivity>())
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = summary?.event?.name ?: context.getString(R.string.app_name),
            style = TextStyle(
                color = GlanceTheme.colors.onSurface,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
            ),
            maxLines = 1,
        )
        Spacer(modifier = GlanceModifier.height(8.dp))
        Row(modifier = GlanceModifier.fillMaxWidth()) {
            Column(modifier = GlanceModifier.defaultWeight()) {
                Text(
                    text = grossTitle,
                    style = TextStyle(color = GlanceTheme.colors.onSurfaceVariant, fontSize = 11.sp),
                )
                Text(
                    text = MarketPnlEngine.formatCurrency(summary?.grossSalesCents ?: 0L),
                    style = TextStyle(
                        color = GlanceTheme.colors.primary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                )
            }
            Column(modifier = GlanceModifier.defaultWeight()) {
                Text(
                    text = breakevenTitle,
                    style = TextStyle(color = GlanceTheme.colors.onSurfaceVariant, fontSize = 11.sp),
                )
                val secondValue = when {
                    summary == null -> MarketPnlEngine.formatCurrency(0L)
                    summary.remainingToBreakevenCents > 0L ->
                        MarketPnlEngine.formatCurrency(summary.remainingToBreakevenCents)
                    else -> MarketPnlEngine.formatCurrency(summary.netBoothProfitCents)
                }
                Text(
                    text = secondValue,
                    style = TextStyle(
                        color = GlanceTheme.colors.secondary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                )
            }
        }
        Spacer(modifier = GlanceModifier.height(6.dp))
        Text(
            text = openLabel,
            style = TextStyle(color = GlanceTheme.colors.onSurfaceVariant, fontSize = 11.sp),
        )
    }
}
