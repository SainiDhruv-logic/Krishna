package app.krishna.anime.ui.screens
import androidx.compose.foundation.lazy.grid.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.first
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import coil.compose.AsyncImage
import app.krishna.anime.data.Anime
import app.krishna.anime.data.DemoCatalogue

private val Bg = Color(0xFF090D13)
private val Panel = Color(0xFF141B24)
private val Orange = Color(0xFFFF9F1C)
private val Muted = Color(0xFF9AA6B2)

@Composable private fun ScreenColumn(content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxSize().background(Bg).verticalScroll(rememberScrollState()).padding(bottom = 24.dp), content = content)
}

@Composable private fun Header(title: String, subtitle: String? = null) {
    Column(Modifier.padding(horizontal = 20.dp, vertical = 18.dp)) {
        Text(title, color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.ExtraBold)
        if (subtitle != null) Text(subtitle, color = Muted, fontSize = 13.sp)
    }
}

@Composable
fun HomeScreen(onSelect: (Anime) -> Unit, onBrowse: () -> Unit) {
    val hero = DemoCatalogue.anime[1]
    ScreenColumn {
        Row(Modifier.fillMaxWidth().padding(20.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("KRISHNA", color = Orange, fontSize = 22.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
            Icon(Icons.Default.Search, "Search", tint = Color.White, modifier = Modifier.clickable { onBrowse() })
        }
        Box(Modifier.fillMaxWidth().height(430.dp).padding(horizontal = 14.dp).clip(RoundedCornerShape(24.dp))) {
            AsyncImage(hero.backdrop, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, Bg.copy(alpha = .98f)))))
            Column(Modifier.align(Alignment.BottomStart).padding(22.dp)) {
                Text("FEATURED SERIES", color = Orange, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                Text(hero.title, color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.Black)
                Text("${hero.year}  •  ${hero.episodes} Episodes  •  ${hero.genre.joinToString()}", color = Color.LightGray, fontSize = 12.sp)
                Spacer(Modifier.height(10.dp))
                Text(hero.synopsis, color = Color.White.copy(alpha = .85f), maxLines = 3, fontSize = 13.sp)
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(onClick = { onSelect(hero) }, colors = ButtonDefaults.buttonColors(containerColor = Orange)) {
                        Icon(Icons.Default.PlayArrow, null); Text("  Watch now", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(onClick = { onSelect(hero) }) { Icon(Icons.Default.Info, null); Text("  Details") }
                }
            }
        }
        Spacer(Modifier.height(24.dp))
        AnimeShelf("Trending now", DemoCatalogue.anime, onSelect)
        AnimeShelf("Popular this season", DemoCatalogue.anime.reversed(), onSelect)
        TextButton(onClick = onBrowse, modifier = Modifier.align(Alignment.CenterHorizontally)) { Text("Explore all anime", color = Orange) }
    }
}

@Composable
private fun AnimeShelf(title: String, items: List<Anime>, onSelect: (Anime) -> Unit) {
    Column {
        Text(title, color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 20.dp, bottom = 12.dp, top = 8.dp))
        LazyRow(contentPadding = PaddingValues(horizontal = 18.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(items, key = { it.id }) { anime ->
                Column(Modifier.width(132.dp).clickable { onSelect(anime) }) {
                    AsyncImage(anime.poster, null, Modifier.fillMaxWidth().height(184.dp).clip(RoundedCornerShape(12.dp)), contentScale = ContentScale.Crop)
                    Spacer(Modifier.height(7.dp))
                    Text(anime.title, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, maxLines = 2)
                    Text("${anime.year}  •  ★ ${anime.rating}", color = Muted, fontSize = 10.sp)
                }
            }
        }
    }
}

@Composable
fun BrowseScreen(onSelect: (Anime) -> Unit) {
    var query by remember { mutableStateOf("") }
    var genre by remember { mutableStateOf("All") }
    val genres = listOf("All", "Action", "Fantasy", "Comedy", "Sports", "Drama")
    val filtered = DemoCatalogue.anime.filter {
        (genre == "All" || it.genre.contains(genre)) && it.title.contains(query, true)
    }
    ScreenColumn {
        Header("Discover", "Find your next favourite anime")
        OutlinedTextField(query, { query = it }, Modifier.fillMaxWidth().padding(horizontal = 18.dp),
            placeholder = { Text("Search anime...") }, leadingIcon = { Icon(Icons.Default.Search, null) }, singleLine = true)
        LazyRow(contentPadding = PaddingValues(18.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(genres) { g ->
                FilterChip(selected = genre == g, onClick = { genre = g }, label = { Text(g) })
            }
        }
        Text("${filtered.size} titles", color = Muted, modifier = Modifier.padding(horizontal = 20.dp))
        LazyVerticalGrid(
            columns = androidx.compose.foundation.lazy.grid.GridCells.Fixed(2),
            modifier = Modifier.height((filtered.size * 145 + 40).dp).padding(horizontal = 12.dp),
            contentPadding = PaddingValues(6.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(filtered, key = { it.id }) { anime ->
                Column(Modifier.clickable { onSelect(anime) }) {
                    AsyncImage(anime.poster, null, Modifier.fillMaxWidth().height(220.dp).clip(RoundedCornerShape(12.dp)), contentScale = ContentScale.Crop)
                    Text(anime.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.padding(top = 7.dp))
                    Text("${anime.year} • ★ ${anime.rating}", color = Muted, fontSize = 11.sp)
                }
            }
        }
    }
}

@Composable
fun DetailsScreen(anime: Anime, saved: Boolean, onBack: () -> Unit, onToggleSave: () -> Unit, onPlay: () -> Unit, onDownload: () -> Unit) {
    ScreenColumn {
        Box(Modifier.fillMaxWidth().height(330.dp)) {
            AsyncImage(anime.backdrop, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, Bg))))
            IconButton(onClick = onBack, modifier = Modifier.align(Alignment.TopStart).padding(12.dp)) {
                Icon(Icons.Default.ArrowBack, null, tint = Color.White)
            }
            Text(anime.title, color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Black, modifier = Modifier.align(Alignment.BottomStart).padding(20.dp))
        }
        Row(Modifier.padding(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = onPlay, colors = ButtonDefaults.buttonColors(containerColor = Orange)) { Icon(Icons.Default.PlayArrow, null); Text(" Play") }
            OutlinedButton(onClick = onToggleSave) {
                Icon(if (saved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder, null)
                Text(if (saved) " Saved" else " Add to list")
            }
        }
        Text("${anime.year}  •  ★ ${anime.rating}  •  ${anime.episodes} episodes", color = Muted, modifier = Modifier.padding(20.dp))
        Text(anime.synopsis, color = Color.White, modifier = Modifier.padding(horizontal = 20.dp))
        Header("Episodes")
        repeat(anime.episodes.coerceAtMost(8)) { index ->
            ListItem(
                headlineContent = { Text("Episode ${index + 1}", color = Color.White) },
                supportingContent = { Text("Episode ${index + 1} • ${anime.title}", color = Muted) },
                leadingContent = { Icon(Icons.Default.PlayCircle, null, tint = Orange) },
                colors = ListItemDefaults.colors(containerColor = Bg)
            )
        }
    }
}

@Composable
fun ListsScreen(items: List<Anime>, onSelect: (Anime) -> Unit) {
    ScreenColumn {
        Header("My Lists", "Your saved anime")
        if (items.isEmpty()) {
            Icon(Icons.Default.Bookmarks, null, tint = Muted, modifier = Modifier.align(Alignment.CenterHorizontally).size(56.dp))
            Text("Your list is empty", color = Color.White, modifier = Modifier.align(Alignment.CenterHorizontally).padding(12.dp))
            Text("Save anime from its details page to see it here.", color = Muted, modifier = Modifier.align(Alignment.CenterHorizontally))
        } else items.forEach { anime ->
            ListItem(
                modifier = Modifier.clickable { onSelect(anime) },
                headlineContent = { Text(anime.title, color = Color.White) },
                supportingContent = { Text("${anime.year} • ${anime.episodes} episodes", color = Muted) },
                leadingContent = { AsyncImage(anime.poster, null, Modifier.size(66.dp, 90.dp).clip(RoundedCornerShape(8.dp)), contentScale = ContentScale.Crop) },
                colors = ListItemDefaults.colors(containerColor = Bg)
            )
        }
    }
}


@Composable
fun DownloadsScreen(repository: app.krishna.anime.downloads.DownloadRepository) {
    var url by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("KRISHNA download") }
    var message by remember { mutableStateOf<String?>(null) }
    var refresh by remember { mutableIntStateOf(0) }
    val items = remember(refresh) { repository.list() }
    ScreenColumn {
        Header("Downloads", "Offline files managed by Android")
        OutlinedTextField(title, { title = it }, Modifier.fillMaxWidth().padding(horizontal = 18.dp), label = { Text("Title") }, singleLine = true)
        OutlinedTextField(url, { url = it }, Modifier.fillMaxWidth().padding(horizontal = 18.dp), label = { Text("Direct media URL") }, placeholder = { Text("https://...mp4") })
        Button(
            onClick = {
                runCatching { repository.enqueueDirectFile(url, title) }
                    .onSuccess { message = "Download queued (ID $it)"; refresh++ }
                    .onFailure { message = it.message ?: "Could not queue download" }
            },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp)
        ) { Icon(Icons.Default.Download, null); Text("  Download direct file") }
        message?.let { Text(it, color = Orange, modifier = Modifier.padding(18.dp)) }
        Header("Download queue")
        if (items.isEmpty()) Text("No downloads yet.", color = Muted, modifier = Modifier.padding(20.dp))
        items.forEach { item ->
            ListItem(
                headlineContent = { Text(item.title, color = Color.White) },
                supportingContent = {
                    val status = when (item.status) {
                        android.app.DownloadManager.STATUS_PENDING -> "Pending"
                        android.app.DownloadManager.STATUS_RUNNING -> "Downloading"
                        android.app.DownloadManager.STATUS_PAUSED -> "Paused"
                        android.app.DownloadManager.STATUS_SUCCESSFUL -> "Completed"
                        android.app.DownloadManager.STATUS_FAILED -> "Failed"
                        else -> "Unknown"
                    }
                    Text("$status • ${item.downloadedBytes} / ${item.totalBytes} bytes", color = Muted)
                },
                trailingContent = { IconButton(onClick = { repository.remove(item.id); refresh++ }) { Icon(Icons.Default.Delete, "Remove", tint = Muted) } },
                colors = ListItemDefaults.colors(containerColor = Bg)
            )
        }
        Text("This download queue supports direct HTTP(S) files. HLS/DASH offline downloads require a Media3 DownloadService integration and provider-resolved request headers.", color = Muted, fontSize = 11.sp, modifier = Modifier.padding(18.dp))
    }
}

@Composable
fun AccountScreen(onExtensions: () -> Unit) {
    ScreenColumn {
        Header("Account", "KRISHNA preferences")
        ListItem(headlineContent = { Text("Extensions", color = Color.White) }, supportingContent = { Text("Repositories, providers and updates", color = Muted) }, leadingContent = { Icon(Icons.Default.Extension, null, tint = Orange) }, modifier = Modifier.clickable { onExtensions() }, colors = ListItemDefaults.colors(containerColor = Bg))
        listOf("Appearance", "Playback settings", "Subtitle preferences", "Storage", "Privacy & permissions", "About KRISHNA").forEach {
            ListItem(headlineContent = { Text(it, color = Color.White) }, leadingContent = { Icon(Icons.Default.Settings, null, tint = Muted) }, colors = ListItemDefaults.colors(containerColor = Bg))
        }
    }
}


@Composable
fun ExtensionsScreen(onBack: () -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = rememberCoroutineScope()
    val installStore = remember { app.krishna.anime.extensions.ExtensionInstallStore(context) }
    val installedIds by installStore.installedIds.collectAsState(initial = emptySet())
    var repoUrl by remember { mutableStateOf("https://raw.githubusercontent.com/phisher98/cloudstream-extensions-phisher/refs/heads/builds/repo.json") }
    var searchQuery by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("Restoring your saved extension repository...") }
    var plugins by remember { mutableStateOf<List<app.krishna.anime.extensions.LegacyPluginInfo>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }
    val client = remember { app.krishna.anime.extensions.CloudStreamRepositoryClient() }

    LaunchedEffect(Unit) {
        val savedUrl = installStore.lastRepositoryUrl.first()
        repoUrl = savedUrl
        runCatching { client.fetchRepository(savedUrl) }
            .onSuccess { plugins = it; status = "Restored ${it.size} extensions from your saved repository." }
            .onFailure { status = "Could not refresh repository: ${it.message ?: "network error"}. Your installed packages remain saved." }
    }
    val visiblePlugins = remember(plugins, searchQuery) {
        plugins.filter {
            searchQuery.isBlank() ||
                it.name.contains(searchQuery, ignoreCase = true) ||
                it.internalName.contains(searchQuery, ignoreCase = true) ||
                it.description.contains(searchQuery, ignoreCase = true)
        }
    }

    ScreenColumn {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = Color.White) }
            Text("Extensions", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        }
        Text("CloudStream repository browser", color = Orange, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 20.dp))
        OutlinedTextField(
            repoUrl, { repoUrl = it }, Modifier.fillMaxWidth().padding(18.dp),
            label = { Text("Repository URL (repo.json)") }, placeholder = { Text("https://.../repo.json") }
        )
        Button(
            onClick = {
                loading = true
                scope.launch {
                    installStore.saveRepository(repoUrl)
                    runCatching { client.fetchRepository(repoUrl) }
                        .onSuccess { plugins = it; status = "Loaded ${it.size} extension entries." }
                        .onFailure { status = it.message ?: "Repository request failed." }
                    loading = false
                }
            },
            enabled = !loading && repoUrl.startsWith("https://"),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp)
        ) { Text(if (loading) "Loading repository..." else "Load repository") }
        Text(status, color = Muted, modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp))
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp),
            label = { Text("Search extensions") },
            leadingIcon = { Icon(Icons.Default.Search, null) },
            singleLine = true
        )
        Text("${visiblePlugins.size} matching extensions", color = Muted, modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp))
        visiblePlugins.forEach { plugin ->
            Card(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 5.dp), colors = CardDefaults.cardColors(containerColor = Panel)) {
                Column(Modifier.padding(14.dp)) {
                    Text(plugin.name, color = Color.White, fontWeight = FontWeight.Bold)
                    Text("${plugin.internalName} • v${plugin.version}", color = Orange, fontSize = 11.sp)
                    Text(plugin.description, color = Muted, fontSize = 12.sp)
                    val installed = plugin.internalName in installedIds &&
                        java.io.File(context.filesDir, "extensions/${plugin.internalName}.cs3").exists()
                    Text(
                        if (installed) "Installed locally • saved across app restarts • runtime integration pending"
                        else "Available in repository • not installed",
                        color = if (installed) Orange else Muted, fontSize = 10.sp
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = {
                            loading = true
                            scope.launch {
                                val destination = java.io.File(
                                    context.filesDir,
                                    "extensions/${plugin.internalName}.cs3"
                                )
                                runCatching {
                                    if (destination.exists() && plugin.internalName in installedIds) {
                                        destination
                                    } else {
                                        client.downloadAndInspect(plugin, destination).getOrThrow().also {
                                            installStore.markInstalled(plugin.internalName)
                                        }
                                    }
                                }
                                    .onSuccess {
                                        status = "${plugin.name} is installed locally. Download skipped when already present."
                                    }
                                    .onFailure {
                                        status = "Install failed: ${it.message ?: "unknown error"}"
                                    }
                                loading = false
                            }
                        },
                        enabled = !loading && plugin.url.startsWith("https://")
                    ) {
                        Text(if (plugin.internalName in installedIds) "Installed • verify/open" else "Download & install")
                    }
                }
            }
        }
        Text(
            "Package download verifies the repository-provided size/hash (when present) and checks for manifest.json + classes.dex. It does NOT execute the extension. Streaming requires a compatible CloudStream API/runtime and extractor bridge; package verification alone is not runtime compatibility.",
            color = Muted, fontSize = 11.sp, modifier = Modifier.padding(18.dp)
        )
    }
}
