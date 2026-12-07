package com.usmanini.briojot.ui.screens.archive

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.usmanini.briojot.domain.model.Note
import com.usmanini.briojot.domain.repository.NoteRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ArchiveUiState(
    val notes: List<Note> = emptyList(),
    val isLoading: Boolean = true
)

class ArchiveViewModel(
    private val noteRepository: NoteRepository
) : ViewModel() {

    val uiState: StateFlow<ArchiveUiState> = noteRepository.observeArchivedNotes()
        .map { ArchiveUiState(notes = it, isLoading = false) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ArchiveUiState()
        )

    fun unarchiveNote(noteId: Long) {
        viewModelScope.launch {
            noteRepository.unarchiveNote(noteId)
        }
    }

    fun archiveNote(noteId: Long) {
        viewModelScope.launch {
            noteRepository.archiveNote(noteId)
        }
    }

    fun moveToTrash(noteId: Long) {
        viewModelScope.launch {
            noteRepository.moveToTrash(noteId)
        }
    }

    fun restoreFromTrash(noteId: Long) {
        viewModelScope.launch {
            noteRepository.restoreFromTrash(noteId)
        }
    }

    class Factory(
        private val noteRepository: NoteRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            ArchiveViewModel(noteRepository) as T
    }
}
