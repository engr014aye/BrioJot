package com.usmanini.briojot.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.usmanini.briojot.domain.model.Note
import com.usmanini.briojot.domain.model.NoteCategory
import com.usmanini.briojot.domain.model.NoteColor

/**
 * Room database entity storing a note or checklist locally on device.
 */
@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val title: String,
    val content: String,
    val isChecklist: Boolean,
    val checklistJson: String,
    val colorName: String,
    val categoryName: String,
    val isPinned: Boolean,
    val isArchived: Boolean,
    val isTrashed: Boolean,
    val createdAt: Long,
    val updatedAt: Long,
    val trashedAt: Long?
) {
    fun toDomain(): Note = Note(
        id = id,
        title = title,
        content = content,
        isChecklist = isChecklist,
        checklistItems = ChecklistCodec.decode(checklistJson),
        color = NoteColor.fromName(colorName),
        category = NoteCategory.fromName(categoryName),
        isPinned = isPinned,
        isArchived = isArchived,
        isTrashed = isTrashed,
        createdAt = createdAt,
        updatedAt = updatedAt,
        trashedAt = trashedAt
    )

    companion object {
        fun fromDomain(note: Note): NoteEntity = NoteEntity(
            id = note.id,
            title = note.title,
            content = note.content,
            isChecklist = note.isChecklist,
            checklistJson = ChecklistCodec.encode(note.checklistItems),
            colorName = note.color.name,
            categoryName = note.category.name,
            isPinned = note.isPinned,
            isArchived = note.isArchived,
            isTrashed = note.isTrashed,
            createdAt = note.createdAt,
            updatedAt = note.updatedAt,
            trashedAt = note.trashedAt
        )
    }
}
