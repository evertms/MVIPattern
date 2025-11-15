package com.example.mvipattern.features.task.data

import kotlinx.coroutines.delay

interface TaskRepository {
    suspend fun getTasks(): List<Task>
    suspend fun addTask(title: String): Task
}

class MockTaskRepository : TaskRepository {
    private val tasks = mutableListOf(
        Task(1, "Comprar pan"),
        Task(2, "Aplicar patrón MVI"),
        Task(3, "Hacer la presentación")
    )

    override suspend fun getTasks(): List<Task> {
        delay(1000)
        return tasks.toList()
    }

    override suspend fun addTask(title: String): Task {
        delay(500)
        val newTask = Task(id = (tasks.maxOfOrNull { it.id } ?: 0) + 1, title)
        tasks.add(newTask)
        return newTask
    }
}