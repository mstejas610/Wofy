package com.example.wofy.core

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import com.example.wofy.data.model.GridStyle
import com.example.wofy.data.model.TextPosition
import com.example.wofy.data.model.WofyConfig
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.math.ceil
import kotlin.math.sqrt

class TimeGridGenerator(private val context: Context) {

    fun generate(config: WofyConfig): Bitmap {
        val displayMetrics = context.resources.displayMetrics
        val width = displayMetrics.widthPixels
        val height = displayMetrics.heightPixels

        return generateWithSize(config, width, height)
    }

    fun generatePreview(config: WofyConfig, maxWidth: Int, maxHeight: Int): Bitmap {
        return generateWithSize(config, maxWidth, maxHeight)
    }

    private fun generateWithSize(config: WofyConfig, width: Int, height: Int): Bitmap {
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        canvas.drawColor(config.colorTheme.backgroundColor)

        val emptyPaint = Paint().apply {
            color = config.colorTheme.emptyColor
            style = Paint.Style.STROKE
            strokeWidth = 2f
            isAntiAlias = true
        }

        val filledPaint = Paint().apply {
            color = config.colorTheme.filledColor
            style = Paint.Style.FILL
            isAntiAlias = true
        }

        val currentDate = LocalDate.now()

        when (config.gridStyle) {
            GridStyle.WEEKS_OF_LIFE -> {
                drawWeeksOfLifeGrid(canvas, config, width, height, emptyPaint, filledPaint, currentDate)
            }
            GridStyle.DAYS_OF_YEAR -> {
                drawDaysOfYearGrid(canvas, config, width, height, emptyPaint, filledPaint, currentDate)
            }
            GridStyle.WEEKS_OF_YEAR -> {
                drawWeeksOfYearGrid(canvas, config, width, height, emptyPaint, filledPaint, currentDate)
            }
        }

        if (config.textOverlay.showDaysLived || config.textOverlay.showDaysRemaining || config.textOverlay.showPercentage) {
            renderTextOverlay(canvas, config, width, height, currentDate)
        }

        return bitmap
    }

    private fun drawWeeksOfLifeGrid(
        canvas: Canvas,
        config: WofyConfig,
        width: Int,
        height: Int,
        emptyPaint: Paint,
        filledPaint: Paint,
        currentDate: LocalDate
    ) {
        val cols = 52
        val rows = config.lifeExpectancy

        val margin = 50f
        val availableWidth = width - (2 * margin)

        val cellSize = availableWidth / cols
        val cellPadding = cellSize * 0.1f
        val boxSize = cellSize - (2 * cellPadding)

        val weeksLived = ChronoUnit.WEEKS.between(config.birthDate, currentDate).toInt()
        var currentWeekIndex = 0

        val gridHeight = rows * cellSize
        val startY = (height - gridHeight) / 2

        for (row in 0 until rows) {
            for (col in 0 until cols) {
                val left = margin + (col * cellSize) + cellPadding
                val top = startY + (row * cellSize) + cellPadding
                val right = left + boxSize
                val bottom = top + boxSize

                if (currentWeekIndex < weeksLived) {
                    canvas.drawRect(left, top, right, bottom, filledPaint)
                } else {
                    canvas.drawRect(left, top, right, bottom, emptyPaint)
                }

                currentWeekIndex++
            }
        }
    }

    private fun drawDaysOfYearGrid(
        canvas: Canvas,
        config: WofyConfig,
        width: Int,
        height: Int,
        emptyPaint: Paint,
        filledPaint: Paint,
        currentDate: LocalDate
    ) {
        val year = currentDate.year
        val isLeapYear = currentDate.isLeapYear
        val totalDays = if (isLeapYear) 366 else 365

        // Calculate grid dimensions (approximately square)
        val cols = 20
        val rows = ceil(totalDays.toDouble() / cols).toInt()

        val margin = 50f
        val availableWidth = width - (2 * margin)
        val availableHeight = height - (2 * margin)

        val cellSizeByWidth = availableWidth / cols
        val cellSizeByHeight = availableHeight / rows
        val cellSize = minOf(cellSizeByWidth, cellSizeByHeight)

        val cellPadding = cellSize * 0.1f
        val boxSize = cellSize - (2 * cellPadding)

        val startOfYear = LocalDate.of(year, 1, 1)
        val dayOfYear = currentDate.dayOfYear

        val gridWidth = cols * cellSize
        val gridHeight = rows * cellSize
        val startX = (width - gridWidth) / 2
        val startY = (height - gridHeight) / 2

        var dayIndex = 0
        for (row in 0 until rows) {
            for (col in 0 until cols) {
                if (dayIndex >= totalDays) break

                val left = startX + (col * cellSize) + cellPadding
                val top = startY + (row * cellSize) + cellPadding
                val right = left + boxSize
                val bottom = top + boxSize

                if (dayIndex < dayOfYear) {
                    canvas.drawRect(left, top, right, bottom, filledPaint)
                } else {
                    canvas.drawRect(left, top, right, bottom, emptyPaint)
                }

                dayIndex++
            }
        }
    }

    private fun drawWeeksOfYearGrid(
        canvas: Canvas,
        config: WofyConfig,
        width: Int,
        height: Int,
        emptyPaint: Paint,
        filledPaint: Paint,
        currentDate: LocalDate
    ) {
        val year = currentDate.year
        val totalWeeks = 52

        // Layout: 13 columns x 4 rows or 4 columns x 13 rows
        val cols = 13
        val rows = 4

        val margin = 80f
        val availableWidth = width - (2 * margin)
        val availableHeight = height - (2 * margin)

        val cellSizeByWidth = availableWidth / cols
        val cellSizeByHeight = availableHeight / rows
        val cellSize = minOf(cellSizeByWidth, cellSizeByHeight)

        val cellPadding = cellSize * 0.1f
        val boxSize = cellSize - (2 * cellPadding)

        val startOfYear = LocalDate.of(year, 1, 1)
        val weekOfYear = ((ChronoUnit.DAYS.between(startOfYear, currentDate) / 7) + 1).toInt()
            .coerceAtMost(totalWeeks)

        val gridWidth = cols * cellSize
        val gridHeight = rows * cellSize
        val startX = (width - gridWidth) / 2
        val startY = (height - gridHeight) / 2

        var weekIndex = 0
        for (row in 0 until rows) {
            for (col in 0 until cols) {
                if (weekIndex >= totalWeeks) break

                val left = startX + (col * cellSize) + cellPadding
                val top = startY + (row * cellSize) + cellPadding
                val right = left + boxSize
                val bottom = top + boxSize

                if (weekIndex < weekOfYear) {
                    canvas.drawRect(left, top, right, bottom, filledPaint)
                } else {
                    canvas.drawRect(left, top, right, bottom, emptyPaint)
                }

                weekIndex++
            }
        }
    }

    private fun renderTextOverlay(
        canvas: Canvas,
        config: WofyConfig,
        width: Int,
        height: Int,
        currentDate: LocalDate
    ) {
        val textPaint = Paint().apply {
            color = config.colorTheme.textColor
            textSize = width * 0.04f
            isAntiAlias = true
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }

        val lines = mutableListOf<String>()

        val daysLived = ChronoUnit.DAYS.between(config.birthDate, currentDate)
        val totalDays = config.lifeExpectancy * 365L
        val daysRemaining = (totalDays - daysLived).coerceAtLeast(0)
        val percentage = ((daysLived.toDouble() / totalDays) * 100).coerceIn(0.0, 100.0)

        if (config.textOverlay.showDaysLived) {
            lines.add("$daysLived days lived")
        }
        if (config.textOverlay.showDaysRemaining) {
            lines.add("$daysRemaining days remaining")
        }
        if (config.textOverlay.showPercentage) {
            lines.add(String.format("%.1f%% complete", percentage))
        }

        if (lines.isEmpty()) return

        val text = lines.joinToString("  |  ")
        val textWidth = textPaint.measureText(text)
        val textHeight = textPaint.fontMetrics.let { it.descent - it.ascent }

        val padding = 40f

        val x: Float
        val y: Float

        when (config.textOverlay.position) {
            TextPosition.TOP_LEFT -> {
                textPaint.textAlign = Paint.Align.LEFT
                x = padding
                y = padding + textHeight
            }
            TextPosition.TOP_CENTER -> {
                textPaint.textAlign = Paint.Align.CENTER
                x = width / 2f
                y = padding + textHeight
            }
            TextPosition.TOP_RIGHT -> {
                textPaint.textAlign = Paint.Align.RIGHT
                x = width - padding
                y = padding + textHeight
            }
            TextPosition.BOTTOM_LEFT -> {
                textPaint.textAlign = Paint.Align.LEFT
                x = padding
                y = height - padding
            }
            TextPosition.BOTTOM_CENTER -> {
                textPaint.textAlign = Paint.Align.CENTER
                x = width / 2f
                y = height - padding
            }
            TextPosition.BOTTOM_RIGHT -> {
                textPaint.textAlign = Paint.Align.RIGHT
                x = width - padding
                y = height - padding
            }
        }

        canvas.drawText(text, x, y, textPaint)
    }
}
