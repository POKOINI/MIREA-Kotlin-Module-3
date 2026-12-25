package com.example.todolist.presentation.ui.screen

import com.example.todolist.domain.model.TodoItem

enum class TodoFilter(val label: String) {
    ALL("Все"),
    ACTIVE("Активные"),
    COMPLETED("Готовые");

    fun apply(todos: List<TodoItem>): List<TodoItem> = when (this) {
        ALL -> todos
        ACTIVE -> todos.filterNot { it.isCompleted }
        COMPLETED -> todos.filter { it.isCompleted }
    }
}
