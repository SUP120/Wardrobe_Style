package com.fitscan.app.data.engine

import com.fitscan.app.data.model.WardrobeItem
import kotlin.math.abs

/**
 * 5-layer outfit scoring engine — 100 points max, zero API cost.
 *
 * Layer 1: Color Harmony       (0–30 pts)
 * Layer 2: Formality Match     (0–25 pts)
 * Layer 3: Pattern Intelligence(0–20 pts)
 * Layer 4: Wear Intelligence   (0–15 pts)
 * Layer 5: Weather Suitability (0–10 pts)
 */
object OutfitScorer {

    data class ScoredOutfit(
        val top: WardrobeItem,
        val bottom: WardrobeItem,
        val shoes: WardrobeItem?,
        val totalScore: Int,
        val breakdown: ScoreBreakdown
    )

    data class ScoreBreakdown(
        val colorHarmony: Int,
        val formalityMatch: Int,
        val patternIntelligence: Int,
        val wearIntelligence: Int,
        val weatherSuitability: Int
    ) {
        override fun toString() =
            "Color:$colorHarmony | Formality:$formalityMatch | " +
            "Pattern:$patternIntelligence | Wear:$wearIntelligence | Weather:$weatherSuitability"
    }

    fun score(
        top: WardrobeItem,
        bottom: WardrobeItem,
        shoes: WardrobeItem?,
        occasion: String,
        temperatureC: Int,
        weatherCondition: String
    ): ScoredOutfit {
        val targetFormality = occasionFormality(occasion)

        val color   = scoreColor(top, bottom, shoes)
        val formal  = scoreFormality(top, bottom, shoes, targetFormality)
        val pattern = scorePattern(top, bottom, shoes)
        val wear    = scoreWear(top, bottom, shoes)
        val weather = scoreWeather(top, bottom, shoes, temperatureC, weatherCondition)

        val total = (color + formal + pattern + wear + weather).coerceIn(0, 100)

        return ScoredOutfit(
            top = top, bottom = bottom, shoes = shoes,
            totalScore = total,
            breakdown = ScoreBreakdown(color, formal, pattern, wear, weather)
        )
    }

    // ── Layer 1: Color Harmony (0–30) ────────────────────────────────────────

    private fun scoreColor(
        top: WardrobeItem,
        bottom: WardrobeItem,
        shoes: WardrobeItem?
    ): Int {
        val topBottom = ColorHarmonyEngine.score(top.colors, bottom.colors)
        val withShoes = shoes?.let {
            val avg = (ColorHarmonyEngine.score(top.colors, it.colors) +
                       ColorHarmonyEngine.score(bottom.colors, it.colors)) / 2
            avg
        } ?: topBottom
        return ((topBottom * 0.6) + (withShoes * 0.4)).toInt().coerceIn(0, 30)
    }

    // ── Layer 2: Formality Consistency (0–25) ────────────────────────────────

    private fun scoreFormality(
        top: WardrobeItem,
        bottom: WardrobeItem,
        shoes: WardrobeItem?,
        targetFormality: Int
    ): Int {
        val items = listOfNotNull(top, bottom, shoes)
        val formalityScores = items.map { it.formalityScore }
        val spread = formalityScores.maxOrNull()!! - formalityScores.minOrNull()!!

        // Internal consistency
        val consistency = when (spread) {
            0    -> 15
            1    -> 13
            2    -> 8
            else -> 0
        }

        // Occasion match bonus (how close avg formality is to occasion target)
        val avg = formalityScores.average()
        val occasionBonus = when (abs(avg - targetFormality).toInt()) {
            0    -> 10
            1    -> 7
            2    -> 3
            else -> 0
        }

        return (consistency + occasionBonus).coerceIn(0, 25)
    }

    // ── Layer 3: Pattern Intelligence (0–20) ─────────────────────────────────

    private fun scorePattern(
        top: WardrobeItem,
        bottom: WardrobeItem,
        shoes: WardrobeItem?
    ): Int {
        val solidTypes = setOf("solid", "plain")
        val boldPatterns = setOf("check", "floral", "graphic", "animal print")
        val subtlePatterns = setOf("stripe", "texture", "weave")

        val items = listOfNotNull(top, bottom, shoes)
        val patterns = items.map { it.pattern.lowercase() }

        val boldCount   = patterns.count { it in boldPatterns }
        val subtleCount = patterns.count { it in subtlePatterns }
        val solidCount  = patterns.count { it in solidTypes }

        return when {
            boldCount == 0 && solidCount == items.size -> 20  // all solid — safest
            boldCount == 1 && solidCount == items.size - 1 -> 18  // 1 pattern + rest solid
            boldCount == 0 && subtleCount <= 2 -> 16  // subtle patterns only
            boldCount == 1 && subtleCount == 1 -> 8   // bold + subtle = tolerable
            boldCount >= 2 -> 0   // two bold patterns = clash
            else -> 12
        }
    }

    // ── Layer 4: Wear Intelligence (0–15, can go negative) ───────────────────

    private fun scoreWear(
        top: WardrobeItem,
        bottom: WardrobeItem,
        shoes: WardrobeItem?
    ): Int {
        val items = listOfNotNull(top, bottom, shoes)
        val scores = items.map { item ->
            val daysSince = item.daysSinceWorn()
            when {
                daysSince == null    -> 12   // never worn → high priority
                daysSince >= 30      -> 15
                daysSince in 14..29  -> 10
                daysSince in 7..13   -> 5
                daysSince in 1..6    -> 0
                else                 -> -20  // worn today
            }
        }
        return (scores.average()).toInt().coerceIn(-20, 15)
    }

    // ── Layer 5: Weather Suitability (0–10) ───────────────────────────────────

    private fun scoreWeather(
        top: WardrobeItem,
        bottom: WardrobeItem,
        shoes: WardrobeItem?,
        temperatureC: Int,
        condition: String
    ): Int {
        var score = 5  // baseline

        val topType    = top.type.lowercase()
        val bottomType = bottom.type.lowercase()

        val isLayeringTop = topType.containsAny("jacket", "coat", "hoodie", "sweater", "cardigan", "raincoat")
        val isLightBottom = bottomType.containsAny("shorts", "skirt", "sarong")

        when {
            temperatureC < 15 -> { if (isLayeringTop) score += 5 else score -= 2 }
            temperatureC in 15..22 -> { if (isLayeringTop) score += 3 else score += 2 }
            temperatureC in 23..32 -> { if (isLightBottom) score += 3 else score += 2 }
            temperatureC > 32 -> {
                if (isLayeringTop) score -= 3
                if (isLightBottom) score += 3
            }
        }

        val isRain = condition.lowercase().containsAny("rain", "drizzle", "thunder")
        if (isRain && topType.containsAny("jacket", "raincoat", "coat")) score += 2

        return score.coerceIn(0, 10)
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private fun occasionFormality(occasion: String): Int = when (occasion.lowercase()) {
        "work"   -> 4
        "date"   -> 3
        "casual" -> 2
        "gym"    -> 1
        else     -> 3
    }
}
