package app.aside.ui.common

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.aside.ui.theme.AsideType

/** Sits at 40% of the height. A blank [title] shows only the quieter line. */
@Composable
fun EmptyState(title: String, detail: String, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize(), contentAlignment = BiasAlignment(0f, -0.2f)) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            if (title.isNotEmpty()) {
                Text(title, color = MaterialTheme.colorScheme.onSurface, style = AsideType.rowName)
            }
            Text(
                detail,
                Modifier.padding(top = 4.dp).widthIn(max = 260.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = AsideType.rowPreview,
                textAlign = TextAlign.Center,
            )
        }
    }
}
