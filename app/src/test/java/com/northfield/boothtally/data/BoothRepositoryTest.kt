package com.northfield.boothtally.data

import android.app.Application
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.northfield.boothtally.data.local.BoothTallyDatabase
import com.northfield.boothtally.data.local.PreferencesRepository
import com.northfield.boothtally.domain.CsvSanitizer
import com.northfield.boothtally.domain.MarketPnlEngine
import com.northfield.boothtally.domain.TenderType
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class BoothRepositoryTest {

    private lateinit var app: Application
    private lateinit var db: BoothTallyDatabase
    private lateinit var repo: BoothRepository

    @Before
    fun setUp() {
        app = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(app, BoothTallyDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repo = BoothRepository(app, db, PreferencesRepository(app))
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `seed, tap sale, undo, and csv export work end to end offline`() = runTest {
        repo.ensureSeeded()
        val events = repo.eventsFlow.first()
        val skus = repo.skusFlow.first()
        assertEquals(1, events.size)
        assertEquals(6, skus.size)

        val event = events.first()
        val mug = skus.first()
        val startStock = mug.currentStock

        val sale = repo.recordSkuSale(event, mug, TenderType.CARD, quantity = 1)
        val afterTapMug = repo.skusFlow.first().first { it.id == mug.id }
        assertEquals(startStock - 1, afterTapMug.currentStock)

        val summary = MarketPnlEngine.computeEventSummary(
            event = event,
            skus = repo.skusFlow.first(),
            sales = repo.salesFlow.first(),
        )
        assertEquals(mug.retailPriceCents, summary.grossSalesCents)
        assertTrue(summary.cardProcessingFeesCents > 0L)

        val csv = CsvSanitizer.buildEventLedgerCsv(event, summary, repo.salesFlow.first())
        assertTrue(csv.contains(mug.name))

        repo.undoSale(sale)
        val afterUndoMug = repo.skusFlow.first().first { it.id == mug.id }
        assertEquals(startStock, afterUndoMug.currentStock)
    }
}
