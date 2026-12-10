package app.krishna.anime.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.krishnaStore by preferencesDataStore(name = "krishna_library")

class LibraryStore(private val context: Context) {
    private val savedKey = stringSetPreferencesKey("saved_anime_ids")
    private val progressPrefix = "progress_"

    val savedIds: Flow<Set<String>> =
        context.krishnaStore.data.map { it[savedKey] ?: emptySet() }

    suspend fun toggleSaved(id: String) {
        context.krishnaStore.edit { prefs ->
            val current = prefs[savedKey] ?: emptySet()
            prefs[savedKey] = if (id in current) current - id else current + id
        }
    }

    suspend fun setProgress(id: String, positionMs: Long) {
        context.krishnaStore.edit { it[longPreferencesKey(progressPrefix + id)] = positionMs }
    }

    fun progress(id: String): Flow<Long> =
        context.krishnaStore.data.map { it[longPreferencesKey(progressPrefix + id)] ?: 0L }
}
