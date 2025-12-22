package com.alex.yang.exoplayermediadrmcompose.core.di

import com.alex.yang.exoplayermediadrmcompose.feature.player.data.repository.PlaybackRepositoryImpl
import com.alex.yang.exoplayermediadrmcompose.feature.player.domain.repository.PlaybackRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Created by AlexYang on 2025/12/20.
 *
 *
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    @Singleton
    abstract fun providePlaybackRepository(impl: PlaybackRepositoryImpl): PlaybackRepository
}