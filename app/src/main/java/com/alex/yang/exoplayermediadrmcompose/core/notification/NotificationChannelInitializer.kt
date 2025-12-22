package com.alex.yang.exoplayermediadrmcompose.core.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationManagerCompat
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Created by AlexYang on 2025/12/17.
 *
 *
 */
@Singleton
class NotificationChannelInitializer @Inject constructor() {
    fun init(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return

        NotificationManagerCompat.from(context)
            .createNotificationChannel(
                NotificationChannel(
                    NotificationChannels.DEFAULT_ID,
                    NotificationChannels.DEFAULT_NAME,
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Channel for breaking news notifications"
                }
            )
    }
}