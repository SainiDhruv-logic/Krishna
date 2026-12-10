package app.krishna.anime.extensions

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.extensionStore by preferencesDataStore(name = "krishna_extensions")

/**
 * Persistent local extension registry. The actual .cs3 files live in filesDir/extensions;
 * this store remembers which verified packages were installed and the last repository URL.
 */
class ExtensionInstallStore(context: Context) {
    private val store = context.applicationContext.extensionStore
    private val installedKey = stringSetPreferencesKey("installed_extension_ids")
    private val repositoryKey = stringPreferencesKey("last_repository_url")

    val installedIds: Flow<Set<String>> = store.data.map { it[installedKey] ?: emptySet() }
    val lastRepositoryUrl: Flow<String> = store.data.map {
        it[repositoryKey] ?: "https://raw.githubusercontent.com/phisher98/cloudstream-extensions-phisher/refs/heads/builds/repo.json"
    }

    suspend fun markInstalled(internalName: String) {
        store.edit { prefs ->
            prefs[installedKey] = (prefs[installedKey] ?: emptySet()) + internalName
        }
    }

    suspend fun markRemoved(internalName: String) {
        store.edit { prefs ->
            prefs[installedKey] = (prefs[installedKey] ?: emptySet()) - internalName
        }
    }

    suspend fun saveRepository(url: String) {
        store.edit { it[repositoryKey] = url }
    }
}
