package com.example.todolist.data.local

import com.example.todolist.data.model.TodoItemDto
import com.google.gson.Strictness
import com.google.gson.stream.JsonReader
import com.google.gson.stream.JsonToken
import java.io.IOException
import java.io.Reader
import java.io.StringReader

class TodoJsonDataSource(private val reader: () -> String) {
    /**
     * Читаем именно схему учебного файла. Gson reflection допускает пропущенные
     * обязательные поля и некоторые преобразования типов; здесь они считаются ошибкой.
     */
    fun getTodos(): List<TodoItemDto> = try {
        val raw = reader()
        require(raw.length <= MAX_SOURCE_CHARS) { "Файл задач слишком велик" }
        JsonReader(StringReader(raw)).use { json ->
            json.strictness = Strictness.STRICT
            require(json.peek() == JsonToken.BEGIN_ARRAY) { "Ожидается массив задач" }
            json.beginArray()
            val ids = mutableSetOf<Int>()
            val tasks = mutableListOf<TodoItemDto>()
            while (json.hasNext()) {
                require(tasks.size < MAX_TASKS) { "Превышено число задач" }
                val item = readItem(json)
                require(ids.add(item.id)) { "Повторяющийся идентификатор задачи" }
                tasks.add(item)
            }
            json.endArray()
            require(json.peek() == JsonToken.END_DOCUMENT) { "Лишние данные после списка" }
            tasks.toList()
        }
    } catch (e: IOException) {
        throw IllegalArgumentException("Не удалось прочитать файл задач", e)
    } catch (e: IllegalStateException) {
        throw IllegalArgumentException("Некорректная структура файла задач", e)
    }

    private fun readItem(json: JsonReader): TodoItemDto {
        require(json.peek() == JsonToken.BEGIN_OBJECT) { "Ожидается объект задачи" }
        json.beginObject()
        var id: Int? = null
        var title: String? = null
        var description: String? = null
        var completed: Boolean? = null
        val seen = mutableSetOf<String>()
        while (json.hasNext()) {
            val name = json.nextName()
            require(seen.add(name)) { "Повторяющееся поле" }
            when (name) {
                "id" -> {
                    require(json.peek() == JsonToken.NUMBER) { "Идентификатор должен быть числом" }
                    val token = json.nextString()
                    id = token.takeIf { ID_PATTERN.matches(it) }?.toIntOrNull()
                    require(id != null) { "Некорректный идентификатор" }
                }
                "title" -> {
                    title = readText(json, MAX_TITLE_CHARS)
                    require(title.isNotBlank()) { "Пустое название" }
                }
                "description" -> description = readText(json, MAX_DESCRIPTION_CHARS)
                "isCompleted" -> {
                    require(json.peek() == JsonToken.BOOLEAN) { "Некорректный статус" }
                    completed = json.nextBoolean()
                }
                else -> throw IllegalArgumentException("Неизвестное поле задачи")
            }
        }
        json.endObject()
        return TodoItemDto(
            requireNotNull(id) { "Отсутствует идентификатор" },
            requireNotNull(title) { "Отсутствует название" },
            requireNotNull(description) { "Отсутствует описание" },
            requireNotNull(completed) { "Отсутствует статус" },
        )
    }

    private fun readText(json: JsonReader, limit: Int): String {
        require(json.peek() == JsonToken.STRING) { "Ожидается строка" }
        return json.nextString().also { require(it.length <= limit) { "Поле слишком длинное" } }
    }

    companion object {
        private const val MAX_SOURCE_CHARS = 262_144
        internal const val MAX_TASKS = 1000
        private const val MAX_TITLE_CHARS = 200
        private const val MAX_DESCRIPTION_CHARS = 2000
        private val ID_PATTERN = Regex("[1-9][0-9]{0,9}")

        internal fun readBounded(reader: Reader): String {
            val result = StringBuilder()
            val buffer = CharArray(4096)
            while (true) {
                val count = reader.read(buffer)
                if (count < 0) break
                require(result.length + count <= MAX_SOURCE_CHARS) { "Файл задач слишком велик" }
                result.append(buffer, 0, count)
            }
            return result.toString()
        }
    }
}
