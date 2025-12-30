package com.trackingapp

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class TrackingApplication : Application(), Configuration.Provider {

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .setMinimumLoggingLevel(android.util.Log.INFO)
            .build()

    override fun onCreate() {
        super.onCreate()
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager = getSystemService(NotificationManager::class.java)

            // Upload channel
            val uploadChannel = NotificationChannel(
                CHANNEL_UPLOAD,
                "Media Upload",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Shows upload progress for media files"
                setShowBadge(false)
            }

            // Reminder channel
            val reminderChannel = NotificationChannel(
                CHANNEL_REMINDER,
                "Smart Reminders",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Daily capture reminders and memory notifications"
                setShowBadge(true)
            }

            notificationManager.createNotificationChannels(listOf(uploadChannel, reminderChannel))
        }
    }

    companion object {
        const val CHANNEL_UPLOAD = "upload_channel"
        const val CHANNEL_REMINDER = "reminder_channel"
    }
}
