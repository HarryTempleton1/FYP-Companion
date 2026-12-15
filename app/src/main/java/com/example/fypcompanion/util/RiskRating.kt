package com.example.fypcompanion.util

enum class Severity { LOW, MEDIUM, HIGH }

/** Pure risk-scoring logic, kept separate from the UI so it can be unit tested. */
object RiskRating {

    /** Risk score = likelihood x impact, with both inputs limited to the 1-5 scale. */
    fun score(likelihood: Int, impact: Int): Int =
        likelihood.coerceIn(1, 5) * impact.coerceIn(1, 5)

    fun severity(score: Int): Severity = when {
        score >= 15 -> Severity.HIGH
        score >= 8 -> Severity.MEDIUM
        else -> Severity.LOW
    }

    /** How many of the given risk scores fall in each severity band (zero if none). */
    fun countBySeverity(scores: List<Int>): Map<Severity, Int> {
        val counts = scores.groupingBy { severity(it) }.eachCount()
        return Severity.entries.associateWith { counts[it] ?: 0 }
    }
}
