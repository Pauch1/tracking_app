package com.trackingapp.data.worker

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.trackingapp.R
import com.trackingapp.domain.repository.MediaRepository
import com.trackingapp.domain.repository.SettingsRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first

@HiltWorker
class ReminderWorker @AssistedInject constructor(
    @Assisted private val appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val mediaRepository: MediaRepository,
    private val settingsRepository: SettingsRepository
) : CoroutineWorker(appContext, workerParams) {

    companion object {
        const val CHANNEL_ID_DAILY = "daily_reminder"
        const val CHANNEL_ID_MEMORY = "memory_reminder"
        const val NOTIFICATION_ID_DAILY = 1001
        const val NOTIFICATION_ID_MEMORY = 1002
        const val WORK_NAME_DAILY = "daily_reminder"
        const val WORK_NAME_MEMORY = "memory_check"
        const val KEY_REMINDER_TYPE = "reminder_type"
        const val TYPE_DAILY = "daily"
        const val TYPE_MEMORY = "memory"
    }

    override suspend fun doWork(): Result {
        val settings = settingsRepository.settings.first()
        val reminderType = inputData.getString(KEY_REMINDER_TYPE) ?: return Result.failure()

        createNotificationChannels()

        return when (reminderType) {
            TYPE_DAILY -> {
                if (settings.dailyReminderEnabled) {
                    showDailyReminder()
                }
                Result.success()
            }
            TYPE_MEMORY -> {
                if (settings.memoryReminderEnabled) {
                    checkMemories()
                }
                Result.success()
            }
            else -> Result.failure()
        }
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager = appContext.getSystemService(NotificationManager::class.java)

            val dailyChannel = NotificationChannel(
                CHANNEL_ID_DAILY,
                "Daily Reminders",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Reminders to capture your day"
            }

            val memoryChannel = NotificationChannel(
                CHANNEL_ID_MEMORY,
                "Memory Reminders",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "On This Day memories"
            }

            notificationManager.createNotificationChannel(dailyChannel)
            notificationManager.createNotificationChannel(memoryChannel)
        }
    }

    private fun showDailyReminder() {
        if (!hasNotificationPermission()) return

        val intent = appContext.packageManager.getLaunchIntentForPackage(appContext.packageName)
        val pendingIntent = PendingIntent.getActivity(
            appContext,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(appContext, CHANNEL_ID_DAILY)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("Capture your day!")
            .setContentText("Don't forget to take a photo or video today.")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(appContext).notify(NOTIFICATION_ID_DAILY, notification)
    }

    private suspend fun checkMemories() {
        if (!hasNotificationPermission()) return

        val memories = mediaRepository.getMemoriesOnThisDay().first()
        if (memories.isEmpty()) return

        val memory = memories.first()
        val intent = appContext.packageManager.getLaunchIntentForPackage(appContext.packageName)
        val pendingIntent = PendingIntent.getActivity(
            appContext,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(appContext, CHANNEL_ID_MEMORY)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("📸 On This Day")
            .setContentText("${memory.yearsAgo} year${if (memory.yearsAgo > 1) "s" else ""} ago you captured ${memory.items.size} moment${if (memory.items.size > 1) "s" else ""}")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(appContext).notify(NOTIFICATION_ID_MEMORY, notification)
    }

    private fun hasNotificationPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                appContext,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }
}
