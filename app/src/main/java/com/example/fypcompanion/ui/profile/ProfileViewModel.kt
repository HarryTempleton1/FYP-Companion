package com.example.fypcompanion.ui.profile

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.fypcompanion.data.AppDatabase
import com.example.fypcompanion.data.AppRepository
import com.example.fypcompanion.data.Objective
import com.example.fypcompanion.data.Project
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ProfileViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = AppRepository(AppDatabase.getInstance(application))

    val project: StateFlow<Project?> = repository.project
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val objectives: StateFlow<List<Objective>> = repository.objectives
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun saveProject(
        title: String,
        description: String,
        aims: String,
        supervisorName: String,
        startDate: Long,
        submissionDate: Long
    ) {
        if (title.isBlank() || submissionDate < startDate) return
        viewModelScope.launch {
            repository.saveProject(
                Project(
                    title = title.trim(),
                    description = description.trim(),
                    aims = aims.trim(),
                    supervisorName = supervisorName.trim(),
                    startDate = startDate,
                    submissionDate = submissionDate
                )
            )
        }
    }

    fun addObjective(text: String) {
        if (text.isBlank()) return
        viewModelScope.launch { repository.saveObjective(Objective(text = text.trim())) }
    }

    fun toggleObjective(objective: Objective) {
        viewModelScope.launch { repository.saveObjective(objective.copy(isAchieved = !objective.isAchieved)) }
    }

    fun deleteObjective(objective: Objective) {
        viewModelScope.launch { repository.deleteObjective(objective) }
    }
}
