package com.alex.yang.exoplayermediadrmcompose.core.util

import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Created by AlexYang on 2025/12/20.
 *
 *
 */
@Singleton
class AppForegroundTracker @Inject constructor() : DefaultLifecycleObserver {
    private val isForeground = AtomicBoolean(false)

    fun isAppInForeground(): Boolean = isForeground.get()

    fun register() {
        ProcessLifecycleOwner.get().lifecycle.addObserver(this)
    }

    override fun onStart(owner: LifecycleOwner) {
        isForeground.set(true)
    }

    override fun onStop(owner: LifecycleOwner) {
        isForeground.set(false)
    }
}