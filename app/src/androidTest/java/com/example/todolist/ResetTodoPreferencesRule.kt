package com.example.todolist

import android.content.Context
import androidx.test.platform.app.InstrumentationRegistry
import com.example.todolist.data.local.PreferencesTodoCompletionStore
import org.junit.rules.ExternalResource

/** Каждый UI-тест начинает работу с исходными тремя задачами. */
internal class ResetTodoPreferencesRule : ExternalResource() {
    private fun reset() {
        val target = InstrumentationRegistry.getInstrumentation().targetContext
        check(target.getSharedPreferences(PreferencesTodoCompletionStore.PREFERENCES_NAME, Context.MODE_PRIVATE)
            .edit().clear().commit())
    }

    override fun before() = reset()
    override fun after() = reset()
}
