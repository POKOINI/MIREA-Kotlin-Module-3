package com.example.todolist.presentation.viewmodel

import com.example.todolist.domain.model.TodoItem
import com.example.todolist.domain.usecase.GetTodosUseCase
import com.example.todolist.domain.usecase.ToggleTodoUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

sealed interface TodoScreenState {
    data object Loading : TodoScreenState
    data class Content(
        val todos: List<TodoItem>,
        val pendingTodoId: Int? = null,
        val message: String? = null,
    ) : TodoScreenState
    data object Error : TodoScreenState
}

internal class TodoStateController(
    private val scope: CoroutineScope,
    private val getTodos: GetTodosUseCase,
    private val toggleTodo: ToggleTodoUseCase,
) {
    private val actions = Mutex()
    private val mutableState = MutableStateFlow<TodoScreenState>(TodoScreenState.Loading)
    val state = mutableState.asStateFlow()

    init { load() }

    fun load() {
        scope.launch {
            actions.withLock {
                val previous = mutableState.value
                val content = previous as? TodoScreenState.Content
                mutableState.value = content?.copy(message = null) ?: TodoScreenState.Loading
                try {
                    mutableState.value = TodoScreenState.Content(getTodos())
                } catch (e: CancellationException) {
                    mutableState.value = previous
                    throw e
                } catch (_: Exception) {
                    mutableState.value = content?.copy(message = "Не удалось обновить список")
                        ?: TodoScreenState.Error
                }
            }
        }
    }

    fun toggle(id: Int) {
        scope.launch {
            actions.withLock {
                val previous = mutableState.value as? TodoScreenState.Content ?: return@withLock
                if (previous.todos.none { it.id == id }) return@withLock
                mutableState.value = previous.copy(pendingTodoId = id, message = null)
                try {
                    toggleTodo(id)
                    mutableState.value = TodoScreenState.Content(getTodos())
                } catch (e: CancellationException) {
                    mutableState.value = previous
                    throw e
                } catch (_: Exception) {
                    // Не скрываем весь список из-за одной неудачной операции.
                    // Повторная загрузка сверяет источник, но не повторяет переключение.
                    mutableState.value = previous.copy(
                        pendingTodoId = null,
                        message = "Не удалось завершить изменение. Обновите список и попробуйте снова.",
                    )
                }
            }
        }
    }
}
