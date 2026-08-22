# gradle/

Gradle configuration files.

## libs.versions.toml

Version catalog for dependency management.

**Key Versions:**
- AGP: 8.13.2
- Kotlin: 2.0.21
- WorkManager: 2.11.0

**Usage in build.gradle.kts:**
```kotlin
implementation(libs.androidx.core.ktx)
implementation(libs.androidx.work.runtime.ktx)
alias(libs.plugins.android.application)
```

## wrapper/

Gradle wrapper files. The `gradlew` and `gradlew.bat` scripts in root use these.
