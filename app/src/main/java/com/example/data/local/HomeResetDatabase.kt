package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ChapterProgressEntity::class,
        ActiveSessionEntity::class,
        SavedPlanEntity::class,
        SessionHistoryEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class HomeResetDatabase : RoomDatabase() {
    abstract fun homeResetDao(): HomeResetDao

    companion object {
        @Volatile
        private var INSTANCE: HomeResetDatabase? = null

        fun getInstance(context: Context): HomeResetDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    HomeResetDatabase::class.java,
                    "home_reset_local.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
