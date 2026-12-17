# Киноатлас · лабораторная 6

Подгрузка страниц при прокрутке каталога и избранного. Защита от параллельных запросов одной страницы.

## Запуск

Нужны JDK 21 или 25, Android SDK Platform 37 и Build Tools 36.0.0. Для первого запуска Gradle нужен интернет. На macOS при отсутствии JAVA_HOME скрипт использует Java из Android Studio. На Windows используйте gradlew.bat.

Откройте корень проекта в Android Studio и выберите конфигурацию androidApp. Для командной строки задайте ANDROID_HOME или позвольте Studio записать sdk.dir в local.properties.

| Действие | Команда |
|---|---|
| Открыть окно Desktop | `./gradlew :desktopApp:run` |
| Собрать отладочный APK | `./gradlew :androidApp:assembleDebug` |
| Установить на запущенный эмулятор | `./gradlew :androidApp:installDebug` |
| Проверить запуск интерфейса | `./gradlew :desktopApp:test` |

APK появится в `androidApp/build/outputs/apk/debug/`. Для iOS откройте `iosApp/iosApp.xcodeproj` в полном Xcode на Mac с Apple Silicon и выберите симулятор iOS 18.2 или новее. Xcode вызывает Gradle для сборки и подключения Shared.framework. Для физического устройства задайте свою команду подписи.

## Доступ к фильмам

Без ключа приложение запускается с демонстрационной подборкой. Для реальных запросов зарегистрируйтесь на [Kinopoisk API Unofficial](https://kinopoiskapiunofficial.tech/) и задайте переменную окружения `KINOPOISK_API_KEY` или добавьте в корневой `local.properties` строку без кавычек, заменив значение своим ключом.

```properties
KINOPOISK_API_KEY=your-key
```

Пересоберите приложение. Ключ подставляется при сборке, поэтому не публикуйте бинарные файлы с личным ключом. Файл local.properties и каталог build исключены из Git.

Сетевой слой можно проверить без ключа командой `./gradlew :core:network:jvmTest`.

## Офлайн

Откройте фильм, добавьте его в избранное, завершите приложение и отключите сеть. При повторном запуске проверьте список, детали и снятие отметки. Постер без кеша заменяется обложкой. Источники демо и API имеют разные списки, а избранное общее по ID Кинопоиска.

На Desktop база находится в `~/.kinoatlas/kinoatlas.db`. Запуск тестов Room и миграции — `./gradlew :core:db:jvmTest`.
