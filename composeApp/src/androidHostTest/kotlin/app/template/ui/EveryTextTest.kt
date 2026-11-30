package app.template.ui

import androidx.test.ext.junit.runners.AndroidJUnit4
import app.template.shared.resources.Res
import app.template.shared.resources.allPluralStringResources
import app.template.shared.resources.allStringResources
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** The texts the app reads once its first frames are out, so that no screen reads one from the app's files. */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [35])
class EveryTextTest {
    @Test
    fun everyTextAndEveryPluralIsRead() {
        val all = Res.allStringResources.size + Res.allPluralStringResources.size
        assertTrue("the app has its texts: $all", all > 0)
        assertEquals(all, runBlocking { readEveryText() })
    }

    @Test
    @Config(sdk = [35], qualifiers = "it")
    fun everyTextIsReadInThePhonesLanguageToo() {
        val all = Res.allStringResources.size + Res.allPluralStringResources.size
        assertEquals(all, runBlocking { readEveryText() })
    }
}
