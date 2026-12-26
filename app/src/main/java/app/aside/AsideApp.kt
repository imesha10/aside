package app.aside

import android.app.Application
import android.content.Context
import android.text.format.DateFormat
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.preferencesDataStoreFile
import androidx.room.Room
import app.aside.data.AsideDatabase
import app.aside.data.Backup
import app.aside.data.SettingsRepository
import app.aside.data.ThreadRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import java.time.ZoneId

open class AsideApp : Application() {
    open val container: AppContainer by lazy {
        AppContainer(
            database = Room.databaseBuilder(this, AsideDatabase::class.java, "aside.db").build(),
            settings = SettingsRepository(
                PreferenceDataStoreFactory.create { preferencesDataStoreFile("settings") }
            ),
            clock = System::currentTimeMillis,
            zone = ZoneId::systemDefault,
            is24h = { DateFormat.is24HourFormat(this) },
        )
    }
}

class AppContainer(
    val database: AsideDatabase,
    val settings: SettingsRepository,
    val clock: () -> Long,
    val zone: () -> ZoneId,
    val is24h: () -> Boolean,
) {
    val threads = ThreadRepository(database.dao(), clock)
    val backup = Backup(database, clock)

    /** Outlives every screen. Anything that must not be lost when a screen closes runs here. */
    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
}

val Context.container: AppContainer get() = (applicationContext as AsideApp).container
