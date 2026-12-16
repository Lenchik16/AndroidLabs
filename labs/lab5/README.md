# Лабораторная работа №5 — UserList («Список пользователей»)

Android-приложение на **Kotlin**, **Jetpack Compose (Material 3)** и **Retrofit** для загрузки и отображения списка пользователей с удалённого API `https://jsonplaceholder.typicode.com/`.

## Цель и функциональность

- Загрузка списка пользователей (`id`, `name`, `email`, `phone`) по сети через Retrofit и Gson в корутинах вне главного потока.
- Управление состояниями экрана (`UsersUiState`: `Loading`, `Success`, `Error`) в `UsersViewModel` с сохранением данных при повороте экрана и отменой предыдущего запроса при повторной загрузке.
- Экран `UsersScreen` с `TopAppBar`, индикатором загрузки (`CircularProgressIndicator`), списком `LazyColumn` на карточках `UserCard` и экраном ошибки с кнопкой «Повторить».

## Структура и стек

- **Стек:** Kotlin `2.2.10`, AGP `9.5.1`, Gradle `9.6.0`, Jetpack Compose (BOM `2026.02.01`, Material 3), Retrofit `3.0.0` + `converter-gson`, Lifecycle Runtime/ViewModel Compose `2.11.0`, `kotlinx-coroutines-test` `1.10.2`.
- [`MainActivity.kt`](app/src/main/java/com/example/userlist/MainActivity.kt) — точка входа и подключение `UsersScreen` с `UsersViewModel`.
- [`data/model/User.kt`](app/src/main/java/com/example/userlist/data/model/User.kt) — модель пользователя (`id`, `name`, `email`, `phone`).
- [`data/remote/UserApi.kt`](app/src/main/java/com/example/userlist/data/remote/UserApi.kt), [`RetrofitClient.kt`](app/src/main/java/com/example/userlist/data/remote/RetrofitClient.kt) — Retrofit API-интерфейс (`@GET("users")`) и синглтон клиента.
- [`data/repository/UserRepository.kt`](app/src/main/java/com/example/userlist/data/repository/UserRepository.kt) — репозиторий для работы с `UserApi`.
- [`ui/UsersUiState.kt`](app/src/main/java/com/example/userlist/ui/UsersUiState.kt), [`ui/UsersViewModel.kt`](app/src/main/java/com/example/userlist/ui/UsersViewModel.kt) — состояния экрана и логика загрузки.
- [`ui/UsersScreen.kt`](app/src/main/java/com/example/userlist/ui/UsersScreen.kt), [`ui/components/UserCard.kt`](app/src/main/java/com/example/userlist/ui/components/UserCard.kt) — UI-экран и карточка пользователя.
- [`ui/theme/`](app/src/main/java/com/example/userlist/ui/theme/) — тема Material 3 (`UserListTheme`).
- Тесты: [`UsersViewModelTest.kt`](app/src/test/java/com/example/userlist/ui/UsersViewModelTest.kt) — unit-тесты с фейковым `UserApi`.

## Запуск и проверка

1. Откройте папку `labs/lab5` в Android Studio и запустите конфигурацию `app` (либо выполните из этой папки `.\gradlew.bat assembleDebug` / `./gradlew assembleDebug`).
2. Для запуска unit-тестов выполните `.\gradlew.bat testDebugUnitTest` (или `./gradlew testDebugUnitTest`).
