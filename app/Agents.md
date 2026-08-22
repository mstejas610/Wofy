# app/

Main Android application module. See subdirectory Agents.md files for details.

## Key Files

- `build.gradle.kts` - Dependencies, SDK versions (min 34, target 36), ViewBinding enabled
- `proguard-rules.pro` - ProGuard configuration for release builds

## Build Commands

```bash
./gradlew :app:assembleDebug
./gradlew :app:assembleRelease
./gradlew :app:test
./gradlew :app:connectedAndroidTest
```

## Subdirectories

- `src/` - Source sets (main, test, androidTest)
