package com.trackingapp.presentation.screens.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBackClick: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
        ) {
            // Sync Settings
            SettingsSection(title = "Sync") {
                SettingsSwitch(
                    title = "Auto Sync",
                    description = "Automatically sync media to cloud",
                    checked = uiState.settings.autoSync,
                    onCheckedChange = { viewModel.setAutoSync(it) }
                )
                SettingsSwitch(
                    title = "Wi-Fi Only",
                    description = "Only upload when connected to Wi-Fi",
                    checked = uiState.settings.wifiOnlyUpload,
                    onCheckedChange = { viewModel.setWifiOnlyUpload(it) }
                )
            }

            HorizontalDivider()

            // Privacy Settings
            SettingsSection(title = "Privacy") {
                SettingsSwitch(
                    title = "Include Location",
                    description = "Tag media with capture location",
                    checked = uiState.settings.includeLocation,
                    onCheckedChange = { viewModel.setIncludeLocation(it) }
                )
                SettingsSwitch(
                    title = "App Lock",
                    description = "Require PIN or biometrics to open",
                    checked = uiState.settings.appLockEnabled,
                    onCheckedChange = { viewModel.setAppLockEnabled(it) }
                )
                if (uiState.settings.appLockEnabled) {
                    SettingsSwitch(
                        title = "Use Biometrics",
                        description = "Use fingerprint or face to unlock",
                        checked = uiState.settings.useBiometric,
                        onCheckedChange = { viewModel.setUseBiometric(it) }
                    )
                }
            }

            HorizontalDivider()

            // Reminder Settings
            SettingsSection(title = "Smart Reminders") {
                SettingsSwitch(
                    title = "Daily Reminder",
                    description = "Remind to capture at ${uiState.settings.dailyReminderTime}",
                    checked = uiState.settings.dailyReminderEnabled,
                    onCheckedChange = { viewModel.setDailyReminderEnabled(it) }
                )
                SettingsSwitch(
                    title = "Memory Notifications",
                    description = "Show 'On This Day' memories",
                    checked = uiState.settings.memoryReminderEnabled,
                    onCheckedChange = { viewModel.setMemoryReminderEnabled(it) }
                )
            }
        }
    }
}

@Composable
private fun SettingsSection(
    title: String,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(8.dp))
        content()
    }
}

@Composable
private fun SettingsSwitch(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}
