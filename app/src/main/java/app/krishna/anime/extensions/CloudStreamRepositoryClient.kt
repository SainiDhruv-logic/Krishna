package app.krishna.anime.extensions

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.security.MessageDigest
import java.util.concurrent.TimeUnit
import java.util.zip.ZipFile

data class LegacyPluginInfo(
    val name: String,
    val internalName: String,
    val version: Int,
    val description: String,
    val authors: String,
    val url: String,
    val fileHash: String?,
    val fileSize: Long?
)

class CloudStreamRepositoryClient {
    private val client = OkHttpClient.Builder()
        .callTimeout(35, TimeUnit.SECONDS)
        .build()

    suspend fun fetchRepository(repoUrl: String): List<LegacyPluginInfo> = withContext(Dispatchers.IO) {
        require(repoUrl.startsWith("https://")) { "Repository URL must use HTTPS." }
        val repo = JSONObject(getText(repoUrl))
        val base = repoUrl.substringBeforeLast('/') + "/"
        val pluginLists = repo.optJSONArray("pluginLists") ?: JSONArray()
        val all = mutableListOf<LegacyPluginInfo>()
        for (i in 0 until pluginLists.length()) {
            val listUrl = resolve(base, pluginLists.optString(i))
            val index = JSONArray(getText(listUrl))
            for (j in 0 until index.length()) {
                val p = index.optJSONObject(j) ?: continue
                val download = resolve(base, p.optString("url"))
                all += LegacyPluginInfo(
                    name = p.optString("name"),
                    internalName = p.optString("internalName"),
                    version = p.optInt("version"),
                    description = p.optString("description"),
                    authors = p.optString("authors"),
                    url = download,
                    fileHash = p.optString("fileHash").takeIf { it.isNotBlank() },
                    fileSize = p.optLong("fileSize").takeIf { it > 0 }
                )
            }
        }
        all
    }

    suspend fun downloadAndInspect(plugin: LegacyPluginInfo, destination: File): Result<File> =
        withContext(Dispatchers.IO) {
            runCatching {
                require(plugin.url.startsWith("https://")) { "Plugin download must use HTTPS." }
                val request = Request.Builder().url(plugin.url).build()
                val response = client.newCall(request).execute()
                response.use {
                    check(it.isSuccessful) { "Download failed: HTTP ${it.code}" }
                    val bytes = it.body?.bytes() ?: error("Empty plugin package")
                    plugin.fileSize?.let { expected -> check(bytes.size.toLong() == expected) { "Package size mismatch" } }
                    plugin.fileHash?.let { expected ->
                        val actual = sha256(bytes)
                        check(normalizeHash(expected) == actual) { "SHA-256 mismatch" }
                    }
                    val parent = destination.parentFile
                        ?: error("Invalid extension destination directory")
                    check(parent.exists() || parent.mkdirs()) {
                        "Could not create extensions directory: ${parent.absolutePath}"
                    }
                    val safeName = destination.name.replace(Regex("[^A-Za-z0-9._-]"), "_")
                    val safeDestination = File(parent, safeName)
                    val temp = File(parent, "$safeName.part")
                    try {
                        temp.writeBytes(bytes)
                        ZipFile(temp).use { zip ->
                            check(zip.getEntry("manifest.json") != null) { "Missing manifest.json" }
                            check(zip.getEntry("classes.dex") != null) { "Missing classes.dex" }
                        }
                        if (safeDestination.exists()) {
                            check(safeDestination.delete()) { "Could not replace existing package" }
                        }
                        check(temp.renameTo(safeDestination)) { "Could not commit verified package" }
                        safeDestination
                    } finally {
                        if (temp.exists()) temp.delete()
                    }
                }
            }
        }

    private fun getText(url: String): String {
        val response = client.newCall(Request.Builder().url(url).build()).execute()
        response.use {
            check(it.isSuccessful) { "HTTP ${it.code} for $url" }
            return it.body?.string() ?: error("Empty response")
        }
    }

    private fun resolve(base: String, path: String): String =
        if (path.startsWith("https://")) path else base + path.removePrefix("/")

    private fun sha256(bytes: ByteArray) =
        MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }

    private fun normalizeHash(value: String) = value.removePrefix("sha256-").lowercase()
}
