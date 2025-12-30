package com.trackingapp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.trackingapp.data.local.entity.MediaEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MediaDao {

    @Query("SELECT * FROM media_items ORDER BY capturedAt DESC")
    fun getAllMedia(): Flow<List<MediaEntity>>

    @Query("SELECT * FROM media_items WHERE id = :id")
    suspend fun getMediaById(id: String): MediaEntity?

    @Query("SELECT * FROM media_items WHERE capturedAt >= :startOfDay AND capturedAt < :endOfDay ORDER BY capturedAt DESC")
    fun getMediaByDate(startOfDay: Long, endOfDay: Long): Flow<List<MediaEntity>>

    @Query("SELECT * FROM media_items WHERE syncStatus = :status ORDER BY capturedAt DESC")
    fun getMediaBySyncStatus(status: String): Flow<List<MediaEntity>>

    @Query("SELECT * FROM media_items WHERE mediaType = :type ORDER BY capturedAt DESC")
    fun getMediaByType(type: String): Flow<List<MediaEntity>>

    @Query("SELECT * FROM media_items WHERE category = :category ORDER BY capturedAt DESC")
    fun getMediaByCategory(category: String): Flow<List<MediaEntity>>

    @Query("""
        SELECT * FROM media_items 
        WHERE notes LIKE '%' || :query || '%' 
           OR tags LIKE '%' || :query || '%'
        ORDER BY capturedAt DESC
    """)
    fun searchMedia(query: String): Flow<List<MediaEntity>>

    @Query("""
        SELECT * FROM media_items 
        WHERE strftime('%m-%d', capturedAt / 1000, 'unixepoch') = strftime('%m-%d', :dateMillis / 1000, 'unixepoch')
          AND capturedAt < :dateMillis
        ORDER BY capturedAt DESC
    """)
    fun getOnThisDayMemories(dateMillis: Long): Flow<List<MediaEntity>>

    @Query("SELECT DISTINCT date(capturedAt / 1000, 'unixepoch') as dateStr FROM media_items WHERE strftime('%Y', capturedAt / 1000, 'unixepoch') = :year AND strftime('%m', capturedAt / 1000, 'unixepoch') = :month")
    fun getDatesWithMedia(year: String, month: String): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedia(media: MediaEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllMedia(media: List<MediaEntity>)

    @Update
    suspend fun updateMedia(media: MediaEntity)

    @Query("UPDATE media_items SET syncStatus = :status, cloudUrl = :cloudUrl, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateSyncStatus(id: String, status: String, cloudUrl: String?, updatedAt: Long)

    @Query("UPDATE media_items SET notes = :notes, tags = :tags, category = :category, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateMetadata(id: String, notes: String?, tags: String?, category: String?, updatedAt: Long)

    @Query("DELETE FROM media_items WHERE id = :id")
    suspend fun deleteMedia(id: String)

    @Query("DELETE FROM media_items WHERE syncStatus = 'SYNCED'")
    suspend fun deleteSyncedMedia(): Int

    // Statistics queries
    @Query("SELECT COUNT(*) FROM media_items WHERE mediaType = 'PHOTO'")
    suspend fun getPhotoCount(): Int

    @Query("SELECT COUNT(*) FROM media_items WHERE mediaType = 'VIDEO'")
    suspend fun getVideoCount(): Int

    @Query("SELECT COUNT(*) FROM media_items WHERE syncStatus = 'SYNCED' AND mediaType = 'PHOTO'")
    suspend fun getSyncedPhotoCount(): Int

    @Query("SELECT COUNT(*) FROM media_items WHERE syncStatus = 'SYNCED' AND mediaType = 'VIDEO'")
    suspend fun getSyncedVideoCount(): Int

    @Query("SELECT COALESCE(SUM(fileSizeBytes), 0) FROM media_items")
    suspend fun getTotalLocalSize(): Long

    @Query("SELECT COUNT(*) FROM media_items WHERE syncStatus = 'LOCAL_ONLY' OR syncStatus = 'UPLOADING'")
    suspend fun getPendingUploadCount(): Int

    @Query("SELECT COUNT(*) FROM media_items WHERE syncStatus = 'FAILED'")
    suspend fun getFailedUploadCount(): Int

    @Query("SELECT COUNT(*) FROM media_items WHERE capturedAt >= :startOfDay AND capturedAt < :endOfDay")
    suspend fun getMediaCountForDate(startOfDay: Long, endOfDay: Long): Int

    @Query("""
        SELECT DISTINCT date(capturedAt / 1000, 'unixepoch') as dateStr 
        FROM media_items 
        ORDER BY capturedAt DESC
    """)
    suspend fun getAllDatesWithMedia(): List<String>
}
