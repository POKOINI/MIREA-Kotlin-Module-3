package com.example.todolist.presentation.ui.component

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.todolist.domain.model.TodoItem

@Composable
fun TodoRow(
    todo: TodoItem,
    onOpen: () -> Unit,
    onToggle: () -> Unit,
    isPending: Boolean = false,
) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Card(
            onClick = onOpen, shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            modifier = Modifier.weight(1f).testTag("todo-card-${todo.id}"),
        ) {
            Column(
                Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(todo.title, style = MaterialTheme.typography.titleMedium)
                if (todo.description.isNotBlank()) {
                    Text(todo.description, style = MaterialTheme.typography.bodyMedium)
                }
                Text(
                    when {
                        isPending -> "Сохранение…"
                        todo.isCompleted -> "Готово"
                        else -> "В работе"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = if (todo.isCompleted && !isPending) MaterialTheme.colorScheme.tertiary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                )
            }
        }
        Checkbox(
            checked = todo.isCompleted,
            onCheckedChange = { onToggle() },
            enabled = !isPending,
            modifier = Modifier.testTag("todo-check-${todo.id}").semantics {
                contentDescription = "Отметить: ${todo.title}"
            },
        )
    }
}
