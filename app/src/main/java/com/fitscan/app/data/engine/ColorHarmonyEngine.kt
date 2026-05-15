package com.fitscan.app.data.engine

import androidx.compose.ui.graphics.Color
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Color harmony engine based on HSL color theory.
 * Returns a score 0–30 for any pair of color names.
 */
object ColorHarmonyEngine {

    // ── Named color → HSL hue (0–360) ────────────────────────────────────────
    private val colorHueMap = mapOf(
        "red" to 0, "crimson" to 5, "coral" to 16, "orange" to 30,
        "amber" to 40, "yellow" to 55, "lime" to 75, "green" to 120,
        "emerald" to 140, "teal" to 170, "cyan" to 185, "sky" to 200,
        "blue" to 215, "navy" to 230, "indigo" to 245, "violet" to 265,
        "purple" to 275, "magenta" to 300, "pink" to 330, "rose" to 345,
        "maroon" to 10, "olive" to 80, "khaki" to 50, "mustard" to 48,
        "burgundy" to 5, "rust" to 15, "peach" to 20, "gold" to 45,
        "mint" to 155, "forest" to 130, "cobalt" to 220, "royal" to 235,
        "lavender" to 250, "lilac" to 285, "fuchsia" to 310, "salmon" to 8
    )

    // Neutrals score differently — they pair well with everything
    private val neutralColors = setOf(
        "white", "black", "grey", "gray", "beige", "cream", "ivory",
        "charcoal", "off-white", "ecru", "nude", "tan", "camel", "brown",
        "chocolate", "denim", "light", "dark", "pale"
    )

    /**
     * Score the harmony between two color lists (from two wardrobe items).
     * Returns 0–30.
     */
    fun score(colors1: List<String>, colors2: List<String>): Int {
        val best = colors1.flatMap { c1 ->
            colors2.map { c2 -> pairScore(c1.lowercase(), c2.lowercase()) }
        }.maxOrNull() ?: 10
        return best.coerceIn(0, 30)
    }

    private fun pairScore(c1: String, c2: String): Int {
        val n1 = isNeutral(c1)
        val n2 = isNeutral(c2)

        // Both neutral → safe but boring
        if (n1 && n2) return 15

        // One neutral + one color → classic anchor rule
        if (n1 || n2) return 22

        val hue1 = hueOf(c1) ?: return 12  // unknown color → neutral score
        val hue2 = hueOf(c2) ?: return 12

        val diff = hueDifference(hue1, hue2)

        return when {
            diff < 15  -> 10   // near-identical → boring (monochromatic)
            diff in 15..40  -> 22  // analogous → harmonious
            diff in 41..80  -> 18  // split-analogous
            diff in 81..140 -> 14  // mid-range tension
            diff in 141..175 -> 30 // complementary → strongest contrast ✨
            diff in 176..180 -> 28 // near-complementary
            else         -> 14
        }
    }

    private fun hueDifference(h1: Int, h2: Int): Int {
        val raw = abs(h1 - h2)
        return if (raw > 180) 360 - raw else raw
    }

    private fun isNeutral(color: String): Boolean =
        neutralColors.any { color.contains(it) }

    private fun hueOf(color: String): Int? {
        colorHueMap.forEach { (key, hue) ->
            if (color.contains(key)) return hue
        }
        return null
    }
}
