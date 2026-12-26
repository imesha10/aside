package app.aside.domain

/** A one-line preview around a search match. [start] and [end] mark the match inside [text]. */
data class MatchPreview(val text: String, val start: Int, val end: Int)

fun matchPreview(body: String, query: String): MatchPreview {
    val line = flatten(body)
    val q = flatten(query)
    val at = if (q.isEmpty()) -1 else line.indexOf(q, ignoreCase = true)
    if (at < 0) return MatchPreview(line, 0, 0)
    if (at <= 30) return MatchPreview(line, at, at + q.length)
    val from = at - 20
    return MatchPreview("…" + line.substring(from), at - from + 1, at - from + 1 + q.length)
}

private val Breaks = Regex("\\s*[\\r\\n]+\\s*")

/** Line breaks become spaces, for one-line previews. */
fun flatten(body: String): String = body.replace(Breaks, " ").trim()

const val SHARE_LIMIT = 100_000

/** Plain text for the share sheet. Very long threads keep the newest part: Android crashes on huge shares. */
fun shareText(topic: String, rows: List<TimelineRow>): String {
    val body = buildString {
        rows.forEachIndexed { i, row ->
            if (row.stamp != null) {
                if (i > 0) append('\n')
                append(row.stamp).append('\n')
            }
            append(row.body).append('\n')
        }
    }.trimEnd()
    if (topic.length + 2 + body.length <= SHARE_LIMIT) return "$topic\n\n$body"
    return "$topic\n(earlier texts left out)\n\n" + body.takeLast(SHARE_LIMIT)
}

private val Link = Regex(
    """\b(?:https?://[^\s<>"]+|www\.[^\s<>"]+|[a-z0-9-]+(?:\.[a-z0-9-]+)*\.(?:com|org|net|io|dev|app|co|ai|edu|gov)(?:/[^\s<>"]*)?)(?=$|[\s,.;:!?)<>"'])""",
    RegexOption.IGNORE_CASE,
)

data class LinkSpan(val start: Int, val end: Int, val url: String)

/** Stricter than Android's own pattern, so "ok.now" or "done.so" in a casual text is not a link. */
fun findLinks(body: String): List<LinkSpan> = Link.findAll(body).mapNotNull { m ->
    val before = body.getOrNull(m.range.first - 1)
    if (before == '@') return@mapNotNull null
    val shown = m.value.trimEnd('.', ',', ';', ':', '!', '?', ')', '\'')
    val url = if (shown.startsWith("http", ignoreCase = true) && "://" in shown) shown else "https://$shown"
    LinkSpan(m.range.first, m.range.first + shown.length, url)
}.toList()

fun count(n: Int, one: String, many: String): String = if (n == 1) "1 $one" else "$n $many"
