package com.example.model

import androidx.annotation.DrawableRes

enum class HomeResetTab(val label: String, val shortLabel: String) {
    HOME("Home", "Home"),
    CHAPTERS("Chapters", "Chapters"),
    STUDIO("Reset Studio", "Studio"),
    PROGRESS("My Progress", "Progress")
}

enum class ThemeMode(val label: String, val shortLabel: String) {
    SYSTEM("System", "System"),
    LIGHT("Warm Ivory", "Light"),
    DARK("Evening Forest", "Dark");

    fun next(): ThemeMode = when (this) {
        SYSTEM -> LIGHT
        LIGHT -> DARK
        DARK -> SYSTEM
    }

    companion object {
        fun fromName(name: String?): ThemeMode =
            entries.firstOrNull { it.name == name } ?: SYSTEM
    }
}

enum class ReadingTextSize(val label: String, val scale: Float) {
    SMALL("Compact", 0.90f),
    STANDARD("Standard", 1.00f),
    COMFORTABLE("Comfortable", 1.14f),
    LARGE("Large", 1.28f);

    companion object {
        fun fromName(name: String?): ReadingTextSize =
            entries.firstOrNull { it.name == name } ?: STANDARD
    }
}

enum class RoomType(val label: String, val shortLabel: String) {
    BEDROOM("Bedroom", "Bedroom"),
    KITCHEN("Kitchen", "Kitchen"),
    BATHROOM("Bathroom", "Bathroom"),
    LIVING_ROOM("Living Room", "Living"),
    HOME_OFFICE("Home Office", "Office"),
    CUSTOM_SPACE("Custom Space", "Custom");

    companion object {
        fun fromName(name: String?): RoomType =
            entries.firstOrNull { it.name == name } ?: LIVING_ROOM
    }
}

enum class EnergyLevel(val label: String, val description: String, val levelRank: Int) {
    LOW("Low", "Gentle, low-effort steps", 1),
    MODERATE("Moderate", "Steady everyday pace", 2),
    HIGH("High", "Ready for deeper work", 3);

    companion object {
        fun fromName(name: String?): EnergyLevel =
            entries.firstOrNull { it.name == name } ?: MODERATE
    }
}

enum class SpaceCondition(val label: String, val description: String) {
    LIGHT_CLUTTER("Light Clutter", "A quick surface refresh"),
    MODERATE_MESS("Moderate Mess", "Visible buildup across surfaces"),
    HEAVY_CLUTTER("Heavy Clutter", "Needs clear triage first");

    companion object {
        fun fromName(name: String?): SpaceCondition =
            entries.firstOrNull { it.name == name } ?: MODERATE_MESS
    }
}

enum class ResetGoal(val label: String, val description: String) {
    QUICK_TIDY("Quick Tidy", "Fast visual calm and clear paths"),
    CLEANING("Cleaning", "Fresh surfaces, dust, and hygiene"),
    DECLUTTERING("Decluttering", "Sort, pare down, and clear excess"),
    GENERAL_RESET("General Reset", "Balanced tidy and surface care");

    companion object {
        fun fromName(name: String?): ResetGoal =
            entries.firstOrNull { it.name == name } ?: QUICK_TIDY
    }
}

enum class TaskCategory(val label: String) {
    TRASH_AND_CLEAR("Clear & Trash"),
    SURFACE_TIDY("Surface Tidy"),
    TEXTILES("Textiles & Linens"),
    DISHES_AND_FOOD("Dishes & Food"),
    SANITATION("Fresh Surfaces"),
    DECLUTTER("Sort & Declutter"),
    FLOOR_AND_AIR("Floor & Air"),
    ORGANIZATION("Organize")
}

data class ChapterSection(
    val heading: String,
    val paragraphs: List<String>,
    val practicalExampleTitle: String? = null,
    val practicalExampleBody: String? = null,
    val techniqueBullets: List<String> = emptyList()
)

data class QuickResetPreset(
    val room: RoomType,
    val durationMinutes: Int,
    val energy: EnergyLevel,
    val condition: SpaceCondition,
    val goal: ResetGoal
)

data class Chapter(
    val id: Int,
    val numberLabel: String,
    val title: String,
    val subtitle: String,
    val readMinutes: Int,
    @DrawableRes val illustrationRes: Int,
    val botanicalCaption: String,
    val introduction: String,
    val sections: List<ChapterSection>,
    val keyTakeaway: String,
    val smallActionTitle: String,
    val smallActionDescription: String,
    val smallActionPreset: QuickResetPreset
)

data class CleaningTask(
    val id: String,
    val title: String,
    val applicableRooms: Set<RoomType>,
    val category: TaskCategory,
    val durationMinutes: Int,
    val effortLevel: EnergyLevel,
    val priority: Int, // 1..10 higher = more foundational/essential
    val dependsOnIds: List<String> = emptyList(),
    val instructions: String,
    val safetyNote: String? = null
)

data class ResetRequest(
    val room: RoomType = RoomType.LIVING_ROOM,
    val customRoomName: String = "",
    val availableMinutes: Int = 10,
    val energyLevel: EnergyLevel = EnergyLevel.MODERATE,
    val spaceCondition: SpaceCondition = SpaceCondition.MODERATE_MESS,
    val primaryGoal: ResetGoal = ResetGoal.QUICK_TIDY,
    val variantIndex: Int = 0
) {
    val displayRoomName: String
        get() = if (room == RoomType.CUSTOM_SPACE && customRoomName.isNotBlank()) {
            customRoomName.trim()
        } else {
            room.label
        }
}

enum class SessionTaskStatus {
    PENDING,
    COMPLETED,
    SKIPPED
}

data class SessionTaskItem(
    val task: CleaningTask,
    val status: SessionTaskStatus = SessionTaskStatus.PENDING
)

data class ActiveResetSession(
    val sessionId: String,
    val title: String,
    val request: ResetRequest,
    val tasks: List<SessionTaskItem>,
    val totalEstimatedMinutes: Int,
    val elapsedSeconds: Int = 0,
    val timerRemainingSeconds: Int,
    val timerEnabled: Boolean = true,
    val timerRunning: Boolean = false,
    val timerExpired: Boolean = false,
    val startedAtMillis: Long = System.currentTimeMillis()
) {
    val completedCount: Int
        get() = tasks.count { it.status == SessionTaskStatus.COMPLETED }

    val skippedCount: Int
        get() = tasks.count { it.status == SessionTaskStatus.SKIPPED }

    val remainingCount: Int
        get() = tasks.count { it.status == SessionTaskStatus.PENDING }

    val activeTaskCount: Int
        get() = tasks.count { it.status != SessionTaskStatus.SKIPPED }

    val progressFraction: Float
        get() {
            val total = activeTaskCount
            return if (total <= 0) 0f else (completedCount.toFloat() / total.toFloat()).coerceIn(0f, 1f)
        }
}

data class SessionCompletionSummary(
    val title: String,
    val roomLabel: String,
    val goalLabel: String,
    val completedTasks: List<CleaningTask>,
    val skippedTasks: List<CleaningTask>,
    val remainingTasks: List<CleaningTask>,
    val elapsedSeconds: Int,
    val plannedMinutes: Int,
    val request: ResetRequest,
    val allTaskIds: List<String>
)
