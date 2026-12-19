package app.daypact

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        val store = Store(ctx)
        val id = intent.getIntExtra(Alarms.EXTRA_ID, -1)
        val mode = intent.getStringExtra(Alarms.EXTRA_MODE) ?: Alarms.MODE_TASK
        val day = intent.getStringExtra(Alarms.EXTRA_DAY) ?: Store.today()

        when (intent.action) {
            Alarms.ACTION_RING -> when (mode) {
                Alarms.MODE_TASK -> ringRoutine(ctx, store, id, day, intent.getIntExtra(Alarms.EXTRA_TRY, 1))
                Alarms.MODE_WAIT -> if (store.routine(id) != null) RingService.start(ctx, id, day, mode)
                Alarms.MODE_WATER -> {
                    Alarms.scheduleWater(ctx)
                    if (store.waterOn && store.glasses() < store.waterGoal) RingService.start(ctx, id, day, mode)
                }
                Alarms.MODE_FAST_OPEN, Alarms.MODE_FAST_CLOSE -> {
                    Alarms.scheduleFasting(ctx)
                    if (store.fastOn) RingService.start(ctx, id, day, mode)
                }
            }
            Alarms.ACTION_MISSED -> {
                val routine = store.routine(id) ?: return
                if (store.statusFor(id, day) != null) return
                store.record(id, day, Store.MISSED)
                Family.tellNotDone(ctx, routine)
            }
            Alarms.ACTION_DONE -> Done.primary(ctx, id, day, mode)
            Alarms.ACTION_UNPAUSE -> Promise.end(ctx)
        }
    }

    private fun ringRoutine(ctx: Context, store: Store, id: Int, day: String, tryNo: Int) {
        val routine = store.routine(id) ?: return
        if (!routine.enabled) return
        if (tryNo == 1) {
            Alarms.schedule(ctx, routine)            // next day it is set for
            Alarms.scheduleMissedCheck(ctx, id, day) // 30 minutes from now
            if (routine.promise) Promise.start(ctx, routine)
        }
        if (store.statusFor(id, day)?.status == Store.DONE) return
        if (tryNo < Alarms.MAX_TRIES) Alarms.scheduleRepeat(ctx, id, day, tryNo + 1)
        RingService.start(ctx, id, day, Alarms.MODE_TASK)
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_BOOT_COMPLETED, Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED, Intent.ACTION_MY_PACKAGE_REPLACED -> Alarms.scheduleAll(ctx)
        }
    }
}

/** What each big button does. */
object Done {
    const val TEST_DAY = "test"

    /** The big green button on the card. */
    fun primary(ctx: Context, id: Int, day: String, mode: String) {
        RingService.finish(ctx, id)
        if (day == TEST_DAY) return
        val store = Store(ctx)
        when (mode) {
            Alarms.MODE_TASK -> {
                val routine = store.routine(id) ?: return
                val wasMissed = store.statusFor(id, day)?.status == Store.MISSED
                store.record(id, day, Store.DONE)
                Alarms.cancelFollowUps(ctx, id)
                Family.tellDone(ctx, routine, late = wasMissed)
                if (routine.waitMinutes > 0) Alarms.scheduleWait(ctx, id, day, routine.waitMinutes)
            }
            Alarms.MODE_WATER -> store.addGlass()
            Alarms.MODE_FAST_OPEN -> store.record(Alarms.FAST_OPEN_ID, day, Store.KEPT)
            else -> Unit // wait and fast close: just OK
        }
    }

    /** The smaller second button, only on the fasting card. */
    fun secondary(ctx: Context, id: Int, day: String, mode: String) {
        RingService.finish(ctx, id)
        if (day == TEST_DAY) return
        if (mode == Alarms.MODE_FAST_OPEN) Store(ctx).record(Alarms.FAST_OPEN_ID, day, Store.BROKE)
    }
}
