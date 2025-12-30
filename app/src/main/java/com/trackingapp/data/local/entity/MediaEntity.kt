package com.trackingapp.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.trackingapp.domain.model.MediaCategory
import com.trackingapp.domain.model.MediaItem
import com.trackingapp.domain.model.MediaType
import com.trackingapp.domain.model.SyncStatus
import java.time.Instant

@Entity(
    tableName = "media_items",
    indices = [
        Index(value = ["capturedAt"]),
        Index(value = ["syncStatus"]),
        Index(value = ["mediaType"]),
        Index(value = ["category"])
    ]
)
data class MediaEntity(
    @PrimaryKey
    val id: String,
    val localUri: String,
    val cloudUrl: String?,
    val mediaType: String,
    val capturedAt: Long, // Epoch milliseconds
    val deviceId: String,
    val locationLat: Double?,
    val locationLng: Double?,
    val notes: String?,
    val tags: String?, // Comma-separated
    val category: String,
    val syncStatus: String,
    val fileSizeBytes: Long,
    val thumbnailUri: String?,
    val durationMs: Long?,
    val createdAt: Long,
    val updatedAt: Long
) {
    fun toDomain(): MediaItem {
        return MediaItem(
            id = id,
            localUri = localUri,
            cloudUrl = cloudUrl,
            mediaType = MediaType.valueOf(mediaType),
            capturedAt = Instant.ofEpochMilli(capturedAt),
            deviceId = deviceId,
            locationLat = locationLat,
            locationLng = locationLng,
            notes = notes,
            tags = tags?.split(",")?.filter { it.isNotBlank() } ?: emptyList(),
            category = MediaCategory.valueOf(category),
            syncStatus = SyncStatus.valueOf(syncStatus),
            fileSizeBytes = fileSizeBytes,
            thumbnailUri = thumbnailUri,
            durationMs = durationMs,
            createdAt = Instant.ofEpochMilli(createdAt),
            updatedAt = Instant.ofEpochMilli(updatedAt)
        )
    }

    companion object {
        fun fromDomain(mediaItem: MediaItem): MediaEntity {
            return MediaEntity(
                id = mediaItem.id,
                localUri = mediaItem.localUri,
                cloudUrl = mediaItem.cloudUrl,
                mediaType = mediaItem.mediaType.name,
                capturedAt = mediaItem.capturedAt.toEpochMilli(),
                deviceId = mediaItem.deviceId,
                locationLat = mediaItem.locationLat,
                locationLng = mediaItem.locationLng,
                notes = mediaItem.notes,
                tags = mediaItem.tags.joinToString(","),
                category = mediaItem.category.name,
                syncStatus = mediaItem.syncStatus.name,
                fileSizeBytes = mediaItem.fileSizeBytes,
                thumbnailUri = mediaItem.thumbnailUri,
                durationMs = mediaItem.durationMs,
                createdAt = mediaItem.createdAt.toEpochMilli(),
                updatedAt = mediaItem.updatedAt.toEpochMilli()
            )
        }
    }
}
