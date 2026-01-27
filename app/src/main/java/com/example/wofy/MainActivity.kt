package com.example.wofy

import android.content.Context
import android.os.Bundle
import android.widget.Button
import android.widget.DatePicker
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.wofy.core.WallpaperWorker
import java.util.Calendar
import java.util.concurrent.TimeUnit

/**
 * The main activity of the WofY application.
 * This activity allows users to select a start date and schedule periodic wallpaper updates.
 */
class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val btnSetWallpaper = findViewById<Button>(R.id.btnSetWallpaper)
        val datePicker = findViewById<DatePicker>(R.id.startDatePicker)

        // Initialize DatePicker to current date or saved date (TODO: Load from DataStore)
        val calendar = Calendar.getInstance()
        datePicker.init(
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH),
            null
        )

        btnSetWallpaper.setOnClickListener {
            val day = datePicker.dayOfMonth
            val month = datePicker.month
            val year = datePicker.year

            saveStartDate(year, month, day)
            scheduleWallpaperUpdate()
            
            Toast.makeText(this, "Wallpaper scheduled!", Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * Saves the selected start date to SharedPreferences.
     *
     * @param year The selected year.
     * @param month The selected month (0-11).
     * @param day The selected day of the month.
     */
    private fun saveStartDate(year: Int, month: Int, day: Int) {
        // TODO: Save to DataStore
        val sharedPref = getSharedPreferences("WofY_Prefs", Context.MODE_PRIVATE)
        with(sharedPref.edit()) {
            putInt("start_year", year)
            putInt("start_month", month)
            putInt("start_day", day)
            apply()
        }
    }

    /**
     * Schedules a periodic wallpaper update every 24 hours using WorkManager.
     * Also triggers an immediate one-time update.
     */
    private fun scheduleWallpaperUpdate() {
        val workRequest = PeriodicWorkRequestBuilder<WallpaperWorker>(24, TimeUnit.HOURS)
            .addTag("wofy_daily_update")
            .build()
            
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "wofy_daily_update",
            androidx.work.ExistingPeriodicWorkPolicy.UPDATE,
            workRequest
        )
        
        // Also run once immediately to set the wallpaper now
        val oneTimeRequest = androidx.work.OneTimeWorkRequestBuilder<WallpaperWorker>()
            .addTag("wofy_immediate")
            .build()
        WorkManager.getInstance(this).enqueue(oneTimeRequest)
    }
}
