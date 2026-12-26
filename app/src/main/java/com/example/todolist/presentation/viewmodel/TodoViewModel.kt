package com.example.todolist.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.todolist.domain.usecase.GetTodosUseCase
import com.example.todolist.domain.usecase.ToggleTodoUseCase

/** Владелец состояния привязан к жизненному циклу Android через viewModelScope. */
class TodoViewModel(getTodos: GetTodosUseCase, toggleTodo: ToggleTodoUseCase) : ViewModel() {
    private val controller = TodoStateController(viewModelScope, getTodos, toggleTodo)
    val state = controller.state

    fun load() = controller.load()
    fun toggle(id: Int) = controller.toggle(id)
}
