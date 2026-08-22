# core/

Core business logic for wallpaper generation and background scheduling.

## TimeGridGenerator.kt

Renders the "life calendar" bitmap using Android Canvas API.

**Input:** Birth date as `LocalDate`
**Output:** `Bitmap` sized to device screen

**Grid Configuration:**
- 52 columns (weeks per year)
- 80 rows (years of life expectancy)
- Black background
- White filled cells = weeks lived
- Dark gray outlined cells = future weeks

**Key Methods:**
- `generate(startDate: LocalDate): Bitmap` - Main entry point

**Rendering Flow:**
1. Get screen dimensions from `DisplayMetrics`
2. Create bitmap with `Bitmap.createBitmap()`
3. Calculate cell size based on available width
4. Loop through 52×80 grid, compare week index to `ChronoUnit.WEEKS.between(startDate, now)`
5. Draw filled or outlined rect for each cell

## WallpaperWorker.kt

WorkManager `Worker` subclass for daily lock screen updates.

**Triggered:** Every 24 hours via `PeriodicWorkRequest`

**doWork() Flow:**
1. Read birth date from SharedPreferences (`WofY_Prefs`)
2. Convert to `LocalDate` (note: SharedPreferences month is 0-indexed, LocalDate is 1-indexed)
3. Call `TimeGridGenerator.generate()`
4. Set bitmap via `WallpaperManager.setBitmap(bitmap, null, true, FLAG_LOCK)`
5. Return `Result.success()` or `Result.retry()` on exception

**Dependencies:**
- `TimeGridGenerator` for bitmap creation
- `WallpaperManager` for setting lock screen
- SharedPreferences for reading birth date
