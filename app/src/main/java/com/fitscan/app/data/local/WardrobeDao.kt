package com.fitscan.app.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface WardrobeDao {

    @Query("SELECT * FROM wardrobe_items WHERE isActive = 1 ORDER BY addedAtMs DESC")
    fun observeAll(): Flow<List<WardrobeItemEntity>>

    @Query("SELECT * FROM wardrobe_items WHERE isActive = 1 AND type IN (:types) ORDER BY addedAtMs DESC")
    fun observeByTypes(types: List<String>): Flow<List<WardrobeItemEntity>>

    @Query("SELECT * FROM wardrobe_items WHERE isActive = 1 ORDER BY addedAtMs DESC")
    suspend fun getAll(): List<WardrobeItemEntity>

    @Query("SELECT * FROM wardrobe_items WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): WardrobeItemEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: WardrobeItemEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<WardrobeItemEntity>)

    @Update
    suspend fun update(item: WardrobeItemEntity)

    @Query("UPDATE wardrobe_items SET isActive = 0 WHERE id = :id")
    suspend fun softDelete(id: String)

    @Query("UPDATE wardrobe_items SET wearCount = wearCount + 1, lastWornDateMs = :dateMs WHERE id = :id")
    suspend fun incrementWear(id: String, dateMs: Long)

    @Query("SELECT COUNT(*) FROM wardrobe_items WHERE isActive = 1")
    suspend fun countActive(): Int

    @Query("DELETE FROM wardrobe_items")
    suspend fun clearAll()
}
