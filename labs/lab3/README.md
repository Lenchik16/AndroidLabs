# Лабораторная работа №3 — TechStore («Каталог электроники»)

Android-приложение «Каталог электроники» на **Kotlin** и **Jetpack Compose (Material 3)**.

## Функциональность

- Каталог электроники (`HomeScreen`) со списком товаров (`Ноутбук`, `Смартфон`, `Наушники`) в `LazyColumn` на базе `ProductCard`.
- Типобезопасная навигация (`Navigation Compose` + `kotlinx-serialization-json`) между маршрутами `Home`, `ProductDetails(productId)` и `Favorites`.
- Экран карточки товара (`ProductRoute` + `ProductScreen` + `ProductViewModel`) с получением `productId` через `SavedStateHandle.toRoute<ProductDetails>()`, изменением количества (`+` / `−`, не ниже 1), расчётом итоговой стоимости (`Итого: ... ₽`), переключением состояния «В избранное» / «В избранном» и обработкой отсутствующего товара (`Товар не найден`).
- Экран избранного (`FavoritesScreen`) с кнопкой возврата «Назад».

## Структура и стек

- **Стек:** Kotlin `2.2.10`, AGP `9.5.1`, Jetpack Compose (BOM `2026.02.01`, Material 3), Navigation Compose `2.10.2`, Kotlinx Serialization `1.9.0`, Lifecycle ViewModel Compose `2.11.0`.
- [`MainActivity.kt`](app/src/main/java/com/example/techstore/MainActivity.kt) и [`App.kt`](app/src/main/java/com/example/techstore/App.kt) — точка входа и корневой контейнер `TechStoreTheme`.
- [`model/Product.kt`](app/src/main/java/com/example/techstore/model/Product.kt) и [`data/ProductCatalog.kt`](app/src/main/java/com/example/techstore/data/ProductCatalog.kt) — модель товара и каталог с `findById(id)`.
- [`navigation/AppRoutes.kt`](app/src/main/java/com/example/techstore/navigation/AppRoutes.kt) и [`navigation/AppNavigation.kt`](app/src/main/java/com/example/techstore/navigation/AppNavigation.kt) — `@Serializable` маршруты и `NavHost`.
- [`ui/components/ProductCard.kt`](app/src/main/java/com/example/techstore/ui/components/ProductCard.kt) — карточка товара.
- [`ui/screens/HomeScreen.kt`](app/src/main/java/com/example/techstore/ui/screens/HomeScreen.kt), [`FavoritesScreen.kt`](app/src/main/java/com/example/techstore/ui/screens/FavoritesScreen.kt), [`ui/screens/product/`](app/src/main/java/com/example/techstore/ui/screens/product/) — экраны и `ProductViewModel`.

## Запуск

Откройте папку `labs/lab3` в Android Studio и запустите конфигурацию `app` (или выполните из этой папки `./gradlew assembleDebug` / `.\gradlew.bat assembleDebug`).
