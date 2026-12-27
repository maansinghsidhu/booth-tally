package com.northfield.boothtally.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MarketPnlEngineTest {

    private val sampleEvent = MarketEvent(
        id = "fair-1",
        name = "Riverfront Craft Market",
        location = "Riverwalk",
        eventDateEpochMs = 1_700_000_000_000L,
        boothFeeCents = 10_000L,
        travelExpenseCents = 2_000L,
        cardFeePercentBps = 260,
        cardFeeFlatCents = 10L,
        salesTaxRateBps = 700,
        hoursOpen = 4.0,
        isActive = true,
    )

    private val mugSku = MakerSku(
        id = "sku-mug",
        eventId = "fair-1",
        name = "Stoneware Mug",
        skuCode = "MUG-01",
        retailPriceCents = 4_000L,
        cogsCents = 1_000L,
        initialStock = 10,
        currentStock = 6,
    )

    private val candleSku = MakerSku(
        id = "sku-candle",
        eventId = "fair-1",
        name = "Soy Candle",
        skuCode = "CND-01",
        retailPriceCents = 2_000L,
        cogsCents = 500L,
        initialStock = 10,
        currentStock = 10,
    )

    @Test
    fun `computeEventSummary computes exact profit, breakeven, fees, and velocity`() {
        val cardFee = MarketPnlEngine.calculateProcessingFeeCents(
            amountCents = 4_000L,
            feePercentBps = 260,
            feeFlatCents = 10L,
            tenderType = TenderType.CARD,
        )
        assertEquals(114L, cardFee)

        val cashFee = MarketPnlEngine.calculateProcessingFeeCents(
            amountCents = 4_000L,
            feePercentBps = 260,
            feeFlatCents = 10L,
            tenderType = TenderType.CASH,
        )
        assertEquals(0L, cashFee)

        val sales = listOf(
            BoothSaleLog(
                id = "s1",
                eventId = "fair-1",
                skuId = "sku-mug",
                skuNameSnapshot = "Stoneware Mug",
                quantity = 2,
                unitPriceCents = 4_000L,
                unitCogsCents = 1_000L,
                tenderType = TenderType.CASH,
                processingFeeCents = 0L,
                timestampEpochMs = 1_700_000_001_000L,
            ),
            BoothSaleLog(
                id = "s2",
                eventId = "fair-1",
                skuId = "sku-mug",
                skuNameSnapshot = "Stoneware Mug",
                quantity = 2,
                unitPriceCents = 4_000L,
                unitCogsCents = 1_000L,
                tenderType = TenderType.CARD,
                processingFeeCents = 218L,
                timestampEpochMs = 1_700_000_002_000L,
            ),
            BoothSaleLog(
                id = "s3-void",
                eventId = "fair-1",
                skuId = "sku-candle",
                skuNameSnapshot = "Soy Candle",
                quantity = 1,
                unitPriceCents = 2_000L,
                unitCogsCents = 500L,
                tenderType = TenderType.VENMO_QR,
                processingFeeCents = 0L,
                timestampEpochMs = 1_700_000_003_000L,
                isVoided = true,
            ),
        )

        val summary = MarketPnlEngine.computeEventSummary(sampleEvent, listOf(mugSku, candleSku), sales)

        assertEquals(16_000L, summary.grossSalesCents)
        assertEquals(4_000L, summary.totalCogsCents)
        assertEquals(12_000L, summary.fixedCostsCents)
        assertEquals(218L, summary.cardProcessingFeesCents)
        assertEquals(16_218L, summary.totalCostTargetCents)
        assertEquals(-218L, summary.netBoothProfitCents)
        assertEquals(218L, summary.remainingToBreakevenCents)
        assertEquals(BreakevenZone.COGS_RECOVERY, summary.breakevenZone)
        assertEquals(1_120L, summary.estimatedSalesTaxCents)
        assertEquals(8_000L, summary.cashSalesCents)
        assertEquals(8_000L, summary.cardSalesCents)
        assertEquals(4, summary.totalTapCount)

        val mugStat = summary.skuStats.first { it.sku.id == "sku-mug" }
        assertEquals(4, mugStat.unitsSold)
        assertEquals(1.0, mugStat.unitsPerHour, 0.001)
        assertEquals(40, mugStat.sellThroughPercent)
    }

    @Test
    fun `computeEventSummary transitions to profit zone when gross exceeds all costs`() {
        val sales = listOf(
            BoothSaleLog(
                id = "s1",
                eventId = "fair-1",
                skuId = "sku-mug",
                skuNameSnapshot = "Stoneware Mug",
                quantity = 5,
                unitPriceCents = 4_000L,
                unitCogsCents = 1_000L,
                tenderType = TenderType.CASH,
                processingFeeCents = 0L,
                timestampEpochMs = 1_700_000_001_000L,
            ),
        )

        val summary = MarketPnlEngine.computeEventSummary(sampleEvent, listOf(mugSku), sales)
        assertEquals(20_000L, summary.grossSalesCents)
        assertEquals(3_000L, summary.netBoothProfitCents)
        assertEquals(0L, summary.remainingToBreakevenCents)
        assertEquals(BreakevenZone.NET_PROFIT_ZONE, summary.breakevenZone)
        assertTrue(summary.gaugeProgress >= summary.cogsMilestoneRatio)
    }

    @Test
    fun `buildDeterministicAdvisorReport highlights top movers and slow movers`() {
        val sales = listOf(
            BoothSaleLog(
                id = "s1",
                eventId = "fair-1",
                skuId = "sku-mug",
                skuNameSnapshot = "Stoneware Mug",
                quantity = 3,
                unitPriceCents = 4_000L,
                unitCogsCents = 1_000L,
                tenderType = TenderType.CASH,
                processingFeeCents = 0L,
                timestampEpochMs = 1_700_000_001_000L,
            ),
        )
        val summary = MarketPnlEngine.computeEventSummary(sampleEvent, listOf(mugSku, candleSku), sales)
        val report = MarketPnlEngine.buildDeterministicAdvisorReport(summary)
        assertTrue(report.contains("Stoneware Mug"))
        assertTrue(report.contains("Soy Candle"))
    }
}
