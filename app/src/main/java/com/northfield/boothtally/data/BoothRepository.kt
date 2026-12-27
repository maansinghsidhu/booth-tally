package com.northfield.boothtally.data

import android.content.Context
import androidx.glance.appwidget.updateAll
import com.northfield.boothtally.data.local.BoothDao
import com.northfield.boothtally.data.local.BoothTallyDatabase
import com.northfield.boothtally.data.local.PreferencesRepository
import com.northfield.boothtally.data.local.toDomain
import com.northfield.boothtally.data.local.toEntity
import com.northfield.boothtally.domain.BoothBackupSnapshot
import com.northfield.boothtally.domain.BoothSaleLog
import com.northfield.boothtally.domain.MakerSku
import com.northfield.boothtally.domain.MarketEvent
import com.northfield.boothtally.domain.MarketPnlEngine
import com.northfield.boothtally.domain.TenderType
import com.northfield.boothtally.widget.BoothGlanceWidget
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.util.UUID

class BoothRepository(
    private val context: Context,
    private val database: BoothTallyDatabase = BoothTallyDatabase.getInstance(context),
    val preferencesRepository: PreferencesRepository = PreferencesRepository(context),
) {
    private val dao: BoothDao = database.boothDao()
    private val json = Json {
        prettyPrint = true
        encodeDefaults = true
    }

    val eventsFlow: Flow<List<MarketEvent>> = dao.observeEvents().map { list -> list.map { it.toDomain() } }
    val skusFlow: Flow<List<MakerSku>> = dao.observeAllSkus().map { list -> list.map { it.toDomain() } }
    val salesFlow: Flow<List<BoothSaleLog>> = dao.observeAllSales().map { list -> list.map { it.toDomain() } }

    suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
        if (dao.countEvents() > 0) return@withContext
        val now = System.currentTimeMillis()
        val eventId = "fair-autumn-makers"
        val defaultEvent = MarketEvent(
            id = eventId,
            name = "Autumn Makers Market",
            location = "Foundry Pavilion, Booth B-14",
            eventDateEpochMs = now,
            boothFeeCents = 15_000L,
            travelExpenseCents = 2_500L,
            cardFeePercentBps = 260,
            cardFeeFlatCents = 10L,
            salesTaxRateBps = 750,
            hoursOpen = 4.0,
            isActive = true,
            updatedAtEpochMs = now,
        )
        val starterSkus = listOf(
            MakerSku(
                id = "sku-stoneware-mug",
                eventId = eventId,
                name = "Speckled Mug",
                skuCode = "CER-MUG-12",
                variantLabel = "12oz Oat Glaze",
                retailPriceCents = 3400L,
                cogsCents = 950L,
                wholesalePriceCents = 1800L,
                initialStock = 18,
                currentStock = 18,
                lowStockThreshold = 4,
                accentColorHex = 0xFFC84B31L,
                sortOrder = 0,
                updatedAtEpochMs = now,
            ),
            MakerSku(
                id = "sku-soy-candle",
                eventId = eventId,
                name = "Cedar Soy Candle",
                skuCode = "CND-CDR-08",
                variantLabel = "8oz Amber Jar",
                retailPriceCents = 2400L,
                cogsCents = 620L,
                wholesalePriceCents = 1300L,
                initialStock = 24,
                currentStock = 24,
                lowStockThreshold = 5,
                accentColorHex = 0xFF2B7A78L,
                sortOrder = 1,
                updatedAtEpochMs = now,
            ),
            MakerSku(
                id = "sku-linen-tote",
                eventId = eventId,
                name = "Blockprint Tote",
                skuCode = "TXT-TOT-01",
                variantLabel = "Natural Heavy Linen",
                retailPriceCents = 3800L,
                cogsCents = 1150L,
                wholesalePriceCents = 2100L,
                initialStock = 12,
                currentStock = 12,
                lowStockThreshold = 3,
                accentColorHex = 0xFF8F5B14L,
                sortOrder = 2,
                updatedAtEpochMs = now,
            ),
            MakerSku(
                id = "sku-matcha-bowl",
                eventId = eventId,
                name = "Pouring Matcha Bowl",
                skuCode = "CER-BWL-04",
                variantLabel = "Kiln Moss",
                retailPriceCents = 4800L,
                cogsCents = 1400L,
                wholesalePriceCents = 2600L,
                initialStock = 8,
                currentStock = 8,
                lowStockThreshold = 2,
                accentColorHex = 0xFF5D4037L,
                sortOrder = 3,
                updatedAtEpochMs = now,
            ),
            MakerSku(
                id = "sku-wax-melt",
                eventId = eventId,
                name = "Botanical Wax Melt",
                skuCode = "CND-MLT-06",
                variantLabel = "6-Cube Tin",
                retailPriceCents = 1200L,
                cogsCents = 280L,
                wholesalePriceCents = 650L,
                initialStock = 30,
                currentStock = 30,
                lowStockThreshold = 6,
                accentColorHex = 0xFFC84B31L,
                sortOrder = 4,
                updatedAtEpochMs = now,
            ),
            MakerSku(
                id = "sku-ceramic-pin",
                eventId = eventId,
                name = "Kiln Enamel Pin",
                skuCode = "ACC-PIN-02",
                variantLabel = "Brass Backing",
                retailPriceCents = 1400L,
                cogsCents = 310L,
                wholesalePriceCents = 750L,
                initialStock = 25,
                currentStock = 25,
                lowStockThreshold = 5,
                accentColorHex = 0xFF2B7A78L,
                sortOrder = 5,
                updatedAtEpochMs = now,
            ),
        )
        dao.upsertEvent(defaultEvent.toEntity())
        dao.upsertSkus(starterSkus.map { it.toEntity() })
        refreshWidgetSafely()
    }

    suspend fun recordSkuSale(
        event: MarketEvent,
        sku: MakerSku,
        tenderType: TenderType,
        quantity: Int = 1,
    ): BoothSaleLog = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val lineAmount = sku.retailPriceCents * quantity
        val cardFee = MarketPnlEngine.calculateProcessingFeeCents(
            amountCents = lineAmount,
            feePercentBps = event.cardFeePercentBps,
            feeFlatCents = event.cardFeeFlatCents,
            tenderType = tenderType,
        )
        val log = BoothSaleLog(
            id = "sale-${UUID.randomUUID()}",
            eventId = event.id,
            skuId = sku.id,
            skuNameSnapshot = if (sku.variantLabel.isNotBlank()) "${sku.name} (${sku.variantLabel})" else sku.name,
            quantity = quantity,
            unitPriceCents = sku.retailPriceCents,
            unitCogsCents = sku.cogsCents,
            tenderType = tenderType,
            processingFeeCents = cardFee,
            timestampEpochMs = now,
            isVoided = false,
        )
        dao.recordTapSale(log.toEntity(), now)
        refreshWidgetSafely()
        log
    }

    suspend fun recordCustomSale(
        event: MarketEvent,
        label: String,
        priceCents: Long,
        cogsCents: Long,
        tenderType: TenderType,
    ): BoothSaleLog = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val cardFee = MarketPnlEngine.calculateProcessingFeeCents(
            amountCents = priceCents,
            feePercentBps = event.cardFeePercentBps,
            feeFlatCents = event.cardFeeFlatCents,
            tenderType = tenderType,
        )
        val log = BoothSaleLog(
            id = "sale-${UUID.randomUUID()}",
            eventId = event.id,
            skuId = BoothDao.CUSTOM_SALE_SKU_ID,
            skuNameSnapshot = label,
            quantity = 1,
            unitPriceCents = priceCents,
            unitCogsCents = cogsCents,
            tenderType = tenderType,
            processingFeeCents = cardFee,
            timestampEpochMs = now,
            isVoided = false,
        )
        dao.recordTapSale(log.toEntity(), now)
        refreshWidgetSafely()
        log
    }

    suspend fun undoSale(sale: BoothSaleLog) = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        dao.undoSaleTap(sale.id, sale.skuId, sale.quantity, now)
        refreshWidgetSafely()
    }

    suspend fun saveEvent(event: MarketEvent, activate: Boolean = false) = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        dao.upsertEvent(event.copy(updatedAtEpochMs = now).toEntity())
        if (activate) {
            dao.setActiveEvent(event.id, now)
        }
        refreshWidgetSafely()
    }

    suspend fun activateEvent(eventId: String) = withContext(Dispatchers.IO) {
        dao.setActiveEvent(eventId, System.currentTimeMillis())
        refreshWidgetSafely()
    }

    suspend fun saveSku(sku: MakerSku) = withContext(Dispatchers.IO) {
        dao.upsertSku(sku.copy(updatedAtEpochMs = System.currentTimeMillis()).toEntity())
    }

    suspend fun restockSku(skuId: String, delta: Int) = withContext(Dispatchers.IO) {
        dao.incrementSkuStock(skuId, delta, System.currentTimeMillis())
    }

    suspend fun archiveSku(skuId: String) = withContext(Dispatchers.IO) {
        dao.archiveSku(skuId, System.currentTimeMillis())
    }

    suspend fun buildBackupSnapshot(): BoothBackupSnapshot = withContext(Dispatchers.IO) {
        BoothBackupSnapshot(
            exportedAtEpochMs = System.currentTimeMillis(),
            events = dao.getAllEventsOnce().map { it.toDomain() },
            skus = dao.getAllSkusOnce().map { it.toDomain() },
            sales = dao.getAllSalesOnce().map { it.toDomain() },
        )
    }

    suspend fun encodeBackupJson(): String = withContext(Dispatchers.IO) {
        json.encodeToString(BoothBackupSnapshot.serializer(), buildBackupSnapshot())
    }

    suspend fun importBackupSnapshot(snapshot: BoothBackupSnapshot) = withContext(Dispatchers.IO) {
        dao.importBackupSnapshot(
            events = snapshot.events.map { it.toEntity() },
            skus = snapshot.skus.map { it.toEntity() },
            sales = snapshot.sales.map { it.toEntity() },
        )
        if (snapshot.events.none { it.isActive }) {
            snapshot.events.firstOrNull()?.let { dao.setActiveEvent(it.id, System.currentTimeMillis()) }
        }
        refreshWidgetSafely()
    }

    private suspend fun refreshWidgetSafely() {
        runCatching {
            BoothGlanceWidget().updateAll(context.applicationContext)
        }
    }
}
