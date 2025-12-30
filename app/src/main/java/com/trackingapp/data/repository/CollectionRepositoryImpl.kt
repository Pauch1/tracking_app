package com.trackingapp.data.repository

import com.trackingapp.data.local.dao.CollectionDao
import com.trackingapp.data.local.entity.CollectionEntity
import com.trackingapp.data.local.entity.CollectionMediaCrossRef
import com.trackingapp.domain.model.Collection
import com.trackingapp.domain.repository.CollectionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.Instant
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CollectionRepositoryImpl @Inject constructor(
    private val collectionDao: CollectionDao
) : CollectionRepository {

    override fun getAllCollections(): Flow<List<Collection>> {
        return collectionDao.getAllCollections().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun getCollectionById(id: String): Collection? {
        return collectionDao.getCollectionById(id)?.toDomain()
    }

    override suspend fun createCollection(name: String, description: String?): String {
        val id = UUID.randomUUID().toString()
        val entity = CollectionEntity(
            id = id,
            name = name,
            description = description,
            coverMediaId = null,
            mediaCount = 0,
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis(),
            syncStatus = "PENDING"
        )
        collectionDao.insertCollection(entity)
        return id
    }

    override suspend fun updateCollection(collection: Collection) {
        collectionDao.updateCollection(collection.toEntity())
    }

    override suspend fun deleteCollection(id: String) {
        collectionDao.deleteCollectionById(id)
    }

    override suspend fun addMediaToCollection(collectionId: String, mediaId: String) {
        collectionDao.addMediaToCollection(
            CollectionMediaCrossRef(
                collectionId = collectionId,
                mediaId = mediaId,
                addedAt = System.currentTimeMillis()
            )
        )
        // Update media count
        val collection = collectionDao.getCollectionById(collectionId)
        collection?.let {
            collectionDao.updateCollection(
                it.copy(
                    mediaCount = it.mediaCount + 1,
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }

    override suspend fun removeMediaFromCollection(collectionId: String, mediaId: String) {
        collectionDao.removeMediaFromCollection(collectionId, mediaId)
        // Update media count
        val collection = collectionDao.getCollectionById(collectionId)
        collection?.let {
            collectionDao.updateCollection(
                it.copy(
                    mediaCount = maxOf(0, it.mediaCount - 1),
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }

    override fun getMediaIdsInCollection(collectionId: String): Flow<List<String>> {
        return collectionDao.getMediaIdsInCollection(collectionId)
    }

    override fun getCollectionsForMedia(mediaId: String): Flow<List<Collection>> {
        return collectionDao.getCollectionsForMedia(mediaId).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    private fun CollectionEntity.toDomain(): Collection {
        return Collection(
            id = id,
            name = name,
            description = description,
            coverMediaId = coverMediaId,
            mediaCount = mediaCount,
            createdAt = Instant.ofEpochMilli(createdAt),
            updatedAt = Instant.ofEpochMilli(updatedAt)
        )
    }

    private fun Collection.toEntity(): CollectionEntity {
        return CollectionEntity(
            id = id,
            name = name,
            description = description,
            coverMediaId = coverMediaId,
            mediaCount = mediaCount,
            createdAt = createdAt.toEpochMilli(),
            updatedAt = updatedAt.toEpochMilli(),
            syncStatus = "PENDING"
        )
    }
}
