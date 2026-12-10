package app.krishna.anime.ui.screens

import android.app.Activity
import android.content.pm.ActivityInfo
import android.net.Uri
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
    var isFullscreen by remember { mutableStateOf(false) }

    val exoPlayer = remember(context, stream?.headers) {
        val httpFactory = DefaultHttpDataSource.Factory()
            .setAllowCrossProtocolRedirects(true)
            .setDefaultRequestProperties(stream?.headers.orEmpty())
        val mediaSourceFactory = DefaultMediaSourceFactory(context)
            .setDataSourceFactory(httpFactory)
        ExoPlayer.Builder(context).setMediaSourceFactory(mediaSourceFactory).build()
    }

    LaunchedEffect(stream, exoPlayer) {
        stream?.let { selected ->
            val subtitles = selected.subtitles.map { subtitle ->
                MediaItem.SubtitleConfiguration.Builder(Uri.parse(subtitle.url))
                    .setLabel(subtitle.language)
                    .setLanguage(subtitle.language)
                    .apply { subtitle.mimeType?.let(::setMimeType) }
                    .build()
            }
            val mediaItem = MediaItem.Builder().setUri(selected.url).apply {
                if (subtitles.isNotEmpty()) setSubtitleConfigurations(subtitles)
            }.build()
            exoPlayer.setMediaItem(mediaItem)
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

        Box(
            Modifier
                .fillMaxWidth()
                .then(if (isFullscreen) Modifier.weight(1f) else Modifier.weight(1f)),
            contentAlignment = Alignment.Center
        ) {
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
                    "Tap the subtitle icon above to choose an available subtitle track or turn subtitles off.",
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
                            exoPlayer.setMediaItem(MediaItem.fromUri(url))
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
                    "Direct MP4 and supported HLS/DASH URLs. Subtitle selection appears when the stream provides subtitle tracks.",
                    color = Color(0xFF9AA6B2), style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}
