package com.sahilos.recall.feature.ideas

import androidx.lifecycle.ViewModel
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
    private val ideaRepository: IdeaRepository
) : ViewModel() {

    val ideas: StateFlow<List<IdeaEntity>> = ideaRepository.observeAllIdeas()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    private val _captureText = MutableStateFlow("")
    val captureText: StateFlow<String> = _captureText.asStateFlow()

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val snackbarEvents = _snackbarEvents.asSharedFlow()

    fun onCaptureTextChanged(value: String) {
        _captureText.value = value
    }

    fun onSaveCapturedIdea() {
        val trimmed = _captureText.value.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            ideaRepository.saveIdea(trimmed)
            _captureText.value = ""
            _snackbarEvents.tryEmit("Saved to your brain")
        }
    }

    fun onTogglePin(idea: IdeaEntity) {
        viewModelScope.launch {
            ideaRepository.togglePin(idea)
        }
    }

    fun onDeleteIdea(idea: IdeaEntity) {
        viewModelScope.launch {
            ideaRepository.deleteIdea(idea)
        }
    }
}
