

    val subtitleFilePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { selectedUri ->
        if (selectedUri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    selectedUri,
                    android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            val mime = context.contentResolver.getType(selectedUri)
                ?: when (selectedUri.lastPathSegment.orEmpty().lowercase()) {
                    else -> if (selectedUri.lastPathSegment.orEmpty().lowercase().endsWith(".srt"))
                        "application/x-subrip" else "text/vtt"
                }
            if (mime !in listOf("application/x-subrip", "application/vnd.ms-srt", "text/vtt")) {
                subtitleError = "Choose an SRT or VTT subtitle file."
            } else if (currentMediaUrl.isBlank()) {
                subtitleError = "Play a video before adding an external subtitle."
            } else {
                val normalizedMime = if (mime == "text/vtt") "text/vtt" else "application/x-subrip"
                externalSubtitles.add(
                    MediaItem.SubtitleConfiguration.Builder(selectedUri)
                        .setMimeType(normalizedMime)
                        .setLanguage(subtitleLanguage.ifBlank { "und" })
                        .setLabel(subtitleLanguage.ifBlank { "Subtitle file" })
                        .build()
                )
                reloadWithSubtitles()
                subtitleError = null
            }
        }
    }package app.krishna.anime.ui.screens

import android.app.Activity
import android.content.pm.ActivityInfo
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Subtitles
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import androidx.media3.ui.TrackSelectionDialogBuilder
import app.krishna.anime.extensions.StreamLink

@Composable
fun PlayerScreen(onBack: () -> Unit, stream: StreamLink? = null) {
    val context = LocalContext.current
    val activity = context as? Activity
    var url by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var subtitleUrl by remember { mutableStateOf("") }
    var subtitleLanguage by remember { mutableStateOf("English") }
    var subtitleError by remember { mutableStateOf<String?>(null) }
    var currentMediaUrl by remember(stream) { mutableStateOf(stream?.url.orEmpty()) }
    var isFullscreen by remember { mutableStateOf(false) }
    val externalSubtitles = remember { mutableStateListOf<MediaItem.SubtitleConfiguration>() }
    val exoPlayer = remember(context, stream?.headers) {
        val httpFactory = DefaultHttpDataSource.Factory()
            .setAllowCrossProtocolRedirects(true)
            .setDefaultRequestProperties(stream?.headers.orEmpty())
        val mediaSourceFactory = DefaultMediaSourceFactory(context)
            .setDataSourceFactory(httpFactory)
        ExoPlayer.Builder(context).setMediaSourceFactory(mediaSourceFactory).build()
    }

    fun createMediaItem(mediaUrl: String): MediaItem {
        val providerSubtitles = stream?.subtitles.orEmpty().map { subtitle ->
            MediaItem.SubtitleConfiguration.Builder(Uri.parse(subtitle.url))
                .setLabel(subtitle.language)
                .setLanguage(subtitle.language)
                .apply { subtitle.mimeType?.let(::setMimeType) }
                .build()
        }
        return MediaItem.Builder().setUri(mediaUrl).apply {
            val allSubtitles = providerSubtitles + externalSubtitles
            if (allSubtitles.isNotEmpty()) setSubtitleConfigurations(allSubtitles)
        }.build()
    }

    fun reloadWithSubtitles() {
        if (currentMediaUrl.isBlank()) return
        val position = exoPlayer.currentPosition
        val wasPlaying = exoPlayer.isPlaying
        exoPlayer.setMediaItem(createMediaItem(currentMediaUrl), position)
        exoPlayer.prepare()
        exoPlayer.playWhenReady = wasPlaying
    }

    LaunchedEffect(stream, exoPlayer) {
        stream?.let { selected ->
            currentMediaUrl = selected.url
            exoPlayer.setMediaItem(createMediaItem(selected.url))
            exoPlayer.prepare()
            exoPlayer.playWhenReady = true
        }
    }

    fun setFullscreen(enabled: Boolean) {
        isFullscreen = enabled
        activity?.requestedOrientation = if (enabled) {
            ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        } else {
            ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
        val window = activity?.window ?: return
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        if (enabled) {
            WindowCompat.setDecorFitsSystemWindows(window, false)
            controller.hide(WindowInsetsCompat.Type.systemBars())
            controller.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        } else {
            controller.show(WindowInsetsCompat.Type.systemBars())
            WindowCompat.setDecorFitsSystemWindows(window, true)
        }
    }

    DisposableEffect(exoPlayer) {
        onDispose {
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            activity?.window?.let { window ->
                WindowInsetsControllerCompat(window, window.decorView)
                    .show(WindowInsetsCompat.Type.systemBars())
                WindowCompat.setDecorFitsSystemWindows(window, true)
            }
            exoPlayer.release()
        }
    }

    Column(Modifier.fillMaxSize().background(Color.Black)) {
        if (!isFullscreen) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, null, tint = Color.White)
                }
                Text("KRISHNA PLAYER", color = Color.White, modifier = Modifier.weight(1f))
                IconButton(onClick = {
                    TrackSelectionDialogBuilder(context, "Subtitles", exoPlayer, C.TRACK_TYPE_TEXT)
                        .build().show()
                }) {
                    Icon(Icons.Default.Subtitles, contentDescription = "Subtitles", tint = Color.White)
                }
                IconButton(onClick = { setFullscreen(true) }) {
                    Icon(Icons.Default.Fullscreen, contentDescription = "Fullscreen", tint = Color.White)
                }
            }
        }

        Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    PlayerView(ctx).apply {
                        useController = true
                        resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                        player = exoPlayer
                    }
                },
                update = { view -> if (view.player !== exoPlayer) view.player = exoPlayer }
            )
            if (isFullscreen) {
                Row(
                    Modifier.align(Alignment.TopEnd).padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = {
                        TrackSelectionDialogBuilder(context, "Subtitles", exoPlayer, C.TRACK_TYPE_TEXT)
                            .build().show()
                    }) {
                        Icon(Icons.Default.Subtitles, contentDescription = "Subtitles", tint = Color.White)
                    }
                    IconButton(onClick = { setFullscreen(false) }) {
                        Icon(Icons.Default.FullscreenExit, contentDescription = "Exit fullscreen", tint = Color.White)
                    }
                }
            }
        }

        if (!isFullscreen) {
            Column(Modifier.fillMaxWidth().background(Color(0xFF101720)).padding(16.dp)) {
                Text("Subtitles", color = Color.White, style = MaterialTheme.typography.titleSmall)
                Text(
                    "Choose an embedded/provider track, or add an external .srt/.vtt subtitle URL.",
                    color = Color(0xFF9AA6B2), style = MaterialTheme.typography.bodySmall
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = subtitleUrl,
                    onValueChange = { subtitleUrl = it; subtitleError = null },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Subtitle URL (.srt or .vtt)") },
                    placeholder = { Text("https://example.com/subtitle.vtt") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                    singleLine = true
                )
                OutlinedTextField(
                    value = subtitleLanguage,
                    onValueChange = { subtitleLanguage = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Subtitle language / label") },
                    singleLine = true
                )
                subtitleError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                OutlinedButton(
                    onClick = { subtitleFilePicker.launch(arrayOf("application/x-subrip", "text/vtt", "application/octet-stream")) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Subtitles, null)
                    Text("  Choose subtitle file from device")
                }
                Button(
                    onClick = {
                        val cleanUrl = subtitleUrl.trim()
                        if (!cleanUrl.startsWith("https://") && !cleanUrl.startsWith("http://")) {
                            subtitleError = "Enter a valid HTTP(S) subtitle URL."
                        } else if (currentMediaUrl.isBlank()) {
                            subtitleError = "Play a video before adding an external subtitle."
                        } else {
                            val path = Uri.parse(cleanUrl).lastPathSegment.orEmpty().lowercase()
                            val mimeType = when {
                                path.endsWith(".srt") -> "application/x-subrip"
                                path.endsWith(".vtt") -> "text/vtt"
                                else -> null
                            }
                            if (mimeType == null) {
                                subtitleError = "Subtitle URL must end in .srt or .vtt."
                            } else {
                                externalSubtitles.add(
                                    MediaItem.SubtitleConfiguration.Builder(Uri.parse(cleanUrl))
                                        .setMimeType(mimeType)
                                        .setLanguage(subtitleLanguage.ifBlank { "und" })
                                        .setLabel(subtitleLanguage.ifBlank { "Subtitle" })
                                        .build()
                                )
                                reloadWithSubtitles()
                                subtitleUrl = ""
                                subtitleError = null
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Subtitles, null)
                    Text("  Add external subtitle")
                }
                Text(
                    "After adding, tap the subtitle icon to select its language or turn subtitles off.",
                    color = Color(0xFF9AA6B2), style = MaterialTheme.typography.bodySmall
                )
                Spacer(Modifier.height(12.dp))
                Text("Stream URL", color = Color.White)
                OutlinedTextField(
                    value = url, onValueChange = { url = it; error = null },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("https://example.com/video.m3u8 or .mp4") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                    singleLine = true
                )
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                Button(
                    onClick = {
                        if (!url.startsWith("https://") && !url.startsWith("http://")) {
                            error = "Enter a valid HTTP(S) media URL."
                        } else {
                            currentMediaUrl = url.trim()
                            externalSubtitles.clear()
                            exoPlayer.setMediaItem(createMediaItem(currentMediaUrl))
                            exoPlayer.prepare()
                            exoPlayer.playWhenReady = true
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.PlayArrow, null)
                    Text("  Play stream")
                }
                Text(
                    "Direct MP4 and supported HLS/DASH URLs. Subtitle selection appears when tracks are available.",
                    color = Color(0xFF9AA6B2), style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}
