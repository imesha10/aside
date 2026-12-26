package app.aside

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.room.Room
import app.aside.data.AsideDatabase
import app.aside.data.SettingsRepository
import java.io.File
import java.time.LocalDateTime
import java.time.ZoneId

val NewYork: ZoneId = ZoneId.of("America/New_York")
fun at(local: String): Long = LocalDateTime.parse(local).atZone(NewYork).toInstant().toEpochMilli()

/** The real app with a database in memory and a clock that tests can set. */
class TestApp : AsideApp() {
    var now: Long = at("2026-12-25T09:41")

    override val container: AppContainer by lazy {
        AppContainer(
            database = Room.inMemoryDatabaseBuilder(this, AsideDatabase::class.java).allowMainThreadQueries().build(),
            settings = SettingsRepository(
                PreferenceDataStoreFactory.create { File.createTempFile("settings", ".preferences_pb").also { it.delete() } }
            ),
            clock = { now },
            zone = { NewYork },
            is24h = { false },
        )
    }
}
