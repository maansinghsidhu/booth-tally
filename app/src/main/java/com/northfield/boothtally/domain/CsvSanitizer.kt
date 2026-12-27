package com.northfield.boothtally.domain

import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

sealed interface ImportValidationResult {
    data class Valid(val snapshot: BoothBackupSnapshot) : ImportValidationResult
    data class Invalid(val reason: String) : ImportValidationResult
}

object CsvSanitizer {

    const val MAX_IMPORT_BYTES = 2 * 1024 * 1024
    const val MAX_IMPORT_RECORDS = 5_000
    private val DANGEROUS_PREFIXES = setOf('=', '+', '-', '@', '\t', '\r')

    private val jsonParser = Json {
        ignoreUnknownKeys = true
        isLenient = false
    }

    fun escapeCsvCell(raw: String): String {
        val safe = if (raw.isNotEmpty() && raw.first() in DANGEROUS_PREFIXES) {
            "'$raw"
        } else {
            raw
        }
        val needsQuotes = safe.contains(',') || safe.contains('"') || safe.contains('\n') || safe.contains('\r')
        return if (needsQuotes) {
            "\"${safe.replace("\"", "\"\"")}\""
        } else {
            safe
        }
    }

    fun buildEventLedgerCsv(
        event: MarketEvent,
        summary: MarketPnlSummary,
        sales: List<BoothSaleLog>,
    ): String {
        val dateFormatter = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US)
        return buildString {
            appendLine("Event,Location,Gross Sales,COGS,Booth Fee,Travel Expense,Card Fees,Net Profit,Est Sales Tax")
            appendLine(
                listOf(
                    escapeCsvCell(event.name),
                    escapeCsvCell(event.location),
                    escapeCsvCell(MarketPnlEngine.formatCurrency(summary.grossSalesCents)),
                    escapeCsvCell(MarketPnlEngine.formatCurrency(summary.totalCogsCents)),
                    escapeCsvCell(MarketPnlEngine.formatCurrency(event.boothFeeCents)),
                    escapeCsvCell(MarketPnlEngine.formatCurrency(event.travelExpenseCents)),
                    escapeCsvCell(MarketPnlEngine.formatCurrency(summary.cardProcessingFeesCents)),
                    escapeCsvCell(MarketPnlEngine.formatCurrency(summary.netBoothProfitCents)),
                    escapeCsvCell(MarketPnlEngine.formatCurrency(summary.estimatedSalesTaxCents)),
                ).joinToString(","),
            )
            appendLine()
            appendLine("Timestamp,SKU Name,Qty,Unit Price,Unit COGS,Tender,Card Fee,Voided")
            val eventSales = sales.filter { it.eventId == event.id }.sortedBy { it.timestampEpochMs }
            for (sale in eventSales) {
                val ts = dateFormatter.format(Date(sale.timestampEpochMs))
                appendLine(
                    listOf(
                        escapeCsvCell(ts),
                        escapeCsvCell(sale.skuNameSnapshot),
                        escapeCsvCell(sale.quantity.toString()),
                        escapeCsvCell(MarketPnlEngine.formatCurrency(sale.unitPriceCents)),
                        escapeCsvCell(MarketPnlEngine.formatCurrency(sale.unitCogsCents)),
                        escapeCsvCell(sale.tenderType.name),
                        escapeCsvCell(MarketPnlEngine.formatCurrency(sale.processingFeeCents)),
                        escapeCsvCell(sale.isVoided.toString()),
                    ).joinToString(","),
                )
            }
        }
    }

    fun buildPlainTextSettlement(event: MarketEvent, summary: MarketPnlSummary): String {
        return buildString {
            appendLine("=== BoothTally Settlement: ${event.name} ===")
            appendLine("Venue: ${event.location}")
            appendLine("Total Taps: ${summary.totalTapCount}")
            appendLine("Gross Sales: ${MarketPnlEngine.formatCurrency(summary.grossSalesCents)}")
            appendLine("  - Cash: ${MarketPnlEngine.formatCurrency(summary.cashSalesCents)} (${summary.cashTapCount})")
            appendLine("  - Card: ${MarketPnlEngine.formatCurrency(summary.cardSalesCents)} (${summary.cardTapCount})")
            appendLine(
                "  - Venmo/QR: ${MarketPnlEngine.formatCurrency(summary.venmoSalesCents)} " +
                    "(${summary.venmoTapCount})",
            )
            appendLine("Item COGS: -${MarketPnlEngine.formatCurrency(summary.totalCogsCents)}")
            appendLine("Booth Fee: -${MarketPnlEngine.formatCurrency(event.boothFeeCents)}")
            appendLine("Travel Expense: -${MarketPnlEngine.formatCurrency(event.travelExpenseCents)}")
            appendLine("Card Fees: -${MarketPnlEngine.formatCurrency(summary.cardProcessingFeesCents)}")
            appendLine("Net Booth Profit: ${MarketPnlEngine.formatCurrency(summary.netBoothProfitCents)}")
            appendLine("Est. Sales Tax: ${MarketPnlEngine.formatCurrency(summary.estimatedSalesTaxCents)}")
        }.trim()
    }

    fun validateImportPayload(rawBytes: ByteArray): ImportValidationResult {
        if (rawBytes.isEmpty()) {
            return ImportValidationResult.Invalid("Backup file is empty.")
        }
        if (rawBytes.size > MAX_IMPORT_BYTES) {
            return ImportValidationResult.Invalid("Backup file exceeds 2 MB safety limit.")
        }
        return try {
            val decoded = jsonParser.decodeFromString(
                BoothBackupSnapshot.serializer(),
                rawBytes.decodeToString(),
            )
            val totalCount = decoded.events.size + decoded.skus.size + decoded.sales.size
            if (totalCount > MAX_IMPORT_RECORDS) {
                ImportValidationResult.Invalid("Backup exceeds $MAX_IMPORT_RECORDS record safety limit.")
            } else if (decoded.events.isEmpty()) {
                ImportValidationResult.Invalid("Backup contains no market events.")
            } else {
                ImportValidationResult.Valid(decoded)
            }
        } catch (ex: SerializationException) {
            ImportValidationResult.Invalid("Invalid BoothTally backup JSON: ${ex.message ?: "parse error"}")
        } catch (ex: IllegalArgumentException) {
            ImportValidationResult.Invalid("Invalid BoothTally backup JSON: ${ex.message ?: "parse error"}")
        }
    }
}
