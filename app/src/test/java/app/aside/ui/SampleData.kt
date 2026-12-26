package app.aside.ui

import app.aside.TestApp
import app.aside.at
import kotlinx.coroutines.runBlocking

/** The same made-up threads the design was drawn with. */
fun TestApp.fillWithSamples() = runBlocking {
    val threads = container.threads
    val finalNow = now
    val airports = listOf(
        "2026-12-04T15:42" to "why do I like airports so much",
        "2026-12-04T15:43" to "I don't even like flying",
        "2026-12-04T15:43:30" to "nobody expects anything from you there",
        "2026-12-04T17:51" to "you're allowed to just sit",
        "2026-12-25T08:56" to "thought about this again in the dentist's waiting room. hated it there. so it's not the waiting",
        "2026-12-25T09:02" to "ok but maybe it's the only place where waiting counts as doing something",
    )
    suspend fun add(topic: String, vararg texts: Pair<String, String>) {
        now = at(texts.first().first)
        val id = threads.create(topic)
        texts.forEach { (time, body) -> now = at(time); threads.send(id, body) }
    }
    add("Why do I like airports so much", *airports.toTypedArray())
    add("Quit in March?", "2026-12-25T08:15" to "what would I regret more in 5 years, honestly")
    add("Garden along the back fence", "2026-12-24T18:00" to "beans need something to climb. the old ladder?")
    add("Names for the band", "2026-12-24T17:20" to "Soft Launch", "2026-12-24T17:20:30" to "The Returns Desk", "2026-12-24T17:21" to "Late Checkout")
    add("Mom's 60th", "2026-12-21T12:00" to "not a party. a long lunch, 8 people max")
    add("Is the app idea any good", "2026-12-18T12:00" to "the switching between topics is the whole point")
    now = at("2026-12-11T12:00")
    threads.create("Letter to J", "I keep starting this in the middle")
    add("Things I'd tell a new hire", "2026-12-02T12:00" to "nobody reads the doc. say it out loud")
    now = finalNow
}
