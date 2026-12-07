package com.usmanini.briojot.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.usmanini.briojot.domain.model.HomeFilter
import com.usmanini.briojot.domain.model.Note
import com.usmanini.briojot.domain.model.NoteCategory
import com.usmanini.briojot.domain.model.SortOrder
import com.usmanini.briojot.domain.model.ViewMode
import com.usmanini.briojot.domain.repository.NoteRepository
import com.usmanini.briojot.domain.repository.PreferencesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HomeUiState(
    val pinnedNotes: List<Note> = emptyList(),
    val otherNotes: List<Note> = emptyList(),
    val viewMode: ViewMode = ViewMode.GRID,
    val searchQuery: String = "",
    val selectedFilter: HomeFilter = HomeFilter.ALL,
    val hasAnyNotes: Boolean = false,
    val isLoading: Boolean = true
)

class HomeViewModel(
    private val noteRepository: NoteRepository,
    private val preferencesRepository: PreferencesRepository
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val selectedFilter = MutableStateFlow(HomeFilter.ALL)

    val uiState: StateFlow<HomeUiState> = combine(
        noteRepository.observeActiveNotes(),
        preferencesRepository.preferencesFlow,
        searchQuery,
        selectedFilter
    ) { allActive, prefs, query, filter ->
        val filtered = allActive
            .filter { note -> matchesFilter(note, filter) }
            .filter { note -> matchesQuery(note, query) }

        val sorted = sortNotes(filtered, prefs.sortOrder)
        val pinned = sorted.filter { it.isPinned }
        val others = sorted.filterNot { it.isPinned }

        HomeUiState(
            pinnedNotes = pinned,
            otherNotes = others,
            viewMode = prefs.viewMode,
            searchQuery = query,
            selectedFilter = filter,
            hasAnyNotes = allActive.isNotEmpty(),
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState()
    )

    fun onSearchQueryChange(query: String) {
        searchQuery.value = query
    }

    fun onFilterSelected(filter: HomeFilter) {
        selectedFilter.value = filter
    }

    fun toggleViewMode() {
        val next = if (uiState.value.viewMode == ViewMode.GRID) ViewMode.LIST else ViewMode.GRID
        viewModelScope.launch {
            preferencesRepository.setViewMode(next)
        }
    }

    fun archiveNote(noteId: Long) {
        viewModelScope.launch {
            noteRepository.archiveNote(noteId)
        }
    }

    fun unarchiveNote(noteId: Long) {
        viewModelScope.launch {
            noteRepository.unarchiveNote(noteId)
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

    private fun matchesFilter(note: Note, filter: HomeFilter): Boolean = when (filter) {
        HomeFilter.ALL -> true
        HomeFilter.PINNED -> note.isPinned
        HomeFilter.CHECKLISTS -> note.isChecklist
        HomeFilter.PERSONAL -> note.category == NoteCategory.PERSONAL
        HomeFilter.WORK -> note.category == NoteCategory.WORK
        HomeFilter.IDEAS -> note.category == NoteCategory.IDEAS
    }

    private fun matchesQuery(note: Note, rawQuery: String): Boolean {
        val q = rawQuery.trim()
        if (q.isEmpty()) return true
        return note.title.contains(q, ignoreCase = true) ||
            note.content.contains(q, ignoreCase = true) ||
            note.checklistItems.any { it.text.contains(q, ignoreCase = true) }
    }

    private fun sortNotes(notes: List<Note>, sortOrder: SortOrder): List<Note> = when (sortOrder) {
        SortOrder.NEWEST -> notes.sortedByDescending { it.updatedAt }
        SortOrder.OLDEST -> notes.sortedBy { it.updatedAt }
        SortOrder.ALPHABETICAL -> notes.sortedWith(
            compareBy(String.CASE_INSENSITIVE_ORDER) { note ->
                note.title.ifBlank {
                    if (note.isChecklist) {
                        note.checklistItems.firstOrNull { it.text.isNotBlank() }?.text.orEmpty()
                    } else {
                        note.content
                    }
                }
            }
        )
    }

    class Factory(
        private val noteRepository: NoteRepository,
        private val preferencesRepository: PreferencesRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            HomeViewModel(noteRepository, preferencesRepository) as T
    }
}
