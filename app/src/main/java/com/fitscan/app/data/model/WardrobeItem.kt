package com.fitscan.app.data.model

import com.google.firebase.Timestamp

/**
 * Mirrors the Firestore document at users/{userId}/wardrobe/{itemId}
 */
data class WardrobeItem(
    val id: String = "",
    val imageUrl: String = "",
    val type: String = "",           // shirt, trouser, dress, kurta, shoes, jacket, saree, shorts, accessory
    val colors: List<String> = emptyList(),
    val pattern: String = "",        // solid, stripe, check, floral, graphic, plain
    val formalityScore: Int = 3,     // 1 (casual) – 5 (formal)
    val tags: List<String> = emptyList(),
    val wearCount: Int = 0,
    val lastWornDate: Timestamp? = null,
    val addedAt: Timestamp? = null,
    val isActive: Boolean = true
) {
    /** Days since item was last worn (null = never worn) */
    fun daysSinceWorn(): Int? {
        val last = lastWornDate ?: return null
        val diffMs = System.currentTimeMillis() - last.toDate().time
        return (diffMs / (1000 * 60 * 60 * 24)).toInt()
    }

    fun isUnworn(): Boolean = lastWornDate == null
    fun isNeglected(): Boolean = (daysSinceWorn() ?: Int.MAX_VALUE) >= 30
}

/** Garment type categories used for filter chips */
enum class GarmentCategory(val label: String, val types: List<String>) {
    ALL("All", emptyList()),
    TOPS("Tops", listOf("shirt", "kurta", "jacket")),
    BOTTOMS("Bottoms", listOf("trouser", "shorts", "saree", "dress")),
    SHOES("Shoes", listOf("shoes")),
    OTHER("Other", listOf("accessory"))
}

/** AI scan result returned from Gemini */
data class GeminiScanResult(
    val type: String = "",
    val colors: List<String> = emptyList(),
    val pattern: String = "",
    val formalityScore: Int = 3,
    val tags: List<String> = emptyList()
)
