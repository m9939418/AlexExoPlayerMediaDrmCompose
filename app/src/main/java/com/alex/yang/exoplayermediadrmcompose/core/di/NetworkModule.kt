package com.alex.yang.exoplayermediadrmcompose.core.di

import com.alex.yang.exoplayermediadrmcompose.feature.player.data.api.PlaybackApi
import com.alex.yang.exoplayermediadrmcompose.feature.player.data.remote.FakePlaybackApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import javax.inject.Singleton

/**
 * Created by AlexYang on 2025/12/20.
 *
 *
 */
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    @Provides
    @Singleton
    fun provideOkHttp(): OkHttpClient =
        OkHttpClient.Builder()
            .addInterceptor(HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BASIC
            })
            .build()

    @Provides
    @Singleton
    fun provideRetrofit(okHttp: OkHttpClient): Retrofit =
        Retrofit.Builder()
            .baseUrl("https://fake.com.tw/")
            .client(okHttp)
            .build()

    @Provides
    @Singleton
    fun providePlaybackApi(): PlaybackApi = FakePlaybackApi()
}