package com.fitscan.app.data.repository

import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.fitscan.app.data.model.StylePreferences
import com.fitscan.app.data.model.User
import kotlinx.coroutines.tasks.await

class AuthRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {

    val currentUser: FirebaseUser? get() = auth.currentUser

    val isLoggedIn: Boolean get() = auth.currentUser != null

    // ─── Email / Password ─────────────────────────────────────────────────────

    suspend fun signUpWithEmail(name: String, email: String, password: String): Result<FirebaseUser> {
        return try {
            val result = auth.createUserWithEmailAndPassword(email, password).await()
            val user = result.user ?: return Result.failure(Exception("Sign up failed"))
            // Update display name
            val profileUpdate = com.google.firebase.auth.UserProfileChangeRequest.Builder()
                .setDisplayName(name).build()
            user.updateProfile(profileUpdate).await()
            // Create Firestore document
            createUserDocument(user, name)
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun signInWithEmail(email: String, password: String): Result<FirebaseUser> {
        return try {
            val result = auth.signInWithEmailAndPassword(email, password).await()
            val user = result.user ?: return Result.failure(Exception("Sign in failed"))
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ─── Google Sign-In ───────────────────────────────────────────────────────

    suspend fun signInWithGoogle(idToken: String): Result<FirebaseUser> {
        return try {
            val credential = GoogleAuthProvider.getCredential(idToken, null)
            val result = auth.signInWithCredential(credential).await()
            val user = result.user ?: return Result.failure(Exception("Google sign in failed"))
            // Create Firestore doc only for new users
            if (result.additionalUserInfo?.isNewUser == true) {
                createUserDocument(user, user.displayName ?: "")
            }
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ─── Firestore ────────────────────────────────────────────────────────────

    private suspend fun createUserDocument(user: FirebaseUser, name: String) {
        val docRef = firestore.collection("users").document(user.uid)
        val snap = docRef.get().await()
        if (!snap.exists()) {
            val userDoc = User(
                uid = user.uid,
                name = name.ifBlank { user.displayName ?: "" },
                email = user.email ?: "",
                photoUrl = user.photoUrl?.toString() ?: "",
                subscription = "free",
                createdAt = Timestamp.now()
            )
            docRef.set(userDoc).await()
        }
    }

    suspend fun saveStylePreferences(prefs: StylePreferences) {
        val uid = auth.currentUser?.uid ?: return
        firestore.collection("users").document(uid)
            .update("stylePreferences", prefs)
            .await()
    }

    suspend fun getUser(): User? {
        val uid = auth.currentUser?.uid ?: return null
        return try {
            val snap = firestore.collection("users").document(uid).get().await()
            snap.toObject(User::class.java)
        } catch (e: Exception) {
            null
        }
    }

    // ─── Sign Out ─────────────────────────────────────────────────────────────

    fun signOut() = auth.signOut()
}
