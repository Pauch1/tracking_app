package com.trackingapp.domain.repository

import com.trackingapp.domain.model.UserSettings
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for user settings/preferences
 */
interface SettingsRepository {
    
    /**
     * Get current settings as Flow
     */
    val settings: Flow<UserSettings>
    
    /**
     * Get current settings (one-shot)
     */
    suspend fun getSettings(): UserSettings
    
    /**
     * Update WiFi-only upload setting
     */
    suspend fun setWifiOnlyUpload(enabled: Boolean)
    
    /**
     * Update auto-sync setting
     */
    suspend fun setAutoSync(enabled: Boolean)
    
    /**
     * Update location tracking setting
     */
    suspend fun setIncludeLocation(enabled: Boolean)
    
    /**
     * Update app lock setting
     */
    suspend fun setAppLockEnabled(enabled: Boolean)
    
    /**
     * Update biometric authentication setting
     */
    suspend fun setUseBiometric(enabled: Boolean)
    
    /**
     * Set app lock PIN
     */
    suspend fun setAppLockPin(pin: String?)
    
    /**
     * Verify app lock PIN
     */
    suspend fun verifyPin(pin: String): Boolean
    
    /**
     * Update daily reminder setting
     */
    suspend fun setDailyReminderEnabled(enabled: Boolean)
    
    /**
     * Update daily reminder time (hour and minute)
     */
    suspend fun setDailyReminderTime(hour: Int, minute: Int)
    
    /**
     * Update memory reminder setting
     */
    suspend fun setMemoryReminderEnabled(enabled: Boolean)
    
    /**
     * Update compression quality
     */
    suspend fun setCompressionQuality(quality: com.trackingapp.domain.model.CompressionQuality)
    
    /**
     * Update theme mode
     */
    suspend fun setThemeMode(mode: com.trackingapp.domain.model.ThemeMode)
    
    /**
     * Get device ID (generates one if not exists)
     */
    suspend fun getDeviceId(): String
    
    /**
     * Check if onboarding is completed
     */
    suspend fun isOnboardingCompleted(): Boolean
    
    /**
     * Mark onboarding as completed
     */
    suspend fun setOnboardingCompleted()
    
    /**
     * Clear all settings (for sign out)
     */
    suspend fun clearSettings()
}
