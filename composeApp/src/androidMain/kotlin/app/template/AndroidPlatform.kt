package app.template

import android.content.Context
import android.os.Process
import app.template.update.AppUpdates
import app.template.update.InAppUpdates
import app.template.update.SnoozeStore
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.io.files.Path
import java.util.concurrent.Executors

/** Android's part of the app: its private folder, its low-priority threads and Google Play's in-app updates. */
class AndroidPlatform(
    private val context: Context,
) : Platform {
    override val filesDir: Path = Path(context.filesDir.path)

    override val background: CoroutineDispatcher = lowPriorityThreads()

    override fun updates(snooze: SnoozeStore): AppUpdates =
        InAppUpdates(AppUpdateManagerFactory.create(context), snooze)
}

/** How many threads run the work that can wait. */
private const val BACKGROUND_THREADS = 2

/**
 * Threads just above background priority, made when the first work comes: below the frames, but not as low as
 * background priority, which can confine a thread to the slow cores.
 */
private fun lowPriorityThreads(): CoroutineDispatcher =
    Executors
        .newFixedThreadPool(BACKGROUND_THREADS) { work ->
            val lowPriority = {
                Process.setThreadPriority(Process.THREAD_PRIORITY_BACKGROUND + Process.THREAD_PRIORITY_MORE_FAVORABLE)
                work.run()
            }
            Thread(lowPriority, "background").apply { isDaemon = true }
        }.asCoroutineDispatcher()
