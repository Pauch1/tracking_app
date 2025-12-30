package com.trackingapp.presentation.screens.camera

import com.trackingapp.domain.model.MediaType

data class CameraUiState(
    val isLoading: Boolean = false,
    val isCameraReady: Boolean = false,
    val isRecording: Boolean = false,
    val recordingDuration: Long = 0L,
    val currentMode: MediaType = MediaType.PHOTO,
    val isFlashEnabled: Boolean = false,
    val isFrontCamera: Boolean = false,
    val capturedMediaId: String? = null,
    val error: String? = null,
    val hasCameraPermission: Boolean = false,
    val hasAudioPermission: Boolean = false,
    val hasStoragePermission: Boolean = false
)

sealed interface CameraEvent {
    data object CapturePhoto : CameraEvent
    data object StartRecording : CameraEvent
    data object StopRecording : CameraEvent
    data object SwitchCamera : CameraEvent
    data object ToggleFlash : CameraEvent
    data class SwitchMode(val mode: MediaType) : CameraEvent
    data object ClearError : CameraEvent
    data class PermissionsResult(
        val camera: Boolean,
        val audio: Boolean,
        val storage: Boolean
    ) : CameraEvent
}
