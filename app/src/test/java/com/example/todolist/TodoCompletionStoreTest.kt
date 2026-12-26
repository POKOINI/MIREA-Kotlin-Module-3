package com.example.todolist

import com.example.todolist.data.local.TodoCompletionCodec
import org.junit.Assert.*
import org.junit.Test

class TodoCompletionStoreTest {
    @Test fun `codec sorts ids and round trips completion values`() {
        val expected = mapOf(10 to false, 1 to true)
        val encoded = TodoCompletionCodec.encode(expected)
        assertEquals("v1\n1=1\n10=0", encoded)
        assertEquals(expected, TodoCompletionCodec.decode(encoded))
        assertEquals(emptyMap<Int, Boolean>(), TodoCompletionCodec.decode(TodoCompletionCodec.encode(emptyMap())))
    }

    @Test fun `corrupt versions entries and repeated ids are refused`() {
        listOf("", "v2", "v1\n1=2", "v1\n0=1", "v1\n01=1",
            "v1\n1=1\n1=0", "v1\n2147483648=1", "v1\n1=1\n", "v1\n x=0").forEach {
                assertThrows(IllegalArgumentException::class.java) { TodoCompletionCodec.decode(it) }
            }
    }

    @Test fun `invalid key and count cannot be persisted`() {
        assertThrows(IllegalArgumentException::class.java) { TodoCompletionCodec.encode(mapOf(-1 to true)) }
        assertThrows(IllegalArgumentException::class.java) { TodoCompletionCodec.encode((1..1001).associateWith { true }) }
    }
}
