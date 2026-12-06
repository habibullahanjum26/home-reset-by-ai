package com.example.data.local

import com.example.data.content.TaskCatalog
import com.example.model.ActiveResetSession
import com.example.model.EnergyLevel
import com.example.model.ResetGoal
import com.example.model.ResetRequest
import com.example.model.RoomType
import com.example.model.SessionTaskItem
import com.example.model.SessionTaskStatus
import com.example.model.SpaceCondition
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class HomeResetRepository(
    private val dao: HomeResetDao,
    val preferencesRepository: UserPreferencesRepository
) {
    val chapterProgressMap: Flow<Map<Int, ChapterProgressEntity>> =
        dao.observeChapterProgress().map { list -> list.associateBy { it.chapterId } }

    val savedPlans: Flow<List<SavedPlanEntity>> = dao.observeSavedPlans()

    val sessionHistory: Flow<List<SessionHistoryEntity>> = dao.observeSessionHistory()

    val activeSession: Flow<ActiveResetSession?> = dao.observeActiveSession().map { entity ->
        entity?.toDomain()
    }

    suspend fun getActiveSessionOnce(): ActiveResetSession? =
        dao.getActiveSessionOnce()?.toDomain()

    suspend fun updateChapterScroll(chapterId: Int, scrollIndex: Int, scrollOffset: Int) {
        val current = dao.getChapterProgress(chapterId)
        val updated = (current ?: ChapterProgressEntity(chapterId = chapterId)).copy(
            scrollIndex = scrollIndex,
            scrollOffset = scrollOffset,
            lastReadAtMillis = System.currentTimeMillis()
        )
        dao.upsertChapterProgress(updated)
    }

    suspend fun toggleChapterBookmark(chapterId: Int) {
        val current = dao.getChapterProgress(chapterId)
        val updated = (current ?: ChapterProgressEntity(chapterId = chapterId)).copy(
            isBookmarked = !(current?.isBookmarked ?: false),
            lastReadAtMillis = System.currentTimeMillis()
        )
        dao.upsertChapterProgress(updated)
    }

    suspend fun setChapterCompleted(chapterId: Int, completed: Boolean) {
        val current = dao.getChapterProgress(chapterId)
        val updated = (current ?: ChapterProgressEntity(chapterId = chapterId)).copy(
            isCompleted = completed,
            lastReadAtMillis = System.currentTimeMillis()
        )
        dao.upsertChapterProgress(updated)
    }

    suspend fun persistActiveSession(session: ActiveResetSession?) {
        if (session == null) {
            dao.clearActiveSession()
        } else {
            dao.upsertActiveSession(session.toEntity())
        }
    }

    suspend fun savePlan(
        title: String,
        request: ResetRequest,
        taskIds: List<String>,
        totalEstimatedMinutes: Int
    ): Long {
        return dao.insertSavedPlan(
            SavedPlanEntity(
                title = title,
                roomType = request.room.name,
                customRoomName = request.customRoomName,
                availableMinutes = request.availableMinutes,
                energyLevel = request.energyLevel.name,
                spaceCondition = request.spaceCondition.name,
                primaryGoal = request.primaryGoal.name,
                taskIdsCsv = taskIds.joinToString(","),
                totalEstimatedMinutes = totalEstimatedMinutes,
                savedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteSavedPlan(id: Long) = dao.deleteSavedPlan(id)

    suspend fun recordSessionHistory(
        title: String,
        roomLabel: String,
        goalLabel: String,
        plannedMinutes: Int,
        elapsedSeconds: Int,
        completedTasks: Int,
        totalTasks: Int
    ) {
        dao.insertSessionHistory(
            SessionHistoryEntity(
                title = title,
                roomLabel = roomLabel,
                goalLabel = goalLabel,
                plannedMinutes = plannedMinutes,
                elapsedSeconds = elapsedSeconds,
                completedTasks = completedTasks,
                totalTasks = totalTasks,
                completedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteSessionHistory(id: Long) = dao.deleteSessionHistory(id)

    suspend fun clearAllUserData() {
        dao.clearChapterProgress()
        dao.clearActiveSession()
        dao.clearSavedPlans()
        dao.clearSessionHistory()
        preferencesRepository.clearReadingPosition()
    }

    private fun ActiveResetSession.toEntity(): ActiveSessionEntity {
        return ActiveSessionEntity(
            id = 1,
            sessionId = sessionId,
            title = title,
            roomType = request.room.name,
            customRoomName = request.customRoomName,
            availableMinutes = request.availableMinutes,
            energyLevel = request.energyLevel.name,
            spaceCondition = request.spaceCondition.name,
            primaryGoal = request.primaryGoal.name,
            variantIndex = request.variantIndex,
            taskIdsCsv = tasks.joinToString(",") { it.task.id },
            taskStatusesCsv = tasks.joinToString(",") { it.status.name },
            totalEstimatedMinutes = totalEstimatedMinutes,
            elapsedSeconds = elapsedSeconds,
            timerRemainingSeconds = timerRemainingSeconds,
            timerEnabled = timerEnabled,
            timerExpired = timerExpired,
            startedAtMillis = startedAtMillis
        )
    }

    private fun ActiveSessionEntity.toDomain(): ActiveResetSession? {
        val ids = taskIdsCsv.split(",").filter { it.isNotBlank() }
        val statuses = taskStatusesCsv.split(",")
        val items = ids.mapIndexedNotNull { index, id ->
            val task = TaskCatalog.byId(id) ?: return@mapIndexedNotNull null
            val status = statuses.getOrNull(index)
                ?.let { runCatching { SessionTaskStatus.valueOf(it) }.getOrNull() }
                ?: SessionTaskStatus.PENDING
            SessionTaskItem(task = task, status = status)
        }
        if (items.isEmpty()) return null
        return ActiveResetSession(
            sessionId = sessionId,
            title = title,
            request = ResetRequest(
                room = RoomType.fromName(roomType),
                customRoomName = customRoomName,
                availableMinutes = availableMinutes,
                energyLevel = EnergyLevel.fromName(energyLevel),
                spaceCondition = SpaceCondition.fromName(spaceCondition),
                primaryGoal = ResetGoal.fromName(primaryGoal),
                variantIndex = variantIndex
            ),
            tasks = items,
            totalEstimatedMinutes = totalEstimatedMinutes,
            elapsedSeconds = elapsedSeconds,
            timerRemainingSeconds = timerRemainingSeconds,
            timerEnabled = timerEnabled,
            timerRunning = false, // Resume calmly paused after app restart
            timerExpired = timerExpired,
            startedAtMillis = startedAtMillis
        )
    }
}
