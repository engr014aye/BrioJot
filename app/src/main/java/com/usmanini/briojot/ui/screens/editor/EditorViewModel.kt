package com.usmanini.briojot.ui.screens.editor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.usmanini.briojot.domain.model.ChecklistItem
import com.usmanini.briojot.domain.model.Note
import com.usmanini.briojot.domain.model.NoteCategory
import com.usmanini.briojot.domain.model.NoteColor
import com.usmanini.briojot.domain.repository.NoteRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.UUID

data class EditorUiState(
    val noteId: Long = 0L,
    val title: String = "",
    val content: String = "",
    val isChecklist: Boolean = false,
    val checklistItems: List<ChecklistItem> = emptyList(),
    val newItemText: String = "",
    val color: NoteColor = NoteColor.DEFAULT,
    val category: NoteCategory = NoteCategory.GENERAL,
    val isPinned: Boolean = false,
    val isArchived: Boolean = false,
    val isTrashed: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val isLoaded: Boolean = false,
    val isExiting: Boolean = false
) {
    val wordCount: Int
        get() {
            val combined = buildString {
                if (title.isNotBlank()) append(title).append(' ')
                if (isChecklist) {
                    checklistItems.forEach { if (it.text.isNotBlank()) append(it.text).append(' ') }
                } else {
                    append(content)
                }
            }.trim()
            return if (combined.isEmpty()) 0 else combined.split(Regex("\\s+")).size
        }

    val charCount: Int
        get() = if (isChecklist) {
            checklistItems.sumOf { it.text.length } + title.length
        } else {
            title.length + content.length
        }
}

class EditorViewModel(
    private val initialNoteId: Long,
    private val initialIsChecklist: Boolean,
    private val noteRepository: NoteRepository,
    private val persistenceScope: CoroutineScope
) : ViewModel() {

    private val _uiState = MutableStateFlow(EditorUiState())
    val uiState: StateFlow<EditorUiState> = _uiState.asStateFlow()

    private val saveMutex = Mutex()
    private var autoSaveJob: Job? = null
    private var hasUnsavedChanges = false

    init {
        loadInitialNote()
    }

    private fun loadInitialNote() {
        viewModelScope.launch {
            if (initialNoteId > 0L) {
                val existing = noteRepository.getNoteById(initialNoteId)
                if (existing != null) {
                    _uiState.value = EditorUiState(
                        noteId = existing.id,
                        title = existing.title,
                        content = existing.content,
                        isChecklist = existing.isChecklist,
                        checklistItems = existing.checklistItems,
                        color = existing.color,
                        category = existing.category,
                        isPinned = existing.isPinned,
                        isArchived = existing.isArchived,
                        isTrashed = existing.isTrashed,
                        createdAt = existing.createdAt,
                        updatedAt = existing.updatedAt,
                        isLoaded = true
                    )
                    return@launch
                }
            }
            val now = System.currentTimeMillis()
            _uiState.value = EditorUiState(
                isChecklist = initialIsChecklist,
                checklistItems = if (initialIsChecklist) listOf(ChecklistItem()) else emptyList(),
                createdAt = now,
                updatedAt = now,
                isLoaded = true
            )
        }
    }

    fun onTitleChange(value: String) {
        updateAndAutoSave { it.copy(title = value, updatedAt = System.currentTimeMillis()) }
    }

    fun onContentChange(value: String) {
        updateAndAutoSave { it.copy(content = value, updatedAt = System.currentTimeMillis()) }
    }

    fun onNewItemTextChange(value: String) {
        _uiState.update { it.copy(newItemText = value) }
    }

    fun addChecklistItem() {
        val trimmed = _uiState.value.newItemText.trim()
        if (trimmed.isEmpty()) return
        val newItem = ChecklistItem(id = UUID.randomUUID().toString(), text = trimmed, isChecked = false)
        updateAndAutoSave { state ->
            state.copy(
                checklistItems = state.checklistItems + newItem,
                newItemText = "",
                updatedAt = System.currentTimeMillis()
            )
        }
    }

    fun appendEmptyChecklistItem(): String {
        val newId = UUID.randomUUID().toString()
        val newItem = ChecklistItem(id = newId, text = "", isChecked = false)
        updateAndAutoSave { state ->
            state.copy(
                checklistItems = state.checklistItems + newItem,
                updatedAt = System.currentTimeMillis()
            )
        }
        return newId
    }

    fun onChecklistItemTextChange(itemId: String, text: String) {
        updateAndAutoSave { state ->
            state.copy(
                checklistItems = state.checklistItems.map { item ->
                    if (item.id == itemId) item.copy(text = text) else item
                },
                updatedAt = System.currentTimeMillis()
            )
        }
    }

    fun onChecklistItemCheckedChange(itemId: String, checked: Boolean) {
        updateAndAutoSave { state ->
            state.copy(
                checklistItems = state.checklistItems.map { item ->
                    if (item.id == itemId) item.copy(isChecked = checked) else item
                },
                updatedAt = System.currentTimeMillis()
            )
        }
    }

    fun deleteChecklistItem(itemId: String) {
        updateAndAutoSave { state ->
            state.copy(
                checklistItems = state.checklistItems.filterNot { it.id == itemId },
                updatedAt = System.currentTimeMillis()
            )
        }
    }

    fun moveChecklistItem(index: Int, delta: Int) {
        val current = _uiState.value.checklistItems
        val targetIndex = index + delta
        if (index !in current.indices || targetIndex !in current.indices) return
        val mutable = current.toMutableList()
        val moved = mutable.removeAt(index)
        mutable.add(targetIndex, moved)
        updateAndAutoSave { state ->
            state.copy(
                checklistItems = mutable,
                updatedAt = System.currentTimeMillis()
            )
        }
    }

    fun toggleChecklistMode() {
        updateAndAutoSave { state ->
            if (state.isChecklist) {
                val joined = state.checklistItems
                    .map { it.text.trimEnd() }
                    .filter { it.isNotBlank() }
                    .joinToString("\n")
                state.copy(
                    isChecklist = false,
                    content = joined,
                    updatedAt = System.currentTimeMillis()
                )
            } else {
                val lines = state.content
                    .lines()
                    .map { it.trim() }
                    .filter { it.isNotEmpty() }
                val items = if (lines.isEmpty()) {
                    listOf(ChecklistItem())
                } else {
                    lines.map { ChecklistItem(text = it) }
                }
                state.copy(
                    isChecklist = true,
                    checklistItems = items,
                    updatedAt = System.currentTimeMillis()
                )
            }
        }
    }

    fun setColor(color: NoteColor) {
        updateAndAutoSave { it.copy(color = color, updatedAt = System.currentTimeMillis()) }
    }

    fun setCategory(category: NoteCategory) {
        updateAndAutoSave { it.copy(category = category, updatedAt = System.currentTimeMillis()) }
    }

    fun togglePinned() {
        updateAndAutoSave {
            it.copy(
                isPinned = !it.isPinned,
                isArchived = false,
                updatedAt = System.currentTimeMillis()
            )
        }
    }

    fun archiveAndExit(onDone: () -> Unit) {
        val current = _uiState.value
        if (current.isExiting) return
        _uiState.update { it.copy(isExiting = true) }
        autoSaveJob?.cancel()

        persistenceScope.launch {
            saveMutex.withLock {
                val note = current.toDomainNote().copy(
                    isArchived = true,
                    isPinned = false,
                    updatedAt = System.currentTimeMillis()
                )
                if (note.isEffectivelyEmpty()) {
                    if (note.id > 0L) noteRepository.deletePermanently(note.id)
                } else {
                    noteRepository.upsertNote(note)
                }
            }
        }
        onDone()
    }

    fun moveToTrashAndExit(onDone: () -> Unit) {
        val current = _uiState.value
        if (current.isExiting) return
        _uiState.update { it.copy(isExiting = true) }
        autoSaveJob?.cancel()

        persistenceScope.launch {
            saveMutex.withLock {
                if (current.noteId > 0L) {
                    val now = System.currentTimeMillis()
                    val note = current.toDomainNote().copy(
                        isTrashed = true,
                        isPinned = false,
                        isArchived = false,
                        trashedAt = now,
                        updatedAt = now
                    )
                    noteRepository.upsertNote(note)
                }
            }
        }
        onDone()
    }

    fun saveAndExit(onDone: () -> Unit) {
        val current = _uiState.value
        if (current.isExiting) return
        _uiState.update { it.copy(isExiting = true) }
        autoSaveJob?.cancel()

        val pendingItemText = current.newItemText.trim()
        val finalizedState = (if (current.isChecklist && pendingItemText.isNotEmpty()) {
            current.copy(
                checklistItems = current.checklistItems + ChecklistItem(text = pendingItemText),
                newItemText = ""
            )
        } else {
            current
        }).copy(isExiting = true)

        if (hasUnsavedChanges || finalizedState.noteId > 0L || !finalizedState.toDomainNote().isEffectivelyEmpty()) {
            persistenceScope.launch {
                saveMutex.withLock {
                    persistStateLocked(finalizedState)
                }
            }
        }
        onDone()
    }

    private fun updateAndAutoSave(transform: (EditorUiState) -> EditorUiState) {
        _uiState.update { current ->
            if (!current.isLoaded || current.isExiting) current else transform(current)
        }
        hasUnsavedChanges = true
        autoSaveJob?.cancel()
        autoSaveJob = viewModelScope.launch {
            delay(250L)
            saveMutex.withLock {
                persistStateLocked(_uiState.value)
            }
        }
    }

    private suspend fun persistStateLocked(state: EditorUiState) {
        if (!state.isLoaded) return
        val note = state.toDomainNote()
        if (note.isEffectivelyEmpty()) {
            if (note.id > 0L) {
                noteRepository.deletePermanently(note.id)
                _uiState.update { it.copy(noteId = 0L) }
            }
            hasUnsavedChanges = false
            return
        }

        val persistedId = noteRepository.upsertNote(note)
        if (state.noteId == 0L && persistedId > 0L) {
            _uiState.update { it.copy(noteId = persistedId) }
        }
        hasUnsavedChanges = false
    }

    private fun EditorUiState.toDomainNote(): Note = Note(
        id = noteId,
        title = title.trim(),
        content = content,
        isChecklist = isChecklist,
        checklistItems = checklistItems.filter { it.text.isNotBlank() || !isExiting },
        color = color,
        category = category,
        isPinned = isPinned,
        isArchived = isArchived,
        isTrashed = isTrashed,
        createdAt = createdAt,
        updatedAt = updatedAt
    )

    override fun onCleared() {
        super.onCleared()
        val current = _uiState.value
        if (!current.isExiting && current.isLoaded && hasUnsavedChanges) {
            persistenceScope.launch {
                saveMutex.withLock {
                    persistStateLocked(current)
                }
            }
        }
    }

    class Factory(
        private val noteId: Long,
        private val isChecklist: Boolean,
        private val noteRepository: NoteRepository,
        private val persistenceScope: CoroutineScope
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            EditorViewModel(noteId, isChecklist, noteRepository, persistenceScope) as T
    }
}
