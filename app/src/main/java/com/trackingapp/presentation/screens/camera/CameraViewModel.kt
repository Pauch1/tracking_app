package com.trackingapp.presentation.screens.camera

import android.content.Context
import android.net.Uri
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.video.FileOutputOptions
import androidx.camera.video.Recording
import androidx.camera.video.VideoRecordEvent
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.trackingapp.di.IoDispatcher
import com.trackingapp.domain.model.MediaItem
import com.trackingapp.domain.model.MediaType
import com.trackingapp.domain.model.SyncStatus
import com.trackingapp.domain.repository.MediaRepository
import com.trackingapp.domain.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File
import java.time.Instant
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class CameraViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val mediaRepository: MediaRepository,
    private val settingsRepository: SettingsRepository,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : ViewModel() {

    private val _uiState = MutableStateFlow(CameraUiState())
    val uiState: StateFlow<CameraUiState> = _uiState.asStateFlow()

    private var imageCapture: ImageCapture? = null
    private var recording: Recording? = null
    private var recordingTimerJob: Job? = null

    private val mediaDir: File by lazy {
        File(context.filesDir, "media").apply { mkdirs() }
    }

    fun onEvent(event: CameraEvent) {
        when (event) {
            is CameraEvent.CapturePhoto -> capturePhoto()
            is CameraEvent.StartRecording -> startRecording()
            is CameraEvent.StopRecording -> stopRecording()
            is CameraEvent.SwitchCamera -> switchCamera()
            is CameraEvent.ToggleFlash -> toggleFlash()
            is CameraEvent.SwitchMode -> switchMode(event.mode)
            is CameraEvent.ClearError -> clearError()
            is CameraEvent.PermissionsResult -> handlePermissions(event)
        }
    }

    fun setImageCapture(imageCapture: ImageCapture) {
        this.imageCapture = imageCapture
    }

    fun setCameraReady(ready: Boolean) {
        _uiState.update { it.copy(isCameraReady = ready) }
    }

    private fun capturePhoto() {
        val imageCapture = imageCapture ?: return

        _uiState.update { it.copy(isLoading = true) }

        val photoFile = File(mediaDir, "IMG_${System.currentTimeMillis()}.jpg")
        val outputOptions = ImageCapture.OutputFileOptions.Builder(photoFile).build()

        imageCapture.takePicture(
            outputOptions,
            ContextCompat.getMainExecutor(context),
            object : ImageCapture.OnImageSavedCallback {
                override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                    viewModelScope.launch(ioDispatcher) {
                        saveMediaToDatabase(
                            uri = Uri.fromFile(photoFile).toString(),
                            type = MediaType.PHOTO,
                            file = photoFile
                        )
                    }
                }

                override fun onError(exception: ImageCaptureException) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = "Failed to capture photo: ${exception.message}"
                        )
                    }
                }
            }
        )
    }

    private fun startRecording() {
        _uiState.update { it.copy(isRecording = true, recordingDuration = 0L) }
        startRecordingTimer()
        // Video recording implementation would go here with CameraX Video API
    }

    private fun stopRecording() {
        recording?.stop()
        recording = null
        recordingTimerJob?.cancel()
        _uiState.update { it.copy(isRecording = false) }
    }

    private fun startRecordingTimer() {
        recordingTimerJob?.cancel()
        recordingTimerJob = viewModelScope.launch {
            var duration = 0L
            while (isActive) {
                delay(1000)
                duration += 1000
                _uiState.update { it.copy(recordingDuration = duration) }
            }
        }
    }

    private fun switchCamera() {
        _uiState.update { it.copy(isFrontCamera = !it.isFrontCamera) }
    }

    private fun toggleFlash() {
        _uiState.update { it.copy(isFlashEnabled = !it.isFlashEnabled) }
    }

    private fun switchMode(mode: MediaType) {
        if (_uiState.value.isRecording) {
            stopRecording()
        }
        _uiState.update { it.copy(currentMode = mode) }
    }

    private fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    private fun handlePermissions(event: CameraEvent.PermissionsResult) {
        _uiState.update {
            it.copy(
                hasCameraPermission = event.camera,
                hasAudioPermission = event.audio,
                hasStoragePermission = event.storage
            )
        }
    }

    private suspend fun saveMediaToDatabase(
        uri: String,
        type: MediaType,
        file: File,
        durationMs: Long? = null
    ) {
        val deviceId = settingsRepository.getDeviceId()
        
        val mediaItem = MediaItem(
            id = UUID.randomUUID().toString(),
            localUri = uri,
            mediaType = type,
            capturedAt = Instant.now(),
            deviceId = deviceId,
            syncStatus = SyncStatus.LOCAL_ONLY,
            fileSizeBytes = file.length(),
            thumbnailUri = if (type == MediaType.PHOTO) uri else null,
            durationMs = durationMs
        )

        mediaRepository.saveMedia(mediaItem).fold(
            onSuccess = { savedMedia ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        capturedMediaId = savedMedia.id
                    )
                }
            },
            onFailure = { error ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = "Failed to save media: ${error.message}"
                    )
                }
            }
        )
    }

    fun getCameraSelector(): CameraSelector {
        return if (_uiState.value.isFrontCamera) {
            CameraSelector.DEFAULT_FRONT_CAMERA
        } else {
            CameraSelector.DEFAULT_BACK_CAMERA
        }
    }

    fun getFlashMode(): Int {
        return if (_uiState.value.isFlashEnabled) {
            ImageCapture.FLASH_MODE_ON
        } else {
            ImageCapture.FLASH_MODE_OFF
        }
    }

    fun clearCapturedMedia() {
        _uiState.update { it.copy(capturedMediaId = null) }
    }
}
