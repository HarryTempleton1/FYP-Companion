package com.example.fypcompanion.ui.risks

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.fypcompanion.data.AppDatabase
import com.example.fypcompanion.data.AppRepository
import com.example.fypcompanion.data.Risk
import com.example.fypcompanion.data.RiskStatus
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class RiskViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = AppRepository(AppDatabase.getInstance(application))

    val risks: StateFlow<List<Risk>> = repository.risks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun addRisk(title: String, likelihood: Int, impact: Int, mitigation: String) {
        if (title.isBlank()) return
        viewModelScope.launch {
            repository.saveRisk(
                Risk(
                    title = title.trim(),
                    likelihood = likelihood.coerceIn(1, 5),
                    impact = impact.coerceIn(1, 5),
                    mitigation = mitigation.trim()
                )
            )
        }
    }

    fun toggleStatus(risk: Risk) {
        val newStatus = if (risk.status == RiskStatus.OPEN) RiskStatus.MITIGATED else RiskStatus.OPEN
        viewModelScope.launch { repository.saveRisk(risk.copy(status = newStatus)) }
    }

    fun deleteRisk(risk: Risk) {
        viewModelScope.launch { repository.deleteRisk(risk) }
    }
}
