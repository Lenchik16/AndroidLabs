# Лабораторная работа №4 — MovieCatalog («Каталог фильмов», Вариант 2)

Android-приложение «Каталог фильмов» на **Kotlin**, **Jetpack Compose (Material 3)** и **Room**.

## Функциональность

- Экран каталога (`MovieCatalogScreen`) с `TopAppBar`, кнопкой добавления фильма (`FloatingActionButton`), фильтром по статусу просмотра (`Все`, `Просмотренные`, `Непросмотренные` на базе `FilterChip`) и списком `LazyColumn` на карточках `MovieCard`.
- Карточка фильма (`MovieCard`) с отображением названия, жанра, оценки (`Оценка: X/10`), быстрым переключением статуса «Просмотрен» (`Checkbox`), редактированием и удалением.
- Единый диалог добавления и редактирования (`MovieFormDialog`) с полями «Название», «Жанр», «Оценка (1–10)», чекбоксом «Просмотрен» и проверкой корректности ввода.
- Локальное хранение данных в SQLite через **Room** (`movie_catalog.db`): все операции записи выполняются асинхронно в корутинах (`viewModelScope.launch`), а список реактивно обновляется через `Flow` и `StateFlow` (`flatMapLatest` + `stateIn`).

## Структура и стек

- **Стек:** Kotlin `2.2.10`, AGP `9.5.1`, Gradle `9.6.0`, Jetpack Compose (BOM `2026.02.01`, Material 3), Room `2.8.5` (KSP `2.3.15`), Lifecycle Runtime/ViewModel Compose `2.11.0`.
- [`MainActivity.kt`](app/src/main/java/com/example/moviecatalog/MainActivity.kt) — точка входа, инициализация `AppDatabase` и `MovieViewModel`.
- [`data/local/Movie.kt`](app/src/main/java/com/example/moviecatalog/data/local/Movie.kt), [`MovieDao.kt`](app/src/main/java/com/example/moviecatalog/data/local/MovieDao.kt), [`AppDatabase.kt`](app/src/main/java/com/example/moviecatalog/data/local/AppDatabase.kt) — сущность Room, DAO и потокобезопасный синглтон БД.
- [`ui/MovieFilter.kt`](app/src/main/java/com/example/moviecatalog/ui/MovieFilter.kt) и [`ui/MovieViewModel.kt`](app/src/main/java/com/example/moviecatalog/ui/MovieViewModel.kt) — фильтры, реактивный поток фильмов и CRUD-операции с валидацией.
- [`ui/MovieCatalogScreen.kt`](app/src/main/java/com/example/moviecatalog/ui/MovieCatalogScreen.kt), [`ui/components/MovieCard.kt`](app/src/main/java/com/example/moviecatalog/ui/components/MovieCard.kt), [`ui/components/MovieFormDialog.kt`](app/src/main/java/com/example/moviecatalog/ui/components/MovieFormDialog.kt) — экран каталога, карточка фильма и диалог формы.
- [`ui/theme/`](app/src/main/java/com/example/moviecatalog/ui/theme/) — тема Material 3 (`MovieCatalogTheme`).
- Тесты: [`MovieValidationTest.kt`](app/src/test/java/com/example/moviecatalog/ui/MovieValidationTest.kt) (unit-тесты валидации) и [`MovieDaoTest.kt`](app/src/androidTest/java/com/example/moviecatalog/data/local/MovieDaoTest.kt) (инструментальный тест DAO).

## Запуск и проверка

1. Откройте папку `labs/lab4` в Android Studio и запустите конфигурацию `app` (либо выполните из этой папки `.\gradlew.bat assembleDebug` / `./gradlew assembleDebug`).
2. Для проверки unit-тестов и компиляции инструментальных тестов выполните:
   - `.\gradlew.bat testDebugUnitTest`
   - `.\gradlew.bat compileDebugAndroidTestKotlin` (или `.\gradlew.bat connectedDebugAndroidTest` при подключённом эмуляторе/устройстве).
3. **Проверка сохранения данных:** добавьте или отредактируйте несколько фильмов, полностью закройте приложение (уберите из списка недавних задач или остановите процесс) и запустите заново — все записи и статусы просмотра сохранятся в файле БД `movie_catalog.db`.
