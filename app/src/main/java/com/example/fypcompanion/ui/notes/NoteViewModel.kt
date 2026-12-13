package com.example.fypcompanion.ui.notes

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.fypcompanion.data.AppDatabase
import com.example.fypcompanion.data.AppRepository
import com.example.fypcompanion.data.Note
import com.example.fypcompanion.data.NoteType
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class NoteViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = AppRepository(AppDatabase.getInstance(application))

    private val _filter = MutableStateFlow<NoteType?>(null) // null means "All"
    val filter: StateFlow<NoteType?> = _filter

    val notes: StateFlow<List<Note>> = _filter
        .flatMapLatest { type ->
            if (type == null) repository.notes() else repository.notesByType(type)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun setFilter(type: NoteType?) {
        _filter.value = type
    }

    fun addNote(title: String, body: String, type: NoteType) {
        if (title.isBlank()) return
        viewModelScope.launch {
            repository.saveNote(Note(title = title.trim(), body = body.trim(), type = type))
        }
    }

    fun deleteNote(note: Note) {
        viewModelScope.launch { repository.deleteNote(note) }
    }
}
