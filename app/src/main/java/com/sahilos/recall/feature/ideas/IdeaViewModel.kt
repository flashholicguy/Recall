package com.sahilos.recall.feature.ideas
import androidx.lifecycle.ViewModel
import com.sahilos.recall.core.common.AppResult
import com.sahilos.recall.core.common.ClockProvider
import com.sahilos.recall.domain.model.Task
import com.sahilos.recall.domain.model.TaskCategory
import com.sahilos.recall.domain.usecase.task.UpsertTaskUseCase
import androidx.lifecycle.viewModelScope
import com.sahilos.recall.data.local.entity.IdeaEntity
import com.sahilos.recall.data.repository.IdeaRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject
@HiltViewModel
class IdeaViewModel @Inject constructor(
    private val ideaRepository: IdeaRepository,
    private val upsertTaskUseCase: UpsertTaskUseCase,
    private val clockProvider: ClockProvider
) : ViewModel() {
    val ideas: StateFlow<List<IdeaEntity>> = ideaRepository.observeAllIdeas()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )
    private val _captureText = MutableStateFlow("")
    val captureText: StateFlow<String> = _captureText.asStateFlow()
    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 5)
    val snackbarEvents = _snackbarEvents.asSharedFlow()
    private val deletedStack = mutableListOf<IdeaEntity>()
    fun nowEpochMs(): Long = clockProvider.nowEpochMs()
    fun onCaptureTextChanged(value: String) {
        _captureText.value = value
    }
    fun onSaveCapturedIdea() {
        val trimmed = _captureText.value.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            try {
                ideaRepository.saveIdea(trimmed)
                _captureText.value = ""
                _snackbarEvents.emit("Saved to your brain")
            } catch (e: Exception) {
                _snackbarEvents.emit("Couldn't save idea. Try again.")
            }
        }
    }
    fun onUpdateIdea(idea: IdeaEntity, newText: String) {
        val trimmed = newText.trim()
        if (trimmed.isEmpty() || trimmed == idea.text) return
        viewModelScope.launch {
            try {
                ideaRepository.restoreIdea(idea.copy(text = trimmed))
                _snackbarEvents.emit("Idea updated")
            } catch (e: Exception) {
                _snackbarEvents.emit("Couldn't update idea. Try again.")
            }
        }
    }
    fun onConvertToTask(idea: IdeaEntity) {
        viewModelScope.launch {
            try {
                val now = clockProvider.nowEpochMs()
                val task = Task(
                    title = idea.text.trim(),
                    description = "",
                    category = TaskCategory.INBOX,
                    createdAtEpochMs = now,
                    updatedAtEpochMs = now
                )
                when (val result = upsertTaskUseCase(task)) {
                    is AppResult.Success -> {
                        ideaRepository.deleteIdea(idea)
                        _snackbarEvents.emit("Converted to task")
                    }
                    is AppResult.Error -> _snackbarEvents.emit(result.message)
                }
            } catch (e: Exception) {
                _snackbarEvents.emit("Couldn't convert idea.")
            }
        }
    }

    fun onTogglePin(idea: IdeaEntity) {
        viewModelScope.launch {
            try {
                ideaRepository.togglePin(idea)
            } catch (e: Exception) {
                _snackbarEvents.emit("Couldn't update pin.")
            }
        }
    }
    fun onDeleteIdea(idea: IdeaEntity) {
        viewModelScope.launch {
            try {
                ideaRepository.deleteIdea(idea)
                deletedStack.add(idea)
                _snackbarEvents.emit("Idea deleted")
            } catch (e: Exception) {
                _snackbarEvents.emit("Couldn't delete idea.")
            }
        }
    }
    fun onUndoDelete() {
        val deleted = deletedStack.lastOrNull() ?: return
        viewModelScope.launch {
            try {
                ideaRepository.restoreIdea(deleted)
                deletedStack.removeLast()
                if (deletedStack.isNotEmpty()) _snackbarEvents.emit("Idea deleted")
            } catch (e: Exception) {
                _snackbarEvents.emit("Couldn't restore idea.")
            }
        }
    }
}
