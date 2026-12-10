package app.krishna.anime.extensions

data class ExtensionManifest(
    val id: String,
    val name: String,
    val version: String,
    val apiVersion: String,
    val description: String
)

data class ProviderSearchResult(val id: String, val title: String, val url: String, val posterUrl: String?)
data class SubtitleTrack(val language: String, val url: String, val mimeType: String? = null)
data class StreamLink(
    val url: String,
    val quality: String?,
    val headers: Map<String, String> = emptyMap(),
    val subtitles: List<SubtitleTrack> = emptyList()
)
data class ProviderEpisode(val name: String, val url: String, val number: Int?)
data class ProviderDetails(val title: String, val description: String, val posterUrl: String?, val episodes: List<ProviderEpisode>)

/** KRISHNA's own provider contract; it is not a binary-compatible CloudStream MainAPI. */
interface KrishnaProvider {
    val manifest: ExtensionManifest
    suspend fun search(query: String): List<ProviderSearchResult>
    suspend fun loadDetails(url: String): ProviderDetails
    suspend fun loadStreams(episodeUrl: String): List<StreamLink>
}

enum class ExtensionState { AVAILABLE, VERIFIED_PACKAGE, UPDATE_AVAILABLE, INCOMPATIBLE, DISABLED, ERROR }

data class ExtensionEntry(
    val manifest: ExtensionManifest,
    val state: ExtensionState,
    val sourceRepository: String
)

/**
 * Current CloudStream .cs3 packages contain manifest.json + classes.dex.
 * Inspection and hash verification do not execute the plugin. A compatible,
 * audited Android class-loading bridge and matching CloudStream API classes
 * are still required for true legacy runtime compatibility.
 */
interface LegacyCloudStreamBridge {
    suspend fun inspectPackage(bytes: ByteArray): Result<ExtensionManifest>
    suspend fun installVerifiedPackage(bytes: ByteArray): Result<ExtensionEntry>
}
