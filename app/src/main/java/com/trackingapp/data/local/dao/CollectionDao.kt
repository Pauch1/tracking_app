package com.trackingapp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.trackingapp.data.local.entity.CollectionEntity
import com.trackingapp.data.local.entity.CollectionMediaEntity
import com.trackingapp.data.local.entity.MediaEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CollectionDao {

    @Query("SELECT * FROM collections ORDER BY createdAt DESC")
    fun getAllCollections(): Flow<List<CollectionEntity>>

    @Query("SELECT * FROM collections WHERE userId = :userId ORDER BY createdAt DESC")
    fun getCollectionsByUser(userId: String): Flow<List<CollectionEntity>>

    @Query("SELECT * FROM collections WHERE id = :id")
    suspend fun getCollectionById(id: String): CollectionEntity?

    @Query("SELECT COUNT(*) FROM collection_media WHERE collectionId = :collectionId")
    suspend fun getMediaCountForCollection(collectionId: String): Int

    @Query("SELECT COUNT(*) FROM collection_media WHERE collectionId = :collectionId")
    fun getMediaCountForCollectionFlow(collectionId: String): Flow<Int>

    @Transaction
    @Query("""
        SELECT m.* FROM media_items m
        INNER JOIN collection_media cm ON m.id = cm.mediaId
        WHERE cm.collectionId = :collectionId
        ORDER BY m.capturedAt DESC
    """)
    fun getMediaInCollection(collectionId: String): Flow<List<MediaEntity>>

    @Transaction
    @Query("""
        SELECT c.* FROM collections c
        INNER JOIN collection_media cm ON c.id = cm.collectionId
        WHERE cm.mediaId = :mediaId
    """)
    fun getCollectionsForMedia(mediaId: String): Flow<List<CollectionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCollection(collection: CollectionEntity)

    @Update
    suspend fun updateCollection(collection: CollectionEntity)

    @Query("UPDATE collections SET coverMediaId = :mediaId, updatedAt = :updatedAt WHERE id = :collectionId")
    suspend fun setCoverMedia(collectionId: String, mediaId: String, updatedAt: Long)

    @Query("DELETE FROM collections WHERE id = :id")
    suspend fun deleteCollection(id: String)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addMediaToCollection(collectionMedia: CollectionMediaEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addMediaToCollection(collectionMedia: List<CollectionMediaEntity>)

    @Query("DELETE FROM collection_media WHERE collectionId = :collectionId AND mediaId = :mediaId")
    suspend fun removeMediaFromCollection(collectionId: String, mediaId: String)
}
