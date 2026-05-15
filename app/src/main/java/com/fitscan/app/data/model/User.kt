package com.fitscan.app.data.model

import com.google.firebase.Timestamp

/**
 * Mirrors the Firestore document at users/{userId}
 */
data class User(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val photoUrl: String = "",
    val city: String = "",
    val stylePreferences: StylePreferences = StylePreferences(),
    val subscription: String = "free",          // "free" | "pro"
    val subscriptionExpiry: Timestamp? = null,
    val createdAt: Timestamp? = null
)

data class StylePreferences(
    val preferredOccasions: List<String> = emptyList(), // ["Work","Casual","Date","Gym"]
    val colourPalette: String = "",                     // "cool"|"warm"|"neutral"|"bold"
    val formalityComfort: String = ""                   // "casual"|"mix"|"formal"
)

/** Quiz completion state stored in DataStore (local only) */
enum class QuizState {
    NOT_STARTED,
    IN_PROGRESS,
    COMPLETED,
    SKIPPED
}
