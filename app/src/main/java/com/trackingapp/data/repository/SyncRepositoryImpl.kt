package com.trackingapp.data.repository

import com.trackingapp.data.remote.GoogleDriveService
import com.trackingapp.domain.model.CloudStorageInfo
import com.trackingapp.domain.model.MediaItem
import com.trackingapp.domain.model.SyncState
import com.trackingapp.domain.model.SyncStatus
import com.trackingapp.domain.model.UploadResult
import com.trackingapp.domain.repository.MediaRepository
import com.trackingapp.domain.repository.SyncRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SyncRepositoryImpl @Inject constructor(
    private val googleDriveService: GoogleDriveService,
    private val mediaRepository: MediaRepository
) : SyncRepository {

    private val _syncState = MutableStateFlow<SyncState>(SyncState.Idle)
    override val syncState: Flow<SyncState> = _syncState.asStateFlow()

    override suspend fun uploadMedia(media: MediaItem): UploadResult {
        return try {
            _syncState.value = SyncState.Syncing(
                current = 1,
                total = 1,
                currentFileName = media.localUri.substringAfterLast("/")
            )

            // Update status to syncing
            mediaRepository.updateSyncStatus(media.id, SyncStatus.SYNCING, null)

            // Upload to Google Drive
            val file = File(media.localUri)
            if (!file.exists()) {
                mediaRepository.updateSyncStatus(media.id, SyncStatus.FAILED, null)
                return UploadResult.Failure(media.id, "File not found")
            }

            val cloudUrl = googleDriveService.uploadFile(
                file = file,
                fileName = file.name,
                mimeType = media.mimeType,
                folderId = googleDriveService.getOrCreateAppFolder()
            )

            if (cloudUrl != null) {
                mediaRepository.updateSyncStatus(media.id, SyncStatus.SYNCED, cloudUrl)
                _syncState.value = SyncState.Idle
                UploadResult.Success(media.id, cloudUrl)
            } else {
                mediaRepository.updateSyncStatus(media.id, SyncStatus.FAILED, null)
                _syncState.value = SyncState.Error("Upload failed")
                UploadResult.Failure(media.id, "Upload failed")
            }
        } catch (e: Exception) {
            mediaRepository.updateSyncStatus(media.id, SyncStatus.FAILED, null)
            _syncState.value = SyncState.Error(e.message ?: "Unknown error")
            UploadResult.Failure(media.id, e.message ?: "Unknown error")
        }
    }

    override suspend fun syncAllPending(): List<UploadResult> {
        val pendingMedia = mediaRepository.getPendingUploads().first()
        val results = mutableListOf<UploadResult>()

        if (pendingMedia.isEmpty()) {
            return results
        }

        pendingMedia.forEachIndexed { index, media ->
            _syncState.value = SyncState.Syncing(
                current = index + 1,
                total = pendingMedia.size,
                currentFileName = media.localUri.substringAfterLast("/")
            )

            val result = uploadMedia(media)
            results.add(result)
        }

        _syncState.value = SyncState.Idle
        return results
    }

    override suspend fun retryFailedUploads(): List<UploadResult> {
        val failedMedia = mediaRepository.getFailedUploads().first()
        val results = mutableListOf<UploadResult>()

        failedMedia.forEachIndexed { index, media ->
            _syncState.value = SyncState.Syncing(
                current = index + 1,
                total = failedMedia.size,
                currentFileName = media.localUri.substringAfterLast("/")
            )

            // Reset status to pending before retry
            mediaRepository.updateSyncStatus(media.id, SyncStatus.PENDING, null)
            val result = uploadMedia(media)
            results.add(result)
        }

        _syncState.value = SyncState.Idle
        return results
    }

    override suspend fun downloadMedia(cloudUrl: String, localPath: String): Boolean {
        return try {
            val fileId = cloudUrl.substringAfterLast("/")
            googleDriveService.downloadFile(fileId, File(localPath))
        } catch (e: Exception) {
            false
        }
    }

    override suspend fun deleteFromCloud(cloudUrl: String): Boolean {
        return try {
            val fileId = cloudUrl.substringAfterLast("/")
            googleDriveService.deleteFile(fileId)
        } catch (e: Exception) {
            false
        }
    }

    override suspend fun getCloudStorageInfo(): CloudStorageInfo {
        return try {
            googleDriveService.getStorageQuota()
        } catch (e: Exception) {
            CloudStorageInfo(
                totalBytes = 0,
                usedBytes = 0,
                appUsedBytes = 0
            )
        }
    }

    override fun isSignedIn(): Boolean {
        return googleDriveService.isSignedIn()
    }
}
