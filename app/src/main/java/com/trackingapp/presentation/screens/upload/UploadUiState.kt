package com.trackingapp.presentation.screens.upload

import android.net.Uri
import com.trackingapp.domain.model.MediaItem
import com.trackingapp.domain.model.SyncStatus

data class UploadUiState(
    val isLoading: Boolean = false,
    val uploadQueue: List<MediaItem> = emptyList(),
    val failedUploads: List<MediaItem> = emptyList(),
    val isUploading: Boolean = false,
    val currentUploadProgress: Float = 0f,
    val selectedUris: List<Uri> = emptyList(),
    val error: String? = null
)

sealed interface UploadEvent {
    data class SelectMedia(val uris: List<Uri>) : UploadEvent
    data object StartUpload : UploadEvent
    data object PauseUpload : UploadEvent
    data object RetryFailed : UploadEvent
    data class RemoveFromQueue(val mediaId: String) : UploadEvent
    data object ClearError : UploadEvent
}
