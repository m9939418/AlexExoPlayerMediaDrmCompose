package com.alex.yang.exoplayermediadrmcompose.feature.player.data.media

import android.util.Log
import androidx.media3.common.C
import androidx.media3.common.DrmInitData
import androidx.media3.common.Format
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DataSource
import androidx.media3.datasource.okhttp.OkHttpDataSource
import androidx.media3.exoplayer.drm.DrmSessionEventListener
import androidx.media3.exoplayer.drm.OfflineLicenseHelper
import com.alex.yang.exoplayermediadrmcompose.DEBUG
import com.google.common.net.HttpHeaders.USER_AGENT
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Created by AlexYang on 2025/12/20.
 *
 *
 */
@Singleton
@UnstableApi
class OfflineLicenseManager @Inject constructor(
    private val okHttpClient: OkHttpClient
) {
    /**
     * 下載 Widevine Offline License，回傳 keySetId（之後用於 MediaItem.DrmConfiguration.setKeySetId）。
     *
     * @param licenseUrl  Widevine license server URL
     * @param drmHeaders  license request headers（no_auth demo 可傳 emptyMap）
     * @param drmFormat   從 DownloadHelper 解析出的帶 drmInitData 的 Format
     */
    suspend fun downloadLicense(
        licenseUrl: String,
        drmHeaders: Map<String, String>,
        drmFormat: Format
    ): ByteArray = withContext(Dispatchers.IO) {
        Log.d(DEBUG, "downloadLicense:start url=$licenseUrl, headers=${drmHeaders.keys}")

        val widevineFormat = buildWidevineOnlyFormat(drmFormat)

        val dsFactory: DataSource.Factory = OkHttpDataSource.Factory(okHttpClient)
            .setUserAgent(USER_AGENT)
            .setDefaultRequestProperties(drmHeaders)

        val helper = OfflineLicenseHelper.newWidevineInstance(
            licenseUrl,
            false,
            dsFactory,
            DrmSessionEventListener.EventDispatcher()
        )

        try {
            val keySetId = helper.downloadLicense(widevineFormat)
            Log.d(DEBUG, "downloadLicense:success keySetIdBytes=${keySetId.size}")

            keySetId
        } catch (throwable: Throwable) {
            Log.d(DEBUG, "downloadLicense:failed error=${throwable.message}")
            throw throwable
        } finally {
            helper.release()
        }
    }

    /**
     * 釋放 Widevine Offline License（建議在刪除離線資產時一併呼叫）。
     */
    fun releaseLicense(
        licenseUrl: String,
        drmHeaders: Map<String, String>,
        keySetId: ByteArray
    ) {
        Log.d(DEBUG, "releaseLicense:start url=$licenseUrl, keySetIdBytes=${keySetId.size}")

        val dsFactory: DataSource.Factory = OkHttpDataSource.Factory(okHttpClient)
            .setUserAgent(USER_AGENT)
            .setDefaultRequestProperties(drmHeaders)

        val helper = OfflineLicenseHelper.newWidevineInstance(
            licenseUrl,
            dsFactory,
            DrmSessionEventListener.EventDispatcher()
        )

        try {
            helper.releaseLicense(keySetId)
            Log.d(DEBUG, "releaseLicense:success")
        } catch (throwable: Throwable) {
            Log.d(DEBUG, "releaseLicense:failed error=${throwable.message}")
            throw throwable
        } finally {
            helper.release()
        }
    }

    private fun buildWidevineOnlyFormat(format: Format): Format {
        val drmInitData = format.drmInitData
            ?: throw IllegalStateException("No drmInitData in format")

        val widevineScheme = (0 until drmInitData.schemeDataCount)
            .map { drmInitData.get(it) }
            .firstOrNull { it.uuid == C.WIDEVINE_UUID }
            ?: throw IllegalStateException("No Widevine schemeData found")

        val widevineOnlyDrmInitData = DrmInitData(widevineScheme)

        return format.buildUpon()
            .setDrmInitData(widevineOnlyDrmInitData)
            .build()
    }
}