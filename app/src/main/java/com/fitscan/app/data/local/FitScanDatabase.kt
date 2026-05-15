package com.fitscan.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [WardrobeItemEntity::class],
    version = 1,
    exportSchema = false
)
abstract class FitScanDatabase : RoomDatabase() {
    abstract fun wardrobeDao(): WardrobeDao

    companion object {
        @Volatile private var INSTANCE: FitScanDatabase? = null

        fun getInstance(context: Context): FitScanDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    FitScanDatabase::class.java,
                    "fitscan_db"
                ).build().also { INSTANCE = it }
            }
    }
}
