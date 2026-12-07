package com.usmanini.briojot.domain.model

/**
 * Layout mode for note collections.
 */
enum class ViewMode(val label: String) {
    GRID("Grid"),
    LIST("List");

    companion object {
        fun fromName(name: String?): ViewMode =
            entries.firstOrNull { it.name == name } ?: GRID
    }
}

/**
 * Sort ordering for active notes on the Home screen.
 */
enum class SortOrder(val label: String) {
    NEWEST("Newest First"),
    OLDEST("Oldest First"),
    ALPHABETICAL("Alphabetical A–Z");

    companion object {
        fun fromName(name: String?): SortOrder =
            entries.firstOrNull { it.name == name } ?: NEWEST
    }
}

/**
 * Persisted user display preferences.
 */
data class UserPreferences(
    val viewMode: ViewMode = ViewMode.GRID,
    val sortOrder: SortOrder = SortOrder.NEWEST
)
