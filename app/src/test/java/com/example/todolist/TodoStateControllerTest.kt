package com.example.todolist

import com.example.todolist.domain.model.TodoItem
import com.example.todolist.domain.repository.TodoRepository
import com.example.todolist.domain.usecase.GetTodosUseCase
import com.example.todolist.domain.usecase.ToggleTodoUseCase
import com.example.todolist.presentation.viewmodel.TodoScreenState
import com.example.todolist.presentation.viewmodel.TodoStateController
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TodoStateControllerTest {
    private class FakeRepository : TodoRepository {
        var items = listOf(TodoItem(1, "Задача", "", false), TodoItem(2, "Вторая", "", true))
        var failLoad = false
        var failSave = false
        var writes = 0
        var waitForWrite: CompletableDeferred<Unit>? = null

        override suspend fun getTodos(): List<TodoItem> {
            if (failLoad) throw IOException("test load failure")
            return items
        }

        override suspend fun toggleTodo(id: Int) {
            writes++
            waitForWrite?.await()
            if (failSave) throw IOException("test write failure")
            items = items.map { if (it.id == id) it.copy(isCompleted = !it.isCompleted) else it }
        }
    }

    @Test fun `initial loading error and explicit retry are distinct`() = runTest {
        val repo = FakeRepository().apply { failLoad = true }
        val controller = TodoStateController(this, GetTodosUseCase(repo), ToggleTodoUseCase(repo))
        assertEquals(TodoScreenState.Loading, controller.state.value)
        advanceUntilIdle()
        assertEquals(TodoScreenState.Error, controller.state.value)
        repo.failLoad = false
        controller.load()
        advanceUntilIdle()
        assertEquals(TodoScreenState.Content(repo.items), controller.state.value)
    }

    @Test fun `busy state and save error preserve previous tasks`() = runTest {
        val repo = FakeRepository()
        val controller = TodoStateController(this, GetTodosUseCase(repo), ToggleTodoUseCase(repo))
        advanceUntilIdle()
        val before = controller.state.value as TodoScreenState.Content
        repo.waitForWrite = CompletableDeferred()
        repo.failSave = true
        controller.toggle(1)
        runCurrent()
        assertEquals(before.todos, (controller.state.value as TodoScreenState.Content).todos)
        assertEquals(1, (controller.state.value as TodoScreenState.Content).pendingTodoId)
        repo.waitForWrite?.complete(Unit)
        advanceUntilIdle()
        val failure = controller.state.value as TodoScreenState.Content
        assertEquals(before.todos, failure.todos)
        assertNull(failure.pendingTodoId)
        assertNotNull(failure.message)
        repo.failSave = false
        controller.load()
        advanceUntilIdle()
        assertEquals(before, controller.state.value)
        assertEquals(1, repo.writes)
        controller.toggle(1)
        advanceUntilIdle()
        assertTrue((controller.state.value as TodoScreenState.Content).todos.first().isCompleted)
        assertEquals(2, repo.writes)
    }

    @Test fun `invalid id never performs a write`() = runTest {
        val repo = FakeRepository()
        val controller = TodoStateController(this, GetTodosUseCase(repo), ToggleTodoUseCase(repo))
        advanceUntilIdle()
        val before = controller.state.value
        controller.toggle(999)
        advanceUntilIdle()
        assertEquals(before, controller.state.value)
        assertEquals(0, repo.writes)
    }

    @Test fun `failed refresh retains the last loaded content`() = runTest {
        val repo = FakeRepository()
        val controller = TodoStateController(this, GetTodosUseCase(repo), ToggleTodoUseCase(repo))
        advanceUntilIdle()
        repo.failLoad = true
        controller.load()
        advanceUntilIdle()
        val state = controller.state.value as TodoScreenState.Content
        assertEquals(repo.items, state.todos)
        assertEquals("Не удалось обновить список", state.message)
    }
    @Test fun `queued requests are serialized until the first write completes`() = runTest {
        val repo = FakeRepository()
        val controller = TodoStateController(this, GetTodosUseCase(repo), ToggleTodoUseCase(repo))
        advanceUntilIdle()
        repo.waitForWrite = CompletableDeferred()
        controller.toggle(1)
        controller.toggle(1)
        runCurrent()
        assertEquals(1, repo.writes)
        assertEquals(1, (controller.state.value as TodoScreenState.Content).pendingTodoId)
        repo.waitForWrite?.complete(Unit)
        advanceUntilIdle()
        assertEquals(2, repo.writes)
        assertFalse((controller.state.value as TodoScreenState.Content).todos.first().isCompleted)
    }

    @Test fun `cancellation is not converted into a user error`() = runTest {
        val task = TodoItem(1, "Задача", "", false)
        val repo = object : TodoRepository {
            override suspend fun getTodos(): List<TodoItem> = listOf(task)
            override suspend fun toggleTodo(id: Int) { throw CancellationException("test cancellation") }
        }
        val controller = TodoStateController(this, GetTodosUseCase(repo), ToggleTodoUseCase(repo))
        advanceUntilIdle()
        controller.toggle(1)
        advanceUntilIdle()
        assertEquals(TodoScreenState.Content(listOf(task)), controller.state.value)
    }

}
