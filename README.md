# Киноатлас · лабораторная 1

Общий экран для Android, Desktop и iOS. Платформа определяется через expect/actual. Модули каталога, деталей и избранного подключены в shared.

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
