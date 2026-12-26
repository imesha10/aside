package app.aside.ui.common

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import app.aside.R
import app.aside.ui.theme.AsideType

/** The gray band. It starts at the very top of the screen, behind the status bar, and never changes color. */
@Composable
fun TopBand(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .statusBarsPadding(),
        content = content,
    )
}

@Composable
fun BandRow(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    Box(modifier.fillMaxWidth().height(64.dp), contentAlignment = Alignment.CenterStart, content = content)
}

@Composable
fun BarButton(
    @DrawableRes icon: Int,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = MaterialTheme.colorScheme.onSurface,
) {
    IconButton(onClick, modifier.size(48.dp)) {
        Icon(painterResource(icon), description, Modifier.size(24.dp), tint = tint)
    }
}

/** Back button and a title in line with the names column at x = 72. */
@Composable
fun SubScreenBar(title: String, onBack: () -> Unit) {
    BandRow {
        BarButton(R.drawable.ic_arrow_back, "Back", onBack, Modifier.padding(start = 4.dp))
        Text(
            title,
            Modifier.padding(start = 72.dp, end = 16.dp).semantics { heading() },
            color = MaterialTheme.colorScheme.onSurface,
            style = AsideType.screenTitle,
            maxLines = 1,
        )
    }
}
