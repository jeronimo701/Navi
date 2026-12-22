# Сборка и проверка 0.1.61

Идентификатор `ru.jeronimo701.navi`, versionCode 62, versionName 0.1.61; minSdk 26, targetSdk 34.
Основной релиз Global Root ARM64. Системное доверие + проверенный официальный корень НУЦ, строгое TLS.
Публичный исходный пакет не содержит ключей подписи или пользовательских данных.

Проект Gradle: Android Gradle Plugin 8.7.3, JDK 17+, Gradle 8.9, Android SDK Platform 35, зависимость AndroidX WebKit 1.16.0 и оригинальный ZXing Core 3.5.3. Сборка:
```bash
gradle :app:assembleGlobalRootRelease
```

Альтернативно `:app:assembleScopedRootRelease`. Этот Gradle entry point предоставлен как проектная сборка, полный Gradle build данной версии не выполнялся. Фактическая проверенная сборка использует Android SDK 37.1 android.jar, build-tools 36.0.0 aapt2/R8/zipalign, Java source/target 8, закреплённые AAR/JAR WebKit и зависимости; `tools/build-tls-variants.sh` показывает ручную упаковку с подготовленным Android toolchain. Стандартный инструментарий устанавливается с официальных источников, не нужен закрытый ключ проекта.

Команда `for f in tests/*.test.js; do node "$f" || exit 1; done` выполняет офлайн-функциональные и статические проверки. Java host tests — отдельные классы; запускаются без сети с указанными зависимостями при наличии JDK. Не запускались живые аккаунты или физический телефон. Проверки TLS ниже не означают, что авторизация всех банков прошла.

Для ARM64 бинарника Brave exact corresponding source и build instructions в `third_party/brave`. Проверяется 16KiB page alignment, точный JNI ABI и SHA-256.

The public ARM64 ELF redacts 133 compiler-generated local user-directory strings in read-only .rodata, with equal byte length; all other bytes (including executable sections, program/section headers, relocation and symbol tables) unchanged. Original verified ELF SHA-256 91075653f9f9c7e509cdaa99e132cf103dfe14c4f011a2812d5c8125f393f278, public ELF 8ed5a5929a039f3d2fc066f750da3c7f0299791c76cf8404a201d7978f310577. Future Rust builds should use RUSTFLAGS --remap-path-prefix=<local build root>=/build and equivalent remapping for cargo registry paths; exact compiler/toolchain otherwise unchanged. The public variant has not been run on physical Android.
