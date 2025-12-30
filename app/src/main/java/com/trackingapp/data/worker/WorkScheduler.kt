package com.trackingapp.data.worker

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.Duration
import java.time.LocalTime
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WorkScheduler @Inject constructor(
    @ApplicationContext private val context: Context,
    private val workManager: WorkManager
) {
    /**
     * Schedule upload for a single media item
     */
    fun scheduleMediaUpload(mediaId: String, wifiOnly: Boolean = false) {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(
                if (wifiOnly) NetworkType.UNMETERED else NetworkType.CONNECTED
            )
            .build()

        val request = OneTimeWorkRequestBuilder<MediaUploadWorker>()
            .setConstraints(constraints)
            .setInputData(workDataOf(MediaUploadWorker.KEY_MEDIA_ID to mediaId))
            .build()

        workManager.enqueueUniqueWork(
            "${MediaUploadWorker.WORK_NAME_SINGLE}_$mediaId",
            ExistingWorkPolicy.REPLACE,
            request
        )
    }

    /**
     * Schedule sync of all pending media
     */
    fun scheduleSyncAllPending(wifiOnly: Boolean = false) {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(
                if (wifiOnly) NetworkType.UNMETERED else NetworkType.CONNECTED
            )
            .build()

        val request = OneTimeWorkRequestBuilder<MediaUploadWorker>()
            .setConstraints(constraints)
            .setInputData(workDataOf(MediaUploadWorker.KEY_UPLOAD_ALL_PENDING to true))
            .build()

        workManager.enqueueUniqueWork(
            MediaUploadWorker.WORK_NAME_SYNC_ALL,
            ExistingWorkPolicy.REPLACE,
            request
        )
    }

    /**
     * Schedule daily reminder at specified time
     */
    fun scheduleDailyReminder(time: String) {
        val targetTime = LocalTime.parse(time)
        val now = LocalTime.now()

        // Calculate initial delay
        var delay = Duration.between(now, targetTime)
        if (delay.isNegative) {
            delay = delay.plusHours(24)
        }

        val request = PeriodicWorkRequestBuilder<ReminderWorker>(
            24, TimeUnit.HOURS
        )
            .setInitialDelay(delay.toMinutes(), TimeUnit.MINUTES)
            .setInputData(workDataOf(ReminderWorker.KEY_REMINDER_TYPE to ReminderWorker.TYPE_DAILY))
            .build()

        workManager.enqueueUniquePeriodicWork(
            ReminderWorker.WORK_NAME_DAILY,
            ExistingPeriodicWorkPolicy.UPDATE,
            request
        )
    }

    /**
     * Cancel daily reminder
     */
    fun cancelDailyReminder() {
        workManager.cancelUniqueWork(ReminderWorker.WORK_NAME_DAILY)
    }

    /**
     * Schedule memory check (runs daily at 10 AM)
     */
    fun scheduleMemoryReminder() {
        val targetTime = LocalTime.of(10, 0)
        val now = LocalTime.now()

        var delay = Duration.between(now, targetTime)
        if (delay.isNegative) {
            delay = delay.plusHours(24)
        }

        val request = PeriodicWorkRequestBuilder<ReminderWorker>(
            24, TimeUnit.HOURS
        )
            .setInitialDelay(delay.toMinutes(), TimeUnit.MINUTES)
            .setInputData(workDataOf(ReminderWorker.KEY_REMINDER_TYPE to ReminderWorker.TYPE_MEMORY))
            .build()

        workManager.enqueueUniquePeriodicWork(
            ReminderWorker.WORK_NAME_MEMORY,
            ExistingPeriodicWorkPolicy.UPDATE,
            request
        )
    }

    /**
     * Cancel memory reminder
     */
    fun cancelMemoryReminder() {
        workManager.cancelUniqueWork(ReminderWorker.WORK_NAME_MEMORY)
    }

    /**
     * Cancel all work
     */
    fun cancelAllWork() {
        workManager.cancelAllWork()
    }
}
