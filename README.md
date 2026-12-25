# Kotlin · Модуль 3

Учебное Android-приложение на Jetpack Compose. Раздел «Практики» показывает
списки, тему, жизненный цикл, состояние, навигацию и адаптивный макет. Раздел
«TodoList» объединяет эти навыки в небольшой локальный список задач.

Три исходные задачи загружаются из `assets/todos.json`. Отметки сохраняются
на устройстве; новые поля в исходный JSON не записываются. Интернет для
работы приложения не нужен.

## Восемь практических заданий

| № | Что реализовано | Как проверить |
|---|---|---|
| 1 | `StudyCard`, `LazyColumn` / `items`, карточки с изображением и текстами | Открыть «Практики», прокрутить восемь карточек. |
| 2 | Светлая и тёмная палитры, Noto Sans, формы 6/14/24 dp | Переключить системную тему. |
| 3 | Шесть методов жизненного цикла Activity | Свернуть, открыть и повернуть приложение; фильтр Logcat `MireaKotlinLifecycle`. |
| 4 | `CounterViewModel` и `StateFlow` | Нажать «Увеличить» трижды и повернуть экран: значение остаётся 3. |
| 5 | `NavHost`, маршруты Home и Details | Открыть Details, затем вернуться. |
| 6 | `calculateWindowSizeClass` и `when` по ширине | Compact — вертикальная компоновка, Medium/Expanded — две колонки. |
| 7 | Data, Domain, Presentation; JSON → репозиторий → use cases → ViewModel → UI | Открыть TodoList, изменить отметку, проверить детальную карточку и открыть приложение снова. |
| 8 | JUnit и Compose UI tests | Запустить проверки ниже, сохранить фактические результаты. |

В TodoList можно переключать фильтры, видеть число выполненных задач и
открывать карточку с описанием. Ошибка загрузки имеет отдельный экран с
повторной попыткой. Если не удалось завершить изменение, ранее загруженный
список остаётся доступен, а повторная загрузка не переключает отметку ещё раз.

## Запуск

В Android Studio открыть корень репозитория и конфигурацию `app`. Требуются
Android SDK Platform 37.0 (`platforms;android-37.0`), Build-Tools 36.0.0 и JDK 17+.
Версии AGP 9.2.0, Kotlin 2.2.10 и Gradle 9.4.1 закреплены в проекте
([совместимость AGP](https://developer.android.com/build/releases/agp-9-2-0-release-notes)).

**Windows:**

```powershell
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest :app:lintDebug :app:assembleDebugAndroidTest
.\gradlew.bat :app:connectedDebugAndroidTest
```

**Linux / macOS:**

```sh
./gradlew :app:assembleDebug :app:testDebugUnitTest :app:lintDebug :app:assembleDebugAndroidTest
./gradlew :app:connectedDebugAndroidTest
```

Для `connectedDebugAndroidTest` необходим подключённый Android или AVD.
Workflow GitHub Actions настроен на сборку APK и тестового APK, JVM-тесты и Android Lint;
отчёты сохраняются как артефакты выполнения. UI-тесты требуют устройства и
запускаются отдельно.

## Устройство приложения

```text
assets/todos.json → TodoJsonDataSource → JsonTodoRepository
                                       ↕
                             TodoCompletionStore
                                       ↓
                             Domain use cases
                                       ↓
                        TodoViewModel / StateFlow
                                       ↓
                      Compose UI + Navigation Compose
```

- **Data.** Отдельный Android-адаптер чтения assets, строгая проверка типов,
  обязательных полей, размера и уникальности ID. Репозиторий выполняет операции
  на IO и сериализует изменения через Mutex.
- **Domain.** Модель задачи, интерфейс репозитория и два use case.
- **Presentation.** ViewModel владеет состоянием через `viewModelScope`, а
  контроллер состояния обрабатывает загрузку, ошибки, изменение отметки и повтор.
  Compose получает состояние через lifecycle-aware collection.
- **Хранение.** В `SharedPreferences` записываются только отличия от исходных
  отметок в JSON. Сначала подтверждается запись, затем меняется кэш; при отказе
  интерфейс не сообщает об успехе. Есть отдельное in-memory хранилище для
  изолированной учебной проверки. Решение рассчитано на один экземпляр
  репозитория в процессе приложения, а не многопроцессные транзакции.
- **Ограничения.** Повреждённые сохранённые данные не принимаются автоматически.
  В крайнем случае очистка данных приложения в настройках Android удалит
  все локальные отметки и вернёт исходный учебный список.

## Проверки и оформление

Ветки исходного задания и расширенной реализации следует сравнивать отдельно.
Проверка 22.12.2026 относилась к первоначальной реализации: 2 JVM-теста и
4/4 instrumented теста (3 функциональных и 1 для получения кадров).

Проверка расширенного JVM-слоя 26.12.2026: **29/29 JUnit-тестов, exit 0**,
компилятор Kotlin 2.2.10, JVM target 17, Gson 2.13.2 и coroutines 1.10.2,
без Android SDK. Повторяемая команда, границы проверок и таблица сценариев:
[docs/TESTING.md](docs/TESTING.md). Полная Android-сборка, Lint и запуск
instrumented тестов этой редакции в данном прогоне не выполнялись.

Учебная тема рассчитана официальной
[Material Color Utilities](https://github.com/material-foundation/material-color-utilities)
0.4.0: seed `#365E8E`, SchemeTonalSpot, контраст 0.
Токены и ZIP-экспорт Material Theme Builder сохранены в `design/`;
[Material Theme Builder](https://material-foundation.github.io/material-theme-builder/).
Шрифт [Noto Sans](https://fonts.google.com/noto/specimen/Noto+Sans), лицензия
в `licenses/Noto-Sans-OFL.txt`. Снимки `M3Evidence` создаются на реальном
устройстве или эмуляторе и не заменяются статическими изображениями.
