package com.usmanini.briojot.data.repository

import com.usmanini.briojot.data.local.NoteDao
import com.usmanini.briojot.data.local.NoteEntity
import com.usmanini.briojot.domain.model.Note
import com.usmanini.briojot.domain.repository.NoteRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

/**
 * Room-backed implementation of [NoteRepository] executing database mutations on [Dispatchers.IO].
 */
class RoomNoteRepository(
    private val noteDao: NoteDao
) : NoteRepository {

    override fun observeActiveNotes(): Flow<List<Note>> =
        noteDao.observeActiveNotes()
            .map { entities -> entities.map { it.toDomain() } }
            .flowOn(Dispatchers.IO)

    override fun observeArchivedNotes(): Flow<List<Note>> =
        noteDao.observeArchivedNotes()
            .map { entities -> entities.map { it.toDomain() } }
            .flowOn(Dispatchers.IO)

    override fun observeTrashedNotes(): Flow<List<Note>> =
        noteDao.observeTrashedNotes()
            .map { entities -> entities.map { it.toDomain() } }
            .flowOn(Dispatchers.IO)

    override fun observeTrashedCount(): Flow<Int> =
        noteDao.observeTrashedCount().flowOn(Dispatchers.IO)

    override suspend fun getNoteById(id: Long): Note? = withContext(Dispatchers.IO) {
        noteDao.getNoteById(id)?.toDomain()
    }

    override suspend fun upsertNote(note: Note): Long = withContext(Dispatchers.IO) {
        val entity = NoteEntity.fromDomain(note)
        if (entity.id == 0L) {
            noteDao.insertNote(entity)
        } else {
            noteDao.updateNote(entity)
            entity.id
        }
    }

    override suspend fun setPinned(id: Long, pinned: Boolean) = withContext(Dispatchers.IO) {
        noteDao.setPinned(id, pinned, System.currentTimeMillis())
    }

    override suspend fun archiveNote(id: Long) = withContext(Dispatchers.IO) {
        noteDao.archiveNote(id, System.currentTimeMillis())
    }

    override suspend fun unarchiveNote(id: Long) = withContext(Dispatchers.IO) {
        noteDao.unarchiveNote(id, System.currentTimeMillis())
    }

    override suspend fun moveToTrash(id: Long) = withContext(Dispatchers.IO) {
        noteDao.moveToTrash(id, System.currentTimeMillis())
    }

    override suspend fun restoreFromTrash(id: Long) = withContext(Dispatchers.IO) {
        noteDao.restoreFromTrash(id, System.currentTimeMillis())
    }

    override suspend fun deletePermanently(id: Long) = withContext(Dispatchers.IO) {
        noteDao.deletePermanently(id)
    }

    override suspend fun emptyTrash() = withContext(Dispatchers.IO) {
        noteDao.emptyTrash()
    }
}
