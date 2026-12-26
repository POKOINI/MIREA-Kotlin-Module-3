package com.example.todolist.presentation.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.todolist.presentation.viewmodel.TodoScreenState

@Composable
fun TodoDetailScreen(state: TodoScreenState, id: Int?, onBack: () -> Unit, onRetry: () -> Unit) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            Modifier.widthIn(max = 760.dp).fillMaxSize().verticalScroll(rememberScrollState())
                .padding(24.dp).testTag("todo-detail"),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            when (state) {
                TodoScreenState.Loading -> LoadingTasks()
                TodoScreenState.Error -> TaskError("Не удалось загрузить задачу", onRetry)
                is TodoScreenState.Content -> {
                    val todo = state.todos.find { it.id == id }
                    if (todo == null) {
                        Text("Задача не найдена", style = MaterialTheme.typography.titleLarge)
                    } else {
                        Text(todo.title, style = MaterialTheme.typography.headlineLarge,
                            modifier = Modifier.semantics { heading() })
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                            shape = MaterialTheme.shapes.medium,
                        ) {
                            Text(when {
                                state.pendingTodoId == todo.id -> "Сохранение…"
                                todo.isCompleted -> "Выполнена"
                                else -> "Не выполнена"
                            },
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp))
                        }
                        Text(todo.description.ifBlank { "Описание отсутствует" }, style = MaterialTheme.typography.bodyLarge)
                    }
                    state.message?.let { TaskError(it, onRetry, retryLabel = "Обновить список") }
                }
            }
            OutlinedButton(onClick = onBack, modifier = Modifier.testTag("todo-back")) { Text("Назад") }
        }
    }
}
