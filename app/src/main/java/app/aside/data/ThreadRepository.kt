package app.aside.data

import kotlinx.coroutines.flow.Flow
import java.util.UUID

/** The only class that touches the DAO for threads and texts. The database is the only truth. */
class ThreadRepository(private val dao: AsideDao, private val clock: () -> Long) {

    /** Enough to put a deleted text back, even if its thread has gone since. */
    data class DeletedText(val text: TextEntity, val thread: ThreadEntity)

    fun active(): Flow<List<ThreadSummary>> = dao.observeActive()
    fun archived(): Flow<List<ThreadSummary>> = dao.observeArchived()
    fun thread(id: Long): Flow<ThreadSummary?> = dao.observeThread(id)
    fun texts(threadId: Long): Flow<List<TextEntity>> = dao.observeTexts(threadId)

    suspend fun find(id: Long): ThreadEntity? = dao.thread(id)
    suspend fun textCount(threadId: Long): Int = dao.textCount(threadId)

    suspend fun create(topic: String, draft: String = ""): Long {
        val now = clock()
        return dao.insertThread(
            ThreadEntity(
                uid = UUID.randomUUID().toString(),
                topic = oneLine(topic),
                color = ((dao.newestColor() ?: -1) + 1) % 8,
                draft = draft,
                createdAt = now,
                updatedAt = now,
                archivedAt = null,
            )
        )
    }

    /** Also brings an archived thread back to the main list. Returns null for a blank body. */
    suspend fun send(threadId: Long, body: String): Long? {
        val trimmed = body.trim()
        if (trimmed.isEmpty()) return null
        return dao.send(threadId, UUID.randomUUID().toString(), trimmed, clock())
    }

    suspend fun saveDraft(threadId: Long, draft: String) = dao.setDraft(threadId, draft)

    suspend fun appendDraft(threadId: Long, extra: String) {
        if (extra.isBlank()) return
        val current = dao.thread(threadId)?.draft.orEmpty()
        dao.setDraft(threadId, if (current.isBlank()) extra else "$current\n$extra")
    }

    suspend fun rename(threadId: Long, topic: String) = dao.setTopic(threadId, oneLine(topic))

    suspend fun archive(threadId: Long) = dao.setArchivedAt(threadId, clock())
    suspend fun setArchivedAt(threadId: Long, at: Long?) = dao.setArchivedAt(threadId, at)

    suspend fun editText(textId: Long, body: String) {
        val trimmed = body.trim()
        if (trimmed.isNotEmpty()) dao.editText(textId, trimmed, clock())
    }

    suspend fun deleteText(text: TextEntity): DeletedText? {
        val thread = dao.thread(text.threadId) ?: return null
        dao.deleteText(text)
        return DeletedText(text, thread)
    }

    suspend fun restoreText(deleted: DeletedText) = dao.restoreText(deleted.text, deleted.thread)

    suspend fun deleteThread(threadId: Long) = dao.deleteThread(threadId)
    suspend fun deleteThreadIfEmpty(threadId: Long) = dao.deleteThreadIfEmpty(threadId)

    suspend fun searchTopics(query: String): List<ThreadSummary> = dao.searchTopics(escapeLike(query), 5)
    suspend fun searchTexts(query: String): List<TextHit> = dao.searchTexts(escapeLike(query))

    private fun oneLine(topic: String) = topic.replace(LineBreaks, " ").trim()

    companion object {
        private val LineBreaks = Regex("\\s*[\\r\\n]+\\s*")

        fun escapeLike(query: String): String =
            query.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_")
    }
}
