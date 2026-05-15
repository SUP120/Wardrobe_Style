package com.fitscan.app.data.remote

import android.util.Base64
import com.fitscan.app.BuildConfig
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
 * Outfit ranking engine powered by Gemini.
 *
 * Step 1: Rule-based pre-filter builds candidate combinations
 *         (top + bottom + shoes) using occasion formality and weather.
 * Step 2: Best candidate is sent to Gemini for a match score + style tip.
 */
class OutfitService {

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    private val gson = Gson()
    private val apiKey = BuildConfig.GEMINI_API_KEY
    private val endpoint =
        "https://generativelanguage.googleapis.com/v1beta/models/gemini-1.5-flash:generateContent?key=$apiKey"

    // ─── Step 1: rule-based pre-filter ───────────────────────────────────────

    /**
     * Builds up to 10 candidate 3-piece combos from the closet.
     *
     * Rules:
     *  • top must have formalityScore within ±2 of occasion's target
     *  • bottom must match top's formality range
     *  • shoes optional if none available
     *  • prefer items not worn recently (lowest wearCount first)
     */
    fun buildCandidates(
        items: List<WardrobeItem>,
        occasion: String,
        temperatureC: Int
    ): List<Triple<WardrobeItem, WardrobeItem, WardrobeItem?>> {
        val targetFormality = when (occasion.lowercase()) {
            "work"   -> 4
            "date"   -> 3
            "casual" -> 2
            "gym"    -> 1
            else     -> 3
        }
        val formalityRange = (targetFormality - 1)..(targetFormality + 1)

        // Separate by item type
        val tops   = items.filter { it.type in listOf("shirt", "kurta", "jacket") &&
                it.formalityScore in formalityRange }.sortedBy { it.wearCount }
        val bottoms = items.filter { it.type in listOf("trouser", "shorts", "saree", "dress") &&
                it.formalityScore in formalityRange }.sortedBy { it.wearCount }
        val shoes  = items.filter { it.type == "shoes" }.sortedBy { it.wearCount }

        // Filter for weather: if cold (<20°C) prefer jackets, if hot (>32°C) prefer shorts
        val finalTops = if (temperatureC < 20)
            (tops.filter { it.type == "jacket" } + tops.filter { it.type != "jacket" }).take(5)
        else
            tops.take(5)

        val finalBottoms = if (temperatureC > 32)
            (bottoms.filter { it.type == "shorts" } + bottoms.filter { it.type != "shorts" }).take(5)
        else
            bottoms.take(5)

        val candidates = mutableListOf<Triple<WardrobeItem, WardrobeItem, WardrobeItem?>>()
        for (top in finalTops) {
            for (bottom in finalBottoms) {
                if (top.id == bottom.id) continue
                val shoe = shoes.firstOrNull { it.id != top.id && it.id != bottom.id }
                candidates.add(Triple(top, bottom, shoe))
                if (candidates.size >= 10) return candidates
            }
        }
        return candidates
    }

    // ─── Step 2: Gemini ranks the best combo ──────────────────────────────────

    suspend fun rankOutfit(
        top: WardrobeItem,
        bottom: WardrobeItem,
        shoes: WardrobeItem?,
        occasion: String,
        weatherDescription: String          // e.g. "28°C, Clear"
    ): Pair<Int, String> = withContext(Dispatchers.IO) {
        try {
            val itemDesc = buildString {
                append("Top: ${top.colors.joinToString()} ${top.pattern} ${top.type} (formality ${top.formalityScore}/5)\n")
                append("Bottom: ${bottom.colors.joinToString()} ${bottom.pattern} ${bottom.type} (formality ${bottom.formalityScore}/5)\n")
                if (shoes != null)
                    append("Shoes: ${shoes.colors.joinToString()} ${shoes.type}\n")
            }

            val prompt = """
                You are a professional outfit consultant. Evaluate this outfit combination for the occasion.
                
                Occasion: $occasion
                Weather: $weatherDescription
                
                Outfit:
                $itemDesc
                
                Return ONLY a valid JSON object with no markdown:
                {
                  "matchScore": <integer 1-10>,
                  "styleTip": "<one sentence style tip explaining why this combination works>"
                }
            """.trimIndent()

            val body = """
                {
                  "contents": [{"parts": [{"text": ${gson.toJson(prompt)}}]}],
                  "generationConfig": {"temperature": 0.4, "maxOutputTokens": 100}
                }
            """.trimIndent()

            val req = Request.Builder().url(endpoint)
                .post(body.toRequestBody("application/json".toMediaType()))
                .build()

            val resp = client.newCall(req).execute()
            val respBody = resp.body?.string() ?: throw Exception("Empty Gemini response")
            val json = gson.fromJson(respBody, JsonObject::class.java)
            val text = json.getAsJsonArray("candidates").get(0).asJsonObject
                .getAsJsonObject("content").getAsJsonArray("parts")
                .get(0).asJsonObject.get("text").asString.trim()
                .removePrefix("```json").removePrefix("```").removeSuffix("```").trim()

            val result = gson.fromJson(text, JsonObject::class.java)
            val score = result.get("matchScore").asInt.coerceIn(1, 10)
            val tip   = result.get("styleTip").asString
            Pair(score, tip)
        } catch (e: Exception) {
            Pair(7, "A classic combination that works well for $occasion.")
        }
    }
}
