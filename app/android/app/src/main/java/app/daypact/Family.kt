package app.daypact

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.telephony.SmsManager

/**
 * Optional: send a plain SMS to one family member from this phone.
 * No server and no cost to DayPact. Uses the phone's own SMS plan.
 * Note: Play Store limits SMS permission. Fine for a direct-install test.
 */
object Family {
    fun canSend(ctx: Context): Boolean =
        Store(ctx).familyPhone.isNotBlank() &&
            ctx.checkSelfPermission(Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED

    private fun who(store: Store) = store.personName.ifBlank { "DayPact" }

    fun tellDone(ctx: Context, r: Routine, late: Boolean) {
        val s = Store(ctx)
        val suffix = if (late) " (late)" else ""
        send(ctx, "${who(s)}: ${r.name} (${r.timeLabel()}) Done at ${formatClock(System.currentTimeMillis())}$suffix. Sent by DayPact")
    }

    fun tellNotDone(ctx: Context, r: Routine) {
        val s = Store(ctx)
        send(ctx, "${who(s)}: ${r.name} (${r.timeLabel()}) not done yet. Sent by DayPact")
    }

    @Suppress("DEPRECATION")
    private fun send(ctx: Context, text: String) {
        if (!canSend(ctx)) return
        try {
            val sms = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S)
                ctx.getSystemService(SmsManager::class.java) else SmsManager.getDefault()
            val parts = sms.divideMessage(text)
            sms.sendMultipartTextMessage(Store(ctx).familyPhone.trim(), null, parts, null, null)
        } catch (_: Exception) {
            // No SIM or no signal: the Done is still saved on the phone.
        }
    }
}
