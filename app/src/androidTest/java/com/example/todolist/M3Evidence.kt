package com.example.todolist

import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.graphics.Bitmap
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith

/** Run explicitly with -e class com.example.todolist.M3Evidence; output is not mocked. */
@RunWith(AndroidJUnit4::class)
class M3Evidence {
    private val compose = createAndroidComposeRule<MainActivity>()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(ResetTodoPreferencesRule()).around(compose)

    private fun capture(fileName: String) {
        compose.waitForIdle()
        val instrument = InstrumentationRegistry.getInstrumentation()
        val folder = File(instrument.targetContext.filesDir, "m3-evidence").apply { mkdirs() }
        // The system compositor can present an older frame after Compose settles.
        android.os.SystemClock.sleep(900)
        val bitmap = checkNotNull(instrument.uiAutomation.takeScreenshot())
        try {
            File(folder, "$fileName.png").outputStream().use {
                check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it))
            }
        } finally {
            bitmap.recycle()
        }
    }

    @Test fun captureActualAppScreens() {
        compose.onNodeWithTag("study-cards").assertIsDisplayed()
        capture("01-home")
        compose.onNodeWithTag("study-cards").performScrollToIndex(7)
        compose.onNodeWithText("08 · Тесты").assertIsDisplayed()
        capture("02-list-scrolled")
        compose.onNodeWithTag("study-cards").performScrollToIndex(0)
        repeat(3) { compose.onNodeWithText("Увеличить").performClick() }
        compose.onNodeWithText("Счётчик: 3").assertIsDisplayed()
        capture("03-counter-before")
        val initial = compose.activity.requestedOrientation
        val initialConfiguration = compose.activity.resources.configuration.orientation
        try {
            compose.activityRule.scenario.onActivity {
                it.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
            }
            compose.waitUntil(7_000) {
                compose.activity.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
            }
            compose.onNodeWithText("Счётчик: 3").assertIsDisplayed()
            capture("04-counter-landscape")
        } finally {
            compose.activityRule.scenario.onActivity { it.requestedOrientation = initial }
            compose.waitUntil(7_000) {
                compose.activity.resources.configuration.orientation == initialConfiguration
            }
        }
        compose.onNodeWithText("Открыть Details").performClick()
        compose.onNodeWithText("Details").assertIsDisplayed()
        capture("05-details")
        compose.onNodeWithText("Назад").performClick()
        compose.onNodeWithTag("tab-todos").performClick()
        compose.waitUntil(7_000) {
            compose.onAllNodesWithTag("todo-progress").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithTag("todo-scroll").performScrollToIndex(0)
        capture("06-todo-list")
        compose.onNodeWithTag("todo-scroll").performScrollToNode(hasTestTag("todo-card-1"))
        compose.onNodeWithTag("todo-check-1").performClick()
        compose.waitUntil(7_000) {
            compose.onAllNodes(hasTestTag("todo-check-1") and isOn()).fetchSemanticsNodes().isNotEmpty()
        }
        capture("07-todo-checked")
        compose.onNodeWithTag("todo-card-1").performClick()
        compose.onNodeWithTag("todo-detail").assertIsDisplayed()
        compose.onNodeWithText("Выполнена").assertIsDisplayed()
        capture("08-todo-detail")
    }
}
