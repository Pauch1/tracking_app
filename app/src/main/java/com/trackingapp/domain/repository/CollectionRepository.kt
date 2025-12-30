package com.trackingapp.domain.repository

import com.trackingapp.domain.model.Collection
import com.trackingapp.domain.model.MediaItem
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for collection operations
 */
interface CollectionRepository {
    
    /**
     * Get all collections for the current user
     */
    fun getAllCollections(): Flow<List<Collection>>
    
    /**
     * Get a collection by ID
     */
    suspend fun getCollectionById(id: String): Collection?
    
    /**
     * Get media items in a collection
     */
    fun getMediaInCollection(collectionId: String): Flow<List<MediaItem>>
    
    /**
     * Create a new collection
     */
    suspend fun createCollection(name: String, description: String? = null): Result<Collection>
    
    /**
     * Update collection details
     */
    suspend fun updateCollection(collection: Collection): Result<Collection>
    
    /**
     * Delete a collection (does not delete media)
     */
    suspend fun deleteCollection(id: String): Result<Unit>
    
    /**
     * Add media to a collection
     */
    suspend fun addMediaToCollection(collectionId: String, mediaId: String): Result<Unit>
    
    /**
     * Add multiple media items to a collection
     */
    suspend fun addMediaToCollection(collectionId: String, mediaIds: List<String>): Result<Unit>
    
    /**
     * Remove media from a collection
     */
    suspend fun removeMediaFromCollection(collectionId: String, mediaId: String): Result<Unit>
    
    /**
     * Set collection cover image
     */
    suspend fun setCoverMedia(collectionId: String, mediaId: String): Result<Unit>
    
    /**
     * Get collections that contain a specific media item
     */
    fun getCollectionsForMedia(mediaId: String): Flow<List<Collection>>
}
