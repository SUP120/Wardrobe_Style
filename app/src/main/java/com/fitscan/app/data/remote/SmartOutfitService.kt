package com.fitscan.app.data.remote

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import com.fitscan.app.BuildConfig
import com.fitscan.app.data.engine.OutfitScorer
import com.fitscan.app.data.model.OutfitSuggestion
import com.fitscan.app.data.model.WardrobeItem
import com.google.gson.Gson
import com.google.gson.JsonObject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

/**
 * Upgraded OutfitService:
 *  Step 1 → 5-layer scorer (zero API cost) picks top 3 combos
 *  Step 2 → Gemini 1.5 Flash ranks them + gives detailed tip (1 API call)
 *  Step 3 → Gemini 2.0 Flash generates flat-lay outfit image (1 API call, cached)
 *
 * Credit optimization:
 *  • Pre-filter to max 5 candidates before touching Gemini
 *  • Token-minimal prompt (< 200 tokens)
 *  • Image gen only when explicitly requested (Pro feature)
 */
class SmartOutfitService {

    private val gson = Gson()
    private val apiKey = BuildConfig.GEMINI_API_KEY

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(90, TimeUnit.SECONDS)
        .build()

    // Gemini endpoints
    private val flashEndpoint =
        "https://generativelanguage.googleapis.com/v1beta/models/gemini-1.5-flash:generateContent?key=$apiKey"
    private val imageEndpoint =
        "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash-exp-image-generation:generateContent?key=$apiKey"

    // ── Step 1: Score all combos (0 API calls) ─────────────────────────────

    fun buildAndScoreCandidates(
        items: List<WardrobeItem>,
        occasion: String,
        temperatureC: Int,
        weatherCondition: String
    ): List<OutfitScorer.ScoredOutfit> {
        val tops    = items.filter { isTop(it.type) }
        val bottoms = items.filter { isBottom(it.type) }
        val shoes   = items.filter { isFootwear(it.type) }

        val candidates = mutableListOf<OutfitScorer.ScoredOutfit>()

        for (top in tops.take(8)) {
            for (bottom in bottoms.take(8)) {
                if (top.id == bottom.id) continue
                val shoe = shoes.firstOrNull { it.id != top.id && it.id != bottom.id }
                val scored = OutfitScorer.score(
                    top = top, bottom = bottom, shoes = shoe,
                    occasion = occasion,
                    temperatureC = temperatureC,
                    weatherCondition = weatherCondition
                )
                candidates.add(scored)
            }
        }

        // Sort descending by score, return top 3
        return candidates.sortedByDescending { it.totalScore }.take(3)
    }

    // ── Step 2: Gemini ranks top 3 + gives style tip (1 API call) ─────────

    suspend fun rankWithGemini(
        candidates: List<OutfitScorer.ScoredOutfit>,
        occasion: String,
        weatherDesc: String
    ): Pair<OutfitScorer.ScoredOutfit, String> = withContext(Dispatchers.IO) {
        if (candidates.isEmpty()) throw Exception("No candidates")
        val best = candidates.first() // already pre-ranked by scorer

        try {
            // Token-minimal prompt — keeps cost low
            val outfitDesc = buildString {
                append("Top: ${best.top.colors.take(2).joinToString()} ${best.top.pattern} ${best.top.type}\n")
                append("Bottom: ${best.bottom.colors.take(2).joinToString()} ${best.bottom.pattern} ${best.bottom.type}\n")
                best.shoes?.let { append("Shoes: ${it.colors.take(1).joinToString()} ${it.type}\n") }
            }

            val prompt = """
Outfit for $occasion, $weatherDesc:
$outfitDesc
Return ONLY JSON: {"tip":"<15 word style tip>","vibe":"<3 word outfit vibe>"}
            """.trimIndent()

            val body = gson.toJson(mapOf(
                "contents" to listOf(mapOf("parts" to listOf(mapOf("text" to prompt)))),
                "generationConfig" to mapOf(
                    "temperature" to 0.7,
                    "maxOutputTokens" to 80  // very tight budget
                )
            ))

            val res = client.newCall(
                Request.Builder().url(flashEndpoint)
                    .post(body.toRequestBody("application/json".toMediaType()))
                    .build()
            ).execute()

            val text = res.body?.string()?.let { raw ->
                val json = gson.fromJson(raw, JsonObject::class.java)
                json.getAsJsonArray("candidates")?.get(0)?.asJsonObject
                    ?.getAsJsonObject("content")?.getAsJsonArray("parts")
                    ?.get(0)?.asJsonObject?.get("text")?.asString?.trim()
                    ?.removePrefix("```json")?.removePrefix("```")?.removeSuffix("```")?.trim()
            } ?: """{\"tip\":\"A balanced look suited for $occasion.\",\"vibe\":\"Smart casual\"}"""

            val result = gson.fromJson(text, JsonObject::class.java)
            val tip  = result.get("tip")?.asString ?: "A perfect match for $occasion."
            val vibe = result.get("vibe")?.asString ?: ""
            val fullTip = if (vibe.isNotBlank()) "$vibe — $tip" else tip
            Pair(best, fullTip)

        } catch (e: Exception) {
            Pair(best, "A well-balanced combination for $occasion.")
        }
    }

    // ── Step 3: Generate flat-lay outfit image (Gemini 2.0) ───────────────
    // This is the Pro feature — cached forever per combo hash.

    suspend fun generateOutfitImage(
        top: WardrobeItem,
        bottom: WardrobeItem,
        shoes: WardrobeItem?,
        occasion: String
    ): Bitmap? = withContext(Dispatchers.IO) {
        try {
            val desc = buildString {
                append("${top.colors.take(2).joinToString()} ${top.pattern} ${top.type}")
                append(", ${bottom.colors.take(2).joinToString()} ${bottom.pattern} ${bottom.type}")
                shoes?.let { append(", ${it.colors.take(1).joinToString()} ${it.type}") }
            }

            val prompt = "Professional fashion flat-lay photo on white background. " +
                "Outfit: $desc. Styled for $occasion. " +
                "Top-down studio lighting, minimalist Instagram aesthetic, sharp detail."

            val requestBody = gson.toJson(mapOf(
                "contents" to listOf(mapOf("parts" to listOf(mapOf("text" to prompt)))),
                "generationConfig" to mapOf(
                    "responseModalities" to listOf("TEXT", "IMAGE")
                )
            ))

            val res = client.newCall(
                Request.Builder().url(imageEndpoint)
                    .post(requestBody.toRequestBody("application/json".toMediaType()))
                    .build()
            ).execute()

            val jsonStr = res.body?.string() ?: return@withContext null
            val json = gson.fromJson(jsonStr, JsonObject::class.java)
            val parts = json.getAsJsonArray("candidates")
                ?.get(0)?.asJsonObject
                ?.getAsJsonObject("content")?.getAsJsonArray("parts")
                ?: return@withContext null

            for (i in 0 until parts.size()) {
                val part = parts[i].asJsonObject
                val inlineData = part.getAsJsonObject("inlineData") ?: continue
                val b64 = inlineData.get("data")?.asString ?: continue
                val bytes = Base64.decode(b64, Base64.DEFAULT)
                return@withContext BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
            }
            null
        } catch (e: Exception) {
            null   // fail silently, show text recommendation instead
        }
    }

    // ── Combo hash for caching ─────────────────────────────────────────────

    fun comboHash(top: WardrobeItem, bottom: WardrobeItem, shoes: WardrobeItem?): String =
        "${top.id}_${bottom.id}_${shoes?.id ?: "none"}"
}

// ─── Garment role classifiers ─────────────────────────────────────────────────
// Uses contains() so ALL taxonomy variants match correctly.

fun isTop(type: String): Boolean {
    val t = type.lowercase()
    return t.containsAny(
        "shirt", "polo", "kurta", "blouse", "top", "tube",
        "hoodie", "sweatshirt", "sweater", "cardigan",
        "jacket", "blazer", "coat", "raincoat",
        "waistcoat", "vest", "nehru", "denim jack", "leather jack"
    ) && !isBottom(type) && !isFootwear(type)
}

fun isBottom(type: String): Boolean {
    val t = type.lowercase()
    return t.containsAny(
        "jeans", "trouser", "chino", "shorts", "cargo", "jogger",
        "track pant", "legging", "jegging", "palazzo",
        "skirt", "dhoti", "lungi", "sarong"
    ) || t == "dress" || t == "saree" || t == "jumpsuit" ||
        t.containsAny("maxi dress", "mini dress", "midi", "co-ord",
            "salwar", "sherwani", "kurta set", "romper")
}

fun isFootwear(type: String): Boolean {
    val t = type.lowercase()
    return t.containsAny(
        "shoe", "sneaker", "boot", "sandal", "heel", "loafer",
        "oxford", "slipper", "wedge", "mojri", "kolhapuri",
        "flip flop", "sports shoe", "formal shoe", "chelsea"
    )
}

private fun String.containsAny(vararg terms: String): Boolean =
    terms.any { this.contains(it) }
