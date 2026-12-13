package com.example.fypcompanion.ui.milestones

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.fypcompanion.data.AppDatabase
import com.example.fypcompanion.data.Milestone
import com.example.fypcompanion.data.MilestoneRepository
import com.example.fypcompanion.util.ProgressCalculator
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MilestoneViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = MilestoneRepository(
        AppDatabase.getInstance(application).milestoneDao()
    )

    val milestones: StateFlow<List<Milestone>> = repository.milestones
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val progressPercent: StateFlow<Int> = combine(
        repository.completedCount,
        repository.totalCount
    ) { completed, total ->
        ProgressCalculator.percentComplete(completed, total)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    val overdueCount: StateFlow<Int> = repository.milestones
        .map { list ->
            val now = System.currentTimeMillis()
            list.count { ProgressCalculator.isOverdue(it.dueDate, it.isComplete, now) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    fun addMilestone(title: String, description: String, dueDate: Long) {
        if (title.isBlank()) return
        viewModelScope.launch {
            repository.save(Milestone(title = title.trim(), description = description.trim(), dueDate = dueDate))
        }
    }

    fun toggleComplete(milestone: Milestone) {
        viewModelScope.launch { repository.setComplete(milestone, !milestone.isComplete) }
    }

    fun delete(milestone: Milestone) {
        viewModelScope.launch { repository.delete(milestone) }
    }
}
