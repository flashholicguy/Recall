package com.sahilos.recall.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.sahilos.recall.data.local.dao.TaskDao
import com.sahilos.recall.data.local.entity.TaskEntity

@Database(
    entities = [TaskEntity::class],
    version = 1,
    exportSchema = true
)
abstract class RecallDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao

    companion object {
        const val DATABASE_NAME = "recall.db"
    }
}
