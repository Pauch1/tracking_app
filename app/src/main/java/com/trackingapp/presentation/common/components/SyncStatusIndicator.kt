package com.trackingapp.presentation.common.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Error
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.trackingapp.domain.model.SyncStatus
import com.trackingapp.presentation.theme.SyncFailed
import com.trackingapp.presentation.theme.SyncLocalOnly
import com.trackingapp.presentation.theme.SyncSynced
import com.trackingapp.presentation.theme.SyncUploading

@Composable
fun SyncStatusIndicator(
    syncStatus: SyncStatus,
    modifier: Modifier = Modifier,
    size: Int = 24
) {
    val backgroundColor = when (syncStatus) {
        SyncStatus.LOCAL_ONLY -> SyncLocalOnly
        SyncStatus.UPLOADING -> SyncUploading
        SyncStatus.SYNCED -> SyncSynced
        SyncStatus.FAILED -> SyncFailed
    }

    Box(
        modifier = modifier
            .size(size.dp)
            .background(
                color = backgroundColor.copy(alpha = 0.9f),
                shape = CircleShape
            )
            .padding(4.dp),
        contentAlignment = Alignment.Center
    ) {
        when (syncStatus) {
            SyncStatus.LOCAL_ONLY -> {
                Icon(
                    imageVector = Icons.Default.CloudOff,
                    contentDescription = "Local only",
                    tint = Color.White,
                    modifier = Modifier.size((size - 8).dp)
                )
            }
            SyncStatus.UPLOADING -> {
                CircularProgressIndicator(
                    modifier = Modifier.size((size - 8).dp),
                    color = Color.White,
                    strokeWidth = 2.dp
                )
            }
            SyncStatus.SYNCED -> {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Synced",
                    tint = Color.White,
                    modifier = Modifier.size((size - 8).dp)
                )
            }
            SyncStatus.FAILED -> {
                Icon(
                    imageVector = Icons.Default.Error,
                    contentDescription = "Sync failed",
                    tint = Color.White,
                    modifier = Modifier.size((size - 8).dp)
                )
            }
        }
    }
}

@Composable
fun SyncStatusBadge(
    syncStatus: SyncStatus,
    modifier: Modifier = Modifier
) {
    val (icon, color, description) = when (syncStatus) {
        SyncStatus.LOCAL_ONLY -> Triple(Icons.Default.CloudOff, SyncLocalOnly, "Not synced")
        SyncStatus.UPLOADING -> Triple(Icons.Default.CloudUpload, SyncUploading, "Uploading")
        SyncStatus.SYNCED -> Triple(Icons.Default.Check, SyncSynced, "Synced")
        SyncStatus.FAILED -> Triple(Icons.Default.Error, SyncFailed, "Failed")
    }

    Box(
        modifier = modifier
            .background(
                color = color.copy(alpha = 0.15f),
                shape = CircleShape
            )
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = description,
            tint = color,
            modifier = Modifier.size(16.dp)
        )
    }
}
