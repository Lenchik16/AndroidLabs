# Лабораторная работа №2 — MiniQuiz

Android-приложение «Мини-квиз» на **Kotlin** и **Jetpack Compose (Material 3)**.
Выполнена с полным покрытием требований [лабораторной работы №1](../lab1/README.md) и №2.

## Функциональность

- Пошаговое прохождение викторины из 3 вопросов по основам Android-разработки.
- Отображение прогресса (`Вопрос X из 3`).
- Подсветка выбранного варианта ответа: зелёным при правильном выборе и красным при ошибке.
- Карточка обратной связи (`Правильно!` / `Неправильно!`) с текущим счётом.
- Переход к следующему вопросу и перезапуск квиза кнопкой `Начать заново`.

## Ключевые файлы

- [`app/src/main/java/com/example/miniquiz/MainActivity.kt`](app/src/main/java/com/example/miniquiz/MainActivity.kt) — модель `Question`, состояние и Compose UI (`QuizScreen`).
- [`app/build.gradle.kts`](app/build.gradle.kts) — конфигурация модуля `app` (`minSdk = 24`, `targetSdk = 37`, Compose BOM, Material 3).
- [`app/src/main/AndroidManifest.xml`](app/src/main/AndroidManifest.xml) — манифест приложения.

## Запуск

Откройте папку `labs/lab2-mini-quiz` в Android Studio и запустите конфигурацию `app` (или выполните из этой папки `./gradlew assembleDebug`).
