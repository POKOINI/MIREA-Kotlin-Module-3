package com.example.todolist.domain.usecase

import com.example.todolist.domain.repository.TodoRepository

class GetTodosUseCase(private val repository: TodoRepository) {
    suspend operator fun invoke() = repository.getTodos()
}
