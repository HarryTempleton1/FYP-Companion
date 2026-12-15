package com.example.fypcompanion.util

import org.junit.Assert.assertEquals
import org.junit.Test

class RiskRatingTest {

    @Test fun score_multipliesLikelihoodAndImpact() = assertEquals(15, RiskRating.score(3, 5))

    @Test fun score_minimumIsOne() = assertEquals(1, RiskRating.score(1, 1))

    @Test fun score_maximumIsTwentyFive() = assertEquals(25, RiskRating.score(5, 5))

    @Test fun score_clampsOutOfRangeInputs() = assertEquals(5, RiskRating.score(0, 9))

    @Test fun severity_fifteenIsHigh() = assertEquals(Severity.HIGH, RiskRating.severity(15))

    @Test fun severity_fourteenIsMedium() = assertEquals(Severity.MEDIUM, RiskRating.severity(14))

    @Test fun severity_eightIsMedium() = assertEquals(Severity.MEDIUM, RiskRating.severity(8))

    @Test fun severity_sevenIsLow() = assertEquals(Severity.LOW, RiskRating.severity(7))

    @Test fun countBySeverity_groupsScoresIntoBands() {
        val counts = RiskRating.countBySeverity(listOf(25, 15, 10, 8, 3))
        assertEquals(2, counts[Severity.HIGH])
        assertEquals(2, counts[Severity.MEDIUM])
        assertEquals(1, counts[Severity.LOW])
    }

    @Test fun countBySeverity_emptyListGivesZeros() {
        val counts = RiskRating.countBySeverity(emptyList())
        assertEquals(0, counts[Severity.HIGH])
        assertEquals(0, counts[Severity.MEDIUM])
        assertEquals(0, counts[Severity.LOW])
    }
}
