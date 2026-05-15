package com.fitscan.app.data.repository

import android.content.Context
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.fitscan.app.data.local.FitScanDatabase
import com.fitscan.app.data.local.WardrobeItemEntity
import com.fitscan.app.data.model.WardrobeItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.io.File
import java.util.UUID

class WardrobeRepository(private val context: Context) {

    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()
    private val storage = FirebaseStorage.getInstance()
    private val dao = FitScanDatabase.getInstance(context).wardrobeDao()
    private val gson = Gson()

    // null when guest / not logged in
    private val uid get() = auth.currentUser?.uid
    private val isGuest get() = uid == null

    // ─── Observe closet (Room, real-time) ────────────────────────────────────

    fun observeWardrobe(): Flow<List<WardrobeItem>> =
        dao.observeAll().map { entities -> entities.map { it.toModel() } }

    fun observeWardrobeByTypes(types: List<String>): Flow<List<WardrobeItem>> =
        dao.observeByTypes(types).map { entities -> entities.map { it.toModel() } }

    // ─── Sync from Firestore into Room ────────────────────────────────────────

    suspend fun syncFromFirestore() {
        val currentUid = uid ?: return  // skip sync in guest mode
        val snapshot = firestore
            .collection("users").document(currentUid)
            .collection("wardrobe")
            .whereEqualTo("isActive", true)
            .get().await()
        val entities = snapshot.documents.mapNotNull { doc ->
            doc.toObject(WardrobeItem::class.java)?.copy(id = doc.id)?.toEntity()
        }
        dao.insertAll(entities)
    }

    // ─── Add new item ─────────────────────────────────────────────────────────

    /**
     * Guest mode  → saves JPEG to local app files, stores local path in Room.
     * Logged-in   → uploads to Firebase Storage, writes Firestore doc, caches in Room.
     */
    suspend fun addItem(imageBytes: ByteArray, item: WardrobeItem): String {
        val itemId = UUID.randomUUID().toString()

        val imageUrl: String
        val finalItem: WardrobeItem

        if (isGuest) {
            // ── Guest: store photo on-device ──────────────────────────────────
            val dir = File(context.filesDir, "wardrobe").also { it.mkdirs() }
            val file = File(dir, "$itemId.jpg")
            file.writeBytes(imageBytes)
            imageUrl = file.absolutePath
            finalItem = item.copy(id = itemId, imageUrl = imageUrl, addedAt = Timestamp.now())

        } else {
            // ── Authenticated: upload to Firebase ─────────────────────────────
            val storageRef = storage.reference
                .child("users/${uid!!}/wardrobe/$itemId.jpg")
            storageRef.putBytes(imageBytes).await()
            imageUrl = storageRef.downloadUrl.await().toString()
            finalItem = item.copy(id = itemId, imageUrl = imageUrl, addedAt = Timestamp.now())

            firestore.collection("users").document(uid!!)
                .collection("wardrobe").document(itemId)
                .set(finalItem).await()
        }

        // Always persist in Room
        dao.insert(finalItem.toEntity())
        return itemId
    }

    // ─── Soft delete ──────────────────────────────────────────────────────────

    suspend fun deleteItem(itemId: String) {
        val currentUid = uid
        if (currentUid != null) {
            firestore.collection("users").document(currentUid)
                .collection("wardrobe").document(itemId)
                .update("isActive", false).await()
        }
        dao.softDelete(itemId)
    }

    // ─── Wear logging ─────────────────────────────────────────────────────────

    suspend fun logWear(itemId: String) {
        val now = System.currentTimeMillis()
        val currentUid = uid
        if (currentUid != null) {
            val ts = Timestamp.now()
            firestore.collection("users").document(currentUid)
                .collection("wardrobe").document(itemId)
                .update(
                    mapOf(
                        "wearCount" to com.google.firebase.firestore.FieldValue.increment(1),
                        "lastWornDate" to ts
                    )
                ).await()
        }
        dao.incrementWear(itemId, now)
    }

    // ─── Count (for free-tier cap) ────────────────────────────────────────────

    suspend fun countItems(): Int = dao.countActive()

    // ─── Mappers ──────────────────────────────────────────────────────────────

    private fun WardrobeItem.toEntity() = WardrobeItemEntity(
        id = id,
        imageUrl = imageUrl,
        type = type,
        colors = gson.toJson(colors),
        pattern = pattern,
        formalityScore = formalityScore,
        tags = gson.toJson(tags),
        wearCount = wearCount,
        lastWornDateMs = lastWornDate?.toDate()?.time,
        addedAtMs = addedAt?.toDate()?.time ?: System.currentTimeMillis(),
        isActive = isActive
    )

    private fun WardrobeItemEntity.toModel(): WardrobeItem {
        val listType = object : TypeToken<List<String>>() {}.type
        return WardrobeItem(
            id = id,
            imageUrl = imageUrl,
            type = type,
            colors = gson.fromJson(colors, listType),
            pattern = pattern,
            formalityScore = formalityScore,
            tags = gson.fromJson(tags, listType),
            wearCount = wearCount,
            lastWornDate = lastWornDateMs?.let { Timestamp(it / 1000, 0) },
            addedAt = Timestamp(addedAtMs / 1000, 0),
            isActive = isActive
        )
    }
}
