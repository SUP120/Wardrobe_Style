package com.fitscan.app.data.local

import androidx.room.*

/**
 * Room entity — local mirror of Firestore wardrobe item document.
 */
@Entity(tableName = "wardrobe_items")
data class WardrobeItemEntity(
    @PrimaryKey val id: String,
    val imageUrl: String,
    val type: String,
    val colors: String,          // JSON array stored as String (Gson)
    val pattern: String,
    val formalityScore: Int,
    val tags: String,            // JSON array stored as String (Gson)
    val wearCount: Int,
    val lastWornDateMs: Long?,   // epoch millis, null = never worn
    val addedAtMs: Long,
    val isActive: Boolean
)

/** Days since last worn — helper used in closet grid */
fun WardrobeItemEntity.daysSinceWorn(): Int? {
    val last = lastWornDateMs ?: return null
    val diffMs = System.currentTimeMillis() - last
    return (diffMs / (1000 * 60 * 60 * 24)).toInt()
}

fun WardrobeItemEntity.isNeglected() = (daysSinceWorn() ?: Int.MAX_VALUE) >= 30
