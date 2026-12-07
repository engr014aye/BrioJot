package com.usmanini.briojot.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.usmanini.briojot.domain.model.SortOrder
import com.usmanini.briojot.domain.model.UserPreferences
import com.usmanini.briojot.domain.model.ViewMode
import com.usmanini.briojot.domain.repository.NoteRepository
import com.usmanini.briojot.domain.repository.PreferencesRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SettingsUiState(
    val preferences: UserPreferences = UserPreferences(),
    val trashedCount: Int = 0
)

class SettingsViewModel(
    private val preferencesRepository: PreferencesRepository,
    private val noteRepository: NoteRepository
) : ViewModel() {

    val uiState: StateFlow<SettingsUiState> = combine(
        preferencesRepository.preferencesFlow,
        noteRepository.observeTrashedCount()
    ) { prefs, trashedCount ->
        SettingsUiState(
            preferences = prefs,
            trashedCount = trashedCount
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SettingsUiState()
    )

    fun setViewMode(viewMode: ViewMode) {
        viewModelScope.launch {
            preferencesRepository.setViewMode(viewMode)
        }
    }

    fun setSortOrder(sortOrder: SortOrder) {
        viewModelScope.launch {
            preferencesRepository.setSortOrder(sortOrder)
        }
    }

    fun clearAllTrash() {
        viewModelScope.launch {
            noteRepository.emptyTrash()
        }
    }

    class Factory(
        private val preferencesRepository: PreferencesRepository,
        private val noteRepository: NoteRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            SettingsViewModel(preferencesRepository, noteRepository) as T
    }
}
