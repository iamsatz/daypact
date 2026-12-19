package app.daypact

import android.content.Context

/** What the big card says for each kind of ring. */
data class RingSpec(
    val title: String,
    val lead: String,
    val timeText: String,
    val photoPath: String?,
    val emoji: String?,
    val primary: String,
    val secondary: String? = null,
    val ringSeconds: Int = 120,
)

object RingSpecs {
    fun of(ctx: Context, id: Int, mode: String): RingSpec? {
        val s = Store(ctx)
        val who = s.personName
        val itIsTime = if (who.isBlank()) "It is time" else "$who, it is time"
        val now = formatClock(System.currentTimeMillis())
        return when (mode) {
            Alarms.MODE_TASK -> s.routine(id)?.let {
                RingSpec(it.name, itIsTime, it.timeLabel(), it.photoPath, null, "\u2713  ${s.doneWord}")
            }
            Alarms.MODE_WAIT -> s.routine(id)?.let {
                RingSpec(it.waitText.ifBlank { "Wait time is over" }, "After ${it.name}", now, null, "\u23F0", "OK", ringSeconds = 60)
            }
            Alarms.MODE_WATER -> RingSpec(
                "Glass ${s.glasses() + 1} of ${s.waterGoal}", if (who.isBlank()) "Water time" else "$who, water time",
                now, null, "\uD83D\uDCA7", "+1 glass", ringSeconds = 30)
            Alarms.MODE_FAST_OPEN -> RingSpec(
                "Eating window is open", "Fast ends now", formatMinutes(s.fastOpenMin), null, "\uD83C\uDF7D\uFE0F",
                "\u2713  I kept my fast", "I ate earlier", ringSeconds = 30)
            Alarms.MODE_FAST_CLOSE -> RingSpec(
                "Eating window closes", "Fast starts now", formatMinutes(s.fastCloseMin), null, "\uD83C\uDF19",
                "OK", ringSeconds = 30)
            else -> null
        }
    }
}
