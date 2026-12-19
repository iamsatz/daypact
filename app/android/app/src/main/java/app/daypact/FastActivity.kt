package app.daypact

import android.app.Activity
import android.app.TimePickerDialog
import android.view.Gravity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/** Fasting: you set the eating window. It rings when it opens and closes, and keeps a log. */
class FastActivity : Activity() {
    override fun onResume() { super.onResume(); render() }

    private fun render() {
        val s = Store(this)
        val col = column()
        col.addView(text("Fasting", Tokens.T_TITLE, Tokens.INK, bold = true))

        if (s.fastOn) {
            val (state, next) = status(s)
            col.addView(card().apply {
                gravity = Gravity.CENTER_HORIZONTAL
                addView(text(state, Tokens.T_TITLE, Tokens.INK, bold = true).apply { gravity = Gravity.CENTER })
                addView(text(next, Tokens.T_BODY, Tokens.INK_SOFT).apply { gravity = Gravity.CENTER })
            })
        }

        col.addView(section("Eating window", "You choose it. DayPact does not suggest a plan."))
        col.addView(switchRow("Ring at open and close", null, s.fastOn) { s.fastOn = it; Alarms.scheduleFasting(this); render() })
        col.addView(text("Opens", Tokens.T_SMALL, Tokens.INK_SOFT).marginTop(Tokens.S3))
        col.addView(bigButton(formatMinutes(s.fastOpenMin), primary = false) {
            TimePickerDialog(this, { _, h, m -> s.fastOpenMin = h * 60 + m; Alarms.scheduleFasting(this); render() },
                s.fastOpenMin / 60, s.fastOpenMin % 60, false).show()
        }.marginTop(Tokens.S1))
        col.addView(text("Closes", Tokens.T_SMALL, Tokens.INK_SOFT).marginTop(Tokens.S3))
        col.addView(bigButton(formatMinutes(s.fastCloseMin), primary = false) {
            TimePickerDialog(this, { _, h, m -> s.fastCloseMin = h * 60 + m; Alarms.scheduleFasting(this); render() },
                s.fastCloseMin / 60, s.fastCloseMin % 60, false).show()
        }.marginTop(Tokens.S1))

        col.addView(section("Last 14 days"))
        val box = card()
        val key = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val show = SimpleDateFormat("EEE d MMM", Locale.getDefault())
        for (back in 0..13) {
            val c = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -back) }
            val e = s.statusFor(Alarms.FAST_OPEN_ID, key.format(c.time)) ?: continue
            val kept = e.status == Store.KEPT
            box.addView(text("${show.format(c.time)}:  ${if (kept) "kept" else "ate earlier"}",
                Tokens.T_SMALL, if (kept) Tokens.GREEN else Tokens.INK_SOFT).marginTop(Tokens.S1))
        }
        if (box.childCount == 0) box.addView(text("Nothing yet. You answer when the window opens.", Tokens.T_SMALL, Tokens.INK_SOFT))
        col.addView(box)
        screen(col)
    }

    companion object {
        /** "Fasting now" / "Eating window" and when it changes. */
        fun status(s: Store): Pair<String, String> {
            val now = nowMinutes()
            val open = s.fastOpenMin; val close = s.fastCloseMin
            val eating = if (open <= close) now in open until close else (now >= open || now < close)
            return if (eating) "Eating window" to "Closes at ${formatMinutes(close)}"
            else "Fasting now" to "Eating window opens at ${formatMinutes(open)}"
        }
    }
}
