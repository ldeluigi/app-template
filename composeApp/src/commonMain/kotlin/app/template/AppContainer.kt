package app.template

import app.template.data.SettingsStore
import app.template.ui.readEveryText
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/** Manual dependency injection: the app's long-lived objects, built once from what the [platform] gives. */
class AppContainer(
    platform: Platform,
    background: CoroutineDispatcher = platform.background,
) {
    private val scope = CoroutineScope(SupervisorJob() + background)

    /** What the app remembers between launches. */
    val settings = SettingsStore(platform.filesDir)

    /** The store's updates of the app. */
    val updates = platform.updates(settings)

    /** What the person has unlocked, the store and ads. */
    val monetization = platform.monetization

    private var warming: Job? = null

    /**
     * The work that waits for the first screen's first frames, which nothing of it delays: the app calls it once they
     * are out, and it runs off the main thread at a low priority ([Platform.background]). Every text is read into
     * memory ([readEveryText]), so that no screen reads one from the app's files in its first frame; heavy loads the
     * app adds (a catalogue, an index) start here too.
     */
    fun afterFirstFrames() {
        if (warming != null) return
        warming = scope.launch { readEveryText() }
    }
}
