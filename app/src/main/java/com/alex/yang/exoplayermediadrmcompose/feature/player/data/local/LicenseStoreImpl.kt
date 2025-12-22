package com.alex.yang.exoplayermediadrmcompose.feature.player.data.local

import android.content.Context
import android.util.Base64
import android.util.Log
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.alex.yang.exoplayermediadrmcompose.DEBUG
import kotlinx.coroutines.flow.first
import javax.inject.Inject

/**
 * Created by AlexYang on 2025/12/20.
 *
 *
 */

private val Context.licenseDataStore by preferencesDataStore(name = "license_store")

class LicenseStoreImpl @Inject constructor(
    private val context: Context
) : LicenseStore {
    override suspend fun save(contentId: String, keySetId: ByteArray) {
        val key = stringPreferencesKey("keyset_$contentId")
        val b64 = Base64.encodeToString(keySetId, Base64.NO_WRAP)

        context.licenseDataStore.edit { it[key] = b64 }

        Log.d(DEBUG, "LicenseStore:save contentId=$contentId, keySetIdBytes=${keySetId.size}")
    }

    override suspend fun load(contentId: String): ByteArray? {
        val key = stringPreferencesKey("keyset_$contentId")
        val prefs = context.licenseDataStore.data.first()

        val b64 = prefs[key]
        val bytes = b64?.let { Base64.decode(it, Base64.NO_WRAP) }

        Log.d(DEBUG, "LicenseStore:load contentId=$contentId, found=${bytes != null}, keySetIdBytes=${bytes?.size ?: 0}")
        return prefs[key]?.let { Base64.decode(it, Base64.NO_WRAP) }
    }

    override suspend fun clear(contentId: String) {
        val key = stringPreferencesKey("keyset_$contentId")

        context.licenseDataStore.edit { it.remove(key) }

        Log.d(DEBUG, "LicenseStore:clear contentId=$contentId")
    }
}