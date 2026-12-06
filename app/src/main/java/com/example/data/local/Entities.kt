package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "chapter_progress")
data class ChapterProgressEntity(
    @PrimaryKey val chapterId: Int,
    val isCompleted: Boolean = false,
    val isBookmarked: Boolean = false,
    val scrollIndex: Int = 0,
    val scrollOffset: Int = 0,
    val lastReadAtMillis: Long = 0L
)

@Entity(tableName = "active_session")
data class ActiveSessionEntity(
    @PrimaryKey val id: Int = 1, // Singleton active session
    val sessionId: String,
    val title: String,
    val roomType: String,
    val customRoomName: String,
    val availableMinutes: Int,
    val energyLevel: String,
    val spaceCondition: String,
    val primaryGoal: String,
    val variantIndex: Int,
    val taskIdsCsv: String,
    val taskStatusesCsv: String,
    val totalEstimatedMinutes: Int,
    val elapsedSeconds: Int,
    val timerRemainingSeconds: Int,
    val timerEnabled: Boolean,
    val timerExpired: Boolean,
    val startedAtMillis: Long
)

@Entity(tableName = "saved_plans")
data class SavedPlanEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val roomType: String,
    val customRoomName: String,
    val availableMinutes: Int,
    val energyLevel: String,
    val spaceCondition: String,
    val primaryGoal: String,
    val taskIdsCsv: String,
    val totalEstimatedMinutes: Int,
    val savedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "session_history")
data class SessionHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val roomLabel: String,
    val goalLabel: String,
    val plannedMinutes: Int,
    val elapsedSeconds: Int,
    val completedTasks: Int,
    val totalTasks: Int,
    val completedAtMillis: Long = System.currentTimeMillis()
)
