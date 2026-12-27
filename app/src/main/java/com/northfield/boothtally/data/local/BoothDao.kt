package com.northfield.boothtally.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface BoothDao {

    @Query("SELECT * FROM market_events ORDER BY isActive DESC, eventDateEpochMs DESC")
    fun observeEvents(): Flow<List<MarketEventEntity>>

    @Query("SELECT * FROM market_events")
    suspend fun getAllEventsOnce(): List<MarketEventEntity>

    @Query("SELECT * FROM maker_skus ORDER BY sortOrder ASC, name ASC")
    fun observeAllSkus(): Flow<List<MakerSkuEntity>>

    @Query("SELECT * FROM maker_skus")
    suspend fun getAllSkusOnce(): List<MakerSkuEntity>

    @Query("SELECT * FROM booth_sales_logs ORDER BY timestampEpochMs DESC")
    fun observeAllSales(): Flow<List<BoothSaleLogEntity>>

    @Query("SELECT * FROM booth_sales_logs")
    suspend fun getAllSalesOnce(): List<BoothSaleLogEntity>

    @Query("SELECT COUNT(*) FROM market_events")
    suspend fun countEvents(): Int

    @Upsert
    suspend fun upsertEvent(event: MarketEventEntity)

    @Upsert
    suspend fun upsertEvents(events: List<MarketEventEntity>)

    @Upsert
    suspend fun upsertSku(sku: MakerSkuEntity)

    @Upsert
    suspend fun upsertSkus(skus: List<MakerSkuEntity>)

    @Upsert
    suspend fun upsertSale(sale: BoothSaleLogEntity)

    @Upsert
    suspend fun upsertSales(sales: List<BoothSaleLogEntity>)

    @Query(
        "UPDATE maker_skus SET currentStock = MAX(0, currentStock - :qty), " +
            "updatedAtEpochMs = :now WHERE id = :skuId",
    )
    suspend fun decrementSkuStock(skuId: String, qty: Int, now: Long)

    @Query("UPDATE maker_skus SET currentStock = currentStock + :qty, updatedAtEpochMs = :now WHERE id = :skuId")
    suspend fun incrementSkuStock(skuId: String, qty: Int, now: Long)

    @Query("UPDATE maker_skus SET isArchived = 1, updatedAtEpochMs = :now WHERE id = :skuId")
    suspend fun archiveSku(skuId: String, now: Long)

    @Query("UPDATE booth_sales_logs SET isVoided = 1 WHERE id = :saleId")
    suspend fun markSaleVoided(saleId: String)

    @Query("UPDATE market_events SET isActive = CASE WHEN id = :eventId THEN 1 ELSE 0 END, updatedAtEpochMs = :now")
    suspend fun setActiveEvent(eventId: String, now: Long)

    @Transaction
    suspend fun recordTapSale(sale: BoothSaleLogEntity, now: Long) {
        upsertSale(sale)
        if (sale.skuId != CUSTOM_SALE_SKU_ID) {
            decrementSkuStock(sale.skuId, sale.quantity, now)
        }
    }

    @Transaction
    suspend fun undoSaleTap(saleId: String, skuId: String, qty: Int, now: Long) {
        markSaleVoided(saleId)
        if (skuId != CUSTOM_SALE_SKU_ID) {
            incrementSkuStock(skuId, qty, now)
        }
    }

    @Transaction
    suspend fun importBackupSnapshot(
        events: List<MarketEventEntity>,
        skus: List<MakerSkuEntity>,
        sales: List<BoothSaleLogEntity>,
    ) {
        upsertEvents(events)
        upsertSkus(skus)
        upsertSales(sales)
    }

    companion object {
        const val CUSTOM_SALE_SKU_ID = "custom-booth-sale"
    }
}
