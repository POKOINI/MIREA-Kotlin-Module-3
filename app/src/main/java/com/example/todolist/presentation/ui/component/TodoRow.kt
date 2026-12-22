package com.example.todolist.presentation.ui.component

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.todolist.domain.model.TodoItem

@Composable
fun TodoRow(todo: TodoItem, onOpen: () -> Unit, onToggle: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Card(
            onClick = onOpen, shape = MaterialTheme.shapes.medium,
            modifier = Modifier.weight(1f).testTag("todo-card-${todo.id}"),
        ) {
            Column(Modifier.padding(14.dp)) {
                Text(todo.title, style = MaterialTheme.typography.titleMedium)
                Text(todo.description, style = MaterialTheme.typography.bodyMedium)
            }
        }
        Checkbox(
            checked = todo.isCompleted,
            onCheckedChange = { onToggle() },
            modifier = Modifier.testTag("todo-check-${todo.id}").semantics { contentDescription = "Отметить: ${todo.title}" },
        )
    }
}
