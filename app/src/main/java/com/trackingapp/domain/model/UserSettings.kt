package com.trackingapp.domain.model

import java.time.LocalTime

/**
 * User settings/preferences
 */
data class UserSettings(
    val wifiOnlyUpload: Boolean = true,
    val autoSync: Boolean = true,
    val includeLocation: Boolean = false,
    val appLockEnabled: Boolean = false,
    val useBiometric: Boolean = false,
    val appLockPin: String? = null,
    val dailyReminderEnabled: Boolean = true,
    val dailyReminderTime: LocalTime = LocalTime.of(20, 0), // 8 PM
    val memoryReminderEnabled: Boolean = true,
    val compressionQuality: CompressionQuality = CompressionQuality.HIGH,
    val darkTheme: ThemeMode = ThemeMode.SYSTEM
)

enum class CompressionQuality {
    LOW,      // Max compression, smaller files
    MEDIUM,   // Balanced
    HIGH,     // Minimal compression, larger files
    ORIGINAL  // No compression
}

enum class ThemeMode {
    LIGHT,
    DARK,
    SYSTEM
}
