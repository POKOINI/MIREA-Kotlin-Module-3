package com.example.todolist.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.todolist.R
import com.example.todolist.presentation.ui.screen.*
import com.example.todolist.presentation.viewmodel.CounterViewModel
import com.example.todolist.presentation.viewmodel.TodoViewModel

@Composable
fun ModuleNavigation(size: WindowWidthSizeClass, counter: CounterViewModel, todos: TodoViewModel) {
    val navigator = rememberNavController()
    val state by todos.state.collectAsStateWithLifecycle()
    val entry by navigator.currentBackStackEntryAsState()
    val onTodoTab = entry?.destination?.route?.let { it == "List" || it.startsWith("Detail/") } == true
    Scaffold(bottomBar = {
        NavigationBar {
            NavigationBarItem(
                selected = !onTodoTab,
                onClick = {
                    if (!navigator.popBackStack("Home", false) && navigator.currentDestination?.route != "Home") {
                        navigator.navigate("Home") { launchSingleTop = true }
                    }
                },
                icon = { Icon(painterResource(R.drawable.ic_practice_tab), contentDescription = null) },
                label = { Text("Практики") },
                modifier = Modifier.testTag("tab-practice"),
            )
            NavigationBarItem(
                selected = onTodoTab,
                onClick = {
                    if (!onTodoTab) {
                        navigator.navigate("List") {
                            popUpTo("Home") { inclusive = false }
                            launchSingleTop = true
                        }
                    } else if (navigator.currentDestination?.route != "List") {
                        navigator.popBackStack("List", false)
                    }
                },
                icon = { Icon(painterResource(R.drawable.ic_todo_tab), contentDescription = null) },
                label = { Text("TodoList") },
                modifier = Modifier.testTag("tab-todos"),
            )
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
                TodoDetailScreen(state, id, onBack = { navigator.popBackStack() }, onRetry = todos::load)
            }
        }
    }
}
