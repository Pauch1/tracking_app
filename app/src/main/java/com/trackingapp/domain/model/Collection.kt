package com.trackingapp.domain.model

import java.time.Instant
import java.util.UUID

/**
 * Domain model representing a collection (album/folder) of media items
 */
data class Collection(
    val id: String = UUID.randomUUID().toString(),
    val userId: String,
    val name: String,
    val description: String? = null,
    val coverMediaId: String? = null,
    val mediaCount: Int = 0,
    val createdAt: Instant = Instant.now(),
    val updatedAt: Instant = Instant.now()
)

/**
 * Junction model for collection-media relationship
 */
data class CollectionMedia(
    val collectionId: String,
    val mediaId: String,
    val addedAt: Instant = Instant.now()
)
