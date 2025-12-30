package com.trackingapp.data.local.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.trackingapp.domain.model.CompressionQuality
import com.trackingapp.domain.model.ThemeMode
import com.trackingapp.domain.model.UserSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalTime
import java.util.UUID
import javax.inject.Inject

class SettingsDataStore @Inject constructor(
    private val dataStore: DataStore<Preferences>
) {
    private object Keys {
        val WIFI_ONLY_UPLOAD = booleanPreferencesKey("wifi_only_upload")
        val AUTO_SYNC = booleanPreferencesKey("auto_sync")
        val INCLUDE_LOCATION = booleanPreferencesKey("include_location")
        val APP_LOCK_ENABLED = booleanPreferencesKey("app_lock_enabled")
        val USE_BIOMETRIC = booleanPreferencesKey("use_biometric")
        val APP_LOCK_PIN = stringPreferencesKey("app_lock_pin")
        val DAILY_REMINDER_ENABLED = booleanPreferencesKey("daily_reminder_enabled")
        val DAILY_REMINDER_HOUR = intPreferencesKey("daily_reminder_hour")
        val DAILY_REMINDER_MINUTE = intPreferencesKey("daily_reminder_minute")
        val MEMORY_REMINDER_ENABLED = booleanPreferencesKey("memory_reminder_enabled")
        val COMPRESSION_QUALITY = stringPreferencesKey("compression_quality")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val DEVICE_ID = stringPreferencesKey("device_id")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
    }

    val settings: Flow<UserSettings> = dataStore.data.map { preferences ->
        UserSettings(
            wifiOnlyUpload = preferences[Keys.WIFI_ONLY_UPLOAD] ?: true,
            autoSync = preferences[Keys.AUTO_SYNC] ?: true,
            includeLocation = preferences[Keys.INCLUDE_LOCATION] ?: false,
            appLockEnabled = preferences[Keys.APP_LOCK_ENABLED] ?: false,
            useBiometric = preferences[Keys.USE_BIOMETRIC] ?: false,
            appLockPin = preferences[Keys.APP_LOCK_PIN],
            dailyReminderEnabled = preferences[Keys.DAILY_REMINDER_ENABLED] ?: true,
            dailyReminderTime = LocalTime.of(
                preferences[Keys.DAILY_REMINDER_HOUR] ?: 20,
                preferences[Keys.DAILY_REMINDER_MINUTE] ?: 0
            ),
            memoryReminderEnabled = preferences[Keys.MEMORY_REMINDER_ENABLED] ?: true,
            compressionQuality = preferences[Keys.COMPRESSION_QUALITY]?.let { 
                CompressionQuality.valueOf(it) 
            } ?: CompressionQuality.HIGH,
            darkTheme = preferences[Keys.THEME_MODE]?.let { 
                ThemeMode.valueOf(it) 
            } ?: ThemeMode.SYSTEM
        )
    }

    suspend fun setWifiOnlyUpload(enabled: Boolean) {
        dataStore.edit { it[Keys.WIFI_ONLY_UPLOAD] = enabled }
    }

    suspend fun setAutoSync(enabled: Boolean) {
        dataStore.edit { it[Keys.AUTO_SYNC] = enabled }
    }

    suspend fun setIncludeLocation(enabled: Boolean) {
        dataStore.edit { it[Keys.INCLUDE_LOCATION] = enabled }
    }

    suspend fun setAppLockEnabled(enabled: Boolean) {
        dataStore.edit { it[Keys.APP_LOCK_ENABLED] = enabled }
    }

    suspend fun setUseBiometric(enabled: Boolean) {
        dataStore.edit { it[Keys.USE_BIOMETRIC] = enabled }
    }

    suspend fun setAppLockPin(pin: String?) {
        dataStore.edit { 
            if (pin != null) {
                it[Keys.APP_LOCK_PIN] = pin
            } else {
                it.remove(Keys.APP_LOCK_PIN)
            }
        }
    }

    suspend fun getAppLockPin(): String? {
        var pin: String? = null
        dataStore.edit { preferences ->
            pin = preferences[Keys.APP_LOCK_PIN]
        }
        return pin
    }

    suspend fun setDailyReminderEnabled(enabled: Boolean) {
        dataStore.edit { it[Keys.DAILY_REMINDER_ENABLED] = enabled }
    }

    suspend fun setDailyReminderTime(hour: Int, minute: Int) {
        dataStore.edit { 
            it[Keys.DAILY_REMINDER_HOUR] = hour
            it[Keys.DAILY_REMINDER_MINUTE] = minute
        }
    }

    suspend fun setMemoryReminderEnabled(enabled: Boolean) {
        dataStore.edit { it[Keys.MEMORY_REMINDER_ENABLED] = enabled }
    }

    suspend fun setCompressionQuality(quality: CompressionQuality) {
        dataStore.edit { it[Keys.COMPRESSION_QUALITY] = quality.name }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun getDeviceId(): String {
        var deviceId: String? = null
        dataStore.edit { preferences ->
            deviceId = preferences[Keys.DEVICE_ID]
            if (deviceId == null) {
                val newId = UUID.randomUUID().toString()
                preferences[Keys.DEVICE_ID] = newId
                deviceId = newId
            }
        }
        return deviceId!!
    }

    suspend fun isOnboardingCompleted(): Boolean {
        var completed = false
        dataStore.edit { preferences ->
            completed = preferences[Keys.ONBOARDING_COMPLETED] ?: false
        }
        return completed
    }

    suspend fun setOnboardingCompleted() {
        dataStore.edit { it[Keys.ONBOARDING_COMPLETED] = true }
    }

    suspend fun clearSettings() {
        dataStore.edit { preferences ->
            val deviceId = preferences[Keys.DEVICE_ID]
            preferences.clear()
            // Keep device ID
            if (deviceId != null) {
                preferences[Keys.DEVICE_ID] = deviceId
            }
        }
    }
}
