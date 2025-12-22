package com.alex.yang.exoplayermediadrmcompose.core.di

import android.content.Context
import androidx.media3.exoplayer.scheduler.PlatformScheduler
import androidx.media3.exoplayer.scheduler.Scheduler
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Created by AlexYang on 2025/12/20.
 *
 *
 */
@Module
@InstallIn(SingletonComponent::class)
object DownloadSchedulerModule {
    private const val DOWNLOAD_JOB_ID = 1001

    @Provides
    @Singleton
    fun provideScheduler(
        @ApplicationContext context: Context
    ): Scheduler = PlatformScheduler(context, DOWNLOAD_JOB_ID)
}