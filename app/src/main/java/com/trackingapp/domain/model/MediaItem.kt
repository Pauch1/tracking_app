package com.trackingapp.domain.model

import java.time.Instant
import java.util.UUID

/**
 * Domain model representing a media item (photo or video)
 */
data class MediaItem(
    val id: String = UUID.randomUUID().toString(),
    val localUri: String,
    val cloudUrl: String? = null,
    val mediaType: MediaType,
    val capturedAt: Instant = Instant.now(),
    val deviceId: String,
    val locationLat: Double? = null,
    val locationLng: Double? = null,
    val notes: String? = null,
    val tags: List<String> = emptyList(),
    val category: MediaCategory = MediaCategory.PERSONAL,
    val syncStatus: SyncStatus = SyncStatus.LOCAL_ONLY,
    val fileSizeBytes: Long,
    val thumbnailUri: String? = null,
    val durationMs: Long? = null, // For videos
    val createdAt: Instant = Instant.now(),
    val updatedAt: Instant = Instant.now()
) {
    val isVideo: Boolean get() = mediaType == MediaType.VIDEO
    val isPhoto: Boolean get() = mediaType == MediaType.PHOTO
    val isSynced: Boolean get() = syncStatus == SyncStatus.SYNCED
    val needsSync: Boolean get() = syncStatus == SyncStatus.LOCAL_ONLY || syncStatus == SyncStatus.FAILED
}

/**
 * Type of media
 */
enum class MediaType {
    PHOTO,
    VIDEO
}

/**
 * Sync status for cloud synchronization
 */
enum class SyncStatus {
    LOCAL_ONLY,  // Not yet uploaded
    UPLOADING,   // Currently uploading
    SYNCED,      // Successfully synced to cloud
    FAILED       // Upload failed, needs retry
}

/**
 * Categories for organizing media
 */
enum class MediaCategory {
    PERSONAL,
    WORK,
    TRAVEL,
    FAMILY,
    EVENTS,
    FOOD,
    NATURE,
    OTHER
}
