package com.sahilos.recall.data.repository
import com.sahilos.recall.core.common.ClockProvider
import com.sahilos.recall.data.local.dao.IdeaDao
import com.sahilos.recall.data.local.entity.IdeaEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton
@Singleton
class IdeaRepository @Inject constructor(
    private val ideaDao: IdeaDao,
    private val clockProvider: ClockProvider
) {
    fun observeAllIdeas(): Flow<List<IdeaEntity>> = ideaDao.observeAllIdeas()
    suspend fun saveIdea(text: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        ideaDao.insertIdea(
            IdeaEntity(
                text = trimmed,
                createdAt = clockProvider.nowEpochMs(),
                isPinned = false
            )
        )
    }
    suspend fun restoreIdea(idea: IdeaEntity) {
        ideaDao.insertIdea(idea)
    }
    suspend fun togglePin(idea: IdeaEntity) {
        ideaDao.setPinned(idea.id, !idea.isPinned)
    }
    suspend fun deleteIdea(idea: IdeaEntity) {
        ideaDao.deleteIdea(idea)
    }
}
