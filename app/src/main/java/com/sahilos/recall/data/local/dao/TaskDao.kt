package com.sahilos.recall.data.local.dao
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.sahilos.recall.data.local.entity.TaskEntity
import kotlinx.coroutines.flow.Flow
@Dao
interface TaskDao {
    @Query("SELECT * FROM tasks WHERE is_deleted = 0 ORDER BY updated_at DESC")
    fun observeAllActiveTasks(): Flow<List<TaskEntity>>
    @Query("SELECT * FROM tasks WHERE is_deleted = 1 ORDER BY updated_at DESC")
    fun observeDeletedTasks(): Flow<List<TaskEntity>>
    @Query("DELETE FROM tasks WHERE id = :id")
    suspend fun deleteById(id: String)
    @Query("DELETE FROM tasks WHERE is_deleted = 1")
    suspend fun deleteAllDeletedTasks(): Int
    @Query("SELECT * FROM tasks WHERE id = :id LIMIT 1")
    fun observeTaskById(id: String): Flow<TaskEntity?>
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTask(entity: TaskEntity)
    @Query("UPDATE tasks SET status = :status, completed_at = :completedAt, updated_at = :updatedAt WHERE id = :id")
    suspend fun updateTaskStatus(id: String, status: String, completedAt: Long?, updatedAt: Long)
    @Query("UPDATE tasks SET is_deleted = 1, updated_at = :updatedAt WHERE id = :id")
    suspend fun softDeleteTask(id: String, updatedAt: Long)
    @Query("UPDATE tasks SET is_deleted = 0, updated_at = :updatedAt WHERE id = :id")
    suspend fun restoreTask(id: String, updatedAt: Long)
    @Query("DELETE FROM tasks WHERE is_deleted = 1 AND updated_at < :cutoffEpochMs")
    suspend fun deleteSoftDeletedBefore(cutoffEpochMs: Long): Int
    @Query("SELECT * FROM tasks ORDER BY updated_at DESC")
    suspend fun getAllTasksSync(): List<TaskEntity>
    @Query("DELETE FROM tasks")
    suspend fun deleteAllTasks()
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllTasks(list: List<TaskEntity>)
}
