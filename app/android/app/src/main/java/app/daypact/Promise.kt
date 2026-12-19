package app.daypact

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.provider.Settings
import android.provider.Telephony
import android.text.TextUtils

/**
 * Promise (zen mode). You choose apps to pause on YOUR OWN phone until a routine is done.
 * - Starts when a routine marked "Promise" rings.
 * - Ends when your verifier types their secret password, or by itself after 45 to 60 minutes.
 * - Never pauses calls, SMS, settings, the home screen or DayPact. Never blocks uninstall.
 */
object Promise {

    fun start(ctx: Context, r: Routine) {
        val s = Store(ctx)
        if (s.pausedApps.isEmpty() || s.pauseActive()) return
        val ends = System.currentTimeMillis() + s.autoOpenMinutes * 60_000L
        s.pauseRoutineId = r.id
        s.pauseEndsAt = ends
        Alarms.scheduleUnpause(ctx, ends)
    }

    fun end(ctx: Context) {
        val s = Store(ctx)
        s.pauseRoutineId = -1
        s.pauseEndsAt = 0
        Alarms.cancelUnpause(ctx)
    }

    fun unlock(ctx: Context, password: String): Boolean {
        val ok = Store(ctx).checkVerifierPassword(password)
        if (ok) end(ctx)
        return ok
    }

    /** Apps that can never be paused. */
    fun essentials(ctx: Context): Set<String> {
        val pm = ctx.packageManager
        val set = mutableSetOf(ctx.packageName, "com.android.settings", "com.android.systemui",
            "com.google.android.dialer", "com.android.dialer", "com.android.phone",
            "com.google.android.apps.messaging", "com.android.mms", "com.android.emergency",
            "com.google.android.packageinstaller", "com.android.packageinstaller")
        pm.resolveActivity(Intent(Intent.ACTION_DIAL), 0)?.activityInfo?.packageName?.let { set += it }
        pm.resolveActivity(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME), PackageManager.MATCH_DEFAULT_ONLY)
            ?.activityInfo?.packageName?.let { set += it }
        Telephony.Sms.getDefaultSmsPackage(ctx)?.let { set += it }
        return set
    }

    /** Should this app be covered right now? */
    fun shouldCover(ctx: Context, pkg: String): Boolean {
        val s = Store(ctx)
        if (!s.pauseActive()) return false
        if (pkg !in s.pausedApps) return false
        return pkg !in essentials(ctx)
    }

    fun serviceEnabled(ctx: Context): Boolean {
        val enabled = Settings.Secure.getString(ctx.contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES) ?: return false
        val me = "${ctx.packageName}/${PauseWatcher::class.java.name}"
        val split = TextUtils.SimpleStringSplitter(':').apply { setString(enabled) }
        return split.any { it.equals(me, ignoreCase = true) || it.equals("${ctx.packageName}/.PauseWatcher", ignoreCase = true) }
    }
}
