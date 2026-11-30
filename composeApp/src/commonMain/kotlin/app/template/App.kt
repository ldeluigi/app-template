package app.template

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.withFrameNanos
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import app.template.ui.about.AboutScreen
import app.template.ui.home.HomeScreen
import app.template.ui.theme.AppTheme
import kotlinx.serialization.Serializable

/** The app's screens, by their routes. */
@Serializable
private data object Home

@Serializable
private data object About

/** How many frames the first screen draws before the work that can wait starts ([AppContainer.afterFirstFrames]). */
private const val FRAMES_BEFORE_THE_REST = 2

/** The whole app, the same on every platform: [versionName] is the version the store shows. */
@Composable
fun App(
    container: AppContainer,
    versionName: String,
) {
    // What can wait for the first screen's first frames waits for them, and then runs off the main thread
    LaunchedEffect(container) {
        repeat(FRAMES_BEFORE_THE_REST) { withFrameNanos { } }
        container.afterFirstFrames()
    }
    AppTheme {
        val navigation = rememberNavController()
        NavHost(navigation, startDestination = Home) {
            composable<Home> {
                HomeScreen(container.updates, onAbout = { navigation.navigate(About) })
            }
            composable<About> {
                AboutScreen(versionName, onBack = navigation::popBackStack)
            }
        }
    }
}
