package com.trackingapp.di

import com.trackingapp.data.repository.MediaRepositoryImpl
import com.trackingapp.data.repository.CollectionRepositoryImpl
import com.trackingapp.data.repository.SyncRepositoryImpl
import com.trackingapp.data.repository.SettingsRepositoryImpl
import com.trackingapp.domain.repository.MediaRepository
import com.trackingapp.domain.repository.CollectionRepository
import com.trackingapp.domain.repository.SyncRepository
import com.trackingapp.domain.repository.SettingsRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindMediaRepository(
        mediaRepositoryImpl: MediaRepositoryImpl
    ): MediaRepository

    @Binds
    @Singleton
    abstract fun bindCollectionRepository(
        collectionRepositoryImpl: CollectionRepositoryImpl
    ): CollectionRepository

    @Binds
    @Singleton
    abstract fun bindSyncRepository(
        syncRepositoryImpl: SyncRepositoryImpl
    ): SyncRepository

    @Binds
    @Singleton
    abstract fun bindSettingsRepository(
        settingsRepositoryImpl: SettingsRepositoryImpl
    ): SettingsRepository
}
