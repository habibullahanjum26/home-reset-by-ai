package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface HomeResetDao {

    @Query("SELECT * FROM chapter_progress ORDER BY chapterId ASC")
    fun observeChapterProgress(): Flow<List<ChapterProgressEntity>>

    @Query("SELECT * FROM chapter_progress WHERE chapterId = :chapterId LIMIT 1")
    suspend fun getChapterProgress(chapterId: Int): ChapterProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertChapterProgress(progress: ChapterProgressEntity)

    @Query("DELETE FROM chapter_progress")
    suspend fun clearChapterProgress()

    @Query("SELECT * FROM active_session WHERE id = 1 LIMIT 1")
    fun observeActiveSession(): Flow<ActiveSessionEntity?>

    @Query("SELECT * FROM active_session WHERE id = 1 LIMIT 1")
    suspend fun getActiveSessionOnce(): ActiveSessionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertActiveSession(session: ActiveSessionEntity)

    @Query("DELETE FROM active_session")
    suspend fun clearActiveSession()

    @Query("SELECT * FROM saved_plans ORDER BY savedAtMillis DESC")
    fun observeSavedPlans(): Flow<List<SavedPlanEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavedPlan(plan: SavedPlanEntity): Long

    @Query("DELETE FROM saved_plans WHERE id = :id")
    suspend fun deleteSavedPlan(id: Long)

    @Query("DELETE FROM saved_plans")
    suspend fun clearSavedPlans()

    @Query("SELECT * FROM session_history ORDER BY completedAtMillis DESC")
    fun observeSessionHistory(): Flow<List<SessionHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSessionHistory(history: SessionHistoryEntity): Long

    @Query("DELETE FROM session_history WHERE id = :id")
    suspend fun deleteSessionHistory(id: Long)

    @Query("DELETE FROM session_history")
    suspend fun clearSessionHistory()
}
