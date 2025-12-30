package com.trackingapp.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.trackingapp.domain.model.Collection
import java.time.Instant

@Entity(
    tableName = "collections",
    indices = [
        Index(value = ["userId"]),
        Index(value = ["createdAt"])
    ]
)
data class CollectionEntity(
    @PrimaryKey
    val id: String,
    val userId: String,
    val name: String,
    val description: String?,
    val coverMediaId: String?,
    val createdAt: Long,
    val updatedAt: Long
) {
    fun toDomain(mediaCount: Int = 0): Collection {
        return Collection(
            id = id,
            userId = userId,
            name = name,
            description = description,
            coverMediaId = coverMediaId,
            mediaCount = mediaCount,
            createdAt = Instant.ofEpochMilli(createdAt),
            updatedAt = Instant.ofEpochMilli(updatedAt)
        )
    }

    companion object {
        fun fromDomain(collection: Collection): CollectionEntity {
            return CollectionEntity(
                id = collection.id,
                userId = collection.userId,
                name = collection.name,
                description = collection.description,
                coverMediaId = collection.coverMediaId,
                createdAt = collection.createdAt.toEpochMilli(),
                updatedAt = collection.updatedAt.toEpochMilli()
            )
        }
    }
}

@Entity(
    tableName = "collection_media",
    primaryKeys = ["collectionId", "mediaId"],
    foreignKeys = [
        ForeignKey(
            entity = CollectionEntity::class,
            parentColumns = ["id"],
            childColumns = ["collectionId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = MediaEntity::class,
            parentColumns = ["id"],
            childColumns = ["mediaId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["collectionId"]),
        Index(value = ["mediaId"])
    ]
)
data class CollectionMediaEntity(
    val collectionId: String,
    val mediaId: String,
    val addedAt: Long = System.currentTimeMillis()
)
