# Лабораторные работы по мобильной разработке (Android)

Репозиторий содержит материалы по 6 лабораторным работам, организованным в общей папке [`labs/`](labs/).

## Навигация по работам

| № | Работа | Папка | Статус | Примечание |
| :---: | --- | --- | :---: | --- |
| 1 | Лабораторная работа №1 | [`labs/lab1`](labs/lab1/) | Выполнена | Зачтена в рамках реализации [ЛР №2 (MiniQuiz)](labs/lab2-mini-quiz/) |
| 2 | Мини-квиз (`MiniQuiz`) | [`labs/lab2-mini-quiz`](labs/lab2-mini-quiz/) | Выполнена | Интерактивная викторина на Jetpack Compose ([`MainActivity.kt`](labs/lab2-mini-quiz/app/src/main/java/com/example/miniquiz/MainActivity.kt)) |
| 3 | Каталог электроники (`TechStore`) | [`labs/lab3`](labs/lab3/) | Выполнена | Каталог товаров с карточками, экраном товара и типобезопасной навигацией ([`App.kt`](labs/lab3/app/src/main/java/com/example/techstore/App.kt)) |
| 4 | Каталог фильмов (`MovieCatalog`) | [`labs/lab4`](labs/lab4/) | Выполнена | Каталог фильмов на Jetpack Compose и Room с фильтрацией и CRUD ([`MainActivity.kt`](labs/lab4/app/src/main/java/com/example/moviecatalog/MainActivity.kt)) |
| 5 | Список пользователей (`UserList`) | [`labs/lab5`](labs/lab5/) | Выполнена | Загрузка пользователей с JSONPlaceholder через Retrofit, корутины и Compose ([`MainActivity.kt`](labs/lab5/app/src/main/java/com/example/userlist/MainActivity.kt)) |
| 6 | Браузер покемонов по типам (`PokemonBrowser`) | [`labs/lab6`](labs/lab6/) | Выполнена | Вариант 2: браузер покемонов с Retrofit, Room-кешем, Compose и Navigation ([`MainActivity.kt`](labs/lab6/app/src/main/java/com/example/pokemonbrowser/MainActivity.kt)) |

## Структура репозитория

Каждая выполненная лабораторная работа оформлена как самостоятельный Android/Gradle-проект внутри соответствующей папки в `labs/`, чтобы проекты можно было независимо открывать и запускать в Android Studio.

## Как открыть выполненную работу в Android Studio

1. Выберите **File → Open** и укажите нужную папку лабораторной работы (например, `labs/lab2-mini-quiz`).
2. Дождитесь синхронизации Gradle и запустите модуль `app` на эмуляторе или физическом устройстве.
