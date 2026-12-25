package com.example.todolist

import android.content.Context
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.todolist.data.local.PreferencesTodoCompletionStore
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PreferencesTodoCompletionStoreTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val preferences = context.getSharedPreferences("todo_completion_test_only", Context.MODE_PRIVATE)

    @Before fun clearBefore() { check(preferences.edit().clear().commit()) }
    @After fun clearAfter() { check(preferences.edit().clear().commit()) }

    @Test fun storedOverridesCanBeReadByAnotherAdapterInstance() {
        val writer = PreferencesTodoCompletionStore(preferences)
        val expected = mapOf(1 to true, 2 to false)
        writer.write(expected)
        val second = PreferencesTodoCompletionStore(preferences)
        assertEquals(expected, second.read())
        second.write(emptyMap())
        assertTrue(writer.read().isEmpty())
    }

    @Test fun invalidPreferenceTypeFailsExplicitly() {
        check(preferences.edit().putInt("overrides", 1).commit())
        assertThrows(IllegalArgumentException::class.java) {
            PreferencesTodoCompletionStore(preferences).read()
        }
    }
}
