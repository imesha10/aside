package app.aside.ui.settings

import android.content.ContentResolver
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.aside.AppContainer
import app.aside.data.RestoreResult
import app.aside.data.Settings
import app.aside.domain.count
import app.aside.ui.UndoBarState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException
import java.time.Instant

class SettingsViewModel(private val container: AppContainer) : ViewModel() {
    val settings: StateFlow<Settings> =
        container.settings.settings.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), Settings())

    fun setEnterSends(on: Boolean) { container.appScope.launch { container.settings.setEnterSends(on) } }
    fun setUsePhoneColors(on: Boolean) { container.appScope.launch { container.settings.setUsePhoneColors(on) } }

    fun backupName(): String =
        "aside-backup-${Instant.ofEpochMilli(container.clock()).atZone(container.zone()).toLocalDate()}.json"

    fun save(uri: Uri, resolver: ContentResolver, bar: UndoBarState) {
        container.appScope.launch {
            val message = try {
                val content = container.backup.export()
                withContext(Dispatchers.IO) {
                    // "wt" cuts off whatever a longer, older file had left at the end.
                    val out = resolver.openOutputStream(uri, "wt") ?: throw IOException("No stream")
                    out.use { it.write(content.toByteArray()) }
                }
                "Backup saved"
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                "Couldn't save the backup"
            }
            bar.show(message)
        }
    }

    fun restore(uri: Uri, resolver: ContentResolver, bar: UndoBarState) {
        container.appScope.launch {
            val result = try {
                val content = withContext(Dispatchers.IO) {
                    val stream = resolver.openInputStream(uri) ?: throw IOException("No stream")
                    stream.use { it.readBytes().decodeToString() }
                }
                container.backup.restore(content)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                RestoreResult.NotABackup
            }
            bar.show(describe(result))
        }
    }

    companion object {
        fun describe(result: RestoreResult): String = when (result) {
            RestoreResult.NotABackup -> "That file isn't an Aside backup"
            is RestoreResult.Added ->
                if (result.threads == 0 && result.texts == 0) "Everything in that backup is already here"
                else "Added ${count(result.threads, "thread", "threads")} and ${count(result.texts, "text", "texts")}"
        }
    }
}
