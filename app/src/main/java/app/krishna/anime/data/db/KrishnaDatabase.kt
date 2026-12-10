package app.krishna.anime.data.db

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "library_items", indices = [Index("updatedAt")])
data class LibraryItemEntity(
    @PrimaryKey val animeId: String,
    val title: String,
    val posterUrl: String,
    val isInWatchlist: Boolean = false,
    val lastEpisodeId: String? = null,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val completed: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "download_records", indices = [Index("animeId")])
data class DownloadRecordEntity(
    @PrimaryKey val downloadId: String,
    val animeId: String,
    val title: String,
    val mediaUri: String,
    val mimeType: String,
    val state: String = "QUEUED",
    val percentDownloaded: Float = 0f,
    val updatedAt: Long = System.currentTimeMillis()
)

@Dao
interface LibraryDao {
    @Query("SELECT * FROM library_items ORDER BY updatedAt DESC") fun observeLibrary(): Flow<List<LibraryItemEntity>>
    @Query("SELECT * FROM library_items WHERE isInWatchlist = 1 ORDER BY updatedAt DESC") fun observeWatchlist(): Flow<List<LibraryItemEntity>>
    @Query("SELECT * FROM library_items WHERE animeId = :id LIMIT 1") suspend fun get(id: String): LibraryItemEntity?
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun upsert(item: LibraryItemEntity)
    @Query("UPDATE library_items SET isInWatchlist = :saved, updatedAt = :now WHERE animeId = :id") suspend fun setWatchlist(id: String, saved: Boolean, now: Long = System.currentTimeMillis())
    @Query("UPDATE library_items SET lastEpisodeId = :episodeId, positionMs = :position, durationMs = :duration, completed = :completed, updatedAt = :now WHERE animeId = :id") suspend fun saveProgress(id: String, episodeId: String?, position: Long, duration: Long, completed: Boolean, now: Long = System.currentTimeMillis())
}

@Dao
interface DownloadRecordDao {
    @Query("SELECT * FROM download_records ORDER BY updatedAt DESC") fun observeAll(): Flow<List<DownloadRecordEntity>>
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun upsert(record: DownloadRecordEntity)
    @Query("DELETE FROM download_records WHERE downloadId = :id") suspend fun delete(id: String)
}

@Database(entities = [LibraryItemEntity::class, DownloadRecordEntity::class], version = 1, exportSchema = true)
abstract class KrishnaDatabase : RoomDatabase() {
    abstract fun libraryDao(): LibraryDao
    abstract fun downloadRecordDao(): DownloadRecordDao

    companion object {
        @Volatile private var INSTANCE: KrishnaDatabase? = null
        fun get(context: Context): KrishnaDatabase = INSTANCE ?: synchronized(this) {
            INSTANCE ?: Room.databaseBuilder(context.applicationContext, KrishnaDatabase::class.java, "krishna.db").build().also { INSTANCE = it }
        }
    }
}
