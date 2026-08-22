package com.example.wofy.core

import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.math.ceil

/**
 * Pure Kotlin time/date calculations for WofY.
 *
 * This class contains NO Android dependencies so that all date math used by the
 * wallpaper renderer can be unit-tested and simulated on the plain JVM
 * (leap years, future birth dates, boundary ages, week-53 years, etc.).
 *
 * All values are defensive: negative progress is clamped to 0 and percentages
 * are clamped to the 0..100 range.
 */
class TimeCalculator {

    /** Statistics describing a life-calendar progress snapshot. */
    data class LifeStats(
        val daysLived: Long,
        val totalDays: Long,
        val daysRemaining: Long,
        val percentage: Double
    )

    /** Whole days between the birth date and the current date (negative if birthDate is in the future). */
    fun daysLived(birthDate: LocalDate, currentDate: LocalDate): Long =
        ChronoUnit.DAYS.between(birthDate, currentDate)

    /** Whole weeks lived, clamped to >= 0 so future birth dates never fill grid cells. */
    fun weeksLived(birthDate: LocalDate, currentDate: LocalDate): Int =
        ChronoUnit.WEEKS.between(birthDate, currentDate).toInt().coerceAtLeast(0)

    /** 1-based day of the year for the given date. */
    fun dayOfYear(currentDate: LocalDate): Int = currentDate.dayOfYear

    /** Number of days in the given year (365, or 366 for leap years). */
    fun totalDaysInYear(year: Int): Int =
        if (LocalDate.of(year, 1, 1).isLeapYear) 366 else 365

    /**
     * Number of rows needed for a days-of-year grid with the given column count.
     * Uses ceil so the last (possibly partial) row is always included.
     */
    fun rowsForDaysOfYearGrid(year: Int, cols: Int = 20): Int =
        ceil(totalDaysInYear(year).toDouble() / cols).toInt()

    /**
     * 1-based week of the year, computed as whole days since Jan 1 divided by 7.
     * Clamped to the 1..totalWeeks range, so a 53rd partial week folds into week 52.
     */
    fun weekOfYear(currentDate: LocalDate, totalWeeks: Int = 52): Int {
        val startOfYear = LocalDate.of(currentDate.year, 1, 1)
        val week = (ChronoUnit.DAYS.between(startOfYear, currentDate) / 7 + 1).toInt()
        return week.coerceIn(1, totalWeeks)
    }

    /**
     * Life progress statistics based on a fixed 365-day year approximation
     * (matches the renderer's text overlay behavior).
     */
    fun lifeStats(birthDate: LocalDate, lifeExpectancyYears: Int, currentDate: LocalDate): LifeStats {
        val days = daysLived(birthDate, currentDate)
        val total = lifeExpectancyYears * 365L
        val remaining = (total - days).coerceAtLeast(0)
        val pct = ((days.toDouble() / total) * 100).coerceIn(0.0, 100.0)
        return LifeStats(
            daysLived = days,
            totalDays = total,
            daysRemaining = remaining,
            percentage = pct
        )
    }

    /** Number of filled cells for the weeks-of-life grid (52 columns x lifeExpectancy rows). */
    fun filledWeeksOfLifeCells(birthDate: LocalDate, lifeExpectancyYears: Int, currentDate: LocalDate): Int {
        val totalCells = 52 * lifeExpectancyYears
        return weeksLived(birthDate, currentDate).coerceAtMost(totalCells)
    }

    /** Number of filled cells for the days-of-year grid. */
    fun filledDaysOfYearCells(currentDate: LocalDate): Int = dayOfYear(currentDate)

    /** Number of filled cells for the weeks-of-year grid. */
    fun filledWeeksOfYearCells(currentDate: LocalDate, totalWeeks: Int = 52): Int =
        weekOfYear(currentDate, totalWeeks)
}