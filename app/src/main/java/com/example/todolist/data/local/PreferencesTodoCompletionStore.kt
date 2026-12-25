package com.example.todolist.data.local

import android.content.Context
import android.content.SharedPreferences
import java.io.IOException

/**
 * Адаптер Android для локальных отметок. Запись выполняется репозиторием на IO.
 * commit() нужен вместо apply(): ошибка записи должна дойти до интерфейса.
 */
class PreferencesTodoCompletionStore(private val preferences: SharedPreferences) : TodoCompletionStore {
    constructor(context: Context) : this(
        context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE),
    )

    override fun read(): Map<Int, Boolean> {
        val raw = try {
            preferences.getString(KEY, null)
        } catch (e: ClassCastException) {
            throw IllegalArgumentException("Некорректный тип сохранённых отметок", e)
        }
        return if (raw == null) emptyMap() else TodoCompletionCodec.decode(raw)
    }

    override fun write(overrides: Map<Int, Boolean>) {
        val raw = TodoCompletionCodec.encode(overrides)
        val previous = preferences.getString(KEY, null)
        if (!preferences.edit().putString(KEY, raw).commit()) {
            // SharedPreferences обновляет свое значение в памяти до записи на диск.
            // Поэтому после отказа возвращаем прежнее значение в памяти (best effort).
            val restore = preferences.edit()
            if (previous == null) restore.remove(KEY) else restore.putString(KEY, previous)
            restore.commit()
            throw IOException("Не удалось сохранить отметки")
        }
    }

    companion object {
        const val PREFERENCES_NAME = "todo_completion_v1"
        private const val KEY = "overrides"
    }
}
