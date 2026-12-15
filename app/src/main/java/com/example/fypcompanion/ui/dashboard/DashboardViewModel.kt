package com.example.fypcompanion.ui.dashboard

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.fypcompanion.data.AppDatabase
import com.example.fypcompanion.data.AppRepository
import com.example.fypcompanion.data.Milestone
import com.example.fypcompanion.data.MilestoneRepository
import com.example.fypcompanion.data.RiskStatus
import com.example.fypcompanion.util.DateRules
import com.example.fypcompanion.util.ProgressCalculator
import com.example.fypcompanion.util.RiskRating
import com.example.fypcompanion.util.Severity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class DashboardState(
    val projectTitle: String? = null,
    val daysToSubmission: Long? = null,
    val progressPercent: Int = 0,
    val completedMilestones: Int = 0,
    val totalMilestones: Int = 0,
    val overdueMilestones: Int = 0,
    val nextMilestone: Milestone? = null,
    val highRisks: Int = 0,
    val mediumRisks: Int = 0,
    val lowRisks: Int = 0
)

class DashboardViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getInstance(application)
    private val appRepository = AppRepository(db)
    private val milestoneRepository = MilestoneRepository(db.milestoneDao())

    val state: StateFlow<DashboardState> = combine(
        appRepository.project,
        milestoneRepository.milestones,
        appRepository.risks
    ) { project, milestones, risks ->
        val now = System.currentTimeMillis()
        val completed = milestones.count { it.isComplete }
        val openRiskScores = risks
            .filter { it.status == RiskStatus.OPEN }
            .map { RiskRating.score(it.likelihood, it.impact) }
        val bySeverity = RiskRating.countBySeverity(openRiskScores)

        DashboardState(
            projectTitle = project?.title,
            daysToSubmission = project?.let {
                DateRules.daysUntil(DateRules.endOfDay(it.submissionDate), now)
            },
            progressPercent = ProgressCalculator.percentComplete(completed, milestones.size),
            completedMilestones = completed,
            totalMilestones = milestones.size,
            overdueMilestones = milestones.count {
                ProgressCalculator.isOverdue(it.dueDate, it.isComplete, now)
            },
            nextMilestone = milestones.filter { !it.isComplete }.minByOrNull { it.dueDate },
            highRisks = bySeverity[Severity.HIGH] ?: 0,
            mediumRisks = bySeverity[Severity.MEDIUM] ?: 0,
            lowRisks = bySeverity[Severity.LOW] ?: 0
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DashboardState())
}
