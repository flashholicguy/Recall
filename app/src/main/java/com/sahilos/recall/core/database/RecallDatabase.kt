package com.sahilos.recall.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.sahilos.recall.data.local.dao.IdeaDao
import com.sahilos.recall.data.local.dao.TaskDao
import com.sahilos.recall.data.local.entity.IdeaEntity
import com.sahilos.recall.data.local.entity.TaskEntity

@Database(
    entities = [TaskEntity::class, IdeaEntity::class],
    version = 2,
    exportSchema = true
)
abstract class RecallDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao
    abstract fun ideaDao(): IdeaDao

    companion object {
        const val DATABASE_NAME = "recall.db"
    }
}
