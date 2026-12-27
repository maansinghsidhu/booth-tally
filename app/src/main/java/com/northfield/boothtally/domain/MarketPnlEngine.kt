package com.northfield.boothtally.domain

import java.text.NumberFormat
import java.util.Locale
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToLong

object MarketPnlEngine {

    private const val BPS_DENOMINATOR = 10_000.0
    private const val MIN_ACTIVE_HOURS = 0.5
    private const val FEE_ZONE_END = 0.35f
    private const val COGS_ZONE_END = 0.70f

    fun calculateProcessingFeeCents(
        amountCents: Long,
        feePercentBps: Int,
        feeFlatCents: Long,
        tenderType: TenderType,
    ): Long {
        if (tenderType != TenderType.CARD || amountCents <= 0L) return 0L
        val variableFee = ((amountCents.toDouble() * feePercentBps.coerceAtLeast(0)) / BPS_DENOMINATOR).roundToLong()
        return variableFee + feeFlatCents.coerceAtLeast(0L)
    }

    fun computeEventSummary(
        event: MarketEvent,
        skus: List<MakerSku>,
        sales: List<BoothSaleLog>,
    ): MarketPnlSummary {
        val activeSales = sales.filter { it.eventId == event.id && !it.isVoided }
        val eventSkus = skus.filter { it.eventId == event.id }

        var grossSalesCents = 0L
        var totalCogsCents = 0L
        var cardProcessingFeesCents = 0L
        var cashSalesCents = 0L
        var cardSalesCents = 0L
        var venmoSalesCents = 0L
        var cashTapCount = 0
        var cardTapCount = 0
        var venmoTapCount = 0
        var totalTapCount = 0

        val qtyBySku = HashMap<String, Int>()
        val revBySku = HashMap<String, Long>()
        val cogsBySku = HashMap<String, Long>()

        for (sale in activeSales) {
            val qty = sale.quantity.coerceAtLeast(0)
            val lineRev = sale.unitPriceCents * qty
            val lineCogs = sale.unitCogsCents * qty
            grossSalesCents += lineRev
            totalCogsCents += lineCogs
            cardProcessingFeesCents += sale.processingFeeCents.coerceAtLeast(0L)
            totalTapCount += qty

            when (sale.tenderType) {
                TenderType.CASH -> {
                    cashSalesCents += lineRev
                    cashTapCount += qty
                }
                TenderType.CARD -> {
                    cardSalesCents += lineRev
                    cardTapCount += qty
                }
                TenderType.VENMO_QR -> {
                    venmoSalesCents += lineRev
                    venmoTapCount += qty
                }
            }

            qtyBySku[sale.skuId] = (qtyBySku[sale.skuId] ?: 0) + qty
            revBySku[sale.skuId] = (revBySku[sale.skuId] ?: 0L) + lineRev
            cogsBySku[sale.skuId] = (cogsBySku[sale.skuId] ?: 0L) + lineCogs
        }

        val fixedCostsCents = event.boothFeeCents.coerceAtLeast(0L) + event.travelExpenseCents.coerceAtLeast(0L)
        val totalCostTargetCents = fixedCostsCents + totalCogsCents + cardProcessingFeesCents
        val netBoothProfitCents = grossSalesCents - totalCostTargetCents
        val remainingToBreakevenCents = max(0L, totalCostTargetCents - grossSalesCents)
        val remainingToFeeCoveredCents = max(0L, fixedCostsCents - grossSalesCents)
        val estimatedSalesTaxCents =
            ((grossSalesCents.toDouble() * event.salesTaxRateBps.coerceAtLeast(0)) / BPS_DENOMINATOR).roundToLong()

        val zone = when {
            fixedCostsCents > 0L && grossSalesCents < fixedCostsCents -> BreakevenZone.FEE_UNCOVERED
            grossSalesCents < totalCostTargetCents -> BreakevenZone.COGS_RECOVERY
            else -> BreakevenZone.NET_PROFIT_ZONE
        }

        val gaugeProgress = computeGaugeProgress(
            grossSalesCents = grossSalesCents,
            fixedCostsCents = fixedCostsCents,
            totalCostTargetCents = totalCostTargetCents,
        )

        val hours = max(MIN_ACTIVE_HOURS, event.hoursOpen)
        val skuStats = eventSkus
            .filter { !it.isArchived || (qtyBySku[it.id] ?: 0) > 0 }
            .map { sku ->
                val sold = qtyBySku[sku.id] ?: 0
                val rev = revBySku[sku.id] ?: 0L
                val cogs = cogsBySku[sku.id] ?: 0L
                val velocity = sold.toDouble() / hours
                val denominator = max(sku.initialStock, sold + sku.currentStock)
                val sellThrough = if (denominator > 0) {
                    min(100, ((sold.toDouble() / denominator.toDouble()) * 100.0).roundToLong().toInt())
                } else {
                    0
                }
                val hoursToEmpty = if (velocity > 0.0 && sku.currentStock > 0) {
                    sku.currentStock.toDouble() / velocity
                } else {
                    null
                }
                SkuVelocityStat(
                    sku = sku,
                    unitsSold = sold,
                    revenueCents = rev,
                    cogsTotalCents = cogs,
                    grossMarginCents = rev - cogs,
                    unitsPerHour = velocity,
                    sellThroughPercent = sellThrough,
                    estimatedHoursToSellOut = hoursToEmpty,
                )
            }
            .sortedWith(compareByDescending<SkuVelocityStat> { it.unitsSold }.thenBy { it.sku.sortOrder })

        return MarketPnlSummary(
            event = event,
            grossSalesCents = grossSalesCents,
            totalCogsCents = totalCogsCents,
            cardProcessingFeesCents = cardProcessingFeesCents,
            fixedCostsCents = fixedCostsCents,
            netBoothProfitCents = netBoothProfitCents,
            totalCostTargetCents = totalCostTargetCents,
            remainingToBreakevenCents = remainingToBreakevenCents,
            remainingToFeeCoveredCents = remainingToFeeCoveredCents,
            estimatedSalesTaxCents = estimatedSalesTaxCents,
            breakevenZone = zone,
            gaugeProgress = gaugeProgress,
            feeMilestoneRatio = FEE_ZONE_END,
            cogsMilestoneRatio = COGS_ZONE_END,
            cashSalesCents = cashSalesCents,
            cardSalesCents = cardSalesCents,
            venmoSalesCents = venmoSalesCents,
            totalTapCount = totalTapCount,
            cashTapCount = cashTapCount,
            cardTapCount = cardTapCount,
            venmoTapCount = venmoTapCount,
            skuStats = skuStats,
        )
    }

    private fun computeGaugeProgress(
        grossSalesCents: Long,
        fixedCostsCents: Long,
        totalCostTargetCents: Long,
    ): Float {
        if (grossSalesCents <= 0L) return 0f
        if (totalCostTargetCents <= 0L) return 1f
        if (fixedCostsCents > 0L && grossSalesCents < fixedCostsCents) {
            return (grossSalesCents.toFloat() / fixedCostsCents.toFloat()) * FEE_ZONE_END
        }
        val cogsSpan = max(1L, totalCostTargetCents - fixedCostsCents)
        if (grossSalesCents < totalCostTargetCents) {
            val cogsProgress = (grossSalesCents - fixedCostsCents).toFloat() / cogsSpan.toFloat()
            return FEE_ZONE_END + (cogsProgress * (COGS_ZONE_END - FEE_ZONE_END))
        }
        val surplus = grossSalesCents - totalCostTargetCents
        val surplusScale = max(5_000L, totalCostTargetCents / 2L)
        val bonus = min(1f, surplus.toFloat() / surplusScale.toFloat()) * (1f - COGS_ZONE_END)
        return (COGS_ZONE_END + bonus).coerceIn(0f, 1f)
    }

    fun computeSeasonSummary(
        events: List<MarketEvent>,
        skus: List<MakerSku>,
        sales: List<BoothSaleLog>,
    ): SeasonPnlSummary {
        var gross = 0L
        var cogs = 0L
        var fixed = 0L
        var cardFees = 0L
        var net = 0L
        var tax = 0L
        var profitable = 0

        for (event in events) {
            val summary = computeEventSummary(event, skus, sales)
            gross += summary.grossSalesCents
            cogs += summary.totalCogsCents
            fixed += summary.fixedCostsCents
            cardFees += summary.cardProcessingFeesCents
            net += summary.netBoothProfitCents
            tax += summary.estimatedSalesTaxCents
            if (summary.netBoothProfitCents > 0L) profitable++
        }

        return SeasonPnlSummary(
            eventCount = events.size,
            totalGrossSalesCents = gross,
            totalCogsCents = cogs,
            totalBoothAndTravelCents = fixed,
            totalCardFeesCents = cardFees,
            totalNetProfitCents = net,
            totalEstimatedTaxCents = tax,
            profitableEventsCount = profitable,
        )
    }

    fun buildDeterministicAdvisorReport(summary: MarketPnlSummary): String {
        val topMovers = summary.skuStats.filter { it.unitsSold > 0 }.take(2)
        val slowMovers = summary.skuStats.filter { it.unitsSold == 0 && it.sku.currentStock > 0 }.take(2)
        val lowStock = summary.skuStats.filter { it.sku.currentStock <= it.sku.lowStockThreshold }

        return buildString {
            appendLine("Offline Deterministic Market Advisory (${summary.event.name})")
            appendLine(
                "Status: Gross ${formatCurrency(summary.grossSalesCents)} | " +
                    "Net ${formatCurrency(summary.netBoothProfitCents)} | " +
                    "To Breakeven ${formatCurrency(summary.remainingToBreakevenCents)}",
            )
            appendLine()
            if (topMovers.isNotEmpty()) {
                appendLine("1. Restock Priorities:")
                for (stat in topMovers) {
                    val rateStr = String.format(Locale.US, "%.1f", stat.unitsPerHour)
                    appendLine(
                        "- ${stat.sku.name}: $rateStr units/hr (${stat.sellThroughPercent}% sold, " +
                            "${stat.sku.currentStock} left). Prep an extra batch before the next show.",
                    )
                }
            } else {
                appendLine("1. Restock Priorities: Log at least a few sales taps to rank hourly sell-through.")
            }
            appendLine()
            if (lowStock.isNotEmpty()) {
                appendLine("2. Low-Stock Watch:")
                for (stat in lowStock.take(3)) {
                    appendLine("- ${stat.sku.name}: only ${stat.sku.currentStock} remaining on table.")
                }
                appendLine()
            }
            if (slowMovers.isNotEmpty()) {
                appendLine("3. Bundle & Clearance Nudges:")
                for (stat in slowMovers) {
                    val bundleCents = ((stat.sku.retailPriceCents * 2) * 0.90).roundToLong()
                    appendLine(
                        "- ${stat.sku.name} (0 sold, ${stat.sku.currentStock} on hand): " +
                            "test a 2-for-${formatCurrency(bundleCents)} booth bundle " +
                            "or front-row eye-level placement.",
                    )
                }
            } else {
                appendLine("3. Pricing Health: All active SKUs have movement. Maintain current retail margins.")
            }
        }.trim()
    }

    fun formatCurrency(cents: Long): String {
        val isNegative = cents < 0L
        val absDollars = kotlin.math.abs(cents).toDouble() / 100.0
        val formatted = NumberFormat.getCurrencyInstance(Locale.US).format(absDollars)
        return if (isNegative) "-$formatted" else formatted
    }

    fun formatBpsAsPercent(bps: Int): String {
        val pct = bps.toDouble() / 100.0
        return String.format(Locale.US, "%.2f%%", pct)
    }
}
