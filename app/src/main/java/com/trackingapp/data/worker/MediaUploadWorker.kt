package com.trackingapp.data.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.trackingapp.domain.model.SyncStatus
import com.trackingapp.domain.model.UploadResult
import com.trackingapp.domain.repository.MediaRepository
import com.trackingapp.domain.repository.SyncRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first

@HiltWorker
class MediaUploadWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val mediaRepository: MediaRepository,
    private val syncRepository: SyncRepository
) : CoroutineWorker(appContext, workerParams) {

    companion object {
        const val KEY_MEDIA_ID = "media_id"
        const val KEY_UPLOAD_ALL_PENDING = "upload_all_pending"
        const val KEY_SUCCESS_COUNT = "success_count"
        const val KEY_FAILURE_COUNT = "failure_count"
        const val WORK_NAME_SINGLE = "single_media_upload"
        const val WORK_NAME_SYNC_ALL = "sync_all_media"
    }

    override suspend fun doWork(): Result {
        val mediaId = inputData.getString(KEY_MEDIA_ID)
        val uploadAllPending = inputData.getBoolean(KEY_UPLOAD_ALL_PENDING, false)

        return when {
            mediaId != null -> uploadSingleMedia(mediaId)
            uploadAllPending -> uploadAllPendingMedia()
            else -> Result.failure()
        }
    }

    private suspend fun uploadSingleMedia(mediaId: String): Result {
        val media = mediaRepository.getMediaById(mediaId)
            ?: return Result.failure(workDataOf("error" to "Media not found"))

        return when (val result = syncRepository.uploadMedia(media)) {
            is UploadResult.Success -> {
                Result.success(workDataOf(
                    KEY_SUCCESS_COUNT to 1,
                    KEY_FAILURE_COUNT to 0
                ))
            }
            is UploadResult.Failure -> {
                // Check if we should retry
                if (runAttemptCount < 3) {
                    Result.retry()
                } else {
                    Result.failure(workDataOf(
                        "error" to result.reason,
                        KEY_SUCCESS_COUNT to 0,
                        KEY_FAILURE_COUNT to 1
                    ))
                }
            }
        }
    }

    private suspend fun uploadAllPendingMedia(): Result {
        val results = syncRepository.syncAllPending()

        val successCount = results.count { it is UploadResult.Success }
        val failureCount = results.count { it is UploadResult.Failure }

        return Result.success(workDataOf(
            KEY_SUCCESS_COUNT to successCount,
            KEY_FAILURE_COUNT to failureCount
        ))
    }
}
