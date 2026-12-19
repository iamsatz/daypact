package app.daypact

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import java.util.Calendar

/**
 * Every ring in the app goes through here.
 *
 * Routine, each day it is set for:
 *  1. At the time: ring (try 1). Alarm clock API, so it works in sleep mode.
 *  2. Not tapped? Ring again after 10 and 20 minutes.
 *  3. Not tapped 30 minutes after the time: "Not done", SMS to family (if set).
 *  4. After Done, if "then wait" is set: ring again after that many minutes.
 *
 * Water: rings every N minutes between start and end hour.
 * Fasting: rings when the eating window opens and when it closes.
 * Promise: opens the paused apps by itself 45 to 60 minutes after the ring.
 */
object Alarms {
    const val ACTION_RING = "app.daypact.RING"
    const val ACTION_MISSED = "app.daypact.MISSED"
    const val ACTION_DONE = "app.daypact.DONE"
    const val ACTION_UNPAUSE = "app.daypact.UNPAUSE"
    const val EXTRA_ID = "id"
    const val EXTRA_DAY = "day"
    const val EXTRA_TRY = "try"
    const val EXTRA_MODE = "mode"

    const val MODE_TASK = "task"
    const val MODE_WAIT = "wait"
    const val MODE_WATER = "water"
    const val MODE_FAST_OPEN = "fast_open"
    const val MODE_FAST_CLOSE = "fast_close"

    // Fixed ids for things that are not routines
    const val WATER_ID = 100_000
    const val FAST_OPEN_ID = 100_001
    const val FAST_CLOSE_ID = 100_002
    const val PAUSE_ID = 100_003

    const val REPEAT_MINUTES = 10
    const val MAX_TRIES = 3
    const val MISSED_AFTER_MINUTES = 30

    private const val KIND_MAIN = 0
    private const val KIND_REPEAT = 1
    private const val KIND_MISSED = 2
    private const val KIND_WAIT = 3

    private fun am(ctx: Context) = ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    fun canRingOnTime(ctx: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.S || am(ctx).canScheduleExactAlarms()

    private fun pending(
        ctx: Context, kind: Int, action: String, id: Int,
        day: String? = null, tryNo: Int = 1, mode: String = MODE_TASK,
    ): PendingIntent {
        val i = Intent(ctx, AlarmReceiver::class.java).apply {
            this.action = action
            putExtra(EXTRA_ID, id)
            if (day != null) putExtra(EXTRA_DAY, day)
            putExtra(EXTRA_TRY, tryNo)
            putExtra(EXTRA_MODE, mode)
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
            am(ctx).setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, op)
        }
    }

    /** Next time at hh:mm, strictly in the future, on an allowed weekday. */
    fun nextTime(hour: Int, minute: Int, days: Int = Routine.ALL_DAYS, from: Long = System.currentTimeMillis()): Long {
        val c = Calendar.getInstance().apply {
            timeInMillis = from
            set(Calendar.HOUR_OF_DAY, hour); set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }
        if (c.timeInMillis <= from + 60_000) c.add(Calendar.DAY_OF_YEAR, 1)
        if (days and Routine.ALL_DAYS == 0) return c.timeInMillis
        repeat(7) {
            if (days and (1 shl (c.get(Calendar.DAY_OF_WEEK) - 1)) != 0) return c.timeInMillis
            c.add(Calendar.DAY_OF_YEAR, 1)
        }
        return c.timeInMillis
    }

    // ---------- Routines ----------
    fun schedule(ctx: Context, r: Routine) {
        cancel(ctx, r.id)
        if (!r.enabled || r.days == 0) return
        setAt(ctx, nextTime(r.hour, r.minute, r.days), pending(ctx, KIND_MAIN, ACTION_RING, r.id))
    }

    fun scheduleRepeat(ctx: Context, id: Int, day: String, nextTry: Int) {
        setAt(ctx, System.currentTimeMillis() + REPEAT_MINUTES * 60_000L,
            pending(ctx, KIND_REPEAT, ACTION_RING, id, day, nextTry))
    }

    fun scheduleMissedCheck(ctx: Context, id: Int, day: String) {
        setAt(ctx, System.currentTimeMillis() + MISSED_AFTER_MINUTES * 60_000L,
            pending(ctx, KIND_MISSED, ACTION_MISSED, id, day))
    }

    fun scheduleWait(ctx: Context, id: Int, day: String, minutes: Int) {
        setAt(ctx, System.currentTimeMillis() + minutes * 60_000L,
            pending(ctx, KIND_WAIT, ACTION_RING, id, day, mode = MODE_WAIT))
    }

    fun cancelFollowUps(ctx: Context, id: Int) {
        am(ctx).cancel(pending(ctx, KIND_REPEAT, ACTION_RING, id))
        am(ctx).cancel(pending(ctx, KIND_MISSED, ACTION_MISSED, id))
    }

    fun cancel(ctx: Context, id: Int) {
        am(ctx).cancel(pending(ctx, KIND_MAIN, ACTION_RING, id))
        am(ctx).cancel(pending(ctx, KIND_WAIT, ACTION_RING, id, mode = MODE_WAIT))
        cancelFollowUps(ctx, id)
    }

    // ---------- Water ----------
    /** Next water slot: start hour, then every N minutes, up to the end hour. */
    fun nextWaterTime(s: Store, from: Long = System.currentTimeMillis()): Long {
        val every = s.waterEveryMinutes.coerceAtLeast(15)
        val start = s.waterStartHour * 60
        val end = s.waterEndHour * 60
        val base = Calendar.getInstance().apply {
            timeInMillis = from
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }
        for (dayOffset in 0..1) {
            var m = start
            while (m <= end) {
                val t = base.timeInMillis + dayOffset * 24L * 3600_000 + m * 60_000L
                if (t > from + 60_000) return t
                m += every
            }
        }
        return base.timeInMillis + 24L * 3600_000 + start * 60_000L
    }

    fun scheduleWater(ctx: Context) {
        val s = Store(ctx)
        val op = pending(ctx, KIND_MAIN, ACTION_RING, WATER_ID, mode = MODE_WATER)
        am(ctx).cancel(op)
        if (s.waterOn) setAt(ctx, nextWaterTime(s), op)
    }

    // ---------- Fasting ----------
    fun scheduleFasting(ctx: Context) {
        val s = Store(ctx)
        val open = pending(ctx, KIND_MAIN, ACTION_RING, FAST_OPEN_ID, mode = MODE_FAST_OPEN)
        val close = pending(ctx, KIND_MAIN, ACTION_RING, FAST_CLOSE_ID, mode = MODE_FAST_CLOSE)
        am(ctx).cancel(open); am(ctx).cancel(close)
        if (!s.fastOn) return
        setAt(ctx, nextTime(s.fastOpenMin / 60, s.fastOpenMin % 60), open)
        setAt(ctx, nextTime(s.fastCloseMin / 60, s.fastCloseMin % 60), close)
    }

    // ---------- Promise auto-open ----------
    fun scheduleUnpause(ctx: Context, at: Long) =
        setAt(ctx, at, pending(ctx, KIND_MAIN, ACTION_UNPAUSE, PAUSE_ID))

    fun cancelUnpause(ctx: Context) =
        am(ctx).cancel(pending(ctx, KIND_MAIN, ACTION_UNPAUSE, PAUSE_ID))

    fun scheduleAll(ctx: Context) {
        Store(ctx).routines().forEach { schedule(ctx, it) }
        scheduleWater(ctx)
        scheduleFasting(ctx)
        val s = Store(ctx)
        if (s.pauseActive()) scheduleUnpause(ctx, s.pauseEndsAt) else Promise.end(ctx)
    }
}
