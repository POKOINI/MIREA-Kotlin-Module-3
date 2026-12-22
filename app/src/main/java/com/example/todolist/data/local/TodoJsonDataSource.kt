package com.example.todolist.data.local

import android.content.Context
import com.example.todolist.data.model.TodoItemDto
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class TodoJsonDataSource(private val reader: () -> String) {
    constructor(context: Context) : this({
        context.assets.open("todos.json").bufferedReader(Charsets.UTF_8).use { it.readText() }
    })
    fun getTodos(): List<TodoItemDto> =
        requireNotNull(Gson().fromJson(reader(), object : TypeToken<List<TodoItemDto>>() {}.type))
}
