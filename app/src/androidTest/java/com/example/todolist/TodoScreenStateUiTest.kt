package com.example.todolist

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.todolist.presentation.ui.screen.TodoDetailScreen
import com.example.todolist.presentation.ui.screen.TodoListScreen
import com.example.todolist.presentation.ui.theme.ModuleTheme
import com.example.todolist.presentation.viewmodel.TodoScreenState
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TodoScreenStateUiTest {
    @get:Rule val compose = createComposeRule()

    @Test fun loadErrorShowsRetryAndInvokesCallback() {
        var retries = 0
        compose.setContent {
            ModuleTheme {
                TodoListScreen(TodoScreenState.Error, {}, {}, { retries++ })
            }
        }
        compose.onNodeWithText("Не удалось загрузить задачи").assertIsDisplayed()
        compose.onNodeWithTag("todo-retry").performClick()
        compose.runOnIdle { assertEquals(1, retries) }
    }

    @Test fun emptySourceShowsEmptyState() {
        compose.setContent {
            ModuleTheme {
                TodoListScreen(TodoScreenState.Content(emptyList()), {}, {}, {})
            }
        }
        compose.onNodeWithTag("todo-scroll").performScrollToNode(hasTestTag("todo-empty"))
        compose.onNodeWithTag("todo-empty").assertTextEquals("Задач пока нет")
    }

    @Test fun detailLoadingIsNotMistakenForMissingTask() {
        compose.setContent {
            ModuleTheme {
                TodoDetailScreen(TodoScreenState.Loading, 1, {}, {})
            }
        }
        compose.onNodeWithText("Загрузка задач…").assertIsDisplayed()
        compose.onNodeWithText("Задача не найдена").assertDoesNotExist()
    }

    @Test fun missingTaskIsShownOnlyAfterLoad() {
        compose.setContent {
            ModuleTheme {
                TodoDetailScreen(TodoScreenState.Content(emptyList()), 1, {}, {})
            }
        }
        compose.onNodeWithText("Задача не найдена").assertIsDisplayed()
        compose.onNodeWithTag("todo-back").assertIsDisplayed()
    }
}
