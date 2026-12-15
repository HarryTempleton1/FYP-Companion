package com.example.fypcompanion.util

import org.junit.Assert.assertEquals
import org.junit.Test

class DateRulesTest {
    private val day = DateRules.ONE_DAY_MS

    @Test fun tenDaysAhead_returnsTen() = assertEquals(10L, DateRules.daysUntil(10 * day, 0L))

    @Test fun sameMoment_returnsZero() = assertEquals(0L, DateRules.daysUntil(500L, 500L))

    @Test fun lessThanOneDayAhead_returnsZero() = assertEquals(0L, DateRules.daysUntil(day / 24, 0L))

    @Test fun twoAndAHalfDaysAhead_returnsTwo() = assertEquals(2L, DateRules.daysUntil(day * 5 / 2, 0L))

    @Test fun oneDayInThePast_returnsMinusOne() = assertEquals(-1L, DateRules.daysUntil(0L, day))

    @Test fun endOfDay_isLastMillisecondOfThatDay() = assertEquals(day - 1, DateRules.endOfDay(0L))
}
