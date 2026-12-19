package app.daypact

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import java.util.Calendar

/**
 * How the ringing works, for each routine, every day:
 *  1. At the set time: ring (try 1). Uses the alarm clock API, so it works in sleep mode.
 *  2. Not tapped? Ring again after 10 minutes (try 2) and 20 minutes (try 3).
 *  3. Still not tapped 30 minutes after the time: mark "not done", text the family (if set).
 */
object Alarms {
    const val ACTION_RING = "app.daypact.RING"
    const val ACTION_MISSED = "app.daypact.MISSED"
    const val ACTION_DONE = "app.daypact.DONE"
    const val EXTRA_ID = "id"
    const val EXTRA_DAY = "day"
    const val EXTRA_TRY = "try"

    const val REPEAT_MINUTES = 10
    const val MAX_TRIES = 3
    const val MISSED_AFTER_MINUTES = 30

    private const val KIND_MAIN = 0
    private const val KIND_REPEAT = 1
    private const val KIND_MISSED = 2

    private fun am(ctx: Context) = ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    fun canRingOnTime(ctx: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.S || am(ctx).canScheduleExactAlarms()

    private fun pending(ctx: Context, kind: Int, action: String, id: Int, day: String? = null, tryNo: Int = 1): PendingIntent {
        val i = Intent(ctx, AlarmReceiver::class.java).apply {
            this.action = action
            putExtra(EXTRA_ID, id)
            if (day != null) putExtra(EXTRA_DAY, day)
            putExtra(EXTRA_TRY, tryNo)
        }
        return PendingIntent.getBroadcast(
            ctx, id * 10 + kind, i,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun setAt(ctx: Context, at: Long, op: PendingIntent) {
        val show = PendingIntent.getActivity(
            ctx, 0, Intent(ctx, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE
        )
        try {
            am(ctx).setAlarmClock(AlarmManager.AlarmClockInfo(at, show), op)
        } catch (e: SecurityException) {
            // Exact alarms not allowed: fall back to a close-enough alarm.
            am(ctx).setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, op)
        }
    }

    /** Next time this routine should ring, strictly in the future. */
    fun nextTime(r: Routine, from: Long = System.currentTimeMillis()): Long {
        val c = Calendar.getInstance().apply {
            timeInMillis = from
            set(Calendar.HOUR_OF_DAY, r.hour)
            set(Calendar.MINUTE, r.minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (c.timeInMillis <= from + 60_000) c.add(Calendar.DAY_OF_YEAR, 1)
        return c.timeInMillis
    }

    fun schedule(ctx: Context, r: Routine) {
        cancel(ctx, r.id)
        if (!r.enabled) return
        setAt(ctx, nextTime(r), pending(ctx, KIND_MAIN, ACTION_RING, r.id, tryNo = 1))
    }

    fun scheduleAll(ctx: Context) = Store(ctx).routines().forEach { schedule(ctx, it) }

    fun scheduleRepeat(ctx: Context, id: Int, day: String, nextTry: Int) {
        val at = System.currentTimeMillis() + REPEAT_MINUTES * 60_000L
        setAt(ctx, at, pending(ctx, KIND_REPEAT, ACTION_RING, id, day, nextTry))
    }

    fun scheduleMissedCheck(ctx: Context, id: Int, day: String) {
        val at = System.currentTimeMillis() + MISSED_AFTER_MINUTES * 60_000L
        setAt(ctx, at, pending(ctx, KIND_MISSED, ACTION_MISSED, id, day))
    }

    /** Stop the follow-up rings and the not-done check (after Done). */
    fun cancelFollowUps(ctx: Context, id: Int) {
        am(ctx).cancel(pending(ctx, KIND_REPEAT, ACTION_RING, id))
        am(ctx).cancel(pending(ctx, KIND_MISSED, ACTION_MISSED, id))
    }

    fun cancel(ctx: Context, id: Int) {
        am(ctx).cancel(pending(ctx, KIND_MAIN, ACTION_RING, id))
        cancelFollowUps(ctx, id)
    }
}
