package com.example.todolist

import com.example.todolist.data.local.TodoJsonDataSource
import com.example.todolist.data.repository.JsonTodoRepository
import com.example.todolist.domain.usecase.GetTodosUseCase
import com.example.todolist.domain.usecase.ToggleTodoUseCase
import java.io.File
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

class TodoUseCasesTest {
    private fun readAsset(): String =
        listOf(File("src/main/assets/todos.json"), File("app/src/main/assets/todos.json"))
            .first { it.isFile }.readText(Charsets.UTF_8)

    @Test
    fun `getTodos returns the three tasks from the bundled JSON`() = runTest {
        val repository = JsonTodoRepository(TodoJsonDataSource(::readAsset), StandardTestDispatcher(testScheduler))
        val tasks = GetTodosUseCase(repository)()
        assertEquals(3, tasks.size)
        assertEquals(listOf(1, 2, 3), tasks.map { it.id })
        assertEquals("Купить молоко", tasks.first().title)
    }

    @Test
    fun `toggle changes only the selected task and is reversible`() = runTest {
        val repository = JsonTodoRepository(TodoJsonDataSource(::readAsset), StandardTestDispatcher(testScheduler))
        val getTodos = GetTodosUseCase(repository)
        val toggle = ToggleTodoUseCase(repository)
        val before = getTodos()
        toggle(1)
        val changed = getTodos()
        assertFalse(before.first().isCompleted)
        assertTrue(changed.first().isCompleted)
        assertEquals(before.drop(1), changed.drop(1))
        toggle(1)
        assertEquals(before, getTodos())
    }
}
