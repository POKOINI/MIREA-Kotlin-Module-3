package com.example.todolist.data.repository

import com.example.todolist.data.local.TodoJsonDataSource
import com.example.todolist.domain.model.TodoItem
import com.example.todolist.domain.repository.TodoRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

class JsonTodoRepository(
    private val source: TodoJsonDataSource,
    private val io: CoroutineDispatcher = Dispatchers.IO,
) : TodoRepository {
    private val mutex = Mutex()
    private var cache: List<TodoItem>? = null
    private fun loadLocked(): List<TodoItem> = cache ?: source.getTodos().map { it.toDomain() }.also { cache = it }

    override suspend fun getTodos(): List<TodoItem> = withContext(io) {
        mutex.withLock { loadLocked().toList() }
    }

    override suspend fun toggleTodo(id: Int): Unit = withContext(io) {
        mutex.withLock {
            cache = loadLocked().map { if (it.id == id) it.copy(isCompleted = !it.isCompleted) else it }
        }
    }
}
