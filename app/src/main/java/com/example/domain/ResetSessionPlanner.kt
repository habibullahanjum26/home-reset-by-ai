package com.example.domain

import com.example.data.content.TaskCatalog
import com.example.model.ActiveResetSession
import com.example.model.CleaningTask
import com.example.model.EnergyLevel
import com.example.model.ResetGoal
import com.example.model.ResetRequest
import com.example.model.SessionTaskItem
import com.example.model.SessionTaskStatus
import com.example.model.SpaceCondition
import com.example.model.TaskCategory
import java.util.UUID
import kotlin.math.abs

/**
 * Deterministic, offline personalized cleaning session generator.
 * Guarantees:
 * - Total estimated duration NEVER exceeds request.availableMinutes.
 * - Zero duplicate tasks.
 * - Respects task dependencies in topological execution order.
 * - Respects user energy ceiling and evaluates room, goal, condition, and priority.
 * - Returns a shorter valid session rather than inventing placeholder tasks.
 */
object ResetSessionPlanner {

    private val categorySequenceOrder: Map<TaskCategory, Int> = mapOf(
        TaskCategory.TRASH_AND_CLEAR to 1,
        TaskCategory.DISHES_AND_FOOD to 2,
        TaskCategory.TEXTILES to 3,
        TaskCategory.SURFACE_TIDY to 4,
        TaskCategory.DECLUTTER to 5,
        TaskCategory.ORGANIZATION to 6,
        TaskCategory.SANITATION to 7,
        TaskCategory.FLOOR_AND_AIR to 8
    )

    fun generateSession(
        request: ResetRequest,
        catalog: List<CleaningTask> = TaskCatalog.allTasks
    ): ActiveResetSession {
        val roomTasks = catalog.filter { request.room in it.applicableRooms }
        val byId = catalog.associateBy { it.id }

        // Enforce energy ceiling strictly; only widen if zero tasks exist at or below ceiling
        val energyEligible = roomTasks.filter { it.effortLevel.levelRank <= request.energyLevel.levelRank }
        val pool = if (energyEligible.isNotEmpty()) energyEligible else roomTasks

        val scored = pool.sortedWith(
            compareByDescending<CleaningTask> { scoreTask(it, request) }
                .thenBy { it.durationMinutes }
                .thenBy { it.id }
        )

        val selectedIds = LinkedHashSet<String>()
        val selectedTasks = mutableListOf<CleaningTask>()
        var usedMinutes = 0
        val budget = request.availableMinutes.coerceAtLeast(1)

        for (candidate in scored) {
            if (candidate.id in selectedIds) continue
            val bundle = resolveDependencyBundle(
                target = candidate,
                alreadySelected = selectedIds,
                byId = byId,
                maxEffortRank = if (energyEligible.isNotEmpty()) request.energyLevel.levelRank else EnergyLevel.HIGH.levelRank
            ) ?: continue

            val bundleMinutes = bundle.sumOf { it.durationMinutes }
            if (usedMinutes + bundleMinutes <= budget) {
                for (task in bundle) {
                    if (selectedIds.add(task.id)) {
                        selectedTasks.add(task)
                        usedMinutes += task.durationMinutes
                    }
                }
            }
        }

        val ordered = orderTasksTopologically(selectedTasks)
        val totalMinutes = ordered.sumOf { it.durationMinutes }

        return ActiveResetSession(
            sessionId = UUID.randomUUID().toString(),
            title = buildSessionTitle(request, totalMinutes),
            request = request,
            tasks = ordered.map { SessionTaskItem(task = it, status = SessionTaskStatus.PENDING) },
            totalEstimatedMinutes = totalMinutes,
            elapsedSeconds = 0,
            timerRemainingSeconds = (totalMinutes.coerceAtLeast(1)) * 60,
            timerEnabled = true,
            timerRunning = false,
            timerExpired = false
        )
    }

    /**
     * Deterministically finds the best eligible replacement task for [targetTaskId]
     * that is not already in the session, respects the energy ceiling, satisfies dependencies,
     * and keeps total active session duration <= request.availableMinutes.
     */
    fun findReplacementTask(
        session: ActiveResetSession,
        targetTaskId: String,
        catalog: List<CleaningTask> = TaskCatalog.allTasks
    ): CleaningTask? {
        val targetIndex = session.tasks.indexOfFirst { it.task.id == targetTaskId }
        if (targetIndex == -1) return null

        val existingIds = session.tasks.map { it.task.id }.toSet()
        // Prevent replacing a task that a later active task explicitly depends on
        val hasDependentAfter = session.tasks.drop(targetIndex + 1).any { item ->
            item.status != SessionTaskStatus.SKIPPED && targetTaskId in item.task.dependsOnIds
        }
        if (hasDependentAfter) return null

        val activeMinutesWithoutTarget = session.tasks
            .filterIndexed { index, item ->
                index != targetIndex && item.status != SessionTaskStatus.SKIPPED
            }
            .sumOf { it.task.durationMinutes }

        val maxAllowedDuration = (session.request.availableMinutes - activeMinutesWithoutTarget).coerceAtLeast(0)
        val priorIds = session.tasks.take(targetIndex)
            .filter { it.status != SessionTaskStatus.SKIPPED }
            .map { it.task.id }
            .toSet()

        val candidates = catalog.filter { task ->
            session.request.room in task.applicableRooms &&
                task.id !in existingIds &&
                task.durationMinutes <= maxAllowedDuration &&
                task.effortLevel.levelRank <= session.request.energyLevel.levelRank &&
                task.dependsOnIds.all { depId -> depId in priorIds }
        }

        return candidates.maxWithOrNull(
            compareBy<CleaningTask> { scoreTask(it, session.request) }
                .thenByDescending { it.priority }
                .thenBy { it.id }
        )
    }

    private fun resolveDependencyBundle(
        target: CleaningTask,
        alreadySelected: Set<String>,
        byId: Map<String, CleaningTask>,
        maxEffortRank: Int,
        visiting: MutableSet<String> = mutableSetOf()
    ): List<CleaningTask>? {
        if (target.id in alreadySelected) return emptyList()
        if (!visiting.add(target.id)) return null // Cycle safety guard
        if (target.effortLevel.levelRank > maxEffortRank) return null

        val result = mutableListOf<CleaningTask>()
        val localSeen = mutableSetOf<String>()
        for (depId in target.dependsOnIds) {
            if (depId in alreadySelected || depId in localSeen) continue
            val depTask = byId[depId] ?: return null
            val depBundle = resolveDependencyBundle(depTask, alreadySelected, byId, maxEffortRank, visiting)
                ?: return null
            for (t in depBundle) {
                if (localSeen.add(t.id)) result.add(t)
            }
        }
        if (localSeen.add(target.id)) {
            result.add(target)
        }
        visiting.remove(target.id)
        return result
    }

    private fun orderTasksTopologically(tasks: List<CleaningTask>): List<CleaningTask> {
        val byId = tasks.associateBy { it.id }
        val inDegree = mutableMapOf<String, Int>()
        val dependents = mutableMapOf<String, MutableList<String>>()

        for (task in tasks) {
            val validDeps = task.dependsOnIds.filter { it in byId }
            inDegree[task.id] = validDeps.size
            for (dep in validDeps) {
                dependents.getOrPut(dep) { mutableListOf() }.add(task.id)
            }
        }

        val ready = tasks.filter { (inDegree[it.id] ?: 0) == 0 }.toMutableList()
        val ordered = mutableListOf<CleaningTask>()

        val comparator = compareBy<CleaningTask>(
            { categorySequenceOrder[it.category] ?: 99 },
            { -it.priority },
            { it.durationMinutes },
            { it.id }
        )

        while (ready.isNotEmpty()) {
            ready.sortWith(comparator)
            val next = ready.removeAt(0)
            ordered.add(next)
            for (depId in dependents[next.id].orEmpty()) {
                val updated = (inDegree[depId] ?: 1) - 1
                inDegree[depId] = updated
                if (updated == 0) {
                    byId[depId]?.let { ready.add(it) }
                }
            }
        }

        // Append any remaining in the rare case of malformed cycle data
        if (ordered.size < tasks.size) {
            val included = ordered.map { it.id }.toSet()
            ordered.addAll(tasks.filter { it.id !in included })
        }
        return ordered
    }

    internal fun scoreTask(task: CleaningTask, request: ResetRequest): Int {
        var score = task.priority * 4

        // Goal alignment
        score += when (request.primaryGoal) {
            ResetGoal.QUICK_TIDY -> when (task.category) {
                TaskCategory.TRASH_AND_CLEAR -> 24
                TaskCategory.SURFACE_TIDY -> 22
                TaskCategory.TEXTILES -> 20
                TaskCategory.DISHES_AND_FOOD -> 18
                TaskCategory.FLOOR_AND_AIR -> 10
                TaskCategory.ORGANIZATION -> 8
                TaskCategory.SANITATION -> 6
                TaskCategory.DECLUTTER -> 2
            }
            ResetGoal.CLEANING -> when (task.category) {
                TaskCategory.SANITATION -> 26
                TaskCategory.FLOOR_AND_AIR -> 20
                TaskCategory.DISHES_AND_FOOD -> 18
                TaskCategory.SURFACE_TIDY -> 14
                TaskCategory.TRASH_AND_CLEAR -> 12
                TaskCategory.TEXTILES -> 10
                TaskCategory.ORGANIZATION -> 4
                TaskCategory.DECLUTTER -> 2
            }
            ResetGoal.DECLUTTERING -> when (task.category) {
                TaskCategory.DECLUTTER -> 28
                TaskCategory.ORGANIZATION -> 22
                TaskCategory.TRASH_AND_CLEAR -> 18
                TaskCategory.SURFACE_TIDY -> 14
                TaskCategory.TEXTILES -> 8
                TaskCategory.DISHES_AND_FOOD -> 6
                TaskCategory.SANITATION -> 2
                TaskCategory.FLOOR_AND_AIR -> 2
            }
            ResetGoal.GENERAL_RESET -> when (task.category) {
                TaskCategory.TRASH_AND_CLEAR -> 22
                TaskCategory.SURFACE_TIDY -> 20
                TaskCategory.DISHES_AND_FOOD -> 18
                TaskCategory.TEXTILES -> 18
                TaskCategory.SANITATION -> 16
                TaskCategory.ORGANIZATION -> 12
                TaskCategory.FLOOR_AND_AIR -> 12
                TaskCategory.DECLUTTER -> 10
            }
        }

        // Space condition adaptation
        score += when (request.spaceCondition) {
            SpaceCondition.HEAVY_CLUTTER -> when (task.category) {
                TaskCategory.TRASH_AND_CLEAR -> 18
                TaskCategory.SURFACE_TIDY -> 14
                TaskCategory.DECLUTTER -> 12
                TaskCategory.DISHES_AND_FOOD -> 12
                TaskCategory.TEXTILES -> 8
                else -> 0
            }
            SpaceCondition.MODERATE_MESS -> when (task.category) {
                TaskCategory.SURFACE_TIDY, TaskCategory.TRASH_AND_CLEAR, TaskCategory.DISHES_AND_FOOD -> 10
                TaskCategory.SANITATION, TaskCategory.TEXTILES -> 8
                else -> 4
            }
            SpaceCondition.LIGHT_CLUTTER -> when (task.category) {
                TaskCategory.SANITATION, TaskCategory.TEXTILES, TaskCategory.ORGANIZATION, TaskCategory.FLOOR_AND_AIR -> 12
                TaskCategory.SURFACE_TIDY -> 8
                else -> 4
            }
        }

        // Energy fit bonus (prefer closer match without exceeding ceiling)
        score += when {
            task.effortLevel == request.energyLevel -> 10
            task.effortLevel.levelRank < request.energyLevel.levelRank -> 5
            else -> -40
        }

        // Prefer compact steps for short 5-10 min sessions
        if (request.availableMinutes <= 10 && task.durationMinutes <= 3) {
            score += 8
        }

        // Deterministic regeneration rotation
        if (request.variantIndex > 0) {
            val hash = abs(task.id.hashCode() * 31 + request.variantIndex * 19) % 15
            score += hash
        }

        return score
    }

    fun buildSessionTitle(request: ResetRequest, estimatedMinutes: Int): String {
        val paceWord = when (request.energyLevel) {
            EnergyLevel.LOW -> "Gentle"
            EnergyLevel.MODERATE -> "Calm"
            EnergyLevel.HIGH -> "Focused"
        }
        val goalWord = when (request.primaryGoal) {
            ResetGoal.QUICK_TIDY -> "Tidy"
            ResetGoal.CLEANING -> "Refresh"
            ResetGoal.DECLUTTERING -> "Declutter"
            ResetGoal.GENERAL_RESET -> "Reset"
        }
        val minutes = if (estimatedMinutes > 0) estimatedMinutes else request.availableMinutes
        return "$paceWord $minutes-Min ${request.displayRoomName} $goalWord"
    }
}
