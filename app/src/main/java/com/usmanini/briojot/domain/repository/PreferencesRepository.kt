package com.usmanini.briojot.domain.repository

import com.usmanini.briojot.domain.model.SortOrder
import com.usmanini.briojot.domain.model.UserPreferences
import com.usmanini.briojot.domain.model.ViewMode
import kotlinx.coroutines.flow.Flow

/**
 * Abstraction for user preferences persisted locally via DataStore.
 */
interface PreferencesRepository {
    val preferencesFlow: Flow<UserPreferences>
    suspend fun setViewMode(viewMode: ViewMode)
    suspend fun setSortOrder(sortOrder: SortOrder)
}
