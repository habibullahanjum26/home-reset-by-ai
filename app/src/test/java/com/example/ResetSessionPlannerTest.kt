package com.example

import com.example.data.content.BookCatalog
import com.example.data.content.TaskCatalog
import com.example.domain.ResetSessionPlanner
import com.example.model.EnergyLevel
import com.example.model.ResetGoal
import com.example.model.ResetRequest
import com.example.model.RoomType
import com.example.model.SpaceCondition
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ResetSessionPlannerTest {

    @Test
    fun bookCatalogContainsExactlyEightCompleteChapters() {
        val chapters = BookCatalog.chapters
        assertEquals(8, chapters.size)
        chapters.forEachIndexed { index, chapter ->
            assertEquals(index + 1, chapter.id)
            assertTrue(chapter.title.isNotBlank())
            assertTrue(chapter.introduction.isNotBlank())
            assertTrue(chapter.sections.isNotEmpty())
            assertTrue(chapter.keyTakeaway.isNotBlank())
            assertTrue(chapter.smallActionTitle.isNotBlank())
        }
    }

    @Test
    fun taskCatalogHasAtLeastEightyUniqueTasksWithValidDependencies() {
        val tasks = TaskCatalog.allTasks
        assertTrue("Expected >= 80 tasks, found ${tasks.size}", tasks.size >= 80)
        val ids = tasks.map { it.id }.toSet()
        assertEquals("Task IDs must be unique", tasks.size, ids.size)

        tasks.forEach { task ->
            assertTrue(task.durationMinutes > 0)
            assertTrue(task.applicableRooms.isNotEmpty())
            assertTrue(task.instructions.isNotBlank())
            task.dependsOnIds.forEach { depId ->
                assertNotNull("Missing dependency $depId for ${task.id}", TaskCatalog.byId(depId))
            }
        }
    }

    @Test
    fun plannerRespectsTimeBudgetDependenciesAndEnergyAcrossAllCombinations() {
        val budgets = listOf(5, 10, 15, 20, 30)
        for (room in RoomType.entries) {
            for (minutes in budgets) {
                for (energy in EnergyLevel.entries) {
                    for (condition in SpaceCondition.entries) {
                        for (goal in ResetGoal.entries) {
                            val request = ResetRequest(
                                room = room,
                                customRoomName = if (room == RoomType.CUSTOM_SPACE) "Entryway" else "",
                                availableMinutes = minutes,
                                energyLevel = energy,
                                spaceCondition = condition,
                                primaryGoal = goal
                            )
                            val session = ResetSessionPlanner.generateSession(request)
                            val taskList = session.tasks.map { it.task }

                            assertTrue("Session should have at least 1 task for $request", taskList.isNotEmpty())

                            // Budget cap strictly enforced
                            val sumMinutes = taskList.sumOf { it.durationMinutes }
                            assertEquals(sumMinutes, session.totalEstimatedMinutes)
                            assertTrue(
                                "Duration $sumMinutes exceeded budget $minutes for $request",
                                sumMinutes <= minutes
                            )

                            // Zero duplicates
                            assertEquals(taskList.size, taskList.map { it.id }.toSet().size)

                            // Energy ceiling enforced
                            taskList.forEach { task ->
                                assertTrue(
                                    "Task ${task.id} effort ${task.effortLevel} exceeded $energy",
                                    task.effortLevel.levelRank <= energy.levelRank
                                )
                            }

                            // Dependencies precede dependents
                            val seen = mutableSetOf<String>()
                            taskList.forEach { task ->
                                task.dependsOnIds.forEach { depId ->
                                    assertTrue(
                                        "Dependency $depId did not precede ${task.id} for $request",
                                        depId in seen
                                    )
                                }
                                seen.add(task.id)
                            }
                        }
                    }
                }
            }
        }
    }

    @Test
    fun replacementTaskStaysWithinBudgetAndAvoidsDuplicates() {
        val request = ResetRequest(
            room = RoomType.KITCHEN,
            availableMinutes = 15,
            energyLevel = EnergyLevel.MODERATE,
            spaceCondition = SpaceCondition.MODERATE_MESS,
            primaryGoal = ResetGoal.GENERAL_RESET
        )
        val session = ResetSessionPlanner.generateSession(request)
        val lastTask = session.tasks.last().task
        val replacement = ResetSessionPlanner.findReplacementTask(session, lastTask.id)
        if (replacement != null) {
            val existingIds = session.tasks.map { it.task.id }.toSet()
            assertTrue(replacement.id !in existingIds)
            val newDuration = session.totalEstimatedMinutes - lastTask.durationMinutes + replacement.durationMinutes
            assertTrue(newDuration <= request.availableMinutes)
        }
    }

    @Test
    fun skippingAllTasksDoesNotReportCompleteProgress() {
        val session = ResetSessionPlanner.generateSession(
            ResetRequest(room = RoomType.BEDROOM, availableMinutes = 10)
        )
        val allSkipped = session.copy(
            tasks = session.tasks.map { it.copy(status = com.example.model.SessionTaskStatus.SKIPPED) }
        )
        assertEquals(0, allSkipped.activeTaskCount)
        assertEquals(0f, allSkipped.progressFraction, 0.001f)
    }
}
