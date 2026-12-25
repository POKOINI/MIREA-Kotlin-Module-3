package com.example.todolist

import com.example.todolist.data.local.InMemoryTodoCompletionStore
import com.example.todolist.data.local.TodoCompletionStore
import com.example.todolist.data.local.TodoJsonDataSource
import com.example.todolist.data.repository.JsonTodoRepository
import java.io.IOException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

class JsonTodoRepositoryTest {
    private val seed = """[
        {"id":1,"title":"Первая","description":"","isCompleted":false},
        {"id":2,"title":"Вторая","description":"","isCompleted":true}
    ]"""
    private fun source(raw: String = seed) = TodoJsonDataSource { raw }

    @Test fun `new repository restores only persisted overrides`() = runTest {
        val store = InMemoryTodoCompletionStore()
        val io = StandardTestDispatcher(testScheduler)
        val first = JsonTodoRepository(source(), io, store)
        first.toggleTodo(1)
        assertEquals(mapOf(1 to true), store.read())
        val second = JsonTodoRepository(source(), io, store)
        assertTrue(second.getTodos().first().isCompleted)
        second.toggleTodo(1)
        assertTrue(store.read().isEmpty())
    }

    @Test fun `new seed keeps defaults and ignores retired task ids`() = runTest {
        val store = InMemoryTodoCompletionStore(mapOf(1 to true, 99 to true))
        val repository = JsonTodoRepository(source(), StandardTestDispatcher(testScheduler), store)
        assertEquals(listOf(true, true), repository.getTodos().map { it.isCompleted })
        repository.toggleTodo(2)
        assertEquals(mapOf(1 to true, 2 to false), store.read())
    }

    @Test fun `failed save never publishes updated cache and may be retried`() = runTest {
        val backing = InMemoryTodoCompletionStore()
        var failSave = true
        val store = object : TodoCompletionStore by backing {
            override fun write(overrides: Map<Int, Boolean>) {
                if (failSave) throw IOException("test failure")
                backing.write(overrides)
            }
        }
        val repository = JsonTodoRepository(source(), StandardTestDispatcher(testScheduler), store)
        val before = repository.getTodos()
        try {
            repository.toggleTodo(1)
            fail("Expected save error")
        } catch (_: IOException) { }
        assertEquals(before, repository.getTodos())
        assertTrue(backing.read().isEmpty())
        failSave = false
        repository.toggleTodo(1)
        assertTrue(repository.getTodos().first().isCompleted)
    }

    @Test fun `unknown id does not create persisted data`() = runTest {
        val store = InMemoryTodoCompletionStore()
        val repository = JsonTodoRepository(source(), StandardTestDispatcher(testScheduler), store)
        val before = repository.getTodos()
        try {
            repository.toggleTodo(999)
            fail("Expected unknown-id error")
        } catch (_: NoSuchElementException) { }
        assertEquals(before, repository.getTodos())
        assertTrue(store.read().isEmpty())
    }

    @Test fun `concurrent toggle requests preserve parity and other tasks`() = runTest {
        val store = InMemoryTodoCompletionStore()
        val repository = JsonTodoRepository(source(), StandardTestDispatcher(testScheduler), store)
        val before = repository.getTodos()
        List(21) { async { repository.toggleTodo(1) } }.awaitAll()
        assertTrue(repository.getTodos().first().isCompleted)
        assertEquals(before.drop(1), repository.getTodos().drop(1))
        assertEquals(mapOf(1 to true), store.read())
        repository.toggleTodo(1)
        assertEquals(before, repository.getTodos())
    }

    @Test fun `source failure does not cache partial data`() = runTest {
        var calls = 0
        val source = TodoJsonDataSource { if (++calls == 1) "invalid" else seed }
        val repository = JsonTodoRepository(source, StandardTestDispatcher(testScheduler))
        try {
            repository.getTodos()
            fail("Expected invalid source")
        } catch (_: IllegalArgumentException) { }
        assertEquals(2, repository.getTodos().size)
        assertEquals(2, repository.getTodos().size)
        assertEquals(2, calls)
    }
    @Test fun `corrupt saved state does not create cache and later valid read works`() = runTest {
        val backing = InMemoryTodoCompletionStore(mapOf(1 to true))
        var failRead = true
        val store = object : TodoCompletionStore by backing {
            override fun read(): Map<Int, Boolean> {
                if (failRead) throw IllegalArgumentException("test corrupt state")
                return backing.read()
            }
        }
        val repository = JsonTodoRepository(source(), StandardTestDispatcher(testScheduler), store)
        try {
            repository.getTodos()
            fail("Expected unreadable saved state")
        } catch (_: IllegalArgumentException) { }
        failRead = false
        assertTrue(repository.getTodos().first().isCompleted)
    }

}
