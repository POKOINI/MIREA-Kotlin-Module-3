package com.example.todolist.presentation.ui.screen

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.todolist.presentation.ui.component.TodoRow
import com.example.todolist.presentation.viewmodel.TodoScreenState

@Composable
fun TodoListScreen(state: TodoScreenState, onOpen: (Int) -> Unit, onToggle: (Int) -> Unit, onRetry: () -> Unit) {
    var filterName by rememberSaveable { mutableStateOf(TodoFilter.ALL.name) }
    val filter = TodoFilter.entries.firstOrNull { it.name == filterName } ?: TodoFilter.ALL
    Box(Modifier.fillMaxSize().testTag("todo-list"), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.widthIn(max = 760.dp).fillMaxHeight().fillMaxWidth().testTag("todo-scroll"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Text("TodoList", style = MaterialTheme.typography.headlineLarge, modifier = Modifier.semantics { heading() })
            }
            when (state) {
                TodoScreenState.Loading -> item { LoadingTasks() }
                TodoScreenState.Error -> item { TaskError("Не удалось загрузить задачи", onRetry) }
                is TodoScreenState.Content -> {
                    val completed = state.todos.count { it.isCompleted }
                    val visible = filter.apply(state.todos)
                    item {
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Выполнено $completed из ${state.todos.size}", style = MaterialTheme.typography.titleMedium,
                                    modifier = Modifier.testTag("todo-progress").semantics { liveRegion = LiveRegionMode.Polite })
                                LinearProgressIndicator(
                                    progress = { if (state.todos.isEmpty()) 0f else completed.toFloat() / state.todos.size },
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                        }
                    }
                    item {
                        Row(
                            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            TodoFilter.entries.forEach { option ->
                                FilterChip(
                                    selected = filter == option,
                                    onClick = { filterName = option.name },
                                    label = { Text(option.label) },
                                    modifier = Modifier.testTag("filter-${option.name.lowercase()}"),
                                )
                            }
                        }
                    }
                    state.message?.let { message -> item { TaskError(message, onRetry, retryLabel = "Обновить список") } }
                    if (visible.isEmpty()) {
                        item {
                            Text(
                                if (state.todos.isEmpty()) "Задач пока нет"
                                else "Нет задач с выбранным статусом",
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier.testTag("todo-empty"),
                            )
                        }
                    }
                    items(visible, key = { it.id }) { item ->
                        TodoRow(item, { onOpen(item.id) }, { onToggle(item.id) }, state.pendingTodoId == item.id)
                    }
                }
            }
        }
    }
}

@Composable
internal fun LoadingTasks() {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        CircularProgressIndicator(modifier = Modifier.size(24.dp))
        Text("Загрузка задач…", modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
    }
}

@Composable
internal fun TaskError(message: String, onRetry: () -> Unit, retryLabel: String = "Повторить") {
    Surface(
        color = MaterialTheme.colorScheme.errorContainer,
        contentColor = MaterialTheme.colorScheme.onErrorContainer,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(message, modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
            OutlinedButton(
                onClick = onRetry,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onErrorContainer),
                modifier = Modifier.testTag("todo-retry"),
            ) { Text(retryLabel) }
        }
    }
}
