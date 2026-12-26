package app.aside.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

data class Settings(val enterSends: Boolean = false, val usePhoneColors: Boolean = false)

class SettingsRepository(private val store: DataStore<Preferences>) {
    val settings: Flow<Settings> = store.data
        .map { Settings(enterSends = it[EnterSends] ?: false, usePhoneColors = it[UsePhoneColors] ?: false) }
        .distinctUntilChanged()

    suspend fun setEnterSends(on: Boolean) { store.edit { it[EnterSends] = on } }
    suspend fun setUsePhoneColors(on: Boolean) { store.edit { it[UsePhoneColors] = on } }

    private companion object {
        val EnterSends = booleanPreferencesKey("enter_sends")
        val UsePhoneColors = booleanPreferencesKey("use_phone_colors")
    }
}
