package com.usmanini.briojot.domain.repository

import com.usmanini.briojot.domain.model.Note
import kotlinx.coroutines.flow.Flow

/**
 * Abstraction for offline local persistence of notes and checklists.
 */
interface NoteRepository {
    fun observeActiveNotes(): Flow<List<Note>>
    fun observeArchivedNotes(): Flow<List<Note>>
    fun observeTrashedNotes(): Flow<List<Note>>
    fun observeTrashedCount(): Flow<Int>
    suspend fun getNoteById(id: Long): Note?
    suspend fun upsertNote(note: Note): Long
    suspend fun setPinned(id: Long, pinned: Boolean)
    suspend fun archiveNote(id: Long)
    suspend fun unarchiveNote(id: Long)
    suspend fun moveToTrash(id: Long)
    suspend fun restoreFromTrash(id: Long)
    suspend fun deletePermanently(id: Long)
    suspend fun emptyTrash()
}
