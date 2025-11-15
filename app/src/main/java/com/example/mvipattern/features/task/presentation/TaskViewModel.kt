package com.example.mvipattern.features.task.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mvipattern.features.task.data.MockTaskRepository
import com.example.mvipattern.features.task.data.TaskRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

class TaskViewModel(
    // En una app real, inyectaríamos la 'TaskRepository' con DI
    private val repository: TaskRepository = MockTaskRepository()
) : ViewModel() {

    // STATE (Model)
    // Privado y Mutable: Solo el ViewModel puede modificarlo.
    private val _state = MutableStateFlow(TaskState())
    // Público e Inmutable: La UI solo puede leerlo.
    val state: StateFlow<TaskState> = _state.asStateFlow()

    // --- EFFECT (Side-Effects) ---
    // Un "Channel" es para eventos de un solo uso.
    private val _effect = Channel<TaskEffect>()
    val effect: Flow<TaskEffect> = _effect.receiveAsFlow()

    /**
     * El "cerebro" central. Recibe todos los Intents.
     */
    fun sendIntent(intent: TaskIntent) {
        viewModelScope.launch {
            when (intent) {
                is TaskIntent.LoadTasks -> loadTasks()
                is TaskIntent.AddTask -> addTask(intent.title)
            }
        }
    }

    // --- Caso de uso 1: Cargar Datos ---
    private suspend fun loadTasks() {
        // Pone la UI en estado de "cargando"
        _state.value = _state.value.copy(isLoading = true)

        val tasks = repository.getTasks()

        // Carga los datos y quita el "cargando"
        _state.value = _state.value.copy(
            tasks = tasks,
            isLoading = false
        )
    }

    // --- Caso de uso 2: Añadir Tarea ---
    private suspend fun addTask(title: String) {
        if (title.isBlank()) {
            _effect.send(TaskEffect.ShowToast("El título no puede estar vacío"))
            return
        }

        repository.addTask(title)

        // Enviamos un efecto para mostrar el Toast
        _effect.send(TaskEffect.ShowToast("Tarea '$title' añadida"))

        // Recargamos la lista para mostrar la nueva tarea
        loadTasks()
    }
}