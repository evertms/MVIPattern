package com.example.mvipattern.features.task.presentation

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun TaskScreen(
    taskViewModel: TaskViewModel = viewModel()
) {
    // 1. Observa el Estado
    val state by taskViewModel.state.collectAsState()

    // 2. Maneja los Efectos (Side-Effects)
    val context = LocalContext.current
    LaunchedEffect(key1 = taskViewModel.effect) {
        taskViewModel.effect.collect { effect ->
            when (effect) {
                is TaskEffect.ShowToast -> {
                    Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    // 3. (Caso de Uso 1) Envía el Intent inicial para cargar datos
    LaunchedEffect(key1 = Unit) {
        taskViewModel.sendIntent(TaskIntent.LoadTasks)
    }

    // 4. Renderiza la UI
    TaskView(
        state = state,
        onAddTask = { title ->
            // (Caso de Uso 2) Envía el Intent para añadir tarea
            taskViewModel.sendIntent(TaskIntent.AddTask(title))
        }
    )
}

/**
 * Esta es la UI "tonta". Solo recibe estado y emite eventos.
 * Es fácil de previsualizar y probar.
 */
@Composable
fun TaskView(
    state: TaskState,
    onAddTask: (String) -> Unit
) {
    var text by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // --- UI para Caso de Uso 2 (Añadir Tarea) ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                label = { Text("Nueva Tarea") },
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Button(onClick = {
                onAddTask(text)
                text = "" // Limpia el campo
            }) {
                Text("Añadir")
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // --- UI para Caso de Uso 1 (Cargar Tareas) ---
        if (state.isLoading) {
            CircularProgressIndicator()
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(state.tasks) { task ->
                    Text(
                        text = "- ${task.title}",
                        fontSize = 18.sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp)
                    )
                }
            }
        }
    }
}