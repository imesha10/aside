package app.aside

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.aside.ui.AsideNav
import app.aside.ui.theme.AsideTheme

class MainActivity : ComponentActivity() {
    private var newThreadRequests by mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (savedInstanceState == null) countShortcut(intent)
        setContent {
            val settings by container.settings.settings.collectAsStateWithLifecycle(initialValue = null)
            // One frame at most. Waiting avoids a flash of the wrong colors when "Use phone colors" is on.
            val loaded = settings ?: return@setContent
            AsideTheme(usePhoneColors = loaded.usePhoneColors) {
                AsideNav(container, loaded.enterSends, newThreadRequests)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        countShortcut(intent)
    }

    private fun countShortcut(intent: Intent?) {
        if (intent?.action == ACTION_NEW_THREAD) newThreadRequests++
    }

    companion object {
        const val ACTION_NEW_THREAD = "app.aside.NEW_THREAD"
    }
}
