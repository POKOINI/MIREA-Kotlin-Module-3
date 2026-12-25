package com.example.todolist

import com.example.todolist.data.local.TodoJsonDataSource
import java.io.StringReader
import org.junit.Assert.*
import org.junit.Test

class TodoJsonDataSourceTest {
    private val item = """{"id":1,"title":"Задача","description":"Описание","isCompleted":false}"""
    private fun read(raw: String) = TodoJsonDataSource { raw }.getTodos()
    private fun reject(raw: String) {
        assertThrows(IllegalArgumentException::class.java) { read(raw) }
    }

    @Test fun `valid source preserves text and completion`() {
        val task = read("[$item]").single()
        assertEquals(1, task.id)
        assertEquals("Задача", task.title)
        assertEquals("Описание", task.description)
        assertFalse(task.isCompleted)
    }

    @Test fun `empty list is valid`() { assertTrue(read("[]").isEmpty()) }

    @Test fun `root must be a complete array`() {
        listOf("null", "{}", "[", "[] true", "/* comment */[]", "[true]").forEach(::reject)
    }

    @Test fun `ids must be unique positive integers`() {
        listOf("0", "-1", "1.5", "1e2", "2147483648", "\"1\"").forEach {
            reject("[" + item.replace("\"id\":1", "\"id\":$it") + "]")
        }
        reject("[$item,$item]")
    }

    @Test fun `fields are required and cannot repeat`() {
        reject("[" + item.replace("\"description\":\"Описание\",", "") + "]")
        reject("[" + item.replace("\"id\":1", "\"id\":1,\"id\":2") + "]")
        reject("[" + item.replace("\"id\":1", "\"id\":1,\"unknown\":true") + "]")
    }

    @Test fun `invalid primitive types and blank title are rejected`() {
        listOf("null", "1", "true", "\"\"", "\"   \"").forEach {
            reject("[" + item.replace("\"Задача\"", it) + "]")
        }
        reject("[" + item.replace("\"Описание\"", "null") + "]")
        reject("[" + item.replace("false", "\"false\"") + "]")
    }

    @Test fun `text and payload sizes are bounded`() {
        assertEquals(200, read("[" + item.replace("Задача", "x".repeat(200)) + "]").single().title.length)
        reject("[" + item.replace("Задача", "x".repeat(201)) + "]")
        assertEquals(2000, read("[" + item.replace("Описание", "x".repeat(2000)) + "]").single().description.length)
        reject("[" + item.replace("Описание", "x".repeat(2001)) + "]")
        reject(" ".repeat(262145))
    }

    @Test fun `task count is bounded`() {
        val tasks = (1..1001).map { item.replace("\"id\":1", "\"id\":$it") }
        assertEquals(1000, read(tasks.take(1000).joinToString(",", "[", "]")).size)
        reject(tasks.joinToString(",", "[", "]"))
    }
    @Test fun `asset reader stops at bounded input size`() {
        val exact = " ".repeat(262144)
        assertEquals(exact.length, TodoJsonDataSource.readBounded(StringReader(exact)).length)
        assertThrows(IllegalArgumentException::class.java) {
            TodoJsonDataSource.readBounded(StringReader(exact + "x"))
        }
    }

}
