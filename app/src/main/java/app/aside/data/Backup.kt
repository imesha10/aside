package app.aside.data

import androidx.room.withTransaction
import kotlinx.serialization.SerializationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class BackupFile(val app: String, val format: Int, val exportedAt: Long, val threads: List<BackupThread>)

@Serializable
data class BackupThread(
    val uid: String,
    val topic: String,
    val color: Int,
    val draft: String = "",
    val createdAt: Long,
    val updatedAt: Long,
    val archivedAt: Long? = null,
    val texts: List<BackupText>,
)

@Serializable
data class BackupText(val uid: String, val body: String, val createdAt: Long, val editedAt: Long? = null)

sealed interface RestoreResult {
    data class Added(val threads: Int, val texts: Int) : RestoreResult
    data object NotABackup : RestoreResult
}

class Backup(private val database: AsideDatabase, private val clock: () -> Long) {
    private val dao = database.dao()
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        prettyPrint = true
    }

    suspend fun export(): String {
        val file = database.withTransaction {
            BackupFile(
                app = APP,
                format = FORMAT,
                exportedAt = clock(),
                threads = dao.allThreads().map { t ->
                    BackupThread(
                        uid = t.uid,
                        topic = t.topic,
                        color = t.color,
                        draft = t.draft,
                        createdAt = t.createdAt,
                        updatedAt = t.updatedAt,
                        archivedAt = t.archivedAt,
                        texts = dao.textsOf(t.id).map { BackupText(it.uid, it.body, it.createdAt, it.editedAt) },
                    )
                },
            )
        }
        return json.encodeToString(BackupFile.serializer(), file)
    }

    /** Adds what is missing. Never deletes or overwrites anything. */
    suspend fun restore(content: String): RestoreResult {
        val file = try {
            json.decodeFromString(BackupFile.serializer(), content)
        } catch (_: SerializationException) {
            return RestoreResult.NotABackup
        } catch (_: IllegalArgumentException) {
            return RestoreResult.NotABackup
        }
        if (file.app != APP || file.format > FORMAT) return RestoreResult.NotABackup

        var threads = 0
        var texts = 0
        database.withTransaction {
            for (t in file.threads) {
                val existing = dao.threadIdByUid(t.uid)
                val id = existing ?: dao.insertThread(
                    ThreadEntity(
                        uid = t.uid,
                        topic = t.topic,
                        color = t.color.mod(8),
                        draft = t.draft,
                        createdAt = t.createdAt,
                        updatedAt = t.updatedAt,
                        archivedAt = t.archivedAt,
                    )
                ).also { threads++ }
                for (x in t.texts) {
                    val row = dao.insertText(
                        TextEntity(uid = x.uid, threadId = id, body = x.body, createdAt = x.createdAt, editedAt = x.editedAt)
                    )
                    if (row != -1L) texts++
                }
                dao.refreshUpdatedAt(id)
            }
        }
        return RestoreResult.Added(threads, texts)
    }

    private companion object {
        const val APP = "aside"
        const val FORMAT = 1
    }
}
