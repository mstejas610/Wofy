package com.example.wofy.core

import android.app.WallpaperManager
import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import androidx.work.Worker
import androidx.work.WorkerParameters
import java.time.LocalDate

class WallpaperWorker(appContext: Context, workerParams: WorkerParameters) :
    Worker(appContext, workerParams) {

    override fun doWork(): Result {
        Log.d("WallpaperWorker", "Starting wallpaper update...")
        
        // Retrieve start date (Mocked for now, need DataStore integration)
        // TODO: Get real date from DataStore
        val sharedPref = applicationContext.getSharedPreferences("WofY_Prefs", Context.MODE_PRIVATE)
        val year = sharedPref.getInt("start_year", 2000)
        val month = sharedPref.getInt("start_month", 0) // Calendar.MONTH is 0-indexed
        val day = sharedPref.getInt("start_day", 1)

        // LocalDate is 1-indexed for months
        val startDate = LocalDate.of(year, month + 1, day)

        try {
            val generator = TimeGridGenerator(applicationContext)
            val config = com.example.wofy.data.model.WofyConfig(birthDate = startDate)
            val bitmap = generator.generate(config)

            val wallpaperManager = WallpaperManager.getInstance(applicationContext)
            // Set for both lock screen and home screen (or just lock screen if API 24+)
            wallpaperManager.setBitmap(bitmap, null, true, WallpaperManager.FLAG_LOCK)
            // Optional: Set system wallpaper too if desired, or make it configurable
            // wallpaperManager.setBitmap(bitmap, null, true, WallpaperManager.FLAG_SYSTEM)
            
             Log.d("WallpaperWorker", "Wallpaper updated successfully.")
            return Result.success()
        } catch (e: Exception) {
            Log.e("WallpaperWorker", "Error updating wallpaper", e)
            return Result.retry()
        }
    }
}
