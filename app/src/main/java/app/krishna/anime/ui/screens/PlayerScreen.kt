package app.krishna.anime.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import android.net.Uri
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import app.krishna.anime.extensions.StreamLink
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView

@Composable
fun PlayerScreen(onBack: () -> Unit, stream: StreamLink? = null) {
    val context = LocalContext.current
    var url by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    val exoPlayer = remember(context, stream?.headers) {
        val httpFactory = DefaultHttpDataSource.Factory()
            .setAllowCrossProtocolRedirects(true)
            .setDefaultRequestProperties(stream?.headers.orEmpty())
        val mediaSourceFactory = DefaultMediaSourceFactory(context)
            .setDataSourceFactory(httpFactory)
        ExoPlayer.Builder(context)
            .setMediaSourceFactory(mediaSourceFactory)
            .build()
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
            val mediaItem = MediaItem.Builder()
                .setUri(selected.url)
                .apply {
                    if (subtitles.isNotEmpty()) setSubtitleConfigurations(subtitles)
                }
                .build()
            exoPlayer.setMediaItem(mediaItem)
            exoPlayer.prepare()
            exoPlayer.playWhenReady = true
        }
    }

    DisposableEffect(exoPlayer) {
        onDispose { exoPlayer.release() }
    }

    Column(Modifier.fillMaxSize().background(Color.Black)) {
        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = Color.White) }
            Text("KRISHNA PLAYER", color = Color.White)
        }
        AndroidView(
            modifier = Modifier.fillMaxWidth().weight(1f),
            factory = { ctx ->
                PlayerView(ctx).apply {
                    useController = true
                    resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                    player = exoPlayer
                }
            },
            update = { view -> if (view.player !== exoPlayer) view.player = exoPlayer }
        )
        Column(Modifier.fillMaxWidth().background(Color(0xFF101720)).padding(16.dp)) {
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
                "Direct MP4 and supported HLS/DASH URLs. Resolved stream headers and subtitle tracks are accepted from KRISHNA providers.",
                color = Color(0xFF9AA6B2), style = MaterialTheme.typography.bodySmall
            )
        }
    }
}
