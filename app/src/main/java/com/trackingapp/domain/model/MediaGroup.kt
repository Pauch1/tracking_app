package com.trackingapp.domain.model

import java.time.LocalDate

/**
 * Represents a group of media items for a specific date
 */
data class MediaGroup(
    val date: LocalDate,
    val items: List<MediaItem>
) {
    val count: Int get() = items.size
    val hasVideos: Boolean get() = items.any { it.isVideo }
    val hasPhotos: Boolean get() = items.any { it.isPhoto }
}

/**
 * Statistics about media storage
 */
data class StorageStats(
    val localPhotoCount: Int,
    val localVideoCount: Int,
    val cloudPhotoCount: Int,
    val cloudVideoCount: Int,
    val localSizeBytes: Long,
    val pendingUploadCount: Int,
    val failedUploadCount: Int
) {
    val totalLocalCount: Int get() = localPhotoCount + localVideoCount
    val totalCloudCount: Int get() = cloudPhotoCount + cloudVideoCount
    
    val localSizeMb: Double get() = localSizeBytes / (1024.0 * 1024.0)
    val localSizeGb: Double get() = localSizeBytes / (1024.0 * 1024.0 * 1024.0)
}

/**
 * Calendar day with media indicator
 */
data class CalendarDay(
    val date: LocalDate,
    val mediaCount: Int,
    val hasPhotos: Boolean,
    val hasVideos: Boolean
)

/**
 * "On This Day" memory
 */
data class Memory(
    val date: LocalDate,
    val yearsAgo: Int,
    val items: List<MediaItem>
)
