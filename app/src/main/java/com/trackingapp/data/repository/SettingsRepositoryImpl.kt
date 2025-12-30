package com.trackingapp.data.repository

import com.trackingapp.domain.model.UserSettings
import com.trackingapp.domain.repository.SettingsRepository
import com.trackingapp.data.local.datastore.SettingsDataStore
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SettingsRepositoryImpl @Inject constructor(
    private val settingsDataStore: SettingsDataStore
) : SettingsRepository {

    override val settings: Flow<UserSettings> = settingsDataStore.settings

    override suspend fun setAutoSync(enabled: Boolean) {
        settingsDataStore.setAutoSync(enabled)
    }

    override suspend fun setWifiOnlyUpload(enabled: Boolean) {
        settingsDataStore.setWifiOnlyUpload(enabled)
    }

    override suspend fun setIncludeLocation(enabled: Boolean) {
        settingsDataStore.setIncludeLocation(enabled)
    }

    override suspend fun setCompressionQuality(quality: Int) {
        settingsDataStore.setCompressionQuality(quality)
    }

    override suspend fun setAppLockEnabled(enabled: Boolean) {
        settingsDataStore.setAppLockEnabled(enabled)
    }

    override suspend fun setAppLockPin(pin: String?) {
        settingsDataStore.setAppLockPin(pin)
    }

    override suspend fun setUseBiometric(enabled: Boolean) {
        settingsDataStore.setUseBiometric(enabled)
    }

    override suspend fun setDailyReminderEnabled(enabled: Boolean) {
        settingsDataStore.setDailyReminderEnabled(enabled)
    }

    override suspend fun setDailyReminderTime(time: String) {
        settingsDataStore.setDailyReminderTime(time)
    }

    override suspend fun setMemoryReminderEnabled(enabled: Boolean) {
        settingsDataStore.setMemoryReminderEnabled(enabled)
    }

    override suspend fun setDefaultCategory(category: String) {
        settingsDataStore.setDefaultCategory(category)
    }
}
