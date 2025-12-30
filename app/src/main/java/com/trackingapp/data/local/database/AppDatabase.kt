package com.trackingapp.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.trackingapp.data.local.dao.CollectionDao
import com.trackingapp.data.local.dao.MediaDao
import com.trackingapp.data.local.entity.CollectionEntity
import com.trackingapp.data.local.entity.CollectionMediaEntity
import com.trackingapp.data.local.entity.MediaEntity

@Database(
    entities = [
        MediaEntity::class,
        CollectionEntity::class,
        CollectionMediaEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun mediaDao(): MediaDao
    abstract fun collectionDao(): CollectionDao
}
