package com.alex.yang.exoplayermediadrmcompose.core.di

import androidx.media3.exoplayer.ExoPlayer
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/**
 * Created by AlexYang on 2025/12/20.
 *
 *
 */
@EntryPoint
@InstallIn(SingletonComponent::class)
interface PlayerEntryPoint {
    fun exoPlayer(): ExoPlayer
}