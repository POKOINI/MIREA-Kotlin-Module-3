package com.example.todolist

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TodoUiTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    private fun openTodos() {
        compose.onNodeWithTag("tab-todos").performClick()
        compose.waitUntil(7_000) {
            compose.onAllNodesWithTag("todo-card-1").fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test fun listShowsAllThreeJsonTasks() {
        openTodos()
        for ((id, title) in listOf(1 to "Купить молоко", 2 to "Позвонить маме", 3 to "Сделать ДЗ по Android")) {
            compose.onNodeWithTag("todo-scroll").performScrollToNode(hasTestTag("todo-card-$id"))
            compose.onNodeWithText(title).assertIsDisplayed()
            compose.onNodeWithTag("todo-card-$id").assertExists()
        }
    }

    @Test fun checkboxChangesStatus() {
        openTodos()
        val checkbox = compose.onNodeWithTag("todo-check-1")
        checkbox.assertIsOff().performClick()
        compose.waitUntil(7_000) {
            compose.onAllNodes(hasTestTag("todo-check-1") and isOn()).fetchSemanticsNodes().isNotEmpty()
        }
        checkbox.assertIsOn()
    }

    @Test fun navigationFollowsListDetailList() {
        openTodos()
        compose.onNodeWithTag("todo-card-1").performClick()
        compose.onNodeWithTag("todo-detail").assertIsDisplayed()
        compose.onNodeWithText("2 литра, обезжиренное").assertIsDisplayed()
        compose.onNodeWithText("Не выполнена").assertIsDisplayed()
        compose.onNodeWithTag("todo-back").performClick()
        compose.onNodeWithTag("todo-list").assertIsDisplayed()
        compose.onNodeWithTag("todo-card-1").assertIsDisplayed()
    }
}
