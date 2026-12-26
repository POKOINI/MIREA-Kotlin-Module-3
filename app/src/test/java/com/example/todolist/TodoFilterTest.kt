package com.example.todolist

import com.example.todolist.domain.model.TodoItem
import com.example.todolist.presentation.ui.screen.TodoFilter
import org.junit.Assert.*
import org.junit.Test

class TodoFilterTest {
    @Test fun `filters keep source order and all tasks for default choice`() {
        val tasks = listOf(TodoItem(4, "A", "", false), TodoItem(2, "B", "", true), TodoItem(3, "C", "", false))
        assertEquals(tasks, TodoFilter.ALL.apply(tasks))
        assertEquals(listOf(4, 3), TodoFilter.ACTIVE.apply(tasks).map { it.id })
        assertEquals(listOf(2), TodoFilter.COMPLETED.apply(tasks).map { it.id })
    }

    @Test fun `no matching tasks returns empty list`() {
        val tasks = listOf(TodoItem(1, "A", "", true))
        assertTrue(TodoFilter.ACTIVE.apply(tasks).isEmpty())
        assertTrue(TodoFilter.COMPLETED.apply(emptyList()).isEmpty())
    }
}
