package com.usmanini.briojot.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.usmanini.briojot.domain.model.SortOrder
import com.usmanini.briojot.domain.model.UserPreferences
import com.usmanini.briojot.domain.model.ViewMode
import com.usmanini.briojot.domain.repository.PreferencesRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.IOException

private val Context.brioJotDataStore: DataStore<Preferences> by preferencesDataStore(name = "briojot_prefs")

/**
 * Jetpack DataStore Preferences implementation of [PreferencesRepository].
 */
class DataStorePreferencesRepository(
    private val context: Context
) : PreferencesRepository {

    private object Keys {
        val VIEW_MODE = stringPreferencesKey("view_mode")
        val SORT_ORDER = stringPreferencesKey("sort_order")
    }

    override val preferencesFlow: Flow<UserPreferences> =
        context.brioJotDataStore.data
            .catch { exception ->
                if (exception is IOException) {
                    emit(emptyPreferences())
                } else {
                    throw exception
                }
            }
            .map { prefs ->
                UserPreferences(
                    viewMode = ViewMode.fromName(prefs[Keys.VIEW_MODE]),
                    sortOrder = SortOrder.fromName(prefs[Keys.SORT_ORDER])
                )
            }
            .flowOn(Dispatchers.IO)

    override suspend fun setViewMode(viewMode: ViewMode) {
        withContext(Dispatchers.IO) {
            context.brioJotDataStore.edit { prefs ->
                prefs[Keys.VIEW_MODE] = viewMode.name
            }
        }
    }

    override suspend fun setSortOrder(sortOrder: SortOrder) {
        withContext(Dispatchers.IO) {
            context.brioJotDataStore.edit { prefs ->
                prefs[Keys.SORT_ORDER] = sortOrder.name
            }
        }
    }
}
