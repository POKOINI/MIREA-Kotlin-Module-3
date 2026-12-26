package com.example.todolist.presentation.ui.screen

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.todolist.R
import com.example.todolist.presentation.viewmodel.CounterViewModel

data class StudyCard(val title: String, val description: String, @DrawableRes val imageRes: Int)

private val courseCards = listOf(
    StudyCard("01 · Списки", "Ленивая вертикальная прокрутка", R.drawable.ic_course),
    StudyCard("02 · Тема", "Цвета, формы и Noto Sans", R.drawable.ic_course),
    StudyCard("03 · Жизненный цикл", "Шесть колбэков, один тег в Logcat", R.drawable.ic_course),
    StudyCard("04 · Состояние", "Счётчик хранится в ViewModel", R.drawable.ic_course),
    StudyCard("05 · Навигация", "Home и Details в NavHost", R.drawable.ic_course),
    StudyCard("06 · Адаптивность", "Макет зависит от ширины окна", R.drawable.ic_course),
    StudyCard("07 · TodoList", "Данные, логика и представление", R.drawable.ic_course),
    StudyCard("08 · Тесты", "Unit и Compose UI", R.drawable.ic_course),
)

@Composable
fun ExerciseList(modifier: Modifier = Modifier) {
    LazyColumn(
        modifier = modifier.testTag("study-cards"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        items(courseCards, key = { it.title }) { item ->
            Card(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(item.imageRes),
                        contentDescription = null,
                        modifier = Modifier.size(56.dp),
                    )
                    Column(Modifier.padding(start = 12.dp).weight(1f)) {
                        Text(item.title, style = MaterialTheme.typography.titleMedium)
                        Text(item.description, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}

@Composable
private fun CounterPanel(counter: CounterViewModel, onDetails: () -> Unit, modifier: Modifier = Modifier) {
    val count by counter.count.collectAsStateWithLifecycle()
    Column(modifier.verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Home · Модуль 3", style = MaterialTheme.typography.headlineLarge)
        Text("Счётчик: $count", modifier = Modifier.testTag("counter"))
        OutlinedButton(onClick = counter::increment) { Text("Увеличить") }
        Button(onClick = onDetails) { Text("Открыть Details") }
    }
}

@Composable
fun AdaptiveHome(size: WindowWidthSizeClass, counter: CounterViewModel, onDetails: () -> Unit) {
    when (size) {
        WindowWidthSizeClass.Compact -> CompactHome(counter, onDetails)
        WindowWidthSizeClass.Medium, WindowWidthSizeClass.Expanded -> Row(
            Modifier.fillMaxSize().testTag("wide-layout"),
        ) {
            ExerciseList(Modifier.weight(1f).fillMaxHeight())
            VerticalDivider(Modifier.fillMaxHeight())
            CounterPanel(counter, onDetails, Modifier.weight(1f))
        }
        else -> CompactHome(counter, onDetails)
    }
}

@Composable
private fun CompactHome(counter: CounterViewModel, onDetails: () -> Unit) {
    BoxWithConstraints(Modifier.fillMaxSize().testTag("compact-layout")) {
        val panelHeight = maxHeight * 0.6f
        Column(Modifier.fillMaxSize()) {
            // Список сохраняет доступное место и при низком окне; панель сама прокручивается.
            CounterPanel(counter, onDetails, Modifier.heightIn(max = panelHeight))
            ExerciseList(Modifier.fillMaxWidth().weight(1f))
        }
    }
}

@Composable
fun ExerciseDetails(onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Details", style = MaterialTheme.typography.headlineLarge)
        Text("Этот экран открыт маршрутом Navigation Compose из Home.")
        OutlinedButton(onClick = onBack) { Text("Назад") }
    }
}
