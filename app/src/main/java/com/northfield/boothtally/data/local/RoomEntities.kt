package com.northfield.boothtally.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.northfield.boothtally.domain.BoothSaleLog
import com.northfield.boothtally.domain.MakerSku
import com.northfield.boothtally.domain.MarketEvent
import com.northfield.boothtally.domain.TenderType

@Entity(tableName = "market_events")
data class MarketEventEntity(
    @PrimaryKey val id: String,
    val name: String,
    val location: String,
    val eventDateEpochMs: Long,
    val boothFeeCents: Long,
    val travelExpenseCents: Long,
    val cardFeePercentBps: Int,
    val cardFeeFlatCents: Long,
    val salesTaxRateBps: Int,
    val hoursOpen: Double,
    val isActive: Boolean,
    val updatedAtEpochMs: Long,
)

@Entity(
    tableName = "maker_skus",
    foreignKeys = [
        ForeignKey(
            entity = MarketEventEntity::class,
            parentColumns = ["id"],
            childColumns = ["eventId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["eventId"])],
)
data class MakerSkuEntity(
    @PrimaryKey val id: String,
    val eventId: String,
    val name: String,
    val skuCode: String,
    val variantLabel: String,
    val retailPriceCents: Long,
    val cogsCents: Long,
    val wholesalePriceCents: Long,
    val initialStock: Int,
    val currentStock: Int,
    val lowStockThreshold: Int,
    val accentColorHex: Long,
    val sortOrder: Int,
    val isArchived: Boolean,
    val updatedAtEpochMs: Long,
)

@Entity(
    tableName = "booth_sales_logs",
    foreignKeys = [
        ForeignKey(
            entity = MarketEventEntity::class,
            parentColumns = ["id"],
            childColumns = ["eventId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["eventId"]), Index(value = ["skuId"])],
)
data class BoothSaleLogEntity(
    @PrimaryKey val id: String,
    val eventId: String,
    val skuId: String,
    val skuNameSnapshot: String,
    val quantity: Int,
    val unitPriceCents: Long,
    val unitCogsCents: Long,
    val tenderType: String,
    val processingFeeCents: Long,
    val timestampEpochMs: Long,
    val isVoided: Boolean,
)

fun MarketEventEntity.toDomain(): MarketEvent = MarketEvent(
    id = id,
    name = name,
    location = location,
    eventDateEpochMs = eventDateEpochMs,
    boothFeeCents = boothFeeCents,
    travelExpenseCents = travelExpenseCents,
    cardFeePercentBps = cardFeePercentBps,
    cardFeeFlatCents = cardFeeFlatCents,
    salesTaxRateBps = salesTaxRateBps,
    hoursOpen = hoursOpen,
    isActive = isActive,
    updatedAtEpochMs = updatedAtEpochMs,
)

fun MarketEvent.toEntity(): MarketEventEntity = MarketEventEntity(
    id = id,
    name = name,
    location = location,
    eventDateEpochMs = eventDateEpochMs,
    boothFeeCents = boothFeeCents,
    travelExpenseCents = travelExpenseCents,
    cardFeePercentBps = cardFeePercentBps,
    cardFeeFlatCents = cardFeeFlatCents,
    salesTaxRateBps = salesTaxRateBps,
    hoursOpen = hoursOpen,
    isActive = isActive,
    updatedAtEpochMs = updatedAtEpochMs,
)

fun MakerSkuEntity.toDomain(): MakerSku = MakerSku(
    id = id,
    eventId = eventId,
    name = name,
    skuCode = skuCode,
    variantLabel = variantLabel,
    retailPriceCents = retailPriceCents,
    cogsCents = cogsCents,
    wholesalePriceCents = wholesalePriceCents,
    initialStock = initialStock,
    currentStock = currentStock,
    lowStockThreshold = lowStockThreshold,
    accentColorHex = accentColorHex,
    sortOrder = sortOrder,
    isArchived = isArchived,
    updatedAtEpochMs = updatedAtEpochMs,
)

fun MakerSku.toEntity(): MakerSkuEntity = MakerSkuEntity(
    id = id,
    eventId = eventId,
    name = name,
    skuCode = skuCode,
    variantLabel = variantLabel,
    retailPriceCents = retailPriceCents,
    cogsCents = cogsCents,
    wholesalePriceCents = wholesalePriceCents,
    initialStock = initialStock,
    currentStock = currentStock,
    lowStockThreshold = lowStockThreshold,
    accentColorHex = accentColorHex,
    sortOrder = sortOrder,
    isArchived = isArchived,
    updatedAtEpochMs = updatedAtEpochMs,
)

fun BoothSaleLogEntity.toDomain(): BoothSaleLog = BoothSaleLog(
    id = id,
    eventId = eventId,
    skuId = skuId,
    skuNameSnapshot = skuNameSnapshot,
    quantity = quantity,
    unitPriceCents = unitPriceCents,
    unitCogsCents = unitCogsCents,
    tenderType = TenderType.entries.firstOrNull { it.name == tenderType } ?: TenderType.CASH,
    processingFeeCents = processingFeeCents,
    timestampEpochMs = timestampEpochMs,
    isVoided = isVoided,
)

fun BoothSaleLog.toEntity(): BoothSaleLogEntity = BoothSaleLogEntity(
    id = id,
    eventId = eventId,
    skuId = skuId,
    skuNameSnapshot = skuNameSnapshot,
    quantity = quantity,
    unitPriceCents = unitPriceCents,
    unitCogsCents = unitCogsCents,
    tenderType = tenderType.name,
    processingFeeCents = processingFeeCents,
    timestampEpochMs = timestampEpochMs,
    isVoided = isVoided,
)
