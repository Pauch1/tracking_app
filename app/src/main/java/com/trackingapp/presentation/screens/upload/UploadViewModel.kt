package com.trackingapp.presentation.screens.upload

import android.content.Context
import android.net.Uri
import android.provider.MediaStore
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.trackingapp.data.worker.MediaUploadWorker
import com.trackingapp.di.IoDispatcher
import com.trackingapp.domain.model.MediaItem
import com.trackingapp.domain.model.MediaType
import com.trackingapp.domain.model.SyncStatus
import com.trackingapp.domain.repository.MediaRepository
import com.trackingapp.domain.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.time.Instant
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class UploadViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val mediaRepository: MediaRepository,
    private val settingsRepository: SettingsRepository,
    private val workManager: WorkManager,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : ViewModel() {

    private val _uiState = MutableStateFlow(UploadUiState())
    val uiState: StateFlow<UploadUiState> = _uiState.asStateFlow()

    init {
        loadUploadQueue()
    }

    fun onEvent(event: UploadEvent) {
        when (event) {
            is UploadEvent.SelectMedia -> selectMedia(event.uris)
            is UploadEvent.StartUpload -> startUpload()
            is UploadEvent.PauseUpload -> pauseUpload()
            is UploadEvent.RetryFailed -> retryFailed()
            is UploadEvent.RemoveFromQueue -> removeFromQueue(event.mediaId)
            is UploadEvent.ClearError -> clearError()
        }
    }

    private fun loadUploadQueue() {
        viewModelScope.launch(ioDispatcher) {
            mediaRepository.getMediaBySyncStatus(SyncStatus.LOCAL_ONLY)
                .collect { pending ->
                    _uiState.update { it.copy(uploadQueue = pending) }
                }
        }
        
        viewModelScope.launch(ioDispatcher) {
            mediaRepository.getMediaBySyncStatus(SyncStatus.FAILED)
                .collect { failed ->
                    _uiState.update { it.copy(failedUploads = failed) }
                }
        }
    }

    private fun selectMedia(uris: List<Uri>) {
        viewModelScope.launch(ioDispatcher) {
            _uiState.update { it.copy(isLoading = true) }
            
            val deviceId = settingsRepository.getDeviceId()
            
            uris.forEach { uri ->
                try {
                    val mediaItem = createMediaItemFromUri(uri, deviceId)
                    mediaRepository.saveMedia(mediaItem)
                } catch (e: Exception) {
                    _uiState.update { 
                        it.copy(error = "Failed to import: ${e.message}") 
                    }
                }
            }
            
            _uiState.update { it.copy(isLoading = false, selectedUris = emptyList()) }
        }
    }

    private suspend fun createMediaItemFromUri(uri: Uri, deviceId: String): MediaItem {
        val mimeType = context.contentResolver.getType(uri) ?: "image/*"
        val isVideo = mimeType.startsWith("video/")
        
        // Copy file to app storage
        val extension = if (isVideo) "mp4" else "jpg"
        val fileName = "${if (isVideo) "VID" else "IMG"}_${System.currentTimeMillis()}.$extension"
        val destFile = File(File(context.filesDir, "media").apply { mkdirs() }, fileName)
        
        context.contentResolver.openInputStream(uri)?.use { input ->
            FileOutputStream(destFile).use { output ->
                input.copyTo(output)
            }
        }
        
        // Get file info
        var dateTaken = Instant.now()
        var duration: Long? = null
        
        context.contentResolver.query(
            uri,
            arrayOf(
                MediaStore.MediaColumns.DATE_TAKEN,
                MediaStore.Video.VideoColumns.DURATION
            ),
            null, null, null
        )?.use { cursor ->
            if (cursor.moveToFirst()) {
                val dateIndex = cursor.getColumnIndex(MediaStore.MediaColumns.DATE_TAKEN)
                if (dateIndex >= 0) {
                    val dateMs = cursor.getLong(dateIndex)
                    if (dateMs > 0) dateTaken = Instant.ofEpochMilli(dateMs)
                }
                
                if (isVideo) {
                    val durationIndex = cursor.getColumnIndex(MediaStore.Video.VideoColumns.DURATION)
                    if (durationIndex >= 0) {
                        duration = cursor.getLong(durationIndex)
                    }
                }
            }
        }
        
        return MediaItem(
            id = UUID.randomUUID().toString(),
            localUri = Uri.fromFile(destFile).toString(),
            mediaType = if (isVideo) MediaType.VIDEO else MediaType.PHOTO,
            capturedAt = dateTaken,
            deviceId = deviceId,
            syncStatus = SyncStatus.LOCAL_ONLY,
            fileSizeBytes = destFile.length(),
            thumbnailUri = if (!isVideo) Uri.fromFile(destFile).toString() else null,
            durationMs = duration
        )
    }

    private fun startUpload() {
        viewModelScope.launch {
            val settings = settingsRepository.getSettings()
            
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(
                    if (settings.wifiOnlyUpload) NetworkType.UNMETERED 
                    else NetworkType.CONNECTED
                )
                .setRequiresBatteryNotLow(true)
                .build()
            
            val uploadRequest = OneTimeWorkRequestBuilder<MediaUploadWorker>()
                .setConstraints(constraints)
                .build()
            
            workManager.enqueueUniqueWork(
                "media_upload",
                ExistingWorkPolicy.KEEP,
                uploadRequest
            )
            
            _uiState.update { it.copy(isUploading = true) }
        }
    }

    private fun pauseUpload() {
        workManager.cancelUniqueWork("media_upload")
        _uiState.update { it.copy(isUploading = false) }
    }

    private fun retryFailed() {
        viewModelScope.launch(ioDispatcher) {
            _uiState.value.failedUploads.forEach { media ->
                mediaRepository.updateSyncStatus(media.id, SyncStatus.LOCAL_ONLY)
            }
            startUpload()
        }
    }

    private fun removeFromQueue(mediaId: String) {
        viewModelScope.launch(ioDispatcher) {
            mediaRepository.deleteMedia(mediaId)
        }
    }

    private fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}
