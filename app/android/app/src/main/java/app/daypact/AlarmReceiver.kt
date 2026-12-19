package app.daypact

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        val store = Store(ctx)
        val id = intent.getIntExtra(Alarms.EXTRA_ID, -1)
        val routine = store.routine(id) ?: return
        if (!routine.enabled && intent.action == Alarms.ACTION_RING) return

        when (intent.action) {
            Alarms.ACTION_RING -> {
                val tryNo = intent.getIntExtra(Alarms.EXTRA_TRY, 1)
                val day = intent.getStringExtra(Alarms.EXTRA_DAY) ?: Store.today()
                if (tryNo == 1) {
                    Alarms.schedule(ctx, routine)            // tomorrow
                    Alarms.scheduleMissedCheck(ctx, id, day) // 30 minutes from now
                }
                if (store.statusFor(id, day)?.status == Store.DONE) return
                if (tryNo < Alarms.MAX_TRIES) Alarms.scheduleRepeat(ctx, id, day, tryNo + 1)
                RingService.start(ctx, id, day)
            }
            Alarms.ACTION_MISSED -> {
                val day = intent.getStringExtra(Alarms.EXTRA_DAY) ?: return
                if (store.statusFor(id, day) != null) return
                store.record(id, day, Store.MISSED)
                Family.tellNotDone(ctx, routine)
            }
            Alarms.ACTION_DONE -> {
                val day = intent.getStringExtra(Alarms.EXTRA_DAY) ?: return
                Done.mark(ctx, id, day)
            }
        }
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

/** What happens when Mom taps Done. */
object Done {
    const val TEST_DAY = "test"

    fun mark(ctx: Context, id: Int, day: String) {
        RingService.finish(ctx, id)
        if (day == TEST_DAY) return
        val store = Store(ctx)
        val routine = store.routine(id) ?: return
        val wasMissed = store.statusFor(id, day)?.status == Store.MISSED
        store.record(id, day, Store.DONE)
        Alarms.cancelFollowUps(ctx, id)
        Family.tellDone(ctx, routine, late = wasMissed)
    }
}
