package com.example.data.content

import com.example.model.CleaningTask
import com.example.model.RoomType

object TaskCatalog {
    val allTasks: List<CleaningTask> by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        roomTasksBedroomKitchenBathroom + roomTasksLivingOfficeCustom
    }

    private val tasksById: Map<String, CleaningTask> by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        allTasks.associateBy { it.id }
    }

    fun byId(id: String): CleaningTask? = tasksById[id]

    fun forRoom(room: RoomType): List<CleaningTask> =
        allTasks.filter { room in it.applicableRooms }
}
