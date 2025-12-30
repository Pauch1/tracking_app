package com.trackingapp.presentation.screens.upload

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.trackingapp.domain.model.MediaItem
import com.trackingapp.domain.model.SyncStatus
import com.trackingapp.presentation.common.components.EmptyState
import com.trackingapp.presentation.common.components.SyncStatusIndicator
import com.trackingapp.presentation.theme.SyncFailed

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UploadScreen(
    onMediaSelected: (String) -> Unit,
    viewModel: UploadViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia()
    ) { uris ->
        if (uris.isNotEmpty()) {
            viewModel.onEvent(UploadEvent.SelectMedia(uris))
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Upload") }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Upload actions
            UploadActions(
                onPickFromGallery = {
                    photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
                    )
                },
                isUploading = uiState.isUploading,
                hasItemsToUpload = uiState.uploadQueue.isNotEmpty(),
                onStartUpload = { viewModel.onEvent(UploadEvent.StartUpload) },
                onPauseUpload = { viewModel.onEvent(UploadEvent.PauseUpload) },
                modifier = Modifier.padding(16.dp)
            )

            // Upload progress
            if (uiState.isUploading) {
                LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            // Failed uploads section
            if (uiState.failedUploads.isNotEmpty()) {
                FailedUploadsSection(
                    failedUploads = uiState.failedUploads,
                    onRetry = { viewModel.onEvent(UploadEvent.RetryFailed) },
                    onRemove = { viewModel.onEvent(UploadEvent.RemoveFromQueue(it)) }
                )
            }

            // Upload queue
            if (uiState.uploadQueue.isEmpty() && uiState.failedUploads.isEmpty()) {
                EmptyState(
                    icon = Icons.Default.CloudUpload,
                    title = "No pending uploads",
                    message = "Select photos or videos from your gallery to upload them to the cloud.",
                    actionLabel = "Select Media",
                    onAction = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
                        )
                    }
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (uiState.uploadQueue.isNotEmpty()) {
                        item {
                            Text(
                                text = "Pending (${uiState.uploadQueue.size})",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        
                        items(uiState.uploadQueue, key = { it.id }) { media ->
                            UploadQueueItem(
                                mediaItem = media,
                                onRemove = { viewModel.onEvent(UploadEvent.RemoveFromQueue(media.id)) },
                                onClick = { onMediaSelected(media.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun UploadActions(
    onPickFromGallery: () -> Unit,
    isUploading: Boolean,
    hasItemsToUpload: Boolean,
    onStartUpload: () -> Unit,
    onPauseUpload: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = onPickFromGallery,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Default.Image,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Gallery")
            }
            
            OutlinedButton(
                onClick = { /* File picker */ },
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Default.Folder,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Files")
            }
        }
        
        Spacer(modifier = Modifier.height(12.dp))
        
        if (hasItemsToUpload) {
            Button(
                onClick = if (isUploading) onPauseUpload else onStartUpload,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = if (isUploading) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (isUploading) "Pause Upload" else "Start Upload")
            }
        }
    }
}

@Composable
private fun FailedUploadsSection(
    failedUploads: List<MediaItem>,
    onRetry: () -> Unit,
    onRemove: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        colors = CardDefaults.cardColors(
            containerColor = SyncFailed.copy(alpha = 0.1f)
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Error,
                        contentDescription = null,
                        tint = SyncFailed,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${failedUploads.size} failed",
                        style = MaterialTheme.typography.titleSmall,
                        color = SyncFailed
                    )
                }
                
                OutlinedButton(onClick = onRetry) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Retry All")
                }
            }
        }
    }
}

@Composable
private fun UploadQueueItem(
    mediaItem: MediaItem,
    onRemove: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(mediaItem.thumbnailUri ?: mediaItem.localUri)
                    .crossfade(true)
                    .build(),
                contentDescription = null,
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )
            
            Spacer(modifier = Modifier.width(12.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = mediaItem.mediaType.name,
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = formatFileSize(mediaItem.fileSizeBytes),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            SyncStatusIndicator(syncStatus = mediaItem.syncStatus)
            
            Spacer(modifier = Modifier.width(8.dp))
            
            IconButton(onClick = onRemove) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Remove",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

private fun formatFileSize(bytes: Long): String {
    return when {
        bytes < 1024 -> "$bytes B"
        bytes < 1024 * 1024 -> "${bytes / 1024} KB"
        bytes < 1024 * 1024 * 1024 -> String.format("%.1f MB", bytes / (1024.0 * 1024.0))
        else -> String.format("%.2f GB", bytes / (1024.0 * 1024.0 * 1024.0))
    }
}
