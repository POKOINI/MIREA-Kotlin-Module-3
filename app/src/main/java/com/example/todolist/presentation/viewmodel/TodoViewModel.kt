package com.example.todolist.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.todolist.domain.model.TodoItem
import com.example.todolist.domain.usecase.GetTodosUseCase
import com.example.todolist.domain.usecase.ToggleTodoUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

sealed interface TodoScreenState {
    data object Loading : TodoScreenState
    data class Content(val todos: List<TodoItem>) : TodoScreenState
    data object Error : TodoScreenState
}

class TodoViewModel(
    private val getTodos: GetTodosUseCase,
    private val toggleTodo: ToggleTodoUseCase,
) : ViewModel() {
    private val actions = Mutex()
    private val mutableState = MutableStateFlow<TodoScreenState>(TodoScreenState.Loading)
    val state = mutableState.asStateFlow()
    init { load() }
    fun load() = update()
    fun toggle(id: Int) = update(id)

    private fun update(id: Int? = null) {
        viewModelScope.launch {
            actions.withLock {
                try {
                    if (id != null) toggleTodo(id)
                    mutableState.value = TodoScreenState.Content(getTodos())
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    mutableState.value = TodoScreenState.Error
                }
            }
        }
    }
}
