package com.example.todolist

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TodoUiTest {
    private val compose = createAndroidComposeRule<MainActivity>()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(ResetTodoPreferencesRule()).around(compose)

    private fun openTodos() {
        compose.onNodeWithTag("tab-todos").performClick()
        compose.waitUntil(7_000) {
            compose.onAllNodesWithTag("todo-progress").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithTag("tab-todos").assertIsSelected()
    }

    private fun scrollTo(tag: String) {
        compose.onNodeWithTag("todo-scroll").performScrollToNode(hasTestTag(tag))
    }

    @Test fun listShowsAllThreeJsonTasks() {
        openTodos()
        for ((id, title) in listOf(1 to "Купить молоко", 2 to "Позвонить маме", 3 to "Сделать ДЗ по Android")) {
            scrollTo("todo-card-$id")
            compose.onNodeWithText(title).assertIsDisplayed()
            compose.onNodeWithTag("todo-card-$id").assertExists()
        }
    }

    @Test fun checkboxChangesStatus() {
        openTodos()
        scrollTo("todo-card-1")
        val checkbox = compose.onNodeWithTag("todo-check-1")
        checkbox.assertIsOff().performClick()
        compose.waitUntil(7_000) {
            compose.onAllNodes(hasTestTag("todo-check-1") and isOn()).fetchSemanticsNodes().isNotEmpty()
        }
        checkbox.assertIsOn()
        scrollTo("todo-progress")
        compose.onNodeWithTag("todo-progress").assertTextEquals("Выполнено 2 из 3")
    }

    @Test fun navigationFollowsListDetailList() {
        openTodos()
        scrollTo("todo-card-1")
        compose.onNodeWithTag("todo-card-1").performClick()
        compose.onNodeWithTag("todo-detail").assertIsDisplayed()
        compose.onNodeWithText("2 литра, обезжиренное").assertIsDisplayed()
        compose.onNodeWithText("Не выполнена").assertIsDisplayed()
        compose.onNodeWithTag("tab-todos").assertIsSelected()
        compose.onNodeWithTag("todo-back").performClick()
        compose.onNodeWithTag("todo-list").assertIsDisplayed()
        scrollTo("todo-card-1")
        compose.onNodeWithTag("todo-card-1").assertIsDisplayed()
    }

    @Test fun completedFilterShowsOnlyCompletedStatus() {
        openTodos()
        scrollTo("filter-completed")
        compose.onNodeWithTag("filter-completed").performClick().assertIsSelected()
        scrollTo("todo-card-2")
        compose.onNodeWithTag("todo-check-2").assertIsOn()
        compose.onNodeWithTag("todo-card-1").assertDoesNotExist()
        compose.onNodeWithTag("todo-card-3").assertDoesNotExist()
    }

    @Test fun filterAndCompletionRemainAfterActivityRecreation() {
        openTodos()
        scrollTo("todo-card-1")
        compose.onNodeWithTag("todo-check-1").performClick()
        compose.waitUntil(7_000) {
            compose.onAllNodes(hasTestTag("todo-check-1") and isOn()).fetchSemanticsNodes().isNotEmpty()
        }
        scrollTo("filter-completed")
        compose.onNodeWithTag("filter-completed").performClick()
        compose.activityRule.scenario.recreate()
        compose.waitUntil(7_000) {
            compose.onAllNodesWithTag("todo-scroll").fetchSemanticsNodes().isNotEmpty()
        }
        scrollTo("filter-completed")
        compose.onNodeWithTag("filter-completed").assertIsSelected()
        scrollTo("todo-card-1")
        compose.onNodeWithTag("todo-check-1").assertIsOn()
    }
}
