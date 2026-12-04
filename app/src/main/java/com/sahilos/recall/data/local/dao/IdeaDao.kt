package com.sahilos.recall.data.local.dao
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.sahilos.recall.data.local.entity.IdeaEntity
import kotlinx.coroutines.flow.Flow
@Dao
interface IdeaDao {
    @Query("SELECT * FROM ideas ORDER BY isPinned DESC, createdAt DESC")
    fun observeAllIdeas(): Flow<List<IdeaEntity>>
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIdea(idea: IdeaEntity)
    @Query("UPDATE ideas SET isPinned = :isPinned WHERE id = :id")
    suspend fun setPinned(id: Int, isPinned: Boolean)
    @Delete
    suspend fun deleteIdea(idea: IdeaEntity)
    @Query("SELECT * FROM ideas ORDER BY createdAt DESC")
    suspend fun getAllIdeasSync(): List<IdeaEntity>
    @Query("DELETE FROM ideas")
    suspend fun deleteAllIdeas()
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllIdeas(list: List<IdeaEntity>)
}
