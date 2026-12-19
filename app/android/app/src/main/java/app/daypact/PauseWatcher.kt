package app.daypact

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent

/**
 * Watches only which app comes to the front. If it is a paused app during a promise,
 * shows the pause screen on top. Reads nothing inside other apps.
 */
class PauseWatcher : AccessibilityService() {
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val pkg = event.packageName?.toString() ?: return
        if (Promise.shouldCover(this, pkg)) {
            startActivity(Intent(this, PauseActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                .putExtra("pkg", pkg))
        }
    }

    override fun onInterrupt() {}
}
