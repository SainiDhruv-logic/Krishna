package app.krishna.anime.downloads

import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Environment
import android.database.Cursor

data class DownloadItem(
    val id: Long,
    val title: String,
    val status: Int,
    val downloadedBytes: Long,
    val totalBytes: Long,
    val localUri: String?
)

class DownloadRepository(private val context: Context) {
    private val manager = context.getSystemService(DownloadManager::class.java)

    fun enqueueDirectFile(url: String, title: String): Long {
        require(url.startsWith("https://") || url.startsWith("http://")) { "A valid HTTP(S) URL is required." }
        val request = DownloadManager.Request(Uri.parse(url))
            .setTitle(title)
            .setDescription("Downloading with KRISHNA")
            .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            .setAllowedOverMetered(true)
            .setAllowedOverRoaming(false)
            .setDestinationInExternalFilesDir(context, Environment.DIRECTORY_MOVIES, safeName(title))
        return manager.enqueue(request)
    }

    fun list(): List<DownloadItem> {
        val cursor = manager.query(DownloadManager.Query())
        return cursor.use { c ->
            val out = mutableListOf<DownloadItem>()
            while (c.moveToNext()) out += c.toItem()
            out
        }
    }

    fun remove(id: Long) { manager.remove(id) }

    private fun Cursor.toItem(): DownloadItem {
        fun long(name: String) = getLong(getColumnIndexOrThrow(name))
        val status = getInt(getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS))
        return DownloadItem(
            id = long(DownloadManager.COLUMN_ID),
            title = getString(getColumnIndexOrThrow(DownloadManager.COLUMN_TITLE)) ?: "Download",
            status = status,
            downloadedBytes = long(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR),
            totalBytes = long(DownloadManager.COLUMN_TOTAL_SIZE_BYTES),
            localUri = getString(getColumnIndexOrThrow(DownloadManager.COLUMN_LOCAL_URI))
        )
    }

    private fun safeName(value: String) = value.replace(Regex("[^A-Za-z0-9._-]"), "_").take(90) + ".mp4"
}
