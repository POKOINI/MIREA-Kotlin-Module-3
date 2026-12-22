# РТУ МИРЭА · Kotlin · Модуль 3

Приложение с двумя разделами: «Практики» (№1–6) и «TodoList» (№7–8).
Задачи читаются из `assets/todos.json`; флажки хранятся в памяти только до завершения процесса, что соответствует локальной заглушке задания.

## Проверка и материалы к отчёту

| № | Что реализовано | Как показать |
|---|---|---|
| 1 | `StudyCard`, `LazyColumn` / `items`, карточки `Image` + два `Text` | Открыть «Практики» и прокрутить список. |
| 2 | Светлая и тёмная палитры, Noto Sans из ресурсов, формы 6/14/24 dp | Сделать кадры приложения в светлом и тёмном режимах. |
| 3 | Шесть методов жизненного цикла; тег `MireaKotlinLifecycle` | Свернуть, открыть и повернуть приложение; показать Logcat с фильтром по тегу. |
| 4 | `CounterViewModel` и `StateFlow` | Три раза нажать «Увеличить», повернуть экран и увидеть 3. |
| 5 | Маршруты Home и Details в `NavHost` | Нажать «Открыть Details», показать текст, вернуться. |
| 6 | `calculateWindowSizeClass` и `when` по ширине | Compact: элементы вертикально; Medium/Expanded: две колонки. |
| 7 | Data, Domain, Presentation; JSON → репозиторий → use cases → ViewModel → UI | Открыть TodoList, отметить задачу, открыть её карточку, вернуться. |
| 8 | Два теста use cases и три теста интерфейса | Прогнать команды ниже; в отчёт включить реальный вывод и ссылку на отдельный репозиторий. |

## Запуск

В Android Studio открыть эту папку как проект и запустить конфигурацию `app`. Требуется Android SDK Platform 37,
Build-Tools 36.0.0, JDK 17+ и Gradle 9.4.1 (совместимость: [официальная справка AGP 9.2](https://developer.android.com/build/releases/agp-9-2-0-release-notes)).
Из этой папки в PowerShell (версия Gradle закреплена в wrapper):

```powershell
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest :app:assembleDebugAndroidTest
# Для выполнения UI-тестов необходимо подключённое устройство или запущенный AVD:
.\gradlew.bat :app:connectedDebugAndroidTest
```

## Границы проверки

Материал занятия №2 отдельно требует экспорт из [Material Theme Builder](https://material-foundation.github.io/material-theme-builder/).
Текущая палитра рассчитана официальной [Material Color Utilities](https://github.com/material-foundation/material-color-utilities) 0.4.0: seed `#365E8E`, `SchemeTonalSpot`, контраст 0. Исходные токены сохранены в `design/material-color-utilities.json`; реальный ZIP-экспорт Jetpack Compose из веб-конструктора сохранён в `design/material-theme.zip`. CRC архива проверена; 70 общих цветовых ролей полностью совпадают с используемыми в приложении, две дополнительные роли surfaceTint заданы отдельно. Noto Sans: [семейство](https://fonts.google.com/noto/specimen/Noto+Sans), [исходные файлы](https://github.com/notofonts/noto-fonts); лицензия в `licenses`.
Проверка 22.12.2026: 2 JVM-теста прошли; Gradle connectedDebugAndroidTest — 4/4 (3 функциональных UI-теста и 1 проверка для получения скриншотов), 0 ошибок, 0 пропусков.

