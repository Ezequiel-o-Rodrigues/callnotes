package com.callnotes.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [CallRecordEntity::class, DemandEntity::class],
    version = 1,
    exportSchema = true
)
abstract class CallNotesDatabase : RoomDatabase() {
    abstract fun callDao(): CallDao

    companion object {
        @Volatile
        private var instance: CallNotesDatabase? = null

        fun getInstance(context: Context): CallNotesDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    CallNotesDatabase::class.java,
                    "callnotes.db"
                ).build().also { instance = it }
            }
    }
}
