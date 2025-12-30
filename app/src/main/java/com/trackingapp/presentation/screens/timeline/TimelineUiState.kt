package com.trackingapp.presentation.screens.timeline

import com.trackingapp.domain.model.MediaGroup
import com.trackingapp.domain.model.MediaItem
import com.trackingapp.domain.model.Memory

data class TimelineUiState(
    val isLoading: Boolean = true,
    val mediaGroups: List<MediaGroup> = emptyList(),
    val memories: List<Memory> = emptyList(),
    val error: String? = null,
    val totalMediaCount: Int = 0,
    val pendingUploadCount: Int = 0
)

sealed interface TimelineEvent {
    data object Refresh : TimelineEvent
    data class DeleteMedia(val mediaId: String) : TimelineEvent
    data object DismissMemories : TimelineEvent
    data object ClearError : TimelineEvent
}
