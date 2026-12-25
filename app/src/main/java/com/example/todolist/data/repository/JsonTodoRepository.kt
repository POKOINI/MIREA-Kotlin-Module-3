package com.example.todolist.data.repository

import com.example.todolist.data.local.InMemoryTodoCompletionStore
import com.example.todolist.data.local.TodoCompletionStore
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
    private val completionStore: TodoCompletionStore = InMemoryTodoCompletionStore(),
) : TodoRepository {
    private data class Snapshot(val defaults: List<TodoItem>, val current: List<TodoItem>)

    private val mutex = Mutex()
    private var cache: Snapshot? = null

    /**
     * Восстанавливаем отметки только для существующих ID. При обновлении файла
     * новая задача получает исходный статус, а удалённая не возвращается в список.
     */
    private fun loadLocked(): Snapshot {
        cache?.let { return it }
        val defaults = source.getTodos().map { it.toDomain() }
        val overrides = completionStore.read()
        val current = defaults.map { task ->
            overrides[task.id]?.let { task.copy(isCompleted = it) } ?: task
        }
        return Snapshot(defaults, current).also { cache = it }
    }

    override suspend fun getTodos(): List<TodoItem> = withContext(io) {
        mutex.withLock { loadLocked().current.toList() }
    }

    override suspend fun toggleTodo(id: Int): Unit = withContext(io) {
        mutex.withLock {
            val snapshot = loadLocked()
            if (snapshot.current.none { it.id == id }) throw NoSuchElementException("Задача не найдена")
            val changed = snapshot.current.map {
                if (it.id == id) it.copy(isCompleted = !it.isCompleted) else it
            }
            val overrides = changed.zip(snapshot.defaults)
                .filter { (task, default) -> task.isCompleted != default.isCompleted }
                .associate { (task, _) -> task.id to task.isCompleted }

            // Сначала подтверждаем запись. При отказе прежний кэш не меняется.
            completionStore.write(overrides)
            cache = snapshot.copy(current = changed)
        }
    }
}
