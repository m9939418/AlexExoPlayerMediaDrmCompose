package com.alex.yang.exoplayermediadrmcompose.core.di

import android.content.Context
import com.alex.yang.exoplayermediadrmcompose.feature.player.data.local.LicenseStore
import com.alex.yang.exoplayermediadrmcompose.feature.player.data.local.LicenseStoreImpl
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
object StorageModule {
    @Provides
    @Singleton
    fun provideLicenseStore(
        @ApplicationContext context: Context
    ): LicenseStore = LicenseStoreImpl(context)
}