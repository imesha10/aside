package app.aside.ui.settings

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.aside.BuildConfig
import app.aside.ui.LocalUndoBar
import app.aside.ui.common.SubScreenBar
import app.aside.ui.common.TopBand
import app.aside.ui.theme.AsideType

@Composable
fun SettingsScreen(viewModel: SettingsViewModel, onBack: () -> Unit) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val bar = LocalUndoBar.current
    val resolver = LocalContext.current.applicationContext.contentResolver
    val save = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) viewModel.save(uri, resolver, bar)
    }
    val open = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) viewModel.restore(uri, resolver, bar)
    }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surfaceContainerLowest)) {
        TopBand { SubScreenBar("Settings", onBack) }
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(vertical = 8.dp)
        ) {
            SwitchRow(
                "Enter key sends", "When off, Enter starts a new line",
                settings.enterSends, viewModel::setEnterSends,
            )
            SwitchRow(
                "Use phone colors", "Follow the color palette set on your phone",
                settings.usePhoneColors, viewModel::setUsePhoneColors,
            )
            Hairline()
            ActionRow("Save a backup file", "Every thread and text, archived ones included") {
                save.launch(viewModel.backupName())
            }
            ActionRow("Restore from a backup file", "Adds what's missing. Never deletes anything") {
                // Some file apps label .json files as plain or unknown data, so allow anything and check it after.
                open.launch(arrayOf("*/*"))
            }
            Hairline()
            Note(
                "Your texts stay on this phone. Aside has no internet access. " +
                    "If Android backup is on, your Google account keeps a copy too."
            )
            Note("Aside ${BuildConfig.VERSION_NAME}")
        }
    }
}

@Composable
private fun Labels(name: String, description: String, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(name, color = MaterialTheme.colorScheme.onSurface, style = AsideType.rowName)
        Text(description, color = MaterialTheme.colorScheme.onSurfaceVariant, style = AsideType.rowPreview)
    }
}

@Composable
private fun SwitchRow(name: String, description: String, on: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .toggleable(on, role = Role.Switch, onValueChange = onChange)
            .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Labels(name, description, Modifier.weight(1f).padding(end = 16.dp))
        Switch(checked = on, onCheckedChange = null)
    }
}

@Composable
private fun ActionRow(name: String, description: String, onClick: () -> Unit) {
    Labels(
        name, description,
        Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onClick).padding(horizontal = 24.dp, vertical = 16.dp),
    )
}

@Composable
private fun Hairline() {
    HorizontalDivider(
        Modifier.padding(vertical = 8.dp),
        thickness = 1.dp,
        color = MaterialTheme.colorScheme.outlineVariant,
    )
}

@Composable
private fun Note(text: String) {
    Text(
        text,
        Modifier.padding(horizontal = 24.dp, vertical = 10.dp),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        style = AsideType.rowPreview,
    )
}
