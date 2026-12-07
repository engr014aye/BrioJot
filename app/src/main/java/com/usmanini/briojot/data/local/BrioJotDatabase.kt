package com.usmanini.briojot.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * Local Room database for BrioJot. Strictly offline with no external sync.
 */
@Database(
    entities = [NoteEntity::class],
    version = 1,
    exportSchema = false
)
abstract class BrioJotDatabase : RoomDatabase() {
    abstract fun noteDao(): NoteDao

    companion object {
        private const val DB_NAME = "briojot.db"

        fun create(context: Context): BrioJotDatabase =
            Room.databaseBuilder(
                context.applicationContext,
                BrioJotDatabase::class.java,
                DB_NAME
            )
                .fallbackToDestructiveMigration()
                .build()
    }
}
