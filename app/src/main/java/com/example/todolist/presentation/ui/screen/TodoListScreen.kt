package com.example.todolist.presentation.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.todolist.presentation.ui.component.TodoRow
import com.example.todolist.presentation.viewmodel.TodoScreenState

@Composable
fun TodoListScreen(state: TodoScreenState, onOpen: (Int) -> Unit, onToggle: (Int) -> Unit, onRetry: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(16.dp).testTag("todo-list"),
        verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("TodoList", style = MaterialTheme.typography.headlineLarge)
        when (state) {
            TodoScreenState.Loading -> CircularProgressIndicator()
            TodoScreenState.Error -> {
                Text("Не удалось загрузить задачи")
                OutlinedButton(onClick = onRetry) { Text("Повторить") }
            }
            is TodoScreenState.Content -> {
                if (state.todos.isEmpty()) Text("Задач пока нет")
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().weight(1f).testTag("todo-scroll"),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(state.todos, key = { it.id }) { item ->
                        TodoRow(item, { onOpen(item.id) }, { onToggle(item.id) })
                    }
                }
            }
        }
    }
}
