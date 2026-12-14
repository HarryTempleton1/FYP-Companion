package com.example.fypcompanion.ui.resources

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.fypcompanion.data.AppDatabase
import com.example.fypcompanion.data.AppRepository
import com.example.fypcompanion.data.Resource
import com.example.fypcompanion.data.ResourceType
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ResourceViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = AppRepository(AppDatabase.getInstance(application))

    val resources: StateFlow<List<Resource>> = repository.resources
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun addResource(title: String, link: String, type: ResourceType) {
        if (title.isBlank() || link.isBlank()) return
        viewModelScope.launch {
            repository.saveResource(Resource(title = title.trim(), link = link, type = type))
        }
    }

    fun deleteResource(resource: Resource) {
        viewModelScope.launch { repository.deleteResource(resource) }
    }
}
