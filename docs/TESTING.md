# Проверка модуля 3

**Кратко:** основной путь — Gradle с Android SDK. Отдельная JVM-проверка
позволяет выполнить тесты логики без эмулятора и без Android SDK. Её результат
не является результатом Android-сборки, Lint или Compose UI.

## Матрица

| Область | Проверки |
|---|---|
| Исходные задания | `TodoUseCasesTest` — чтение трёх задач, обратимое переключение отметки; 2 |
| JSON | `TodoJsonDataSourceTest` — строгая схема, пустой массив, типы, ID, дубли, лимиты текста, количества и чтения; 9 |
| Сохранённые отметки | `TodoCompletionStoreTest` — каноническое кодирование, повтор ID, версия, недопустимые значения; 3 |
| Репозиторий | `JsonTodoRepositoryTest` — новый экземпляр, обновление исходных задач, отказ записи, неизвестный ID, конкурентные запросы и повтор после ошибок; 7 |
| Фильтры | `TodoFilterTest` — порядок, выбранный статус, пустое множество; 2 |
| Состояние | `TodoStateControllerTest` — загрузка, ошибка, retry, состояние занятой операции, отказ, очередность и отмена; 6 |
| Android UI | `TodoUiTest` — список, checkbox, прогресс, маршрут, фильтр, пересоздание Activity; 5 |
| Android-хранилище | `PreferencesTodoCompletionStoreTest` — запись/чтение в другом экземпляре адаптера и неверный тип; 2 |
| UI-состояния | `TodoScreenStateUiTest` — ошибка/retry, пустое состояние, загрузка/отсутствие задачи; 4 |
| Снимки | `M3Evidence` — кадры реального запущенного приложения, а не отдельный тест качества дизайна; 1 |

Android UI-тесты сбрасывают учебные отметки до запуска своей Activity и после
её закрытия. Проверка пересоздания Activity не является проверкой завершения
процесса; отдельный тест адаптера проверяет сохранённые значения в другом
экземпляре, а тест репозитория проверяет восстановление через его интерфейс.

## Команды проверок

```sh
# SDK Platform 37.0, Build-Tools 36.0.0, JDK 17+
./gradlew :app:testDebugUnitTest :app:lintDebug :app:assembleDebug :app:assembleDebugAndroidTest

# Подключённый телефон или AVD
./gradlew :app:connectedDebugAndroidTest

# Только функциональные instrumented tests
./gradlew :app:connectedDebugAndroidTest \
  -Pandroid.testInstrumentationRunnerArguments.class=com.example.todolist.TodoUiTest,com.example.todolist.TodoScreenStateUiTest,com.example.todolist.PreferencesTodoCompletionStoreTest

# Только получение кадров
./gradlew :app:connectedDebugAndroidTest \
  -Pandroid.testInstrumentationRunnerArguments.class=com.example.todolist.M3Evidence
```

Для Windows используется `.\gradlew.bat`. Снимки от `M3Evidence` сохраняются
во внутренний каталог приложения `files/m3-evidence`. Сначала нужно выполнить
сам тест на устройстве; для debug-сборки их можно получить командой, например:

```sh
adb exec-out run-as com.example.todolist cat files/m3-evidence/01-home.png > 01-home.png
```

## Отдельная JVM-проверка без Android SDK

Скрипт `tools/run-pure-jvm-tests.sh` использует два уже подготовленных каталога
JAR-файлов. Он проверяет их SHA-256, компилирует реальные исходники, запускает
JUnit и удаляет собственный временный каталог. Интернет не используется.
Требуются Java 17+ и стандартные Unix-утилиты `sha256sum`, `mktemp`.

```sh
tools/run-pure-jvm-tests.sh /path/to/compiler-cache /path/to/runtime-cache
```

Содержимое каталогов задаётся файлами `tools/jvm-compiler.sha256` и
`tools/jvm-runtime.sha256`. Источник артефактов — [Maven Central](https://repo.maven.apache.org/maven2/).
Отдельно проверены опубликованные SHA-1 при получении файлов; в скрипте
закреплены вычисленные SHA-256.

Версии: Kotlin Compiler/Stdlib 2.2.10, Kotlin Reflect 1.6.10 и coroutines 1.8.0
(зависимости самого компилятора), JUnit 4.13.2, Hamcrest 1.3, JetBrains
Annotations 13.0; Gson 2.13.2, coroutines-core-jvm и coroutines-test-jvm 1.10.2
(зависимости приложения и тестов). Android-адаптеры, Compose, Activity,
ViewModel и ресурсы не входят в самостоятельную JVM-компиляцию.

## Фактический результат

26.12.2026: проверка SHA-256 всех 12 JAR-файлов, компиляция Kotlin
2.2.10 (JVM target 17) и JUnit Core, **29 тестов, 0 ошибок, exit 0**.
JUnit сообщил 0.165 с. Вывод: `OK (29 tests)`.

Android SDK и подключённого устройства в этой проверке не было, поэтому
Gradle Android, Lint, instrumentation, визуальная приёмка и покрытие строк
не измерялись. Статус GitHub Actions следует смотреть по конкретному
коммиту, а не выводить из самостоятельного JVM-прогона.
