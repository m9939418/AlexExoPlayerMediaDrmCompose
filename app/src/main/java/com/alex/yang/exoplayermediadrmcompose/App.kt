package com.alex.yang.exoplayermediadrmcompose

import android.app.Application
import com.alex.yang.exoplayermediadrmcompose.core.notification.NotificationChannelInitializer
import com.alex.yang.exoplayermediadrmcompose.core.util.AppForegroundTracker
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

/**
 * Created by AlexYang on 2025/12/19.
 *
 *
 */
@HiltAndroidApp
class App : Application() {
    @Inject
    lateinit var foregroundTracker: AppForegroundTracker

    override fun onCreate() {
        super.onCreate()
        foregroundTracker.register()
        NotificationChannelInitializer().init(this)
    }
}

const val DEBUG = "DEBUG"
const val USR_AGENT = "AlexExoPlayerMediaDrmCompose"