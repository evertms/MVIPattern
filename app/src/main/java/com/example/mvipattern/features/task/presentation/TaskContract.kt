package com.example.mvipattern.features.task.presentation

import com.example.mvipattern.features.task.data.Task

// M de model: El estado de la UI, la única "fuente de verdad"
data class TaskState(
    val tasks: List<Task> = emptyList(),
    val isLoading: Boolean = false
)

// I de intent: las intenciones del usuario
sealed class TaskIntent {
    // Caso de uso 1: cargar datos
    object LoadTasks : TaskIntent()

    // caso de uso 2: actualizar UI agregando nueva tarea
    data class AddTask(val title: String) : TaskIntent()
}

// eventos de un solo uso
sealed class TaskEffect {
    data class ShowToast(val message: String) : TaskEffect()
}