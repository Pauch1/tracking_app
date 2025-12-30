package com.trackingapp.presentation.screens.timeline

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.trackingapp.di.IoDispatcher
import com.trackingapp.domain.model.MediaGroup
import com.trackingapp.domain.model.Memory
import com.trackingapp.domain.repository.MediaRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class TimelineViewModel @Inject constructor(
    private val mediaRepository: MediaRepository,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : ViewModel() {

    private val _uiState = MutableStateFlow(TimelineUiState())
    val uiState: StateFlow<TimelineUiState> = _uiState.asStateFlow()

    init {
        loadTimeline()
        loadMemories()
    }

    fun onEvent(event: TimelineEvent) {
        when (event) {
            is TimelineEvent.Refresh -> loadTimeline()
            is TimelineEvent.DeleteMedia -> deleteMedia(event.mediaId)
            is TimelineEvent.DismissMemories -> dismissMemories()
            is TimelineEvent.ClearError -> clearError()
        }
    }

    private fun loadTimeline() {
        viewModelScope.launch(ioDispatcher) {
            _uiState.update { it.copy(isLoading = true) }

            mediaRepository.getMediaGroupedByDate()
                .catch { e ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = e.message ?: "Failed to load media"
                        )
                    }
                }
                .collect { groups ->
                    val totalCount = groups.sumOf { it.count }
                    val pendingCount = mediaRepository.getPendingUploadCount()
                    
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            mediaGroups = groups,
                            totalMediaCount = totalCount,
                            pendingUploadCount = pendingCount,
                            error = null
                        )
                    }
                }
        }
    }

    private fun loadMemories() {
        viewModelScope.launch(ioDispatcher) {
            val today = LocalDate.now()
            mediaRepository.getOnThisDayMemories(today)
                .catch { /* Silently fail for memories */ }
                .collect { mediaItems ->
                    if (mediaItems.isNotEmpty()) {
                        // Group by year
                        val memoriesByYear = mediaItems.groupBy { 
                            today.year - it.capturedAt.atZone(java.time.ZoneId.systemDefault()).year
                        }
                        
                        val memories = memoriesByYear.map { (yearsAgo, items) ->
                            Memory(
                                date = today.minusYears(yearsAgo.toLong()),
                                yearsAgo = yearsAgo,
                                items = items
                            )
                        }.sortedBy { it.yearsAgo }
                        
                        _uiState.update { it.copy(memories = memories) }
                    }
                }
        }
    }

    private fun deleteMedia(mediaId: String) {
        viewModelScope.launch(ioDispatcher) {
            mediaRepository.deleteMedia(mediaId).fold(
                onSuccess = { /* Refresh handled by Flow */ },
                onFailure = { e ->
                    _uiState.update { it.copy(error = "Failed to delete: ${e.message}") }
                }
            )
        }
    }

    private fun dismissMemories() {
        _uiState.update { it.copy(memories = emptyList()) }
    }

    private fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}
