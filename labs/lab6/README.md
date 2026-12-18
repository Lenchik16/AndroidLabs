# Лабораторная работа №6 — PokemonBrowser («Браузер покемонов по типам»)

Android-приложение на **Kotlin**, **Jetpack Compose (Material 3)**, **Retrofit** и **Room** (вариант 2) для просмотра покемонов по типам с использованием [PokeAPI](https://pokeapi.co/).

## Цель и функциональность

- **Экран типов (`TypesScreen`):** сетка типов покемонов (спрайт + название), cache-first кеширование в Room с TTL 1 день.
- **Экран списка покемонов типа (`TypePokemonListScreen`):** список покемонов выбранного типа (Flow из Room + параллельное обновление по сети с транзакционной заменой) и поиск по имени на уровне DAO (`LIKE`).
- **Экран деталей покемона (`PokemonDetailScreen`):** карточка покемона со спрайтом, типами и характеристиками (network-first с fallback на Room).
- **Обработка загрузки и ошибок:** тонкий `LinearProgressIndicator` отдельно от списка и `Snackbar` с кнопкой «Повторить», не блокирующий отображение кешированных данных.

## Структура и стек

- **Стек:** Kotlin `2.2.10`, AGP `9.5.1`, Gradle `9.6.0`, Jetpack Compose (BOM `2026.02.01`, Material 3), Navigation Compose `2.10.2`, Room `2.8.5` (KSP `2.3.15`), Retrofit `3.0.0` + `converter-gson`, Coil Compose `2.7.0`, `kotlinx-coroutines-test` `1.10.2`.
- [`MainActivity.kt`](app/src/main/java/com/example/pokemonbrowser/MainActivity.kt) — инициализация зависимостей и запуск `AppNavigation`.
- [`navigation/`](app/src/main/java/com/example/pokemonbrowser/navigation/) — маршруты (`AppRoutes.kt`) и граф навигации (`AppNavigation.kt`).
- [`data/remote/`](app/src/main/java/com/example/pokemonbrowser/data/remote/) — DTO, интерфейс `PokeApi` и `RetrofitClient`.
- [`data/local/`](app/src/main/java/com/example/pokemonbrowser/data/local/) — сущности Room (`TypeEntity`, `PokemonByTypeEntity`, `PokemonDetailEntity`), DAO и `AppDatabase` (версия 1).
- [`data/repository/`](app/src/main/java/com/example/pokemonbrowser/data/repository/) — `TypeRepository` и `PokemonRepository` с раздельными стратегиями кеширования.
- [`ui/`](app/src/main/java/com/example/pokemonbrowser/ui/) — ViewModel (`TypeViewModel`, `TypePokemonListViewModel`, `PokemonDetailViewModel`), экраны и тема `PokemonBrowserTheme`.
- Тесты: [`TypeRepositoryTest.kt`](app/src/test/java/com/example/pokemonbrowser/data/repository/TypeRepositoryTest.kt), [`PokemonRepositoryTest.kt`](app/src/test/java/com/example/pokemonbrowser/data/repository/PokemonRepositoryTest.kt), [`ViewModelsTest.kt`](app/src/test/java/com/example/pokemonbrowser/ui/ViewModelsTest.kt).

## Запуск и проверка

1. Откройте папку `labs/lab6` в Android Studio и запустите конфигурацию `app` (либо выполните из этой папки `.\gradlew.bat assembleDebug`).
2. Для запуска unit-тестов выполните `.\gradlew.bat testDebugUnitTest`.
