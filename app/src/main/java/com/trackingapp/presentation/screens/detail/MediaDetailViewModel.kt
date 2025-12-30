package com.trackingapp.presentation.screens.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.trackingapp.di.IoDispatcher
import com.trackingapp.domain.model.MediaItem
import com.trackingapp.domain.repository.MediaRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MediaDetailUiState(
    val isLoading: Boolean = true,
    val mediaItem: MediaItem? = null,
    val error: String? = null
)

@HiltViewModel
class MediaDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val mediaRepository: MediaRepository,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : ViewModel() {

    private val mediaId: String = savedStateHandle.get<String>("mediaId") ?: ""

    private val _uiState = MutableStateFlow(MediaDetailUiState())
    val uiState: StateFlow<MediaDetailUiState> = _uiState.asStateFlow()

    init {
        loadMedia()
    }

    private fun loadMedia() {
        viewModelScope.launch(ioDispatcher) {
            val media = mediaRepository.getMediaById(mediaId)
            _uiState.update {
                it.copy(
                    isLoading = false,
                    mediaItem = media,
                    error = if (media == null) "Media not found" else null
                )
            }
        }
    }

    fun deleteMedia() {
        viewModelScope.launch(ioDispatcher) {
            mediaRepository.deleteMedia(mediaId)
        }
    }
}
