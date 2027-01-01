package app.template

import android.os.Looper
import android.os.Process
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** Android's part of the app: the work that waits for the first frames runs below them. */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [35])
class AndroidPlatformTest {
    private val platform = AndroidPlatform(ApplicationProvider.getApplicationContext())

    @Test
    fun theWorkThatCanWaitRunsOffTheMainThreadJustAboveBackgroundPriority() {
        val (main, priority) =
            runBlocking {
                withContext(platform.background) {
                    (Looper.myLooper() == Looper.getMainLooper()) to Process.getThreadPriority(Process.myTid())
                }
            }
        assertFalse("on the main thread", main)
        assertEquals(Process.THREAD_PRIORITY_BACKGROUND + Process.THREAD_PRIORITY_MORE_FAVORABLE, priority)
    }
}
