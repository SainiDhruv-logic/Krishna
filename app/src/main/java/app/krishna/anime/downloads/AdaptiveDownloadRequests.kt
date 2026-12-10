package app.krishna.anime.downloads

import android.content.Context
import android.net.Uri
import androidx.media3.common.MimeTypes
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.offline.DownloadRequest
import androidx.media3.exoplayer.offline.DownloadService

/** Adds a persistent adaptive-stream download. The URI must be a lawful, directly accessible media manifest. */
@UnstableApi
object AdaptiveDownloadRequests {
    fun enqueue(context: Context, id: String, uri: String, title: String, mimeType: String) {
        require(uri.startsWith("https://") || uri.startsWith("http://")) { "Only HTTP(S) media URLs are supported" }
        val normalizedMime = when (mimeType.lowercase()) {
            "hls", "m3u8" -> MimeTypes.APPLICATION_M3U8
            "dash", "mpd" -> MimeTypes.APPLICATION_MPD
            else -> mimeType
        }
        val request = DownloadRequest.Builder(id, Uri.parse(uri))
            .setMimeType(normalizedMime)
            .setData(title.toByteArray(Charsets.UTF_8))
            .build()
        DownloadService.sendAddDownload(context, AdaptiveDownloadService::class.java, request, false)
    }
}
