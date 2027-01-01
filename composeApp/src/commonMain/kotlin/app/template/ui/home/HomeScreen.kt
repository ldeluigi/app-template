package app.template.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import app.template.shared.AppInfo
import app.template.shared.resources.Res
import app.template.shared.resources.about
import app.template.shared.resources.count
import app.template.shared.resources.counted
import app.template.shared.resources.reset
import app.template.update.AppUpdates
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

/** How many frames the home screen draws before it asks the store for an update. */
private const val FRAMES_BEFORE_THE_STORE = 2

/** The first screen: the app's name, the sample counter, the store's update banner and the way to About. */
@Composable
fun HomeScreen(
    updates: AppUpdates,
    onAbout: () -> Unit,
    model: HomeViewModel = viewModel { HomeViewModel() },
) {
    val counter by model.counter.collectAsStateWithLifecycle()
    val update by updates.state.collectAsStateWithLifecycle()
    // The store is asked once the screen has drawn its first frames, which never wait for it
    LaunchedEffect(Unit) {
        repeat(FRAMES_BEFORE_THE_STORE) { withFrameNanos { } }
        updates.check()
    }
    Surface(Modifier.fillMaxSize()) {
        // The banner keeps its gap inside its own animation, outside the spaced column: a column's gap before it would
        // make everything below jump by a whole gap as it starts to open and as it finishes closing
        Column(Modifier.safeDrawingPadding().padding(24.dp)) {
            UpdateBanner(
                update,
                onUpdate = updates::download,
                onLater = updates::snooze,
                onInstall = updates::install,
                gapBelow = GAP,
            )
            Column(
                Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(GAP),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(AppInfo.NAME, style = MaterialTheme.typography.headlineLarge)
                Text(pluralStringResource(Res.plurals.counted, counter.count, counter.count))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(onClick = model::increment) { Text(stringResource(Res.string.count)) }
                    OutlinedButton(onClick = model::reset) { Text(stringResource(Res.string.reset)) }
                }
                TextButton(onClick = onAbout) { Text(stringResource(Res.string.about)) }
            }
        }
    }
}

/** The gap between the home screen's items, the update banner's included. */
private val GAP = 16.dp
