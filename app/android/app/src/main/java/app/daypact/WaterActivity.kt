package app.daypact

import android.app.Activity
import android.os.Bundle
import android.view.Gravity

/** Water: count glasses with one tap, and set the reminder. */
class WaterActivity : Activity() {
    override fun onResume() { super.onResume(); render() }

    private fun render() {
        val s = Store(this)
        val col = column()
        col.addView(text("Water", Tokens.T_TITLE, Tokens.INK, bold = true))

        col.addView(card().apply {
            gravity = Gravity.CENTER_HORIZONTAL
            addView(text("\uD83D\uDCA7", 56f).apply { gravity = Gravity.CENTER })
            addView(text("${s.glasses()} of ${s.waterGoal} glasses today", Tokens.T_TITLE, Tokens.INK, bold = true).apply { gravity = Gravity.CENTER })
            addView(bigButton("+1 glass") { s.addGlass(); render() })
            addView(bigButton("Undo one", primary = false) { s.removeGlass(); render() })
        })

        col.addView(section("Reminder", "You choose the numbers. DayPact does not suggest how much to drink."))
        col.addView(switchRow("Ring for water", null, s.waterOn) { s.waterOn = it; Alarms.scheduleWater(this) })
        col.addView(stepper("Glasses per day", s.waterGoal, 1, 1, 30, { "$it" }) { s.waterGoal = it })
        col.addView(stepper("Start", s.waterStartHour, 1, 0, 23, { formatTime(it, 0) }) { s.waterStartHour = it; Alarms.scheduleWater(this) })
        col.addView(stepper("End", s.waterEndHour, 1, 0, 23, { formatTime(it, 0) }) { s.waterEndHour = it; Alarms.scheduleWater(this) })
        col.addView(stepper("Ring every", s.waterEveryMinutes, 15, 15, 240, { "${it / 60} h ${it % 60} min".replace("0 h ", "").replace(" 0 min", "") }) {
            s.waterEveryMinutes = it; Alarms.scheduleWater(this)
        })
        col.addView(text("It stops ringing for the day once the goal is reached.", Tokens.T_SMALL, Tokens.INK_SOFT).marginTop(Tokens.S3))
        screen(col)
    }
}
