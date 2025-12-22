package com.alex.yang.exoplayermediadrmcompose.feature.player.data.local

/**
 * Created by AlexYang on 2025/12/20.
 *
 *
 */
interface LicenseStore {
    suspend fun save(contentId: String, keySetId: ByteArray)
    suspend fun load(contentId: String): ByteArray?
    suspend fun clear(contentId: String)
}