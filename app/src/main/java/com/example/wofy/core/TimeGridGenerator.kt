package com.example.wofy.core

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import java.time.LocalDate
import java.time.temporal.ChronoUnit

class TimeGridGenerator(private val context: Context) {

    fun generate(startDate: LocalDate): Bitmap {
        // Device dimensions (simplified, ideally we get real screen metrics)
        val width = 1080 // Standard width, will scale
        val height = 1920 // Standard height
        
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        
        // Background
        canvas.drawColor(Color.BLACK)

        val paint = Paint().apply {
            color = Color.DKGRAY
            style = Paint.Style.STROKE
            strokeWidth = 2f
            isAntiAlias = true
        }

        val filledPaint = Paint().apply {
            color = Color.WHITE
            style = Paint.Style.FILL
            isAntiAlias = true
        }

        // Grid Configuration
        val cols = 52 // Weeks
        val rows = 80 // Years (Life expectancy)
        
        val margin = 50f
        val availableWidth = width - (2 * margin)
        // val availableHeight = height - (2 * margin) 
        
        val cellSize = availableWidth / cols
        val cellPadding = 4f
        val boxSize = cellSize - (2 * cellPadding)

        val currentDate = LocalDate.now()
        val weeksLived = ChronoUnit.WEEKS.between(startDate, currentDate)
        var currentWeekIndex = 0

        val startY = (height - (rows * cellSize)) / 2 // Center vertically

        for (row in 0 until rows) {
            for (col in 0 until cols) {
                val left = margin + (col * cellSize) + cellPadding
                val top = startY + (row * cellSize) + cellPadding
                val right = left + boxSize
                val bottom = top + boxSize
                
                // Draw filled or empty
                if (currentWeekIndex < weeksLived) {
                    canvas.drawRect(left, top, right, bottom, filledPaint)
                } else {
                    canvas.drawRect(left, top, right, bottom, paint)
                }
                
                currentWeekIndex++
            }
        }
        
        return bitmap
    }
}
