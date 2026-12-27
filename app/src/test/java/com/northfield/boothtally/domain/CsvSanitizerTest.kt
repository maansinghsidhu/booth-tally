package com.northfield.boothtally.domain

import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CsvSanitizerTest {

    @Test
    fun `escapeCsvCell neutralizes formula injection prefixes and quotes special chars`() {
        assertEquals("'=SUM(A1:A2)", CsvSanitizer.escapeCsvCell("=SUM(A1:A2)"))
        assertEquals("'+cmd", CsvSanitizer.escapeCsvCell("+cmd"))
        assertEquals("'-100", CsvSanitizer.escapeCsvCell("-100"))
        assertEquals("'@HYPERLINK", CsvSanitizer.escapeCsvCell("@HYPERLINK"))
        assertEquals("'\tTAB", CsvSanitizer.escapeCsvCell("\tTAB"))
        assertEquals("\"'\rCR\"", CsvSanitizer.escapeCsvCell("\rCR"))
        assertEquals("\"Mug, 12oz \"\"Oat\"\"\"", CsvSanitizer.escapeCsvCell("Mug, 12oz \"Oat\""))
    }

    @Test
    fun `validateImportPayload enforces size and record limits`() {
        val emptyResult = CsvSanitizer.validateImportPayload(ByteArray(0))
        assertTrue(emptyResult is ImportValidationResult.Invalid)

        val oversized = ByteArray(CsvSanitizer.MAX_IMPORT_BYTES + 1) { 'a'.code.toByte() }
        val oversizedResult = CsvSanitizer.validateImportPayload(oversized)
        assertTrue(oversizedResult is ImportValidationResult.Invalid)

        val badJson = CsvSanitizer.validateImportPayload("{not-valid}".toByteArray())
        assertTrue(badJson is ImportValidationResult.Invalid)

        val validSnapshot = BoothBackupSnapshot(
            exportedAtEpochMs = 1_700_000_000_000L,
            events = listOf(
                MarketEvent(
                    id = "f1",
                    name = "Sunday Craft Fair",
                    location = "Town Square",
                    eventDateEpochMs = 1_700_000_000_000L,
                    boothFeeCents = 8_000L,
                    travelExpenseCents = 1_000L,
                ),
            ),
            skus = emptyList(),
            sales = emptyList(),
        )
        val encoded = Json.encodeToString(BoothBackupSnapshot.serializer(), validSnapshot).toByteArray()
        val okResult = CsvSanitizer.validateImportPayload(encoded)
        assertTrue(okResult is ImportValidationResult.Valid)
        assertEquals("Sunday Craft Fair", (okResult as ImportValidationResult.Valid).snapshot.events.first().name)
    }
}
