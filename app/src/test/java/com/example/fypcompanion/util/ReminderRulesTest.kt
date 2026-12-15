package com.example.fypcompanion.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ReminderRulesTest {
    private val day = DateRules.ONE_DAY_MS

    @Test fun dueInThreeDays_remindsInTwoDays() =
        assertEquals(2 * day, ReminderRules.reminderDelayMs(dueDate = 3 * day, now = 0L))

    @Test fun dueInTwelveHours_remindsImmediately() =
        assertEquals(0L, ReminderRules.reminderDelayMs(dueDate = day / 2, now = 0L))

    @Test fun exactlyOneDayAway_remindsImmediately() =
        assertEquals(0L, ReminderRules.reminderDelayMs(dueDate = day, now = 0L))

    @Test fun deadlinePassed_returnsNull() =
        assertNull(ReminderRules.reminderDelayMs(dueDate = 100L, now = 200L))

    @Test fun deadlineIsNow_returnsNull() =
        assertNull(ReminderRules.reminderDelayMs(dueDate = 200L, now = 200L))
}
