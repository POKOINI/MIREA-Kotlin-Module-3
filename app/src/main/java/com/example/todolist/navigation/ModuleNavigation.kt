package com.example.todolist.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.todolist.presentation.ui.screen.*
import com.example.todolist.presentation.viewmodel.CounterViewModel
import com.example.todolist.presentation.viewmodel.TodoScreenState
import com.example.todolist.presentation.viewmodel.TodoViewModel

@Composable
fun ModuleNavigation(size: WindowWidthSizeClass, counter: CounterViewModel, todos: TodoViewModel) {
    val navigator = rememberNavController()
    val state by todos.state.collectAsStateWithLifecycle()
    Scaffold(bottomBar = {
        Surface(tonalElevation = 2.dp) {
            Row(Modifier.fillMaxWidth().navigationBarsPadding().padding(8.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                TextButton(onClick = {
                    if (!navigator.popBackStack("Home", false) && navigator.currentDestination?.route != "Home") {
                        navigator.navigate("Home") { launchSingleTop = true }
                    }
                }) { Text("Практики") }
                TextButton(onClick = {
                    if (navigator.currentDestination?.route != "List") {
                        navigator.navigate("List") {
                            popUpTo("Home") { inclusive = false }
                            launchSingleTop = true
                        }
                    }
                }, modifier = Modifier.testTag("tab-todos")) { Text("TodoList") }
            }
        }
    }) { insets ->
        NavHost(navigator, startDestination = "Home", modifier = Modifier.padding(insets)) {
            composable("Home") { AdaptiveHome(size, counter) { navigator.navigate("Details") } }
            composable("Details") { ExerciseDetails { navigator.popBackStack() } }
            composable("List") {
                TodoListScreen(
                    state = state, onOpen = { navigator.navigate("Detail/$it") },
                    onToggle = todos::toggle, onRetry = todos::load,
                )
            }
            composable("Detail/{id}", arguments = listOf(navArgument("id") { type = NavType.IntType })) { entry ->
                val id = entry.arguments?.getInt("id")
                val todo = (state as? TodoScreenState.Content)?.todos?.find { it.id == id }
                TodoDetailScreen(todo) { navigator.popBackStack() }
            }
        }
    }
}
