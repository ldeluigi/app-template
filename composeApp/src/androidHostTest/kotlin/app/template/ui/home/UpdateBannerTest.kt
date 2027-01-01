package app.template.ui.home

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.template.shared.AppInfo
import app.template.shared.resources.Res
import app.template.shared.resources.update_later
import app.template.shared.resources.update_now
import app.template.ui.theme.AppTheme
import app.template.update.AppUpdates
import app.template.update.UpdateState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.runBlocking
import org.jetbrains.compose.resources.getString
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import kotlin.math.abs

/**
 * The update banner on the home screen, frame by frame: what stands below it glides the whole way as it opens and
 * closes, with no step of a whole gap as it starts to open or finishes closing, and a banner that is closing no longer
 * acts on a tap.
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [35], qualifiers = "w360dp-h640dp-xxhdpi")
class UpdateBannerTest {
    @get:Rule
    val compose = createComposeRule()

    private val updates = FakeUpdates()

    @Test
    fun whatStandsBelowGlidesAsTheBannerOpensAndCloses() {
        showHome()
        val start = nameTop()

        updates.mutableState.value = UpdateState.Available
        val opening = frames()
        assertTrue("the banner opened: $opening", opening.last() - start > GAP_PX)
        assertTrue("no step as it starts to open: ${opening.first() - start} px", opening.first() - start < GAP_PX)
        assertGlides(listOf(start) + opening)

        val open = opening.last()
        updates.mutableState.value = UpdateState.Idle
        val closing = frames()
        assertEquals("the screen is back where it was", start, closing.last(), 0f)
        val beforeTheEnd = closing.dropLastWhile { it == closing.last() }.lastOrNull() ?: open
        assertTrue("no step as it finishes closing: ${beforeTheEnd - start} px", beforeTheEnd - start < GAP_PX)
        assertGlides(listOf(open) + closing)
    }

    @Test
    fun aClosingBannerNoLongerActs() {
        showHome()
        updates.mutableState.value = UpdateState.Available
        frames()

        compose.onNodeWithText(text { getString(Res.string.update_later) }).performClick()
        repeat(2) { compose.mainClock.advanceTimeByFrame() }
        compose.onNodeWithText(text { getString(Res.string.update_now) }).performClick()
        frames()

        assertEquals("Later, then nothing", listOf("snooze"), updates.calls)
    }

    private fun showHome() {
        compose.mainClock.autoAdvance = false
        compose.setContent { AppTheme { HomeScreen(updates, onAbout = {}) } }
        frames()
    }

    /** Where the app's name stands, below the banner, at each of the next frames. */
    private fun frames(): List<Float> =
        List(FRAMES) {
            compose.mainClock.advanceTimeByFrame()
            nameTop()
        }

    private fun text(read: suspend () -> String): String = runBlocking { read() }

    private fun nameTop(): Float {
        val name = compose.onNodeWithText(AppInfo.NAME).fetchSemanticsNode()
        return name.boundsInRoot.top
    }

    /** No frame moves what stands below by a whole gap: it follows the banner's room, frame by frame. */
    private fun assertGlides(tops: List<Float>) {
        val steps = tops.zipWithNext { a, b -> b - a }
        assertTrue("a step of a whole gap between frames: $steps", steps.all { abs(it) < GAP_PX })
    }

    private class FakeUpdates : AppUpdates {
        val mutableState = MutableStateFlow<UpdateState>(UpdateState.Idle)
        val calls = mutableListOf<String>()

        override val state: StateFlow<UpdateState> = mutableState.asStateFlow()

        override suspend fun check() = Unit

        override fun download() {
            calls += "download"
            mutableState.value = UpdateState.Downloading
        }

        override fun snooze() {
            calls += "snooze"
            mutableState.value = UpdateState.Idle
        }

        override fun install() {
            calls += "install"
        }
    }

    private companion object {
        /** Long enough for the banner's animations to settle, at 60 frames a second. */
        const val FRAMES = 90

        /** The home screen's gap between its items, 16 dp at the test's density (xxhdpi, 3 px a dp). */
        const val GAP_PX = 16f * 3
    }
}
