package com.trackingapp.domain.repository

import com.trackingapp.domain.model.MediaCategory
import com.trackingapp.domain.model.MediaGroup
import com.trackingapp.domain.model.MediaItem
import com.trackingapp.domain.model.MediaType
import com.trackingapp.domain.model.StorageStats
import com.trackingapp.domain.model.SyncStatus
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

/**
 * Repository interface for media operations
 */
interface MediaRepository {
    
    /**
     * Get all media items as a Flow
     */
    fun getAllMedia(): Flow<List<MediaItem>>
    
    /**
     * Get media items grouped by date
     */
    fun getMediaGroupedByDate(): Flow<List<MediaGroup>>
    
    /**
     * Get media item by ID
     */
    suspend fun getMediaById(id: String): MediaItem?
    
    /**
     * Get media items for a specific date
     */
    fun getMediaByDate(date: LocalDate): Flow<List<MediaItem>>
    
    /**
     * Get media items by sync status
     */
    fun getMediaBySyncStatus(status: SyncStatus): Flow<List<MediaItem>>
    
    /**
     * Get media items by type (photo/video)
     */
    fun getMediaByType(type: MediaType): Flow<List<MediaItem>>
    
    /**
     * Get media items by category
     */
    fun getMediaByCategory(category: MediaCategory): Flow<List<MediaItem>>
    
    /**
     * Search media by notes or tags
     */
    fun searchMedia(query: String): Flow<List<MediaItem>>
    
    /**
     * Get "On This Day" memories (same date in previous years)
     */
    fun getOnThisDayMemories(date: LocalDate): Flow<List<MediaItem>>
    
    /**
     * Get storage statistics
     */
    fun getStorageStats(): Flow<StorageStats>
    
    /**
     * Get dates that have media (for calendar view)
     */
    fun getDatesWithMedia(year: Int, month: Int): Flow<List<LocalDate>>
    
    /**
     * Save a new media item
     */
    suspend fun saveMedia(mediaItem: MediaItem): Result<MediaItem>
    
    /**
     * Update an existing media item
     */
    suspend fun updateMedia(mediaItem: MediaItem): Result<MediaItem>
    
    /**
     * Update sync status
     */
    suspend fun updateSyncStatus(id: String, status: SyncStatus, cloudUrl: String? = null)
    
    /**
     * Update media metadata (notes, tags, category)
     */
    suspend fun updateMetadata(
        id: String,
        notes: String? = null,
        tags: List<String>? = null,
        category: MediaCategory? = null
    )
    
    /**
     * Delete a media item
     */
    suspend fun deleteMedia(id: String): Result<Unit>
    
    /**
     * Delete media items that are synced to cloud
     */
    suspend fun deleteLocalSyncedMedia(): Result<Int>
    
    /**
     * Get count of items pending upload
     */
    suspend fun getPendingUploadCount(): Int
    
    /**
     * Check if user captured media today
     */
    suspend fun hasCapturedToday(): Boolean
    
    /**
     * Get current capture streak (consecutive days)
     */
    suspend fun getCurrentStreak(): Int
}
