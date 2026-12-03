package com.sahilos.recall.di

import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.sahilos.recall.core.database.RecallDatabase
import com.sahilos.recall.data.local.dao.IdeaDao
import com.sahilos.recall.data.local.dao.TaskDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    private val MIGRATION_1_2 = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `ideas` (
                    `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `text` TEXT NOT NULL,
                    `createdAt` INTEGER NOT NULL,
                    `isPinned` INTEGER NOT NULL DEFAULT 0
                )
                """.trimIndent()
            )
        }
    }

    @Provides
    @Singleton
    fun provideRecallDatabase(
        @ApplicationContext context: Context
    ): RecallDatabase = Room.databaseBuilder(
        context,
        RecallDatabase::class.java,
        RecallDatabase.DATABASE_NAME
    )
        .addMigrations(MIGRATION_1_2)
        .build()

    @Provides
    fun provideTaskDao(database: RecallDatabase): TaskDao = database.taskDao()

    @Provides
    fun provideIdeaDao(database: RecallDatabase): IdeaDao = database.ideaDao()
}
