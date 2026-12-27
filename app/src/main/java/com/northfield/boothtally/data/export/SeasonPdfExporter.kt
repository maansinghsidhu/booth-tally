package com.northfield.boothtally.data.export

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.core.content.FileProvider
import com.northfield.boothtally.domain.MarketPnlEngine
import com.northfield.boothtally.domain.MarketPnlSummary
import com.northfield.boothtally.domain.SeasonPnlSummary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object SeasonPdfExporter {

    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842
    private const val MARGIN_X = 42f

    suspend fun writeTextFileToCache(
        context: Context,
        fileName: String,
        contents: String,
    ): Uri = withContext(Dispatchers.IO) {
        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(exportDir, fileName)
        file.writeText(contents, Charsets.UTF_8)
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }

    suspend fun writeSeasonPdfToCache(
        context: Context,
        season: SeasonPnlSummary,
        eventSummaries: List<MarketPnlSummary>,
    ): Uri = withContext(Dispatchers.IO) {
        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(exportDir, "boothtally-season-pnl.pdf")
        val document = PdfDocument()
        try {
            val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
            val page = document.startPage(pageInfo)
            drawSeasonReportPage(page.canvas, season, eventSummaries)
            document.finishPage(page)
            file.outputStream().use { out -> document.writeTo(out) }
        } finally {
            document.close()
        }
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }

    private fun drawSeasonReportPage(
        canvas: Canvas,
        season: SeasonPnlSummary,
        eventSummaries: List<MarketPnlSummary>,
    ) {
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(30, 25, 21)
            textSize = 20f
            isFakeBoldText = true
        }
        val sectionPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(200, 75, 49)
            textSize = 13f
            isFakeBoldText = true
        }
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(30, 25, 21)
            textSize = 11f
        }
        val mutedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(89, 78, 69)
            textSize = 10f
        }

        var y = 48f
        canvas.drawText("BoothTally — Season P&L & Sales Tax Report", MARGIN_X, y, titlePaint)
        y += 20f
        val stamp = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date())
        canvas.drawText("Generated: $stamp | Fairs Included: ${season.eventCount}", MARGIN_X, y, mutedPaint)

        y += 28f
        canvas.drawText("Season Totals", MARGIN_X, y, sectionPaint)
        y += 18f
        val rows = listOf(
            "Total Gross Sales" to MarketPnlEngine.formatCurrency(season.totalGrossSalesCents),
            "Total Item COGS" to MarketPnlEngine.formatCurrency(season.totalCogsCents),
            "Total Booth & Travel Fees" to MarketPnlEngine.formatCurrency(season.totalBoothAndTravelCents),
            "Total Card Processing Fees" to MarketPnlEngine.formatCurrency(season.totalCardFeesCents),
            "Net Season Profit" to MarketPnlEngine.formatCurrency(season.totalNetProfitCents),
            "Estimated Sales Tax Liability" to MarketPnlEngine.formatCurrency(season.totalEstimatedTaxCents),
        )
        for ((label, value) in rows) {
            canvas.drawText(label, MARGIN_X, y, bodyPaint)
            canvas.drawText(value, 390f, y, bodyPaint)
            y += 16f
        }

        y += 18f
        canvas.drawText("Per-Fair Breakdown", MARGIN_X, y, sectionPaint)
        y += 18f
        for (summary in eventSummaries.take(16)) {
            if (y > PAGE_HEIGHT - 48) break
            val grossStr = MarketPnlEngine.formatCurrency(summary.grossSalesCents)
            val netStr = MarketPnlEngine.formatCurrency(summary.netBoothProfitCents)
            val taxStr = MarketPnlEngine.formatCurrency(summary.estimatedSalesTaxCents)
            val line = "${summary.event.name.take(26)} | Gross $grossStr | Net $netStr | Tax $taxStr"
            canvas.drawText(line, MARGIN_X, y, bodyPaint)
            y += 16f
        }
    }

    fun buildShareIntent(uri: Uri, mimeType: String, subject: String): Intent {
        return Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, subject)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }
}
