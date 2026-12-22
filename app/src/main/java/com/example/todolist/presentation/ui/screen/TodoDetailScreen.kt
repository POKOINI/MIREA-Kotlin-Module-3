package com.example.todolist.presentation.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.todolist.domain.model.TodoItem

@Composable
fun TodoDetailScreen(todo: TodoItem?, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(24.dp).testTag("todo-detail"),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (todo == null) {
            Text("Задача не найдена")
        } else {
            Text(todo.title, style = MaterialTheme.typography.headlineLarge)
            Text(todo.description, style = MaterialTheme.typography.bodyLarge)
            Text(if (todo.isCompleted) "Выполнена" else "Не выполнена")
        }
        OutlinedButton(onClick = onBack, modifier = Modifier.testTag("todo-back")) { Text("Назад") }
    }
}
