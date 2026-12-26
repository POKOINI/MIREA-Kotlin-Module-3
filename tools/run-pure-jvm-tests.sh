#!/bin/sh
# Проверка JVM-слоя без SDK и без загрузки зависимостей.
set -eu

if [ "$#" -ne 2 ]; then
    echo "Usage: $0 COMPILER_CACHE RUNTIME_CACHE" >&2
    exit 2
fi
root=$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)
compiler=$(CDPATH= cd -- "$1" && pwd)
runtime=$(CDPATH= cd -- "$2" && pwd)
(cd "$compiler" && sha256sum -c "$root/tools/jvm-compiler.sha256")
(cd "$runtime" && sha256sum -c "$root/tools/jvm-runtime.sha256")

out=$(mktemp -d)
trap 'rm -rf "$out"' 0 1 2 15

compiler_cp="$compiler/kotlin-compiler-embeddable-2.2.10.jar:$compiler/kotlin-stdlib-2.2.10.jar:$compiler/kotlin-reflect-1.6.10.jar:$compiler/kotlin-script-runtime-2.2.10.jar:$compiler/kotlin-daemon-embeddable-2.2.10.jar:$compiler/annotations-13.0.jar:$compiler/kotlinx-coroutines-core-jvm-1.8.0.jar"
runtime_cp="$compiler/kotlin-stdlib-2.2.10.jar:$compiler/junit-4.13.2.jar:$compiler/hamcrest-core-1.3.jar:$compiler/annotations-13.0.jar:$runtime/gson-2.13.2.jar:$runtime/kotlinx-coroutines-core-jvm-1.10.2.jar:$runtime/kotlinx-coroutines-test-jvm-1.10.2.jar"

cd "$root"
base=app/src/main/java/com/example/todolist
tests=app/src/test/java/com/example/todolist
java -Djava.io.tmpdir="$out" -cp "$compiler_cp" org.jetbrains.kotlin.cli.jvm.K2JVMCompiler \
    -no-stdlib -no-reflect -jvm-target 17 -classpath "$runtime_cp" -d "$out/tests.jar" \
    "$base/data/local/TodoJsonDataSource.kt" \
    "$base/data/local/TodoCompletionStore.kt" \
    "$base/data/model/TodoItemDto.kt" \
    "$base/data/repository/JsonTodoRepository.kt" \
    "$base/domain/model/TodoItem.kt" \
    "$base/domain/repository/TodoRepository.kt" \
    "$base/domain/usecase/GetTodosUseCase.kt" \
    "$base/domain/usecase/ToggleTodoUseCase.kt" \
    "$base/presentation/ui/screen/TodoFilter.kt" \
    "$base/presentation/viewmodel/TodoStateController.kt" \
    "$tests/TodoUseCasesTest.kt" \
    "$tests/TodoJsonDataSourceTest.kt" \
    "$tests/TodoCompletionStoreTest.kt" \
    "$tests/JsonTodoRepositoryTest.kt" \
    "$tests/TodoFilterTest.kt" \
    "$tests/TodoStateControllerTest.kt"

java -cp "$out/tests.jar:$runtime_cp" org.junit.runner.JUnitCore \
    com.example.todolist.TodoUseCasesTest \
    com.example.todolist.TodoJsonDataSourceTest \
    com.example.todolist.TodoCompletionStoreTest \
    com.example.todolist.JsonTodoRepositoryTest \
    com.example.todolist.TodoFilterTest \
    com.example.todolist.TodoStateControllerTest
