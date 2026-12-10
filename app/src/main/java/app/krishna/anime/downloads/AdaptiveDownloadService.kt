package app.krishna.anime.downloads

import android.app.Notification
import android.content.Context
import androidx.media3.common.util.UnstableApi
import androidx.media3.database.StandaloneDatabaseProvider
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.offline.DownloadManager
import androidx.media3.exoplayer.offline.DownloadNotificationHelper
import androidx.media3.exoplayer.offline.DownloadService
import androidx.media3.exoplayer.offline.Download
import androidx.media3.exoplayer.scheduler.Scheduler
import androidx.media3.datasource.cache.NoOpCacheEvictor
import androidx.media3.datasource.cache.SimpleCache
import app.krishna.anime.R
import java.io.File
import java.util.concurrent.Executors

/** Media3 service used for persistent progressive, HLS and DASH downloads. */
@UnstableApi
class AdaptiveDownloadService : DownloadService(
    NOTIFICATION_ID,
    DEFAULT_FOREGROUND_NOTIFICATION_UPDATE_INTERVAL,
    CHANNEL_ID,
    R.string.download_channel_name,
    R.string.download_channel_description
) {
    override fun getDownloadManager(): DownloadManager = DownloadComponents.manager(this)
    override fun getScheduler(): Scheduler? = null
    override fun getForegroundNotification(downloads: MutableList<Download>, notMetRequirements: Int): Notification =
        DownloadComponents.notification(this).buildProgressNotification(this, android.R.drawable.stat_sys_download, null, null, downloads, notMetRequirements)

    companion object {
        const val CHANNEL_ID = "krishna_downloads"
        private const val NOTIFICATION_ID = 4201
    }
}

@UnstableApi
object DownloadComponents {
    @Volatile private var databaseProvider: StandaloneDatabaseProvider? = null
    @Volatile private var cache: SimpleCache? = null
    @Volatile private var manager: DownloadManager? = null
    @Volatile private var notification: DownloadNotificationHelper? = null

    private fun database(context: Context): StandaloneDatabaseProvider = databaseProvider ?: synchronized(this) {
        databaseProvider ?: StandaloneDatabaseProvider(context.applicationContext).also { databaseProvider = it }
    }
    fun cache(context: Context): SimpleCache = cache ?: synchronized(this) {
        cache ?: SimpleCache(File(context.filesDir, "media_downloads"), NoOpCacheEvictor(), database(context)).also { cache = it }
    }
    fun manager(context: Context): DownloadManager = manager ?: synchronized(this) {
        val dataSource = DefaultHttpDataSource.Factory().setUserAgent("KRISHNA Android")
        DownloadManager(context, database(context), cache(context), dataSource, Executors.newFixedThreadPool(3)).also {
            it.maxParallelDownloads = 2
            manager = it
        }
    }
    fun notification(context: Context): DownloadNotificationHelper = notification ?: synchronized(this) {
        DownloadNotificationHelper(context, AdaptiveDownloadService.CHANNEL_ID).also { notification = it }
    }
}
