package com.northfield.boothtally.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        MarketEventEntity::class,
        MakerSkuEntity::class,
        BoothSaleLogEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class BoothTallyDatabase : RoomDatabase() {
    abstract fun boothDao(): BoothDao

    companion object {
        @Volatile
        private var instance: BoothTallyDatabase? = null

        fun getInstance(context: Context): BoothTallyDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    BoothTallyDatabase::class.java,
                    "booth_tally.db",
                ).build().also { instance = it }
            }
        }
    }
}
