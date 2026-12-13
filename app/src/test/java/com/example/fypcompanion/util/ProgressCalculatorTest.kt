package com.example.fypcompanion.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ProgressCalculatorTest {

    @Test fun noMilestones_returnsZero() = assertEquals(0, ProgressCalculator.percentComplete(0, 0))

    @Test fun noneComplete_returnsZero() = assertEquals(0, ProgressCalculator.percentComplete(0, 5))

    @Test fun halfComplete_returnsFifty() = assertEquals(50, ProgressCalculator.percentComplete(2, 4))

    @Test fun allComplete_returnsHundred() = assertEquals(100, ProgressCalculator.percentComplete(5, 5))

    @Test fun roundsDown() = assertEquals(33, ProgressCalculator.percentComplete(1, 3))

    @Test fun roundsUp() = assertEquals(67, ProgressCalculator.percentComplete(2, 3))

    @Test fun completedAboveTotal_isCappedAtHundred() =
        assertEquals(100, ProgressCalculator.percentComplete(7, 5))

    @Test fun negativeCompleted_isTreatedAsZero() =
        assertEquals(0, ProgressCalculator.percentComplete(-2, 5))

    @Test fun pastDueAndIncomplete_isOverdue() =
        assertTrue(ProgressCalculator.isOverdue(dueDate = 100L, isComplete = false, now = 200L))

    @Test fun pastDueButComplete_isNotOverdue() =
        assertFalse(ProgressCalculator.isOverdue(dueDate = 100L, isComplete = true, now = 200L))

    @Test fun futureDue_isNotOverdue() =
        assertFalse(ProgressCalculator.isOverdue(dueDate = 300L, isComplete = false, now = 200L))
}
