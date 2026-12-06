package com.example.viewmodel

import android.content.Context
import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.content.BookCatalog
import com.example.data.content.TaskCatalog
import com.example.data.local.ChapterProgressEntity
import com.example.data.local.HomeResetDatabase
import com.example.data.local.HomeResetRepository
import com.example.data.local.SavedPlanEntity
import com.example.data.local.SessionHistoryEntity
import com.example.data.local.UserPreferences
import com.example.data.local.UserPreferencesRepository
import com.example.domain.ResetSessionPlanner
import com.example.model.ActiveResetSession
import com.example.model.EnergyLevel
import com.example.model.HomeResetTab
import com.example.model.QuickResetPreset
import com.example.model.ReadingTextSize
import com.example.model.ResetGoal
import com.example.model.ResetRequest
import com.example.model.RoomType
import com.example.model.SessionCompletionSummary
import com.example.model.SessionTaskItem
import com.example.model.SessionTaskStatus
import com.example.model.SpaceCondition
import com.example.model.ThemeMode
import com.example.ui.components.AppImageCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

data class AppStartupState(
    val isReady: Boolean = false,
    val progress: Float = 0.15f,
    val statusLabel: String = "Opening your quiet space..."
)

class HomeResetViewModel(
    private val appContext: Context
) : ViewModel() {

    @Volatile
    private var preferencesRepo: UserPreferencesRepository? = null

    @Volatile
    private var repository: HomeResetRepository? = null

    private val repoLock = Any()

    private val _startupState = MutableStateFlow(AppStartupState())
    val startupState: StateFlow<AppStartupState> = _startupState.asStateFlow()

    private val _preferences = MutableStateFlow(UserPreferences())
    val preferences: StateFlow<UserPreferences> = _preferences.asStateFlow()

    private val _chapterProgress = MutableStateFlow<Map<Int, ChapterProgressEntity>>(emptyMap())
    val chapterProgress: StateFlow<Map<Int, ChapterProgressEntity>> = _chapterProgress.asStateFlow()

    private val _savedPlans = MutableStateFlow<List<SavedPlanEntity>>(emptyList())
    val savedPlans: StateFlow<List<SavedPlanEntity>> = _savedPlans.asStateFlow()

    private val _sessionHistory = MutableStateFlow<List<SessionHistoryEntity>>(emptyList())
    val sessionHistory: StateFlow<List<SessionHistoryEntity>> = _sessionHistory.asStateFlow()

    private val _currentTab = MutableStateFlow(HomeResetTab.HOME)
    val currentTab: StateFlow<HomeResetTab> = _currentTab.asStateFlow()

    private val _activeChapterId = MutableStateFlow(1)
    val activeChapterId: StateFlow<Int> = _activeChapterId.asStateFlow()

    private val _studioRequest = MutableStateFlow(ResetRequest())
    val studioRequest: StateFlow<ResetRequest> = _studioRequest.asStateFlow()

    private val _activeSession = MutableStateFlow<ActiveResetSession?>(null)
    val activeSession: StateFlow<ActiveResetSession?> = _activeSession.asStateFlow()

    private val _showConfigurator = MutableStateFlow(true)
    val showConfigurator: StateFlow<Boolean> = _showConfigurator.asStateFlow()

    private val _completionSummary = MutableStateFlow<SessionCompletionSummary?>(null)
    val completionSummary: StateFlow<SessionCompletionSummary?> = _completionSummary.asStateFlow()

    private val _studioNotice = MutableStateFlow<String?>(null)
    val studioNotice: StateFlow<String?> = _studioNotice.asStateFlow()

    private val _hapticPulse = MutableStateFlow(0)
    val hapticPulse: StateFlow<Int> = _hapticPulse.asStateFlow()

    private val _customRoomError = MutableStateFlow<String?>(null)
    val customRoomError: StateFlow<String?> = _customRoomError.asStateFlow()

    private var timerJob: Job? = null

    init {
        startLightweightBoot()
    }

    /**
     * Two-stage low-RAM startup:
     * Stage 1 (Behind Splash): Read ONLY tiny DataStore preferences (~100 bytes), then open Home immediately.
     * Stage 2 (After Home is visible): Lazily open Room DB and hydrate tables incrementally with short
     * breathers so low-end CPUs and storage never stall. TaskCatalog and images stay strictly lazy on demand.
     */
    private fun startLightweightBoot() {
        viewModelScope.launch {
            val startElapsedMs = SystemClock.elapsedRealtime()
            val isLowRam = AppImageCache.isLowRamDevice(appContext)

            _startupState.value = AppStartupState(
                isReady = false,
                progress = 0.45f,
                statusLabel = "Opening Home Reset..."
            )

            // Stage 1: Lightweight preferences only (no SQLite, no TaskCatalog, no eager bitmap decoding)
            val prefsRepo = withContext(Dispatchers.IO) {
                UserPreferencesRepository(appContext).also { preferencesRepo = it }
            }
            val initialPrefs = withContext(Dispatchers.IO) {
                prefsRepo.preferences.first()
            }

            _preferences.value = initialPrefs
            _activeChapterId.value = initialPrefs.lastChapterId
            _studioRequest.value = ResetRequest(
                room = initialPrefs.preferredRoom,
                availableMinutes = 10,
                energyLevel = EnergyLevel.MODERATE,
                spaceCondition = SpaceCondition.MODERATE_MESS,
                primaryGoal = ResetGoal.QUICK_TIDY
            )

            // Observe preferences changes in background
            viewModelScope.launch {
                prefsRepo.preferences.collect { _preferences.value = it }
            }

            // Show Home immediately on low-RAM / reduced-motion devices; tiny smooth beat on faster phones
            val minSplashMs = if (isLowRam || initialPrefs.reducedMotion) 0L else 180L
            val elapsed = SystemClock.elapsedRealtime() - startElapsedMs
            if (elapsed < minSplashMs) {
                delay(minSplashMs - elapsed)
            }

            _startupState.value = AppStartupState(
                isReady = true,
                progress = 1.0f,
                statusLabel = "Ready"
            )

            // Stage 2: Deferred, staggered Room hydration AFTER first Home frame settles
            hydrateDatabaseIncrementally()
        }
    }

    private fun hydrateDatabaseIncrementally() {
        viewModelScope.launch(Dispatchers.IO) {
            // Give the UI thread breathing room to draw the first Home frames smoothly
            delay(100L)
            val repo = ensureRepository()

            // Chunk 1: Lightweight chapter progress & active session recovery (used on Home)
            val chapters = repo.chapterProgressMap.first()
            _chapterProgress.value = chapters
            val restoredSession = repo.getActiveSessionOnce()
            if (restoredSession != null && _activeSession.value == null) {
                _activeSession.value = restoredSession
                _studioRequest.value = restoredSession.request
                _showConfigurator.value = false
            }

            // Brief pause so budget flash storage & CPU stay responsive while user scrolls Home
            delay(120L)

            // Chunk 2: Saved plans & history
            val plans = repo.savedPlans.first()
            _savedPlans.value = plans
            val history = repo.sessionHistory.first()
            _sessionHistory.value = history

            // Attach reactive Room observers only after staggered snapshots are loaded
            startRoomObservers(repo)
        }
    }

    private fun ensurePreferencesRepo(): UserPreferencesRepository {
        preferencesRepo?.let { return it }
        return synchronized(repoLock) {
            preferencesRepo ?: UserPreferencesRepository(appContext).also { preferencesRepo = it }
        }
    }

    private fun ensureRepository(): HomeResetRepository {
        repository?.let { return it }
        return synchronized(repoLock) {
            repository ?: run {
                val prefsRepo = preferencesRepo ?: UserPreferencesRepository(appContext).also {
                    preferencesRepo = it
                }
                val db = HomeResetDatabase.getInstance(appContext)
                HomeResetRepository(
                    dao = db.homeResetDao(),
                    preferencesRepository = prefsRepo
                ).also { repository = it }
            }
        }
    }

    private fun startRoomObservers(repo: HomeResetRepository) {
        viewModelScope.launch {
            repo.chapterProgressMap.collect { _chapterProgress.value = it }
        }
        viewModelScope.launch {
            repo.savedPlans.collect { _savedPlans.value = it }
        }
        viewModelScope.launch {
            repo.sessionHistory.collect { _sessionHistory.value = it }
        }
    }

    // ---------- Navigation ----------

    fun selectTab(tab: HomeResetTab) {
        _currentTab.value = tab
    }

    fun navigateToChapter(chapterId: Int) {
        val safeId = chapterId.coerceIn(1, BookCatalog.TOTAL_CHAPTERS)
        _activeChapterId.value = safeId
        _currentTab.value = HomeResetTab.CHAPTERS
        viewModelScope.launch(Dispatchers.IO) {
            ensurePreferencesRepo().setLastChapterId(safeId)
        }
    }

    fun onChapterVisible(chapterId: Int) {
        val safeId = chapterId.coerceIn(1, BookCatalog.TOTAL_CHAPTERS)
        if (_activeChapterId.value != safeId) {
            _activeChapterId.value = safeId
        }
        viewModelScope.launch(Dispatchers.IO) {
            ensurePreferencesRepo().setLastChapterId(safeId)
        }
    }

    fun openQuickResetFromHome() {
        val preferredRoom = preferences.value.preferredRoom
        _studioRequest.value = ResetRequest(
            room = preferredRoom,
            customRoomName = "",
            availableMinutes = 10,
            energyLevel = EnergyLevel.MODERATE,
            spaceCondition = SpaceCondition.MODERATE_MESS,
            primaryGoal = ResetGoal.QUICK_TIDY,
            variantIndex = 0
        )
        _customRoomError.value = null
        _completionSummary.value = null
        _showConfigurator.value = true
        _currentTab.value = HomeResetTab.STUDIO
    }

    fun resumeActiveResetFromHome() {
        _completionSummary.value = null
        _showConfigurator.value = _activeSession.value == null
        _currentTab.value = HomeResetTab.STUDIO
    }

    fun openStudioWithPreset(preset: QuickResetPreset) {
        _studioRequest.value = ResetRequest(
            room = preset.room,
            customRoomName = "",
            availableMinutes = preset.durationMinutes,
            energyLevel = preset.energy,
            spaceCondition = preset.condition,
            primaryGoal = preset.goal,
            variantIndex = 0
        )
        _customRoomError.value = null
        _completionSummary.value = null
        _showConfigurator.value = true
        _currentTab.value = HomeResetTab.STUDIO
    }

    fun openStudioFromFinalChapter() {
        val preferredRoom = preferences.value.preferredRoom
        _studioRequest.value = ResetRequest(
            room = preferredRoom,
            availableMinutes = 10,
            energyLevel = EnergyLevel.MODERATE,
            spaceCondition = SpaceCondition.MODERATE_MESS,
            primaryGoal = ResetGoal.GENERAL_RESET
        )
        _completionSummary.value = null
        _showConfigurator.value = _activeSession.value == null
        _currentTab.value = HomeResetTab.STUDIO
    }

    // ---------- Reading & Preferences ----------

    fun saveChapterScroll(chapterId: Int, scrollIndex: Int, scrollOffset: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            ensureRepository().updateChapterScroll(chapterId, scrollIndex, scrollOffset)
        }
    }

    fun toggleBookmark(chapterId: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            ensureRepository().toggleChapterBookmark(chapterId)
        }
    }

    fun toggleChapterCompleted(chapterId: Int) {
        val currentlyCompleted = chapterProgress.value[chapterId]?.isCompleted == true
        viewModelScope.launch(Dispatchers.IO) {
            ensureRepository().setChapterCompleted(chapterId, !currentlyCompleted)
        }
    }

    fun cycleThemeMode() {
        val next = preferences.value.themeMode.next()
        setThemeMode(next)
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch(Dispatchers.IO) {
            ensurePreferencesRepo().setThemeMode(mode)
        }
    }

    fun setReadingTextSize(size: ReadingTextSize) {
        viewModelScope.launch(Dispatchers.IO) {
            ensurePreferencesRepo().setReadingTextSize(size)
        }
    }

    fun setReducedMotion(enabled: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            ensurePreferencesRepo().setReducedMotion(enabled)
        }
    }

    // ---------- Reset Studio Configuration ----------

    fun updateRoom(room: RoomType) {
        _customRoomError.value = null
        _studioRequest.value = _studioRequest.value.copy(room = room, variantIndex = 0)
        if (room != RoomType.CUSTOM_SPACE) {
            viewModelScope.launch(Dispatchers.IO) {
                ensurePreferencesRepo().setPreferredRoom(room)
            }
        }
    }

    fun updateCustomRoomName(name: String) {
        _customRoomError.value = null
        _studioRequest.value = _studioRequest.value.copy(customRoomName = name.take(40))
    }

    fun updateAvailableMinutes(minutes: Int) {
        _studioRequest.value = _studioRequest.value.copy(availableMinutes = minutes, variantIndex = 0)
    }

    fun updateEnergyLevel(energy: EnergyLevel) {
        _studioRequest.value = _studioRequest.value.copy(energyLevel = energy, variantIndex = 0)
    }

    fun updateSpaceCondition(condition: SpaceCondition) {
        _studioRequest.value = _studioRequest.value.copy(spaceCondition = condition, variantIndex = 0)
    }

    fun updatePrimaryGoal(goal: ResetGoal) {
        _studioRequest.value = _studioRequest.value.copy(primaryGoal = goal, variantIndex = 0)
    }

    fun showStudioSetup() {
        pauseTimer()
        _completionSummary.value = null
        _showConfigurator.value = true
    }

    fun returnToActiveSession() {
        if (_activeSession.value != null) {
            _completionSummary.value = null
            _showConfigurator.value = false
        }
    }

    fun generateSession() {
        val req = _studioRequest.value
        if (req.room == RoomType.CUSTOM_SPACE && req.customRoomName.isBlank()) {
            _customRoomError.value = "Name your space (for example: Entryway, Balcony, or Pantry)."
            return
        }
        _customRoomError.value = null
        stopTimerJob()
        viewModelScope.launch {
            val generated = withContext(Dispatchers.Default) {
                ResetSessionPlanner.generateSession(req)
            }
            _completionSummary.value = null
            _activeSession.value = generated
            _showConfigurator.value = false
            persistSession(generated)
        }
    }

    fun regenerateSession() {
        val current = _activeSession.value ?: return
        stopTimerJob()
        val nextRequest = current.request.copy(variantIndex = current.request.variantIndex + 1)
        _studioRequest.value = nextRequest
        viewModelScope.launch {
            val regenerated = withContext(Dispatchers.Default) {
                ResetSessionPlanner.generateSession(nextRequest)
            }
            _activeSession.value = regenerated
            persistSession(regenerated)
            _studioNotice.value = "Generated a fresh sequence within ${nextRequest.availableMinutes} min."
        }
    }

    // ---------- Active Session Interactions ----------

    fun toggleTaskCompletion(taskId: String) {
        val session = _activeSession.value ?: return
        var becameCompleted = false
        val updatedTasks = session.tasks.map { item ->
            if (item.task.id == taskId) {
                val nextStatus = if (item.status == SessionTaskStatus.COMPLETED) {
                    SessionTaskStatus.PENDING
                } else {
                    becameCompleted = true
                    SessionTaskStatus.COMPLETED
                }
                item.copy(status = nextStatus)
            } else {
                item
            }
        }
        val updated = session.copy(tasks = updatedTasks)
        _activeSession.value = updated
        persistSession(updated)
        if (becameCompleted) {
            triggerHapticPulse()
        }
    }

    fun skipTask(taskId: String) {
        val session = _activeSession.value ?: return
        val updatedTasks = session.tasks.map { item ->
            if (item.task.id == taskId) {
                val nextStatus = if (item.status == SessionTaskStatus.SKIPPED) {
                    SessionTaskStatus.PENDING
                } else {
                    SessionTaskStatus.SKIPPED
                }
                item.copy(status = nextStatus)
            } else {
                item
            }
        }
        val activeMinutes = updatedTasks
            .filter { it.status != SessionTaskStatus.SKIPPED }
            .sumOf { it.task.durationMinutes }
        val syncedRemaining = if (!session.timerRunning && session.elapsedSeconds == 0) {
            activeMinutes.coerceAtLeast(1) * 60
        } else {
            session.timerRemainingSeconds
        }
        val updated = session.copy(
            tasks = updatedTasks,
            totalEstimatedMinutes = activeMinutes,
            timerRemainingSeconds = syncedRemaining
        )
        _activeSession.value = updated
        persistSession(updated)
    }

    fun replaceTask(taskId: String) {
        val session = _activeSession.value ?: return
        val replacement = ResetSessionPlanner.findReplacementTask(session, taskId)
        if (replacement == null) {
            _studioNotice.value = "No other task fits this slot's budget or dependencies — feel free to skip it."
            return
        }
        val updatedTasks = session.tasks.map { item ->
            if (item.task.id == taskId) {
                SessionTaskItem(task = replacement, status = SessionTaskStatus.PENDING)
            } else {
                item
            }
        }
        val activeMinutes = updatedTasks
            .filter { it.status != SessionTaskStatus.SKIPPED }
            .sumOf { it.task.durationMinutes }
        val syncedRemaining = if (!session.timerRunning && session.elapsedSeconds == 0) {
            activeMinutes.coerceAtLeast(1) * 60
        } else {
            session.timerRemainingSeconds
        }
        val updated = session.copy(
            tasks = updatedTasks,
            totalEstimatedMinutes = activeMinutes,
            timerRemainingSeconds = syncedRemaining
        )
        _activeSession.value = updated
        persistSession(updated)
        _studioNotice.value = "Swapped in: ${replacement.title}."
    }

    // ---------- Countdown Timer ----------

    fun toggleTimerEnabled(enabled: Boolean) {
        val session = _activeSession.value ?: return
        if (!enabled) stopTimerJob()
        val updated = session.copy(
            timerEnabled = enabled,
            timerRunning = if (!enabled) false else session.timerRunning
        )
        _activeSession.value = updated
        persistSession(updated)
    }

    fun startOrResumeTimer() {
        val session = _activeSession.value ?: return
        if (!session.timerEnabled) return
        val resetRemaining = if (session.timerRemainingSeconds <= 0) {
            (session.totalEstimatedMinutes.coerceAtLeast(1)) * 60
        } else {
            session.timerRemainingSeconds
        }
        val started = session.copy(
            timerRemainingSeconds = resetRemaining,
            timerRunning = true,
            timerExpired = false
        )
        _activeSession.value = started
        persistSession(started)
        launchTimerLoop()
    }

    fun pauseTimer() {
        stopTimerJob()
        val session = _activeSession.value ?: return
        if (session.timerRunning) {
            val paused = session.copy(timerRunning = false)
            _activeSession.value = paused
            persistSession(paused)
        }
    }

    fun resetTimer() {
        stopTimerJob()
        val session = _activeSession.value ?: return
        val minutes = session.totalEstimatedMinutes.coerceAtLeast(1)
        val reset = session.copy(
            timerRemainingSeconds = minutes * 60,
            timerRunning = false,
            timerExpired = false
        )
        _activeSession.value = reset
        persistSession(reset)
    }

    private fun launchTimerLoop() {
        stopTimerJob()
        timerJob = viewModelScope.launch {
            var tickCounter = 0
            while (true) {
                delay(1_000L)
                val current = _activeSession.value
                if (current == null || !current.timerRunning) {
                    break
                }
                val nextRemaining = (current.timerRemainingSeconds - 1).coerceAtLeast(0)
                val nextElapsed = current.elapsedSeconds + 1
                val expired = nextRemaining == 0
                val updated = current.copy(
                    elapsedSeconds = nextElapsed,
                    timerRemainingSeconds = nextRemaining,
                    timerRunning = !expired,
                    timerExpired = expired
                )
                _activeSession.value = updated
                tickCounter++
                if (expired) {
                    triggerHapticPulse()
                    persistSession(updated)
                    break
                } else if (tickCounter % 5 == 0) {
                    persistSession(updated)
                }
            }
        }
    }

    private fun stopTimerJob() {
        timerJob?.cancel()
        timerJob = null
    }

    fun persistTimerSnapshotIfRunning() {
        val session = _activeSession.value ?: return
        if (session.timerRunning || session.elapsedSeconds > 0) {
            persistSession(session)
        }
    }

    // ---------- Save, Finish, Reuse & Delete ----------

    fun saveCurrentSessionAsPlan() {
        val session = _activeSession.value ?: return
        val activeTasks = session.tasks
            .filter { it.status != SessionTaskStatus.SKIPPED }
            .ifEmpty { session.tasks }
        val taskIds = activeTasks.map { it.task.id }
        val csv = taskIds.joinToString(",")
        val alreadyExists = savedPlans.value.any { it.title == session.title && it.taskIdsCsv == csv }
        if (alreadyExists) {
            _studioNotice.value = "This plan is already saved in My Progress."
            return
        }
        viewModelScope.launch(Dispatchers.IO) {
            ensureRepository().savePlan(
                title = session.title,
                request = session.request,
                taskIds = taskIds,
                totalEstimatedMinutes = activeTasks.sumOf { it.task.durationMinutes }.coerceAtLeast(1)
            )
            _studioNotice.value = "Saved \"${session.title}\" to My Progress."
        }
    }

    fun saveCompletedSummaryAsPlan() {
        val summary = _completionSummary.value ?: return
        val csv = summary.allTaskIds.joinToString(",")
        val alreadyExists = savedPlans.value.any { it.title == summary.title && it.taskIdsCsv == csv }
        if (alreadyExists) {
            _studioNotice.value = "This plan is already saved in My Progress."
            return
        }
        viewModelScope.launch(Dispatchers.IO) {
            ensureRepository().savePlan(
                title = summary.title,
                request = summary.request,
                taskIds = summary.allTaskIds,
                totalEstimatedMinutes = summary.plannedMinutes.coerceAtLeast(1)
            )
            _studioNotice.value = "Saved \"${summary.title}\" for future reuse."
        }
    }

    fun finishActiveSession() {
        stopTimerJob()
        val session = _activeSession.value ?: return
        val completed = session.tasks.filter { it.status == SessionTaskStatus.COMPLETED }.map { it.task }
        val skipped = session.tasks.filter { it.status == SessionTaskStatus.SKIPPED }.map { it.task }
        val remaining = session.tasks.filter { it.status == SessionTaskStatus.PENDING }.map { it.task }

        val wallElapsedSeconds = ((System.currentTimeMillis() - session.startedAtMillis) / 1000L)
            .toInt()
            .coerceIn(0, 7200)
        val recordedElapsed = if (session.elapsedSeconds > 0) session.elapsedSeconds else wallElapsedSeconds

        val summary = SessionCompletionSummary(
            title = session.title,
            roomLabel = session.request.displayRoomName,
            goalLabel = session.request.primaryGoal.label,
            completedTasks = completed,
            skippedTasks = skipped,
            remainingTasks = remaining,
            elapsedSeconds = recordedElapsed,
            plannedMinutes = session.totalEstimatedMinutes.coerceAtLeast(1),
            request = session.request,
            allTaskIds = session.tasks.map { it.task.id }
        )

        _completionSummary.value = summary
        _activeSession.value = null
        _showConfigurator.value = false
        triggerHapticPulse()

        val activeTotalTasks = session.activeTaskCount.coerceAtLeast(completed.size)
        viewModelScope.launch(Dispatchers.IO) {
            val repo = ensureRepository()
            repo.persistActiveSession(null)
            repo.recordSessionHistory(
                title = summary.title,
                roomLabel = summary.roomLabel,
                goalLabel = summary.goalLabel,
                plannedMinutes = summary.plannedMinutes,
                elapsedSeconds = summary.elapsedSeconds,
                completedTasks = completed.size,
                totalTasks = activeTotalTasks
            )
        }
    }

    fun discardActiveSession() {
        stopTimerJob()
        _activeSession.value = null
        _showConfigurator.value = true
        viewModelScope.launch(Dispatchers.IO) {
            ensureRepository().persistActiveSession(null)
        }
    }

    fun dismissSummaryAndConfigure() {
        _completionSummary.value = null
        _showConfigurator.value = true
    }

    fun launchSavedPlan(plan: SavedPlanEntity) {
        stopTimerJob()
        val taskIds = plan.taskIdsCsv.split(",").filter { it.isNotBlank() }
        val tasks = taskIds.mapNotNull { TaskCatalog.byId(it) }
        val req = ResetRequest(
            room = RoomType.fromName(plan.roomType),
            customRoomName = plan.customRoomName,
            availableMinutes = plan.availableMinutes,
            energyLevel = EnergyLevel.fromName(plan.energyLevel),
            spaceCondition = SpaceCondition.fromName(plan.spaceCondition),
            primaryGoal = ResetGoal.fromName(plan.primaryGoal)
        )
        val session = if (tasks.isNotEmpty()) {
            val totalMins = tasks.sumOf { it.durationMinutes }
            ActiveResetSession(
                sessionId = UUID.randomUUID().toString(),
                title = plan.title,
                request = req,
                tasks = tasks.map { SessionTaskItem(it, SessionTaskStatus.PENDING) },
                totalEstimatedMinutes = totalMins,
                timerRemainingSeconds = totalMins.coerceAtLeast(1) * 60
            )
        } else {
            ResetSessionPlanner.generateSession(req)
        }

        _studioRequest.value = req
        _completionSummary.value = null
        _activeSession.value = session
        _showConfigurator.value = false
        _currentTab.value = HomeResetTab.STUDIO
        persistSession(session)
    }

    fun deleteSavedPlan(planId: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            ensureRepository().deleteSavedPlan(planId)
            _studioNotice.value = "Saved plan removed."
        }
    }

    fun deleteHistoryItem(historyId: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            ensureRepository().deleteSessionHistory(historyId)
        }
    }

    fun clearAllLocalData() {
        stopTimerJob()
        _activeSession.value = null
        _completionSummary.value = null
        _showConfigurator.value = true
        _activeChapterId.value = 1
        viewModelScope.launch(Dispatchers.IO) {
            ensureRepository().clearAllUserData()
            _studioNotice.value = "All local progress and saved plans cleared."
        }
    }

    fun consumeNotice() {
        _studioNotice.value = null
    }

    private fun persistSession(session: ActiveResetSession) {
        viewModelScope.launch(Dispatchers.IO) {
            ensureRepository().persistActiveSession(session)
        }
    }

    private fun triggerHapticPulse() {
        _hapticPulse.value = _hapticPulse.value + 1
    }

    override fun onCleared() {
        super.onCleared()
        stopTimerJob()
    }

    class Factory(private val appContext: Context) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return HomeResetViewModel(appContext.applicationContext) as T
        }
    }
}
