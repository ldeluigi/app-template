package app.template.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.template.shared.resources.Res
import app.template.shared.resources.update_available
import app.template.shared.resources.update_downloading
import app.template.shared.resources.update_later
import app.template.shared.resources.update_now
import app.template.shared.resources.update_ready
import app.template.shared.resources.update_restart
import app.template.update.UpdateState
import org.jetbrains.compose.resources.stringResource

/**
 * The store's update, when there is one: "Update" or "Later", then progress, then "Restart". It comes and goes by
 * opening and closing its room, and grows or shrinks with its buttons, so that the screen below glides rather than
 * jumps. The gap between it and what stands below is [gapBelow], inside that room: a gap its column put there would
 * arrive at once as it starts to open and go at once as it finishes closing.
 */
@Composable
fun UpdateBanner(
    state: UpdateState,
    onUpdate: () -> Unit,
    onLater: () -> Unit,
    onInstall: () -> Unit,
    gapBelow: Dp = 0.dp,
) {
    val showing = state != UpdateState.Idle
    // While it closes, the banner still shows the update it had, but its buttons no longer act: "Update" must not
    // start a download in the moment after "Later"
    val last = remember { arrayOf(state) }
    if (showing) last[0] = state
    AnimatedVisibility(
        visible = showing,
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically(),
    ) {
        Banner(
            last[0],
            onUpdate = if (showing) onUpdate else IGNORED,
            onLater = if (showing) onLater else IGNORED,
            onInstall = if (showing) onInstall else IGNORED,
            Modifier.padding(bottom = gapBelow),
        )
    }
}

/** What a banner's button does while the banner closes. */
private val IGNORED: () -> Unit = {}

@Composable
private fun Banner(
    state: UpdateState,
    onUpdate: () -> Unit,
    onLater: () -> Unit,
    onInstall: () -> Unit,
    modifier: Modifier,
) {
    Card(modifier.fillMaxWidth().animateContentSize()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            val text =
                when (state) {
                    UpdateState.ReadyToInstall -> Res.string.update_ready
                    UpdateState.Downloading -> Res.string.update_downloading
                    else -> Res.string.update_available
                }
            Text(stringResource(text))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                when (state) {
                    UpdateState.Available -> {
                        TextButton(onClick = onLater) { Text(stringResource(Res.string.update_later)) }
                        TextButton(onClick = onUpdate) { Text(stringResource(Res.string.update_now)) }
                    }

                    UpdateState.ReadyToInstall -> {
                        TextButton(onClick = onInstall) { Text(stringResource(Res.string.update_restart)) }
                    }

                    else -> {}
                }
            }
        }
    }
}
