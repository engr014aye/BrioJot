package com.usmanini.briojot

import android.app.Application
import com.usmanini.briojot.data.local.BrioJotDatabase
import com.usmanini.briojot.data.preferences.DataStorePreferencesRepository
import com.usmanini.briojot.data.repository.RoomNoteRepository
import com.usmanini.briojot.domain.repository.NoteRepository
import com.usmanini.briojot.domain.repository.PreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

/**
 * Lightweight dependency container shared across the app lifecycle.
 */
class AppContainer(application: Application) {
    private val database: BrioJotDatabase by lazy {
        BrioJotDatabase.create(application)
    }

    val noteRepository: NoteRepository by lazy {
        RoomNoteRepository(database.noteDao())
    }

    val preferencesRepository: PreferencesRepository by lazy {
        DataStorePreferencesRepository(application)
    }

    /** Application-scoped IO coroutine scope for guaranteed persistence across screen exits. */
    val persistenceScope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
}

/**
 * Application entry point initializing BrioJot's offline container.
 */
class BrioJotApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
