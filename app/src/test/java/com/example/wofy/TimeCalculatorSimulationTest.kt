package com.example.wofy

import com.example.wofy.core.TimeCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

/**
 * Simulation suite for TimeCalculator.
 *
 * These tests simulate real-world scenarios on the plain JVM:
 * leap-year birthdays, future birth dates, boundary ages, week-53 years,
 * and full-life progress sweeps — verifying every value the wallpaper
 * renderer depends on.
 */
class TimeCalculatorSimulationTest {

    private val calculator = TimeCalculator()

    // ------------------------------------------------------------------
    // Weeks-of-life grid
    // ------------------------------------------------------------------

    @Test
    fun `weeks lived for a known date span`() {
        val birth = LocalDate.of(2000, 1, 1)
        val now = LocalDate.of(2024, 1, 1) // exactly 24 years
        val weeks = calculator.weeksLived(birth, now)
        assertEquals(1252, weeks)
    }

    @Test
    fun `leap-year birthday counts Feb 29 correctly`() {
        // Born on a leap day; one year later is 366 days => 52 whole weeks + 2 days
        val birth = LocalDate.of(2000, 2, 29)
        val oneYearLater = LocalDate.of(2001, 2, 28)
        assertEquals(52, calculator.weeksLived(birth, oneYearLater))

        val twoYearsLater = LocalDate.of(2002, 2, 28) // 731 days => 104 weeks + 3 days
        assertEquals(104, calculator.weeksLived(birth, twoYearsLater))
    }

    @Test
    fun `future birth date never fills any cell`() {
        val filled = calculator.filledWeeksOfLifeCells(
            birthDate = LocalDate.of(2100, 1, 1),
            lifeExpectancyYears = 80,
            currentDate = LocalDate.of(2026, 8, 23)
        )
        assertEquals("Future birthdays must not fill cells", 0, filled)
    }

    @Test
    fun `weeks clamp to grid size at end of life expectancy`() {
        // Someone born 200 years ago: weeks far exceed the grid
        val filled = calculator.filledWeeksOfLifeCells(
            birthDate = LocalDate.of(1826, 1, 1),
            lifeExpectancyYears = 80,
            currentDate = LocalDate.of(2026, 1, 1)
        )
        assertEquals(52 * 80, filled)
    }

    @Test
    fun `one day old baby fills zero cells but shows one day lived`() {
        val birth = LocalDate.of(2026, 8, 22)
        val stats = calculator.lifeStats(birth, lifeExpectancyYears = 80, currentDate = LocalDate.of(2026, 8, 23))
        assertEquals(0, calculator.weeksLived(birth, LocalDate.of(2026, 8, 23)))
        assertEquals(1L, stats.daysLived)
    }

    // ------------------------------------------------------------------
    // Days-of-year grid
    // ------------------------------------------------------------------

    @Test
    fun `non-leap year has 365 days and 19 rows in a 20-column grid`() {
        assertEquals(365, calculator.totalDaysInYear(2023))
        assertEquals(19, calculator.rowsForDaysOfYearGrid(2023, cols = 20)) // ceil(365/20)=19
    }

    @Test
    fun `leap year has 366 days and 19 rows in a 20-column grid`() {
        assertTrue(LocalDate.of(2024, 1, 1).isLeapYear)
        assertEquals(366, calculator.totalDaysInYear(2024))
        assertEquals(19, calculator.rowsForDaysOfYearGrid(2024, cols = 20))
    }

    @Test
    fun `century non-leap rule - 1900 and 2100 are not leap years`() {
        assertEquals(365, calculator.totalDaysInYear(1900))
        assertEquals(365, calculator.totalDaysInYear(2100))
    }

    @Test
    fun `day of year progresses across year boundary`() {
        assertEquals(365, calculator.dayOfYear(LocalDate.of(2023, 12, 31))) // non-leap
        assertEquals(1, calculator.dayOfYear(LocalDate.of(2024, 1, 1)))     // resets
        assertEquals(366, calculator.dayOfYear(LocalDate.of(2024, 12, 31))) // leap
    }

    @Test
    fun `filled days cells equal day of year`() {
        assertEquals(60, calculator.filledDaysOfYearCells(LocalDate.of(2024, 2, 29))) // leap day itself
    }

    // ------------------------------------------------------------------
    // Weeks-of-year grid
    // ------------------------------------------------------------------

    @Test
    fun `january first is week one`() {
        assertEquals(1, calculator.weekOfYear(LocalDate.of(2026, 1, 1)))
    }

    @Test
    fun `december thirtyfirst folds into week 52 even in leap years`() {
        // Day 366 => (366-1)/7+1 = 53 -> clamped to 52
        assertEquals(52, calculator.weekOfYear(LocalDate.of(2024, 12, 31)))
        assertEquals(52, calculator.weekOfYear(LocalDate.of(2023, 12, 31)))
    }

    @Test
    fun `week boundaries advance every seven days`() {
        assertEquals(1, calculator.weekOfYear(LocalDate.of(2026, 1, 7)))   // day 7 -> week 1
        assertEquals(2, calculator.weekOfYear(LocalDate.of(2026, 1, 8)))   // day 8 -> week 2
        assertEquals(10, calculator.weekOfYear(LocalDate.of(2026, 3, 6)))  // day 65 -> week 10
    }

    // ------------------------------------------------------------------
    // Life statistics / text overlay values
    // ------------------------------------------------------------------

    @Test
    fun `life stats at roughly half of life expectancy`() {
        val birth = LocalDate.of(1986, 1, 1)
        val now = LocalDate.of(2026, 1, 1) // 14610 days lived
        val stats = calculator.lifeStats(birth, lifeExpectancyYears = 80, currentDate = now)
        assertEquals(14610L, stats.daysLived)
        assertEquals(29200L, stats.totalDays)
        assertEquals(14590L, stats.daysRemaining)
        assertEquals(50.03, stats.percentage, 0.01)
    }

    @Test
    fun `percentage never exceeds 100 even past life expectancy`() {
        val stats = calculator.lifeStats(
            birthDate = LocalDate.of(1900, 1, 1),
            lifeExpectancyYears = 80,
            currentDate = LocalDate.of(2026, 1, 1)
        )
        assertEquals(100.0, stats.percentage, 0.0)
        assertEquals(0L, stats.daysRemaining)
    }

    @Test
    fun `percentage is zero or positive for future birth dates`() {
        val stats = calculator.lifeStats(
            birthDate = LocalDate.of(2100, 1, 1),
            lifeExpectancyYears = 80,
            currentDate = LocalDate.of(2026, 1, 1)
        )
        assertEquals(-27028L, stats.daysLived)    // raw negative is preserved for display honesty
        assertEquals(56228L, stats.daysRemaining) // total - negative days
        assertEquals(0.0, stats.percentage, 0.0)  // but percentage floors at 0
    }

    // ------------------------------------------------------------------
    // Full-life sweep simulation (every day from birth to ~80 years)
    // ------------------------------------------------------------------

    @Test
    fun `sweep - filled cells grow monotonically across an entire simulated life`() {
        val birth = LocalDate.of(1990, 6, 15)
        var lastFilled = -1
        var current = birth
        repeat(80 * 365) {
            current = current.plusDays(1)
            val filled = calculator.filledWeeksOfLifeCells(birth, 80, current)
            assertTrue(
                "Filled cells must be monotonic at $current ($filled < $lastFilled)",
                filled >= lastFilled
            )
            lastFilled = filled
        }
        // After ~80 simulated years the grid should be completely full
        assertEquals(52 * 80, lastFilled)
    }
}
