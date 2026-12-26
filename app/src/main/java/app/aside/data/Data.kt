package app.aside.data

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "threads", indices = [Index("uid", unique = true)])
data class ThreadEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val uid: String,            // UUID string, never changes, used to match backups
    val topic: String,          // may be blank
    val color: Int,             // 0..7, index into the avatar color table
    val draft: String,          // unsent composer text, "" when none
    val createdAt: Long,
    val updatedAt: Long,        // time of the newest text, or createdAt when there are none
    val archivedAt: Long?,      // null: in the main list
)

@Entity(
    tableName = "texts",
    foreignKeys = [ForeignKey(
        entity = ThreadEntity::class, parentColumns = ["id"], childColumns = ["threadId"],
        onDelete = ForeignKey.CASCADE,
    )],
    indices = [Index("uid", unique = true), Index("threadId", "createdAt")],
)
data class TextEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val uid: String,
    val threadId: Long,
    val body: String,
    val createdAt: Long,
    val editedAt: Long?,
)

data class ThreadSummary(
    @Embedded val thread: ThreadEntity,
    val firstText: String?,
    val lastText: String?,
    val textCount: Int,
)

data class TextHit(val textId: Long, val threadId: Long, val body: String, val createdAt: Long)

private const val SUMMARY = """
    SELECT t.*,
      (SELECT body FROM texts WHERE threadId = t.id ORDER BY createdAt ASC,  id ASC  LIMIT 1) AS firstText,
      (SELECT body FROM texts WHERE threadId = t.id ORDER BY createdAt DESC, id DESC LIMIT 1) AS lastText,
      (SELECT COUNT(*) FROM texts WHERE threadId = t.id) AS textCount
    FROM threads t"""

@Dao
interface AsideDao {
    @Query("$SUMMARY WHERE t.archivedAt IS NULL ORDER BY t.updatedAt DESC, t.id DESC")
    fun observeActive(): Flow<List<ThreadSummary>>

    @Query("$SUMMARY WHERE t.archivedAt IS NOT NULL ORDER BY t.archivedAt DESC, t.id DESC")
    fun observeArchived(): Flow<List<ThreadSummary>>

    @Query("$SUMMARY WHERE t.id = :id")
    fun observeThread(id: Long): Flow<ThreadSummary?>

    @Query("SELECT * FROM texts WHERE threadId = :threadId ORDER BY createdAt ASC, id ASC")
    fun observeTexts(threadId: Long): Flow<List<TextEntity>>

    // For both searches: escape \ % _ in the query with a backslash first.
    @Query("$SUMMARY WHERE t.topic LIKE '%' || :q || '%' ESCAPE '\\' ORDER BY t.updatedAt DESC LIMIT :limit")
    suspend fun searchTopics(q: String, limit: Int): List<ThreadSummary>

    @Query("SELECT id AS textId, threadId, body, createdAt FROM texts WHERE body LIKE '%' || :q || '%' ESCAPE '\\' ORDER BY createdAt DESC LIMIT 200")
    suspend fun searchTexts(q: String): List<TextHit>

    @Insert suspend fun insertThread(thread: ThreadEntity): Long
    @Insert(onConflict = OnConflictStrategy.IGNORE) suspend fun insertText(text: TextEntity): Long

    @Query("SELECT * FROM threads") suspend fun allThreads(): List<ThreadEntity>
    @Query("SELECT * FROM texts WHERE threadId = :threadId ORDER BY createdAt ASC, id ASC") suspend fun textsOf(threadId: Long): List<TextEntity>
    @Query("SELECT id FROM threads WHERE uid = :uid") suspend fun threadIdByUid(uid: String): Long?
    @Query("SELECT color FROM threads ORDER BY id DESC LIMIT 1") suspend fun newestColor(): Int?
    @Query("SELECT MAX(createdAt) FROM texts WHERE threadId = :threadId") suspend fun newestTextAt(threadId: Long): Long?

    @Query("UPDATE threads SET topic = :topic WHERE id = :id") suspend fun setTopic(id: Long, topic: String)
    @Query("UPDATE threads SET draft = :draft WHERE id = :id") suspend fun setDraft(id: Long, draft: String)
    @Query("UPDATE threads SET archivedAt = :at WHERE id = :id") suspend fun setArchivedAt(id: Long, at: Long?)
    @Query("UPDATE texts SET body = :body, editedAt = :at WHERE id = :id") suspend fun editText(id: Long, body: String, at: Long)
    @Query("UPDATE threads SET updatedAt = :at, archivedAt = NULL, draft = '' WHERE id = :id") suspend fun markSent(id: Long, at: Long)
    @Query("UPDATE threads SET updatedAt = COALESCE((SELECT MAX(createdAt) FROM texts WHERE threadId = :id), createdAt) WHERE id = :id") suspend fun refreshUpdatedAt(id: Long)
    @Query("DELETE FROM threads WHERE id = :id") suspend fun deleteThread(id: Long)
    @Query("DELETE FROM texts WHERE id = :id") suspend fun deleteTextRow(id: Long)
    @Query("DELETE FROM threads WHERE id = :id AND TRIM(topic) = '' AND TRIM(draft) = '' AND NOT EXISTS (SELECT 1 FROM texts WHERE threadId = :id)") suspend fun deleteThreadIfEmpty(id: Long)
    @Query("SELECT * FROM threads WHERE id = :id") suspend fun thread(id: Long): ThreadEntity?
    @Query("SELECT COUNT(*) FROM texts WHERE threadId = :threadId") suspend fun textCount(threadId: Long): Int

    /** Order is always the order of sending, even if the phone's clock jumps backwards. */
    @Transaction
    suspend fun send(threadId: Long, uid: String, body: String, now: Long): Long {
        val at = maxOf(now, (newestTextAt(threadId) ?: 0L) + 1)
        val id = insertText(TextEntity(uid = uid, threadId = threadId, body = body, createdAt = at, editedAt = null))
        markSent(threadId, at)
        return id
    }

    @Transaction
    suspend fun deleteText(text: TextEntity) {
        deleteTextRow(text.id)
        refreshUpdatedAt(text.threadId)
    }

    /** Undo for deleteText: the same row, same id, same time. [parent] covers a thread that vanished meanwhile. */
    @Transaction
    suspend fun restoreText(text: TextEntity, parent: ThreadEntity) {
        if (thread(parent.id) == null) insertThread(parent)
        insertText(text)
        refreshUpdatedAt(text.threadId)
    }
}

@Database(entities = [ThreadEntity::class, TextEntity::class], version = 1, exportSchema = true)
abstract class AsideDatabase : RoomDatabase() {
    abstract fun dao(): AsideDao
}
