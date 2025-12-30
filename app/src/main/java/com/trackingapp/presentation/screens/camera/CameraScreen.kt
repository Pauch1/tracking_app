package com.trackingapp.presentation.screens.camera

import android.Manifest
import android.view.ViewGroup
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.rememberMultiplePermissionsState
import com.trackingapp.domain.model.MediaType
import com.trackingapp.presentation.common.components.EmptyState
import com.trackingapp.presentation.theme.CameraRecordingRed
import java.time.Duration
import java.util.concurrent.Executors

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun CameraScreen(
    onMediaCaptured: (String) -> Unit,
    viewModel: CameraViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val permissionsState = rememberMultiplePermissionsState(
        permissions = listOf(
            Manifest.permission.CAMERA,
            Manifest.permission.RECORD_AUDIO
        )
    )

    LaunchedEffect(permissionsState.allPermissionsGranted) {
        viewModel.onEvent(
            CameraEvent.PermissionsResult(
                camera = permissionsState.permissions.any { 
                    it.permission == Manifest.permission.CAMERA && it.status.isGranted 
                },
                audio = permissionsState.permissions.any { 
                    it.permission == Manifest.permission.RECORD_AUDIO && it.status.isGranted 
                },
                storage = true // Scoped storage doesn't need permission for app-specific dir
            )
        )
    }

    LaunchedEffect(uiState.capturedMediaId) {
        uiState.capturedMediaId?.let { mediaId ->
            onMediaCaptured(mediaId)
            viewModel.clearCapturedMedia()
        }
    }

    if (!permissionsState.allPermissionsGranted) {
        PermissionRequest(
            onRequestPermission = { permissionsState.launchMultiplePermissionRequest() }
        )
    } else {
        CameraContent(
            uiState = uiState,
            onEvent = viewModel::onEvent,
            viewModel = viewModel
        )
    }
}

@Composable
private fun PermissionRequest(
    onRequestPermission: () -> Unit
) {
    EmptyState(
        icon = Icons.Default.PhotoCamera,
        title = "Camera Permission Required",
        message = "We need access to your camera to capture photos and videos.",
        actionLabel = "Grant Permission",
        onAction = onRequestPermission
    )
}

@Composable
private fun CameraContent(
    uiState: CameraUiState,
    onEvent: (CameraEvent) -> Unit,
    viewModel: CameraViewModel
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val cameraExecutor = remember { Executors.newSingleThreadExecutor() }

    Box(modifier = Modifier.fillMaxSize()) {
        // Camera Preview
        AndroidView(
            factory = { ctx ->
                PreviewView(ctx).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    scaleType = PreviewView.ScaleType.FILL_CENTER
                }
            },
            modifier = Modifier.fillMaxSize(),
            update = { previewView ->
                val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
                cameraProviderFuture.addListener({
                    val cameraProvider = cameraProviderFuture.get()

                    val preview = Preview.Builder()
                        .build()
                        .also { it.setSurfaceProvider(previewView.surfaceProvider) }

                    val imageCapture = ImageCapture.Builder()
                        .setFlashMode(viewModel.getFlashMode())
                        .build()

                    viewModel.setImageCapture(imageCapture)

                    try {
                        cameraProvider.unbindAll()
                        cameraProvider.bindToLifecycle(
                            lifecycleOwner,
                            viewModel.getCameraSelector(),
                            preview,
                            imageCapture
                        )
                        viewModel.setCameraReady(true)
                    } catch (e: Exception) {
                        viewModel.setCameraReady(false)
                    }
                }, ContextCompat.getMainExecutor(context))
            }
        )

        // Recording indicator
        if (uiState.isRecording) {
            RecordingIndicator(
                duration = uiState.recordingDuration,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 48.dp)
            )
        }

        // Controls overlay
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .background(Color.Black.copy(alpha = 0.3f))
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Mode selector
            ModeSelector(
                currentMode = uiState.currentMode,
                onModeSelected = { onEvent(CameraEvent.SwitchMode(it)) }
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Main controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Flash toggle
                IconButton(
                    onClick = { onEvent(CameraEvent.ToggleFlash) }
                ) {
                    Icon(
                        imageVector = if (uiState.isFlashEnabled) Icons.Default.FlashOn else Icons.Default.FlashOff,
                        contentDescription = "Toggle flash",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }

                // Capture button
                CaptureButton(
                    isRecording = uiState.isRecording,
                    isVideo = uiState.currentMode == MediaType.VIDEO,
                    isLoading = uiState.isLoading,
                    onClick = {
                        when {
                            uiState.currentMode == MediaType.PHOTO -> onEvent(CameraEvent.CapturePhoto)
                            uiState.isRecording -> onEvent(CameraEvent.StopRecording)
                            else -> onEvent(CameraEvent.StartRecording)
                        }
                    }
                )

                // Switch camera
                IconButton(
                    onClick = { onEvent(CameraEvent.SwitchCamera) }
                ) {
                    Icon(
                        imageVector = Icons.Default.Cameraswitch,
                        contentDescription = "Switch camera",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            cameraExecutor.shutdown()
        }
    }
}

@Composable
private fun ModeSelector(
    currentMode: MediaType,
    onModeSelected: (MediaType) -> Unit
) {
    Row(
        modifier = Modifier
            .background(
                color = Color.Black.copy(alpha = 0.4f),
                shape = RoundedCornerShape(24.dp)
            )
            .padding(4.dp),
        horizontalArrangement = Arrangement.Center
    ) {
        ModeChip(
            label = "Photo",
            icon = Icons.Default.PhotoCamera,
            isSelected = currentMode == MediaType.PHOTO,
            onClick = { onModeSelected(MediaType.PHOTO) }
        )
        Spacer(modifier = Modifier.width(8.dp))
        ModeChip(
            label = "Video",
            icon = Icons.Default.Videocam,
            isSelected = currentMode == MediaType.VIDEO,
            onClick = { onModeSelected(MediaType.VIDEO) }
        )
    }
}

@Composable
private fun ModeChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val backgroundColor by animateColorAsState(
        targetValue = if (isSelected) Color.White else Color.Transparent,
        label = "mode background"
    )
    val contentColor by animateColorAsState(
        targetValue = if (isSelected) Color.Black else Color.White,
        label = "mode content"
    )

    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(backgroundColor)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            color = contentColor,
            style = MaterialTheme.typography.labelLarge
        )
    }
}

@Composable
private fun CaptureButton(
    isRecording: Boolean,
    isVideo: Boolean,
    isLoading: Boolean,
    onClick: () -> Unit
) {
    val buttonColor by animateColorAsState(
        targetValue = if (isRecording) CameraRecordingRed else Color.White,
        label = "capture button"
    )

    Box(
        modifier = Modifier
            .size(72.dp)
            .border(4.dp, Color.White, CircleShape)
            .padding(4.dp)
            .clip(CircleShape)
            .background(buttonColor)
            .clickable(enabled = !isLoading, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (isRecording) {
            Icon(
                imageVector = Icons.Default.Stop,
                contentDescription = "Stop recording",
                tint = Color.White,
                modifier = Modifier.size(32.dp)
            )
        }
    }
}

@Composable
private fun RecordingIndicator(
    duration: Long,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = CameraRecordingRed
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .background(Color.White, CircleShape)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = formatRecordingDuration(duration),
                color = Color.White,
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}

private fun formatRecordingDuration(durationMs: Long): String {
    val duration = Duration.ofMillis(durationMs)
    val minutes = duration.toMinutes()
    val seconds = duration.seconds % 60
    return String.format("%02d:%02d", minutes, seconds)
}
