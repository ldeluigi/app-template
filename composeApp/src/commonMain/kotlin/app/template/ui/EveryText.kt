package app.template.ui

import app.template.shared.resources.Res
import app.template.shared.resources.allPluralStringResources
import app.template.shared.resources.allStringResources
import kotlinx.coroutines.CancellationException
import org.jetbrains.compose.resources.getPluralString
import org.jetbrains.compose.resources.getString

/**
 * Reads every text of the app once, in the phone's language, into the memory the screens read them from. Compose
 * reads a text from the app's files the first time a screen asks for it, and waits for it in the frame that shows
 * the screen: read here first, off the main thread, none is read then. Returns how many texts it read.
 */
internal suspend fun readEveryText(): Int {
    val texts = Res.allStringResources.values.count { readOrNull { getString(it) } != null }
    val plurals = Res.allPluralStringResources.values.count { readOrNull { getPluralString(it, 1) } != null }
    return texts + plurals
}

/** What [read] gives, or null when the text can't be read: its screen then fails to read it as it would have. */
private suspend fun <T> readOrNull(read: suspend () -> T): T? =
    try {
        read()
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (_: Exception) {
        null
    }
