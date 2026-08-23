# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

WofY (Wallpaper of the Year) is an Android lock-screen wallpaper app that visualizes time as a "life calendar" grid. It renders a bitmap showing time progress (weeks of life, days of year, or weeks of year) and sets it as the lock screen wallpaper.

## Build Commands

```bash
# Build debug APK
./gradlew assembleDebug

# Build release APK
./gradlew assembleRelease

# Run unit tests
./gradlew test

# Run only JVM unit tests for the debug variant
./gradlew :app:testDebugUnitTest

# Run instrumented tests (requires device/emulator)
./gradlew connectedAndroidTest

# Clean build
./gradlew clean
```

## Git Branch Structure

- `main` — stable baseline
- `dev` — integration branch; feature branches merge here first
- `feature/*` — one branch per feature (e.g. `feature/pure-time-logic`)
- `test/*` — test/simulation branches (e.g. `test/time-simulations`)

## Architecture

The app follows a task-oriented architecture with no UI frameworks (no Compose, no Room, no LiveData):

### Core (`app/src/main/java/com/example/wofy/core/`)

- **TimeCalculator**: Pure Kotlin date/grid math with NO Android dependencies — fully unit-testable on the plain JVM. Computes weeks lived, day/week of year, life stats (days lived/remaining, percentage), and filled-cell counts per grid style. All outputs are defensively clamped (negative progress floors at 0, percentage clamped to 0..100).
- **TimeGridGenerator**: Core rendering engine. Uses Android Canvas API to draw the configured grid onto a bitmap sized to the device screen. Delegates ALL date math to TimeCalculator (injectable via constructor for testing).
- **WallpaperWorker**: WorkManager Worker that runs daily. Reads config via WofyPreferencesRepository, generates a bitmap via TimeGridGenerator, and sets it as lock screen wallpaper using WallpaperManager (`FLAG_LOCK`).

### Data (`app/src/main/java/com/example/wofy/data/`)

- **model/WofyConfig**: Immutable configuration (birthDate, gridStyle, colorTheme, textOverlay, lifeExpectancy, wallpaper targets)
- **model/GridStyle**: `WEEKS_OF_LIFE` (52 cols × lifeExpectancy rows), `DAYS_OF_YEAR` (20-col grid, leap-year aware), `WEEKS_OF_YEAR` (13×4 grid)
- **model/ColorTheme** + **ColorThemes**: Theme catalog — 6 built-in themes (Default Dark, OLED Pure, Warm Sepia, Cool Blue, Forest Green, Sunset Orange)
- **model/TextOverlay**: Optional stats text (days lived / days remaining / percentage) with 6 position options
- **repository/WofyPreferencesRepository**: DataStore-backed persistence with a one-time migration from legacy SharedPreferences (`Wofy_Prefs`). Exposes `configFlow: Flow<WofyConfig>` plus suspend save methods.

### Entry point

- **MainActivity**: View-based UI (ViewBinding + DatePicker). Saves the birth date and schedules daily WorkManager updates plus an immediate one-time run.

## Key Design Decisions

- **No Compose**: Uses View-based UI with ViewBinding for efficiency
- **DataStore over SharedPreferences**: New config lives in DataStore; SharedPreferences kept only as a migration source (TODO: migrate MainActivity/WallpaperWorker fully)
- **Pure logic separation**: All date math lives in TimeCalculator so it can be tested without an emulator
- **Single bitmap render**: One Canvas draw per update, then process exits
- **WorkManager for scheduling**: 24-hour periodic updates, Doze-friendly
- **Lock screen only**: Sets `WallpaperManager.FLAG_LOCK` (system wallpaper configurable via `WofyConfig.setHomeScreen`)

## Testing

JVM unit tests live in `app/src/test/java/com/example/wofy/`:

- **TimeCalculatorSimulationTest**: 17 simulation tests covering leap-year birthdays, future birth dates, past-life-expectancy clamping, week-53 folding in leap years, century leap rules (1900/2100), and a full-life monotonic sweep (~29,200 simulated days).

Run them with `./gradlew :app:testDebugUnitTest`. Results land in `app/build/test-results/testDebugUnitTest/`.

## Tech Stack

- Kotlin with JVM target 11
- Min SDK 34, Target SDK 36
- Android View system with ViewBinding
- WorkManager for background scheduling
- Android Canvas API for bitmap rendering
- Jetpack DataStore (Preferences) for persistence
- JUnit 4 for JVM unit tests
