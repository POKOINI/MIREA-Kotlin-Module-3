package com.example.todolist.data.local

/** Храним только отличия от значений файла assets/todos.json. */
interface TodoCompletionStore {
    fun read(): Map<Int, Boolean>
    fun write(overrides: Map<Int, Boolean>)
}

/** Заглушка для изолированных тестов и учебного сценария без Android. */
class InMemoryTodoCompletionStore(initial: Map<Int, Boolean> = emptyMap()) : TodoCompletionStore {
    private var values = initial.toMap()

    @Synchronized override fun read(): Map<Int, Boolean> = values.toMap()
    @Synchronized override fun write(overrides: Map<Int, Boolean>) {
        values = overrides.toMap()
    }
}

/**
 * Компактный версионированный формат: первая строка v1, затем id=0/1.
 * Одинаковые данные дают одинаковый результат; дубли и повреждения запрещены.
 */
internal object TodoCompletionCodec {
    private const val VERSION = "v1"
    private const val MAX_CHARS = 16_384
    private val ENTRY = Regex("([1-9][0-9]{0,9})=([01])")

    fun encode(values: Map<Int, Boolean>): String {
        require(values.size <= TodoJsonDataSource.MAX_TASKS && values.keys.all { it > 0 })
        return buildString {
            append(VERSION)
            values.toSortedMap().forEach { (id, done) ->
                append('\n').append(id).append('=').append(if (done) '1' else '0')
            }
        }.also { require(it.length <= MAX_CHARS) }
    }

    fun decode(raw: String): Map<Int, Boolean> {
        require(raw.length <= MAX_CHARS) { "Сохранённые отметки слишком велики" }
        val lines = raw.split('\n')
        require(lines.first() == VERSION && lines.size - 1 <= TodoJsonDataSource.MAX_TASKS) {
            "Неизвестный формат отметок"
        }
        val result = linkedMapOf<Int, Boolean>()
        for (line in lines.drop(1)) {
            val match = requireNotNull(ENTRY.matchEntire(line)) { "Некорректная сохранённая отметка" }
            val id = requireNotNull(match.groupValues[1].toIntOrNull()) { "Некорректный идентификатор" }
            val done = match.groupValues[2] == "1"
            require(result.put(id, done) == null) { "Повторяющаяся сохранённая отметка" }
        }
        return result.toMap()
    }
}
