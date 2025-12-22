package com.alex.yang.exoplayermediadrmcompose.core.di

import android.content.Context
import androidx.media3.common.util.UnstableApi
import androidx.media3.database.ExoDatabaseProvider
import androidx.media3.datasource.DataSource
import androidx.media3.datasource.cache.CacheDataSource
import androidx.media3.datasource.cache.NoOpCacheEvictor
import androidx.media3.datasource.cache.SimpleCache
import androidx.media3.datasource.okhttp.OkHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.offline.DownloadManager
import androidx.media3.exoplayer.offline.DownloadNotificationHelper
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.exoplayer.source.MediaSource
import com.alex.yang.exoplayermediadrmcompose.USR_AGENT
import com.alex.yang.exoplayermediadrmcompose.core.notification.NotificationChannels.DEFAULT_ID
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import java.io.File
import java.util.concurrent.Executors
import javax.inject.Singleton

/**
 * Created by AlexYang on 2025/12/20.
 *
 *
 */
@Module
@InstallIn(SingletonComponent::class)
@UnstableApi
object Media3Module {
    @Provides
    @Singleton
    fun provideExoDatabaseProvider(
        @ApplicationContext context: Context
    ) = ExoDatabaseProvider(context)

    @Provides
    @Singleton
    fun provideCache(
        @ApplicationContext context: Context,
        dbProvider: ExoDatabaseProvider
    ): SimpleCache {
        val dir = File(context.getExternalFilesDir(null), "media3_downloads")
        return SimpleCache(dir, NoOpCacheEvictor(), dbProvider)
    }

    @Provides
    @Singleton
    fun provideOkHttpDataSourceFactory(okHttpClient: OkHttpClient) =
        OkHttpDataSource
            .Factory(okHttpClient)
            .setUserAgent(USR_AGENT)

    @Provides
    @Singleton
    fun provideDownloadManager(
        @ApplicationContext context: Context,
        exoDatabaseProvider: ExoDatabaseProvider,
        simpleCache: SimpleCache,
        okHttpDataSourceFactory: OkHttpDataSource.Factory
    ): DownloadManager = DownloadManager(
        context,
        exoDatabaseProvider,
        simpleCache,
        okHttpDataSourceFactory,
        Executors.newFixedThreadPool(2)
    )

    @Provides
    @Singleton
    fun provideDownloadNotificationHelper(
        @ApplicationContext context: Context
    ): DownloadNotificationHelper =
        DownloadNotificationHelper(context, DEFAULT_ID)

    @Provides
    @Singleton
    fun provideCacheDataSourceFactory(
        simpleCache: SimpleCache,
        okHttpDataSourceFactory: OkHttpDataSource.Factory
    ): DataSource.Factory = CacheDataSource.Factory()
        .setCache(simpleCache)
        .setUpstreamDataSourceFactory(okHttpDataSourceFactory)
        .setCacheWriteDataSinkFactory(null)

    @Provides
    @Singleton
    fun provideMediaSourceFactory(
        @ApplicationContext context: Context,
        cacheDataSourceFactory: DataSource.Factory
    ): MediaSource.Factory =
        DefaultMediaSourceFactory(context)
            .setDataSourceFactory(cacheDataSourceFactory)

    @Provides
    @Singleton
    fun provideExoPlayer(
        @ApplicationContext context: Context,
        mediaSourceFactory: MediaSource.Factory
    ): ExoPlayer = ExoPlayer.Builder(context)
        .setMediaSourceFactory(mediaSourceFactory)
        .build()
}