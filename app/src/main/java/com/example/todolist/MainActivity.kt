package com.example.todolist

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.todolist.data.local.todoAssetDataSource
import com.example.todolist.data.local.PreferencesTodoCompletionStore
import com.example.todolist.data.repository.JsonTodoRepository
import com.example.todolist.domain.usecase.GetTodosUseCase
import com.example.todolist.domain.usecase.ToggleTodoUseCase
import com.example.todolist.navigation.ModuleNavigation
import com.example.todolist.presentation.ui.theme.ModuleTheme
import com.example.todolist.presentation.viewmodel.CounterViewModel
import com.example.todolist.presentation.viewmodel.TodoViewModel

class MainActivity : ComponentActivity() {
    private val counter by viewModels<CounterViewModel>()
    private val todos by viewModels<TodoViewModel> {
        viewModelFactory {
            initializer {
                val repository = JsonTodoRepository(
                    source = todoAssetDataSource(applicationContext),
                    completionStore = PreferencesTodoCompletionStore(applicationContext),
                )
                TodoViewModel(GetTodosUseCase(repository), ToggleTodoUseCase(repository))
            }
        }
    }

    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "onCreate")
        enableEdgeToEdge()
        setContent {
            val width = calculateWindowSizeClass(this).widthSizeClass
            ModuleTheme { ModuleNavigation(width, counter, todos) }
        }
    }
    override fun onStart() { super.onStart(); Log.d(TAG, "onStart") }
    override fun onResume() { super.onResume(); Log.d(TAG, "onResume") }
    override fun onPause() { super.onPause(); Log.d(TAG, "onPause") }
    override fun onStop() { super.onStop(); Log.d(TAG, "onStop") }
    override fun onDestroy() { super.onDestroy(); Log.d(TAG, "onDestroy") }

    companion object { const val TAG = "MireaKotlinLifecycle" }
}
