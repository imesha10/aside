package app.aside.ui.common

import androidx.compose.runtime.Immutable
import app.aside.data.ThreadSummary
import app.aside.domain.avatarGlyph
import app.aside.domain.displayTopic
import app.aside.domain.flatten
import app.aside.domain.listTime
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.time.ZoneId

/** A finished thread row: screens only draw it. */
@Immutable
data class ThreadRowUi(
    val id: Long,
    val name: String,
    val glyph: String,
    val color: Int,
    val preview: String,
    val isDraft: Boolean,
    val time: String,
    val textCount: Int,
    val archivedAt: Long?,
)

const val NO_TEXTS = "No texts yet"

fun ThreadSummary.toRow(now: Long, zone: ZoneId, is24h: Boolean): ThreadRowUi {
    val name = displayTopic(thread.topic, firstText, thread.draft)
    val draft = flatten(thread.draft)
    return ThreadRowUi(
        id = thread.id,
        name = name,
        glyph = avatarGlyph(name),
        color = thread.color,
        preview = draft.ifEmpty { lastText?.let(::flatten) ?: NO_TEXTS },
        isDraft = draft.isNotEmpty(),
        time = listTime(thread.updatedAt, now, zone, is24h),
        textCount = textCount,
        archivedAt = thread.archivedAt,
    )
}

/** Emits now and every 30 seconds, so "2 min" does not go stale while a list is on screen. */
fun ticker(): Flow<Unit> = flow {
    while (true) {
        emit(Unit)
        delay(30_000)
    }
}
