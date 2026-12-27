package com.northfield.boothtally.data.ai

import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.content
import com.northfield.boothtally.domain.MarketPnlEngine
import com.northfield.boothtally.domain.MarketPnlSummary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout

data class AiAdvisoryResult(
    val text: String,
    val usedLiveGemini: Boolean,
)

class BoothAiAdvisorService(private val context: Context) {

    suspend fun generateRestockAndPricingAdvice(
        summary: MarketPnlSummary,
        boothPhotoUri: Uri?,
    ): AiAdvisoryResult = withContext(Dispatchers.IO) {
        val deterministicFallback = MarketPnlEngine.buildDeterministicAdvisorReport(summary)
        val hasFirebase = runCatching { FirebaseApp.getApps(context).isNotEmpty() }.getOrDefault(false)
        if (!hasFirebase) {
            return@withContext AiAdvisoryResult(deterministicFallback, usedLiveGemini = false)
        }

        val bitmap = boothPhotoUri?.let { decodeScaledBitmap(it) }
        val promptText = buildPrompt(summary, hasPhoto = bitmap != null)

        val liveText = runCatching {
            withTimeout(8_000L) {
                val model = Firebase.ai(backend = GenerativeBackend.googleAI())
                    .generativeModel("gemini-2.5-flash")
                val response = if (bitmap != null) {
                    model.generateContent(
                        content {
                            image(bitmap)
                            text(promptText)
                        },
                    )
                } else {
                    model.generateContent(promptText)
                }
                response.text?.trim()?.takeIf { it.isNotEmpty() }
            }
        }.getOrNull()

        if (liveText != null) {
            AiAdvisoryResult(liveText, usedLiveGemini = true)
        } else {
            AiAdvisoryResult(deterministicFallback, usedLiveGemini = false)
        }
    }

    private fun buildPrompt(summary: MarketPnlSummary, hasPhoto: Boolean): String {
        val skuLines = summary.skuStats.take(12).joinToString("\n") { stat ->
            val price = MarketPnlEngine.formatCurrency(stat.sku.retailPriceCents)
            val cogs = MarketPnlEngine.formatCurrency(stat.sku.cogsCents)
            val rate = "%.1f".format(stat.unitsPerHour)
            "- ${stat.sku.name} (${stat.sku.skuCode}): price=$price, " +
                "cogs=$cogs, sold=${stat.unitsSold}, stockLeft=${stat.sku.currentStock}, rate=$rate/hr"
        }
        val photoInstruction = if (hasPhoto) {
            "Also inspect the attached booth-table photo for display height, " +
                "eye-level placement, signage clarity, and bundle opportunities."
        } else {
            "No booth photo attached; base visual merchandising advice on SKU price tiers and sell-through."
        }
        return """
            You are a craft fair & pop-up market merchandising advisor.
            Event: ${summary.event.name} (${summary.event.location})
            Gross Sales: ${MarketPnlEngine.formatCurrency(summary.grossSalesCents)}
            Net Booth Profit: ${MarketPnlEngine.formatCurrency(summary.netBoothProfitCents)}
            Remaining to Breakeven: ${MarketPnlEngine.formatCurrency(summary.remainingToBreakevenCents)}
            SKUs:
            $skuLines
            
            $photoInstruction
            Give concise, actionable recommendations under 180 words covering:
            1) Top restock batch priorities
            2) Bundle or price-elasticity nudges
            3) Slow-mover clearance or table placement tweaks
        """.trimIndent()
    }

    @Suppress("DEPRECATION")
    private fun decodeScaledBitmap(uri: Uri): Bitmap? = runCatching {
        val raw = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val source = ImageDecoder.createSource(context.contentResolver, uri)
            ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                val maxDim = 1024
                val w = info.size.width
                val h = info.size.height
                if (w > maxDim || h > maxDim) {
                    val scale = maxOf(w, h).toFloat() / maxDim.toFloat()
                    decoder.setTargetSize((w / scale).toInt(), (h / scale).toInt())
                }
            }
        } else {
            MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
        }
        if (raw.width > 1024 || raw.height > 1024) {
            val scale = maxOf(raw.width, raw.height).toFloat() / 1024f
            Bitmap.createScaledBitmap(raw, (raw.width / scale).toInt(), (raw.height / scale).toInt(), true)
        } else {
            raw
        }
    }.getOrNull()
}
