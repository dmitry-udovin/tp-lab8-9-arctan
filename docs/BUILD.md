# Проверка сборки

- JDK: OpenJDK 21.
- Gradle 8.10.2, Android Gradle Plugin 8.7.3.
- compileSdk/targetSdk 35, minSdk 23, Build Tools 35.0.0.
- `assembleDebug` и `lintDebug`: BUILD SUCCESSFUL.
- `test-calculator.sh`: 425 утверждений успешно.
- APK `dist/arctan-debug.apk` собран Gradle и проверен apksigner.
- Установлен на AOSP Android 15 (API 35), x86_64, эмулятор с KVM.
- Графический режим эмулятора на проверочной машине: GPU off (гостевой программный рендеринг).

Сценарии пользовательского интерфейса и снимки реального приложения находятся в `android-test-results.json` и `screenshots/`.
