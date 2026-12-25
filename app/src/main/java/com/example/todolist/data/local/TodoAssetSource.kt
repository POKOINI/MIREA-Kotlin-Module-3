package com.example.todolist.data.local

import android.content.Context

/** Android-адаптер: ограничивает чтение asset до передачи текста валидатору. */
fun todoAssetDataSource(context: Context): TodoJsonDataSource {
    val assets = context.applicationContext.assets
    return TodoJsonDataSource {
        assets.open("todos.json").bufferedReader(Charsets.UTF_8).use { TodoJsonDataSource.readBounded(it) }
    }
}
