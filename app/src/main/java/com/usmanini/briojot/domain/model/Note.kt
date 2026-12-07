package com.usmanini.briojot.domain.model

import java.util.UUID

/**
 * Represents a single checkable item inside a checklist note.
 */
data class ChecklistItem(
    val id: String = UUID.randomUUID().toString(),
    val text: String = "",
    val isChecked: Boolean = false
)

/**
 * Studio Clean Light Mode pastel tints available for notes and checklists.
 */
enum class NoteColor(val label: String, val colorHex: Long) {
    DEFAULT("Default", 0xFFFFFFFF),
    MINT("Soft Mint", 0xFFECFDF5),
    SAND("Warm Sand", 0xFFFFFBEB),
    SKY("Pale Sky", 0xFFF0F9FF),
    BLUSH("Soft Blush", 0xFFFFF1F2);

    companion object {
        fun fromName(name: String?): NoteColor =
            entries.firstOrNull { it.name == name } ?: DEFAULT
    }
}

/**
 * Categories for organizing notes and checklists.
 */
enum class NoteCategory(val label: String) {
    GENERAL("General"),
    PERSONAL("Personal"),
    WORK("Work"),
    IDEAS("Ideas");

    companion object {
        fun fromName(name: String?): NoteCategory =
            entries.firstOrNull { it.name == name } ?: GENERAL
    }
}

/**
 * Core domain entity representing a text note or interactive checklist.
 */
data class Note(
    val id: Long = 0L,
    val title: String = "",
    val content: String = "",
    val isChecklist: Boolean = false,
    val checklistItems: List<ChecklistItem> = emptyList(),
    val color: NoteColor = NoteColor.DEFAULT,
    val category: NoteCategory = NoteCategory.GENERAL,
    val isPinned: Boolean = false,
    val isArchived: Boolean = false,
    val isTrashed: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val trashedAt: Long? = null
) {
    /** Returns true when title, body, and all checklist items contain no visible characters. */
    fun isEffectivelyEmpty(): Boolean {
        val hasTitle = title.isNotBlank()
        val hasBody = !isChecklist && content.isNotBlank()
        val hasItems = isChecklist && checklistItems.any { it.text.isNotBlank() }
        return !hasTitle && !hasBody && !hasItems
    }
}
