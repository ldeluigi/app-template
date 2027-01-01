package app.template

import app.template.update.AppUpdates
import app.template.update.SnoozeStore
import app.template.update.StoreListingUpdates
import app.template.update.appStoreRelease
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Runnable
import kotlinx.io.files.Path
import platform.Foundation.NSApplicationSupportDirectory
import platform.Foundation.NSBundle
import platform.Foundation.NSFileManager
import platform.Foundation.NSURL
import platform.Foundation.NSUserDomainMask
import platform.UIKit.UIApplication
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_global_queue
import platform.posix.QOS_CLASS_UTILITY
import kotlin.coroutines.CoroutineContext

/** iOS's part of the app: its private folder, the system's utility queue and the App Store's updates. */
class IosPlatform : Platform {
    override val filesDir: Path = Path(applicationSupport())

    override val background: CoroutineDispatcher = UtilityQueue

    override fun updates(snooze: SnoozeStore): AppUpdates =
        StoreListingUpdates(versionName, snooze, { appStoreRelease(bundleId) }, ::open)

    private val bundleId: String get() = checkNotNull(NSBundle.mainBundle.bundleIdentifier) { "No bundle id" }

    private fun applicationSupport(): String {
        @Suppress("UNCHECKED_CAST")
        val folders = NSFileManager.defaultManager.URLsForDirectory(NSApplicationSupportDirectory, NSUserDomainMask)
        return checkNotNull((folders.firstOrNull() as? NSURL)?.path) { "No Application Support folder" }
    }
}

/** The system's utility queue: work nobody waits for, below the frames, as iOS schedules it. */
private object UtilityQueue : CoroutineDispatcher() {
    private val queue = dispatch_get_global_queue(QOS_CLASS_UTILITY.toLong(), 0u)

    override fun dispatch(
        context: CoroutineContext,
        block: Runnable,
    ) {
        dispatch_async(queue) { block.run() }
    }
}

/** Opens [link] in its app, or in the browser. */
internal fun open(link: String) {
    NSURL.URLWithString(link)?.let { UIApplication.sharedApplication.openURL(it, emptyMap<Any?, Any>(), null) }
}
