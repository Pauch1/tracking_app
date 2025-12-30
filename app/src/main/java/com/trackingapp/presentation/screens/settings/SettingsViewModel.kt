package com.trackingapp.presentation.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.trackingapp.di.IoDispatcher
import com.trackingapp.domain.model.UserSettings
import com.trackingapp.domain.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val settings: UserSettings = UserSettings()
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        loadSettings()
    }

    private fun loadSettings() {
        viewModelScope.launch(ioDispatcher) {
            settingsRepository.settings.collect { settings ->
                _uiState.update { it.copy(settings = settings) }
            }
        }
    }

    fun setAutoSync(enabled: Boolean) {
        viewModelScope.launch(ioDispatcher) {
            settingsRepository.setAutoSync(enabled)
        }
    }

    fun setWifiOnlyUpload(enabled: Boolean) {
        viewModelScope.launch(ioDispatcher) {
            settingsRepository.setWifiOnlyUpload(enabled)
        }
    }

    fun setIncludeLocation(enabled: Boolean) {
        viewModelScope.launch(ioDispatcher) {
            settingsRepository.setIncludeLocation(enabled)
        }
    }

    fun setAppLockEnabled(enabled: Boolean) {
        viewModelScope.launch(ioDispatcher) {
            settingsRepository.setAppLockEnabled(enabled)
        }
    }

    fun setUseBiometric(enabled: Boolean) {
        viewModelScope.launch(ioDispatcher) {
            settingsRepository.setUseBiometric(enabled)
        }
    }

    fun setDailyReminderEnabled(enabled: Boolean) {
        viewModelScope.launch(ioDispatcher) {
            settingsRepository.setDailyReminderEnabled(enabled)
        }
    }

    fun setMemoryReminderEnabled(enabled: Boolean) {
        viewModelScope.launch(ioDispatcher) {
            settingsRepository.setMemoryReminderEnabled(enabled)
        }
    }
}
