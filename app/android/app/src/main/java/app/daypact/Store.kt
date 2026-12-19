package app.daypact

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class Routine(
    val id: Int,
    val name: String,
    val hour: Int,
    val minute: Int,
    val photoPath: String?,
    val enabled: Boolean = true,
) {
    fun timeLabel(): String = formatTime(hour, minute)
}

/** One line in the log: a routine on a day, done or missed. */
data class LogEntry(val routineId: Int, val day: String, val status: String, val at: Long)

/**
 * Everything is stored on this phone only. No account, no server, no running cost.
 */
class Store(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("daypact", Context.MODE_PRIVATE)

    fun routines(): List<Routine> {
        val arr = JSONArray(prefs.getString("routines", "[]"))
        return (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            Routine(
                id = o.getInt("id"),
                name = o.getString("name"),
                hour = o.getInt("hour"),
                minute = o.getInt("minute"),
                photoPath = o.optString("photo").ifEmpty { null },
                enabled = o.optBoolean("enabled", true),
            )
        }.sortedBy { it.hour * 60 + it.minute }
    }

    fun routine(id: Int): Routine? = routines().firstOrNull { it.id == id }

    fun save(r: Routine) {
        val list = routines().filter { it.id != r.id } + r
        val arr = JSONArray()
        list.forEach {
            arr.put(JSONObject().apply {
                put("id", it.id); put("name", it.name); put("hour", it.hour); put("minute", it.minute)
                put("photo", it.photoPath ?: ""); put("enabled", it.enabled)
            })
        }
        prefs.edit().putString("routines", arr.toString()).apply()
    }

    fun delete(id: Int) {
        val arr = JSONArray()
        routines().filter { it.id != id }.forEach {
            arr.put(JSONObject().apply {
                put("id", it.id); put("name", it.name); put("hour", it.hour); put("minute", it.minute)
                put("photo", it.photoPath ?: ""); put("enabled", it.enabled)
            })
        }
        prefs.edit().putString("routines", arr.toString()).apply()
    }

    fun newId(): Int {
        val next = prefs.getInt("nextId", 1)
        prefs.edit().putInt("nextId", next + 1).apply()
        return next
    }

    // Log, kept for the last 60 days
    fun log(): List<LogEntry> {
        val arr = JSONArray(prefs.getString("log", "[]"))
        return (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            LogEntry(o.getInt("r"), o.getString("d"), o.getString("s"), o.getLong("t"))
        }
    }

    fun statusFor(routineId: Int, day: String): LogEntry? =
        log().lastOrNull { it.routineId == routineId && it.day == day }

    fun record(routineId: Int, day: String, status: String) {
        val cutoff = System.currentTimeMillis() - 60L * 24 * 3600 * 1000
        val kept = log().filter { it.at > cutoff && !(it.routineId == routineId && it.day == day) }
        val arr = JSONArray()
        (kept + LogEntry(routineId, day, status, System.currentTimeMillis())).forEach {
            arr.put(JSONObject().apply { put("r", it.routineId); put("d", it.day); put("s", it.status); put("t", it.at) })
        }
        prefs.edit().putString("log", arr.toString()).apply()
    }

    // Settings
    var personName: String
        get() = prefs.getString("personName", "") ?: ""
        set(v) = prefs.edit().putString("personName", v).apply()

    var familyPhone: String
        get() = prefs.getString("familyPhone", "") ?: ""
        set(v) = prefs.edit().putString("familyPhone", v).apply()

    var doneWord: String
        get() = prefs.getString("doneWord", "Done") ?: "Done"
        set(v) = prefs.edit().putString("doneWord", v.ifBlank { "Done" }).apply()

    companion object {
        const val DONE = "done"
        const val MISSED = "missed"
        fun today(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    }
}

fun formatTime(hour: Int, minute: Int): String {
    val h12 = if (hour % 12 == 0) 12 else hour % 12
    val ampm = if (hour < 12) "AM" else "PM"
    return String.format(Locale.US, "%d:%02d %s", h12, minute, ampm)
}

fun formatClock(millis: Long): String {
    val c = java.util.Calendar.getInstance().apply { timeInMillis = millis }
    return formatTime(c.get(java.util.Calendar.HOUR_OF_DAY), c.get(java.util.Calendar.MINUTE))
}
