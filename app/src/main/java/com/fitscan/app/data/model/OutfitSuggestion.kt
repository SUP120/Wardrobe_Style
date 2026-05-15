package com.fitscan.app.data.model

import com.google.firebase.Timestamp

/**
 * Outfit suggestion document — stored in Firestore at:
 * users/{userId}/outfits/{outfitId}
 */
data class OutfitSuggestion(
    val id: String = "",
    val itemIds: List<String> = emptyList(),
    val occasion: String = "",
    val matchScore: Int = 0,
    val styleTip: String = "",
    val generatedAt: Timestamp? = null,
    val worn: Boolean = false,
    val sharedAt: Timestamp? = null,
    // ── Transient (not in Firestore, populated locally) ────────────────────────
    val items: List<WardrobeItem> = emptyList()
)

/**
 * Weather data returned from OpenWeatherMap.
 */
data class WeatherInfo(
    val city: String = "",
    val temperatureC: Int = 0,
    val condition: String = "",   // "Clear", "Rain", "Clouds", etc.
    val iconCode: String = "",    // e.g. "01d"
    val emoji: String = "🌤️"
) {
    companion object {
        fun emojiFor(condition: String): String = when (condition.lowercase()) {
            "clear"        -> "☀️"
            "clouds"       -> "⛅"
            "rain",
            "drizzle"      -> "🌧️"
            "thunderstorm" -> "⛈️"
            "snow"         -> "❄️"
            "mist", "fog",
            "haze"         -> "🌫️"
            else           -> "🌤️"
        }
    }
}
