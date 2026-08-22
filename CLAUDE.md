# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

WofY (Wallpaper of the Year) is an Android lock-screen wallpaper app that visualizes time as a "life calendar" grid. It renders a bitmap showing weeks lived vs remaining (52 columns × 80 rows = ~80 years of life in weeks) and sets it as the lock screen wallpaper.

## Build Commands

```bash
# Build debug APK
./gradlew assembleDebug

# Build release APK
./gradlew assembleRelease

# Run unit tests
./gradlew test

# Run instrumented tests (requires device/emulator)
./gradlew connectedAndroidTest

# Clean build
./gradlew clean
```

## Architecture

The app follows a task-oriented architecture with no frameworks (no Compose, no Room, no LiveData):

- **MainActivity** (`app/src/main/java/.../MainActivity.kt`): Entry point with DatePicker UI. Saves user's birth date to SharedPreferences and schedules wallpaper updates via WorkManager.

- **TimeGridGenerator** (`app/src/main/java/.../core/TimeGridGenerator.kt`): Core rendering engine. Uses Android Canvas API to draw a 52×80 grid bitmap where filled cells represent weeks lived. Sizes to device screen dimensions.

- **WallpaperWorker** (`app/src/main/java/.../core/WallpaperWorker.kt`): WorkManager Worker that runs daily. Reads start date from SharedPreferences, generates bitmap via TimeGridGenerator, and sets it as lock screen wallpaper using WallpaperManager.

## Key Design Decisions

- **No Compose**: Uses View-based UI with ViewBinding for efficiency
- **No database**: SharedPreferences for simple key-value storage (TODOs exist for DataStore migration)
- **Single bitmap render**: One Canvas draw per update, then process exits
- **WorkManager for scheduling**: 24-hour periodic updates, Doze-friendly
- **Lock screen only**: Sets `WallpaperManager.FLAG_LOCK` (system wallpaper commented out)

## Tech Stack

- Kotlin with JVM target 11
- Min SDK 34, Target SDK 36
- Android View system with ViewBinding
- WorkManager for background scheduling
- Android Canvas API for bitmap rendering
