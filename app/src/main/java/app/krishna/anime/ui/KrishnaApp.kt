package app.krishna.anime.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import app.krishna.anime.data.Anime
import app.krishna.anime.data.DemoCatalogue
import app.krishna.anime.data.LibraryStore
import app.krishna.anime.downloads.DownloadRepository
import app.krishna.anime.ui.screens.*
import kotlinx.coroutines.launch

private enum class Tab(val label: String) { Home("Home"), Browse("Browse"), Lists("My Lists"), Downloads("Downloads"), Account("Account") }

@Composable
fun KrishnaApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val library = remember { LibraryStore(context.applicationContext) }
    val savedIds by library.savedIds.collectAsState(initial = emptySet())
    val downloadRepository = remember { DownloadRepository(context.applicationContext) }

    var tab by remember { mutableStateOf(Tab.Home) }
    var selectedAnime by remember { mutableStateOf<Anime?>(null) }
    var showExtensions by remember { mutableStateOf(false) }
    var playing by remember { mutableStateOf(false) }

    MaterialTheme {
        Scaffold(
            containerColor = Color(0xFF090D13),
            bottomBar = {
                if (selectedAnime == null && !playing && !showExtensions) {
                    NavigationBar(containerColor = Color(0xFF101720), tonalElevation = 0.dp) {
                        Tab.entries.forEach { item ->
                            val icon = when (item) {
                                Tab.Home -> Icons.Default.Home
                                Tab.Browse -> Icons.Default.Explore
                                Tab.Lists -> Icons.Default.Bookmarks
                                Tab.Downloads -> Icons.Default.Download
                                Tab.Account -> Icons.Default.Person
                            }
                            NavigationBarItem(
                                selected = tab == item, onClick = { tab = item },
                                icon = { Icon(icon, item.label) }, label = { Text(item.label) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Color(0xFFFF9F1C),
                                    selectedTextColor = Color(0xFFFF9F1C),
                                    indicatorColor = Color(0xFF342718),
                                    unselectedIconColor = Color(0xFF8793A2),
                                    unselectedTextColor = Color(0xFF8793A2)
                                )
                            )
                        }
                    }
                }
            }
        ) { padding ->
            Box(Modifier.fillMaxSize().padding(if (selectedAnime == null && !playing && !showExtensions) padding else PaddingValues(0.dp))) {
                when {
                    playing -> PlayerScreen(onBack = { playing = false })
                    showExtensions -> ExtensionsScreen(onBack = { showExtensions = false })
                    selectedAnime != null -> {
                        val anime = selectedAnime!!
                        DetailsScreen(
                            anime = anime, saved = anime.id in savedIds,
                            onBack = { selectedAnime = null },
                            onToggleSave = { scope.launch { library.toggleSaved(anime.id) } },
                            onPlay = { playing = true },
                            onDownload = {
                                // Download action is only enabled once a provider supplies a direct file URL.
                            }
                        )
                    }
                    else -> when (tab) {
                        Tab.Home -> HomeScreen(onSelect = { selectedAnime = it }, onBrowse = { tab = Tab.Browse })
                        Tab.Browse -> BrowseScreen(onSelect = { selectedAnime = it })
                        Tab.Lists -> ListsScreen(items = DemoCatalogue.anime.filter { it.id in savedIds }, onSelect = { selectedAnime = it })
                        Tab.Downloads -> DownloadsScreen(repository = downloadRepository)
                        Tab.Account -> AccountScreen(onExtensions = { showExtensions = true })
                    }
                }
            }
        }
    }
}
