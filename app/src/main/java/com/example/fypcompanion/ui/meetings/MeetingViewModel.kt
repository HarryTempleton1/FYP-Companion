package com.example.fypcompanion.ui.meetings

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.fypcompanion.data.ActionPoint
import com.example.fypcompanion.data.AppDatabase
import com.example.fypcompanion.data.AppRepository
import com.example.fypcompanion.data.Meeting
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MeetingViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = AppRepository(AppDatabase.getInstance(application))

    val meetings: StateFlow<List<Meeting>> = repository.meetings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun actionPoints(meetingId: Int): Flow<List<ActionPoint>> = repository.actionPoints(meetingId)

    fun addMeeting(date: Long, location: String, summary: String) {
        viewModelScope.launch {
            repository.saveMeeting(Meeting(date = date, location = location.trim(), summary = summary.trim()))
        }
    }

    fun deleteMeeting(meeting: Meeting) {
        viewModelScope.launch { repository.deleteMeeting(meeting) }
    }

    fun addActionPoint(meetingId: Int, text: String) {
        if (text.isBlank()) return
        viewModelScope.launch {
            repository.saveActionPoint(ActionPoint(meetingId = meetingId, text = text.trim()))
        }
    }

    fun toggleActionPoint(actionPoint: ActionPoint) {
        viewModelScope.launch {
            repository.saveActionPoint(actionPoint.copy(isDone = !actionPoint.isDone))
        }
    }

    fun deleteActionPoint(actionPoint: ActionPoint) {
        viewModelScope.launch { repository.deleteActionPoint(actionPoint) }
    }
}
