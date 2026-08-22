# wofy/

Root package for WofY application code.

## MainActivity.kt

Main UI activity and app entry point.

**UI Components:**
- `DatePicker` (`R.id.startDatePicker`) - Birth date selection
- `Button` (`R.id.btnSetWallpaper`) - Triggers wallpaper generation

**Data Storage:**
- SharedPreferences key: `"WofY_Prefs"`
- Stored values: `start_year`, `start_month` (0-indexed), `start_day`

**WorkManager Scheduling:**
- Unique periodic work name: `"wofy_daily_update"`
- Period: 24 hours
- Policy: `ExistingPeriodicWorkPolicy.UPDATE`
- Also enqueues one-time immediate work on button click

## Subpackages

- `core/` - TimeGridGenerator and WallpaperWorker (see core/Agents.md)
