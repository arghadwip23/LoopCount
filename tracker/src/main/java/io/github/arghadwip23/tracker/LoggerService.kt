package io.github.arghadwip23.tracker
import android.accessibilityservice.AccessibilityService
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.Log
import android.view.accessibility.AccessibilityEvent

private const val WATCH_TIME_MS = 2000L
private const val SESSION_GAP_MS = 5 * 60 * 1000L

class LoggerService : AccessibilityService() {
    private val handler = Handler(Looper.getMainLooper())
    private val countedIndexes = mutableSetOf<Int>()
    private var currentIndex = -1
    private var lastEventTime = 0L
    private val store by lazy { CountStore(this) }

    // Runs only if you stay on a reel for 2 seconds
    private val countReel = Runnable {
        if (countedIndexes.add(currentIndex)) {
            store.addOne()
            Log.d("ReelLog", "COUNT = ${store.today()} (index $currentIndex)")
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent) {
        if (event.eventType != AccessibilityEvent.TYPE_VIEW_SCROLLED) return
        val id = event.source?.viewIdResourceName ?: return
        if (!id.endsWith("clips_viewer_view_pager")) return
        val index = event.fromIndex
        if (index == -1) return

        // After a long break, treat it as a new session
        val now = SystemClock.elapsedRealtime()
        if (now - lastEventTime > SESSION_GAP_MS) {
            countedIndexes.clear()
            currentIndex = -1
        }
        lastEventTime = now

        if (index == currentIndex) return
        currentIndex = index
        handler.removeCallbacks(countReel)
        handler.postDelayed(countReel, WATCH_TIME_MS)
    }

    override fun onInterrupt() {}

    override fun onDestroy() {
        handler.removeCallbacks(countReel)
        super.onDestroy()
    }
}