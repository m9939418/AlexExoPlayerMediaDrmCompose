package com.alex.yang.exoplayermediadrmcompose.feature.player.data.media

import android.content.Context
import android.util.Log
import androidx.annotation.OptIn
import androidx.media3.common.Format
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DataSource
import androidx.media3.datasource.okhttp.OkHttpDataSource
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.offline.DownloadHelper
import androidx.media3.exoplayer.offline.DownloadRequest
import com.alex.yang.exoplayermediadrmcompose.DEBUG
import com.alex.yang.exoplayermediadrmcompose.USR_AGENT
import com.alex.yang.exoplayermediadrmcompose.feature.player.domain.model.PlaybackConfig
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.suspendCancellableCoroutine
import okhttp3.OkHttpClient
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * Created by AlexYang on 2025/12/19.
 *
 *
 */
@Singleton
@OptIn(UnstableApi::class)
class DownloadPreparer @Inject constructor(
    @ApplicationContext private val context: Context,
    private val okHttp: OkHttpClient
) {
    suspend fun prepare(config: PlaybackConfig): Prepared = suspendCancellableCoroutine { cont ->
        Log.d(DEBUG, "prepare:start contentId=${config.contentId}")

        val mediaItem = DrmMediaItemFactory.online(config)

        val httpFactory: DataSource.Factory = OkHttpDataSource.Factory(okHttp)
            .setUserAgent(USR_AGENT)

        val downloadHelper = DownloadHelper.Factory()
            .setRenderersFactory(DefaultRenderersFactory(context))
            .setDataSourceFactory(httpFactory)
            .create(mediaItem)

        // 若 coroutine 被取消，務必釋放 helper
        cont.invokeOnCancellation {
            downloadHelper.release()
        }

        downloadHelper.prepare(
            object : DownloadHelper.Callback {
                override fun onPrepared(helper: DownloadHelper, tracksInfoAvailable: Boolean) {
                    helper.dumpTracksForDebug(DEBUG)

                    val drmFormat: Format? = helper.extractDrmFormatOrNull()
                    Log.d(
                        DEBUG,
                        "prepare:onPrepared contentId=${config.contentId}, " +
                                "drmFormat=${drmFormat != null}, " +
                                "mime=${drmFormat?.sampleMimeType}, " +
                                "hasDrmInitData=${drmFormat?.drmInitData != null}"
                    )

                    val request: DownloadRequest = helper.getDownloadRequest(config.contentId, null)
                    Log.d(DEBUG, "prepare:downloadRequest id=${request.id}")

                    helper.release()

                    if (cont.isActive) {
                        cont.resume(Prepared(drmFormat = drmFormat, request = request))
                    }
                }

                override fun onPrepareError(helper: DownloadHelper, e: IOException) {
                    Log.d(
                        DEBUG,
                        "prepare:onPrepareError contentId=${config.contentId}, error=${e.message}"
                    )
                    helper.release()
                    cont.resumeWithException(e)
                }
            }
        )
    }

    /**
     * 從解析後的 TrackGroups 取出「第一個帶 drmInitData 的 Format」。
     * 優先選 video track（較常見），找不到再退而求其次。
     */
    private fun DownloadHelper.extractDrmFormatOrNull(): Format? {
        var anyDrmFormat: Format? = null

        for (periodIndex in 0 until periodCount) {
            val groups = getTrackGroups(periodIndex)

            for (groupIndex in 0 until groups.length) {
                val group = groups[groupIndex]

                for (formatIndex in 0 until group.length) {
                    val format = group.getFormat(formatIndex)
                    if (format.drmInitData == null) continue

                    // 優先選 video track
                    if (format.sampleMimeType?.startsWith("video/") == true) {
                        return format
                    }
                    anyDrmFormat = anyDrmFormat ?: format
                }
            }
        }

        return anyDrmFormat
    }

    private fun DownloadHelper.dumpTracksForDebug(tag: String, maxFormatsPerGroup: Int = 6) {
        for (p in 0 until periodCount) {
            val groups = getTrackGroups(p)
            Log.d(tag, "dumpTracks: period=$p groups=${groups.length}")

            for (g in 0 until groups.length) {
                val group = groups[g]
                Log.d(tag, "  group=$g length=${group.length}")

                val limit = minOf(group.length, maxFormatsPerGroup)
                for (i in 0 until limit) {
                    val f = group.getFormat(i)
                    val drm = f.drmInitData
                    val drmCount = drm?.schemeDataCount ?: 0
                    Log.d(
                        tag,
                        "    format=$i mime=${f.sampleMimeType} codecs=${f.codecs} " +
                                "w=${f.width} h=${f.height} br=${f.bitrate} " +
                                "drm=${drm != null} schemeCount=$drmCount"
                    )

                    if (drm != null) {
                        for (s in 0 until drm.schemeDataCount) {
                            val sd = drm.get(s)
                            Log.d(
                                tag,
                                "      scheme[$s] uuid=${sd.uuid} " +
                                        "dataLen=${sd.data?.size ?: 0} " +
                                        "licenseUrl=${sd.licenseServerUrl ?: "null"}"
                            )
                        }
                    }
                }
            }
        }
    }

    data class Prepared(val drmFormat: Format?, val request: DownloadRequest)
}