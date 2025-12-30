package com.trackingapp.data.repository

import android.provider.Settings
import com.trackingapp.data.local.dao.MediaDao
import com.trackingapp.data.local.entity.MediaEntity
import com.trackingapp.domain.model.CalendarDay
import com.trackingapp.domain.model.MediaCategory
import com.trackingapp.domain.model.MediaGroup
import com.trackingapp.domain.model.MediaItem
import com.trackingapp.domain.model.MediaType
import com.trackingapp.domain.model.Memory
import com.trackingapp.domain.model.StorageStats
import com.trackingapp.domain.model.SyncStatus
import com.trackingapp.domain.repository.MediaRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MediaRepositoryImpl @Inject constructor(
    private val mediaDao: MediaDao
) : MediaRepository {

    override fun getAllMedia(): Flow<List<MediaItem>> {
        return mediaDao.getAllMedia().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun getMediaGroupedByDate(): Flow<List<MediaGroup>> {
        return mediaDao.getAllMedia().map { entities ->
            entities
                .map { it.toDomain() }
                .groupBy { media ->
                    media.capturedAt
                        .atZone(ZoneId.systemDefault())
                        .toLocalDate()
                }
                .map { (date, items) ->
                    MediaGroup(date = date, items = items)
                }
                .sortedByDescending { it.date }
        }
    }

    override fun getMediaByDateRange(startDate: LocalDate, endDate: LocalDate): Flow<List<MediaItem>> {
        val startInstant = startDate.atStartOfDay(ZoneId.systemDefault()).toInstant()
        val endInstant = endDate.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant()
        return mediaDao.getMediaByDateRange(startInstant.toEpochMilli(), endInstant.toEpochMilli())
            .map { entities -> entities.map { it.toDomain() } }
    }

    override fun getMediaByDate(date: LocalDate): Flow<List<MediaItem>> {
        val startOfDay = date.atStartOfDay(ZoneId.systemDefault()).toInstant()
        val endOfDay = date.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant()
        return mediaDao.getMediaByDateRange(startOfDay.toEpochMilli(), endOfDay.toEpochMilli())
            .map { entities -> entities.map { it.toDomain() } }
    }

    override suspend fun getMediaById(id: String): MediaItem? {
        return mediaDao.getMediaById(id)?.toDomain()
    }

    override suspend fun insertMedia(media: MediaItem) {
        mediaDao.insertMedia(media.toEntity())
    }

    override suspend fun updateMedia(media: MediaItem) {
        mediaDao.updateMedia(media.toEntity())
    }

    override suspend fun deleteMedia(id: String) {
        mediaDao.deleteMediaById(id)
    }

    override fun searchMedia(query: String): Flow<List<MediaItem>> {
        return mediaDao.searchMedia(query).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun getMediaByCategory(category: MediaCategory): Flow<List<MediaItem>> {
        return mediaDao.getMediaByCategory(category.name).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun getMediaByTags(tags: List<String>): Flow<List<MediaItem>> {
        return mediaDao.getAllMedia().map { entities ->
            entities.filter { entity ->
                val mediaTags = entity.tags?.split(",")?.map { it.trim() } ?: emptyList()
                tags.any { it in mediaTags }
            }.map { it.toDomain() }
        }
    }

    override fun getPendingUploads(): Flow<List<MediaItem>> {
        return mediaDao.getPendingMedia().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun getFailedUploads(): Flow<List<MediaItem>> {
        return mediaDao.getFailedMedia().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun updateSyncStatus(id: String, status: SyncStatus, cloudUrl: String?) {
        val media = mediaDao.getMediaById(id) ?: return
        val updatedMedia = media.copy(
            syncStatus = status.name,
            cloudUrl = cloudUrl,
            lastSyncedAt = if (status == SyncStatus.SYNCED) System.currentTimeMillis() else media.lastSyncedAt
        )
        mediaDao.updateMedia(updatedMedia)
    }

    override suspend fun getStorageStats(): StorageStats {
        val localBytes = mediaDao.getTotalLocalSize()
        val cloudBytes = mediaDao.getSyncedMediaCount() * 1024 * 1024L // Approximation
        val totalCount = mediaDao.getMediaCount()
        val syncedCount = mediaDao.getSyncedMediaCount()

        return StorageStats(
            localSizeBytes = localBytes,
            cloudSizeBytes = cloudBytes,
            totalMediaCount = totalCount,
            syncedMediaCount = syncedCount
        )
    }

    override fun getCalendarData(year: Int, month: Int): Flow<List<CalendarDay>> {
        val startDate = LocalDate.of(year, month, 1)
        val endDate = startDate.plusMonths(1).minusDays(1)

        return getMediaByDateRange(startDate, endDate).map { mediaList ->
            val mediaByDate = mediaList.groupBy { media ->
                media.capturedAt.atZone(ZoneId.systemDefault()).toLocalDate()
            }

            (1..endDate.dayOfMonth).map { day ->
                val date = LocalDate.of(year, month, day)
                val dayMedia = mediaByDate[date] ?: emptyList()
                CalendarDay(
                    date = date,
                    hasMedia = dayMedia.isNotEmpty(),
                    mediaCount = dayMedia.size,
                    thumbnailUri = dayMedia.firstOrNull()?.thumbnailUri
                )
            }
        }
    }

    override fun getMemoriesOnThisDay(): Flow<List<Memory>> = flow {
        val today = LocalDate.now()
        val memories = mutableListOf<Memory>()

        // Check past 5 years
        for (yearsAgo in 1..5) {
            val pastDate = today.minusYears(yearsAgo.toLong())
            val mediaOnDate = getMediaByDate(pastDate).first()

            if (mediaOnDate.isNotEmpty()) {
                memories.add(
                    Memory(
                        yearsAgo = yearsAgo,
                        date = pastDate,
                        items = mediaOnDate
                    )
                )
            }
        }

        emit(memories)
    }

    override fun getDatesWithMedia(): Flow<List<LocalDate>> {
        return mediaDao.getAllMedia().map { entities ->
            entities.map { entity ->
                Instant.ofEpochMilli(entity.capturedAt)
                    .atZone(ZoneId.systemDefault())
                    .toLocalDate()
            }.distinct()
        }
    }

    private fun MediaEntity.toDomain(): MediaItem {
        return MediaItem(
            id = id,
            localUri = localUri,
            cloudUrl = cloudUrl,
            thumbnailUri = thumbnailUri,
            mediaType = MediaType.valueOf(mediaType),
            syncStatus = SyncStatus.valueOf(syncStatus),
            capturedAt = Instant.ofEpochMilli(capturedAt),
            uploadedAt = uploadedAt?.let { Instant.ofEpochMilli(it) },
            fileSizeBytes = fileSizeBytes,
            durationMs = durationMs,
            width = width,
            height = height,
            mimeType = mimeType,
            deviceId = deviceId,
            locationLat = locationLat,
            locationLng = locationLng,
            locationName = locationName,
            category = MediaCategory.valueOf(category),
            tags = tags?.split(",")?.map { it.trim() } ?: emptyList(),
            notes = notes,
            isFavorite = isFavorite,
            isDeleted = isDeleted
        )
    }

    private fun MediaItem.toEntity(): MediaEntity {
        return MediaEntity(
            id = id,
            localUri = localUri,
            cloudUrl = cloudUrl,
            thumbnailUri = thumbnailUri,
            mediaType = mediaType.name,
            syncStatus = syncStatus.name,
            capturedAt = capturedAt.toEpochMilli(),
            uploadedAt = uploadedAt?.toEpochMilli(),
            lastSyncedAt = null,
            fileSizeBytes = fileSizeBytes,
            durationMs = durationMs,
            width = width,
            height = height,
            mimeType = mimeType,
            deviceId = deviceId,
            locationLat = locationLat,
            locationLng = locationLng,
            locationName = locationName,
            category = category.name,
            tags = tags.joinToString(","),
            notes = notes,
            isFavorite = isFavorite,
            isDeleted = isDeleted
        )
    }
}
