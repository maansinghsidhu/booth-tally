package com.northfield.boothtally.domain

import kotlinx.serialization.Serializable

enum class AppTier {
    FREE,
    PRO,
}

@Serializable
enum class TenderType {
    CASH,
    CARD,
    VENMO_QR,
}

enum class BreakevenZone {
    FEE_UNCOVERED,
    COGS_RECOVERY,
    NET_PROFIT_ZONE,
}

@Serializable
data class MarketEvent(
    val id: String,
    val name: String,
    val location: String,
    val eventDateEpochMs: Long,
    val boothFeeCents: Long,
    val travelExpenseCents: Long,
    val cardFeePercentBps: Int = 260,
    val cardFeeFlatCents: Long = 10L,
    val salesTaxRateBps: Int = 700,
    val hoursOpen: Double = 6.0,
    val isActive: Boolean = false,
    val updatedAtEpochMs: Long = 0L,
)

@Serializable
data class MakerSku(
    val id: String,
    val eventId: String,
    val name: String,
    val skuCode: String,
    val variantLabel: String = "",
    val retailPriceCents: Long,
    val cogsCents: Long,
    val wholesalePriceCents: Long = 0L,
    val initialStock: Int,
    val currentStock: Int,
    val lowStockThreshold: Int = 3,
    val accentColorHex: Long = 0xFFC84B31L,
    val sortOrder: Int = 0,
    val isArchived: Boolean = false,
    val updatedAtEpochMs: Long = 0L,
)

@Serializable
data class BoothSaleLog(
    val id: String,
    val eventId: String,
    val skuId: String,
    val skuNameSnapshot: String,
    val quantity: Int = 1,
    val unitPriceCents: Long,
    val unitCogsCents: Long,
    val tenderType: TenderType,
    val processingFeeCents: Long,
    val timestampEpochMs: Long,
    val isVoided: Boolean = false,
)

data class SkuVelocityStat(
    val sku: MakerSku,
    val unitsSold: Int,
    val revenueCents: Long,
    val cogsTotalCents: Long,
    val grossMarginCents: Long,
    val unitsPerHour: Double,
    val sellThroughPercent: Int,
    val estimatedHoursToSellOut: Double?,
)

data class MarketPnlSummary(
    val event: MarketEvent,
    val grossSalesCents: Long,
    val totalCogsCents: Long,
    val cardProcessingFeesCents: Long,
    val fixedCostsCents: Long,
    val netBoothProfitCents: Long,
    val totalCostTargetCents: Long,
    val remainingToBreakevenCents: Long,
    val remainingToFeeCoveredCents: Long,
    val estimatedSalesTaxCents: Long,
    val breakevenZone: BreakevenZone,
    val gaugeProgress: Float,
    val feeMilestoneRatio: Float,
    val cogsMilestoneRatio: Float,
    val cashSalesCents: Long,
    val cardSalesCents: Long,
    val venmoSalesCents: Long,
    val totalTapCount: Int,
    val cashTapCount: Int,
    val cardTapCount: Int,
    val venmoTapCount: Int,
    val skuStats: List<SkuVelocityStat>,
)

data class SeasonPnlSummary(
    val eventCount: Int,
    val totalGrossSalesCents: Long,
    val totalCogsCents: Long,
    val totalBoothAndTravelCents: Long,
    val totalCardFeesCents: Long,
    val totalNetProfitCents: Long,
    val totalEstimatedTaxCents: Long,
    val profitableEventsCount: Int,
)

@Serializable
data class BoothBackupSnapshot(
    val schemaVersion: Int = 1,
    val exportedAtEpochMs: Long,
    val events: List<MarketEvent>,
    val skus: List<MakerSku>,
    val sales: List<BoothSaleLog>,
)
