package app.daypact

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class Routine(
    val id: Int,
    val name: String,
    val hour: Int,
    val minute: Int,
    val photoPath: String?,
    val enabled: Boolean = true,
    /** Days it rings. Bit 0 = Sunday ... bit 6 = Saturday. 127 = every day. */
    val days: Int = ALL_DAYS,
    /** Optional "then wait": after Done, ring again after this many minutes. 0 = off. */
    val waitMinutes: Int = 0,
    val waitText: String = "",
    /** Promise: pause chosen apps from the ring until the verifier unlocks. */
    val promise: Boolean = false,
) {
    fun timeLabel(): String = formatTime(hour, minute)
    fun ringsOn(dayOfWeek: Int): Boolean = days and (1 shl (dayOfWeek - 1)) != 0

    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id); put("name", name); put("hour", hour); put("minute", minute)
        put("photo", photoPath ?: ""); put("enabled", enabled); put("days", days)
        put("wait", waitMinutes); put("waitText", waitText); put("promise", promise)
    }

    companion object {
        const val ALL_DAYS = 127
        fun fromJson(o: JSONObject) = Routine(
            id = o.getInt("id"),
            name = o.getString("name"),
            hour = o.getInt("hour"),
            minute = o.getInt("minute"),
            photoPath = o.optString("photo").ifEmpty { null },
            enabled = o.optBoolean("enabled", true),
            days = o.optInt("days", ALL_DAYS),
            waitMinutes = o.optInt("wait", 0),
            waitText = o.optString("waitText", ""),
            promise = o.optBoolean("promise", false),
        )
    }
}

/** One line in the log: a routine on a day, done or missed. */
data class LogEntry(val routineId: Int, val day: String, val status: String, val at: Long)

/** One fever log line. Recorded as typed. DayPact never judges the number. */
data class FeverEntry(val at: Long, val person: String, val temp: String, val unit: String, val medicine: String, val note: String)

/**
 * Everything is stored on this phone only. No account, no server, no running cost.
 */
class Store(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("daypact", Context.MODE_PRIVATE)

    // ---------- Routines ----------
    fun routines(): List<Routine> {
        val arr = JSONArray(prefs.getString("routines", "[]"))
        return (0 until arr.length()).map { Routine.fromJson(arr.getJSONObject(it)) }
            .sortedBy { it.hour * 60 + it.minute }
    }

    fun routine(id: Int): Routine? = routines().firstOrNull { it.id == id }

    private fun writeRoutines(list: List<Routine>) {
        val arr = JSONArray(); list.forEach { arr.put(it.toJson()) }
        prefs.edit().putString("routines", arr.toString()).apply()
    }

    fun save(r: Routine) = writeRoutines(routines().filter { it.id != r.id } + r)
    fun delete(id: Int) = writeRoutines(routines().filter { it.id != id })

    fun newId(): Int {
        val next = prefs.getInt("nextId", 1)
        prefs.edit().putInt("nextId", next + 1).apply()
        return next
    }

    // ---------- Done / not done log, kept 60 days ----------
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

    // ---------- Water ----------
    var waterOn: Boolean
        get() = prefs.getBoolean("waterOn", false)
        set(v) = prefs.edit().putBoolean("waterOn", v).apply()
    var waterGoal: Int
        get() = prefs.getInt("waterGoal", 8)
        set(v) = prefs.edit().putInt("waterGoal", v).apply()
    var waterStartHour: Int
        get() = prefs.getInt("waterStart", 8)
        set(v) = prefs.edit().putInt("waterStart", v).apply()
    var waterEndHour: Int
        get() = prefs.getInt("waterEnd", 20)
        set(v) = prefs.edit().putInt("waterEnd", v).apply()
    var waterEveryMinutes: Int
        get() = prefs.getInt("waterEvery", 90)
        set(v) = prefs.edit().putInt("waterEvery", v).apply()

    fun glasses(day: String = today()): Int = prefs.getInt("water_$day", 0)
    fun addGlass(day: String = today()) = prefs.edit().putInt("water_$day", glasses(day) + 1).apply()
    fun removeGlass(day: String = today()) = prefs.edit().putInt("water_$day", maxOf(0, glasses(day) - 1)).apply()

    // ---------- Fasting (eating window) ----------
    var fastOn: Boolean
        get() = prefs.getBoolean("fastOn", false)
        set(v) = prefs.edit().putBoolean("fastOn", v).apply()
    var fastOpenMin: Int      // minutes after midnight when eating may start
        get() = prefs.getInt("fastOpen", 12 * 60)
        set(v) = prefs.edit().putInt("fastOpen", v).apply()
    var fastCloseMin: Int     // minutes after midnight when eating stops
        get() = prefs.getInt("fastClose", 20 * 60)
        set(v) = prefs.edit().putInt("fastClose", v).apply()

    // ---------- Fever log, kept 90 days ----------
    fun fever(): List<FeverEntry> {
        val arr = JSONArray(prefs.getString("fever", "[]"))
        return (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            FeverEntry(o.getLong("t"), o.optString("p"), o.optString("temp"), o.optString("u", "°C"), o.optString("m"), o.optString("n"))
        }.sortedByDescending { it.at }
    }

    fun addFever(e: FeverEntry) {
        val cutoff = System.currentTimeMillis() - 90L * 24 * 3600 * 1000
        val arr = JSONArray()
        (fever().filter { it.at > cutoff } + e).forEach {
            arr.put(JSONObject().apply {
                put("t", it.at); put("p", it.person); put("temp", it.temp); put("u", it.unit); put("m", it.medicine); put("n", it.note)
            })
        }
        prefs.edit().putString("fever", arr.toString()).apply()
    }

    fun deleteFever(at: Long) {
        val arr = JSONArray()
        fever().filter { it.at != at }.forEach {
            arr.put(JSONObject().apply {
                put("t", it.at); put("p", it.person); put("temp", it.temp); put("u", it.unit); put("m", it.medicine); put("n", it.note)
            })
        }
        prefs.edit().putString("fever", arr.toString()).apply()
    }

    var feverUnit: String
        get() = prefs.getString("feverUnit", "°C") ?: "°C"
        set(v) = prefs.edit().putString("feverUnit", v).apply()

    // ---------- Promise (pause apps until the verifier unlocks) ----------
    var pausedApps: Set<String>
        get() = prefs.getStringSet("pausedApps", emptySet()) ?: emptySet()
        set(v) = prefs.edit().putStringSet("pausedApps", v).apply()
    var verifierName: String
        get() = prefs.getString("verifierName", "") ?: ""
        set(v) = prefs.edit().putString("verifierName", v).apply()
    var autoOpenMinutes: Int
        get() = prefs.getInt("autoOpen", 45)
        set(v) = prefs.edit().putInt("autoOpen", v.coerceIn(45, 60)).apply()

    fun setVerifierPassword(p: String) = prefs.edit().putString("passHash", hash(p)).apply()
    fun hasVerifierPassword() = !prefs.getString("passHash", "").isNullOrEmpty()
    fun checkVerifierPassword(p: String) = hasVerifierPassword() && prefs.getString("passHash", "") == hash(p)

    /** The pause running now: which routine, and when it opens by itself. */
    var pauseRoutineId: Int
        get() = prefs.getInt("pauseRoutine", -1)
        set(v) = prefs.edit().putInt("pauseRoutine", v).apply()
    var pauseEndsAt: Long
        get() = prefs.getLong("pauseEnds", 0)
        set(v) = prefs.edit().putLong("pauseEnds", v).apply()

    fun pauseActive(): Boolean = pauseRoutineId != -1 && System.currentTimeMillis() < pauseEndsAt

    private fun hash(p: String): String =
        MessageDigest.getInstance("SHA-256").digest(("daypact:" + p.trim()).toByteArray())
            .joinToString("") { "%02x".format(it) }

    // ---------- Settings ----------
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
        const val KEPT = "kept"
        const val BROKE = "broke"
        fun today(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        fun dayKey(millis: Long): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(millis))
    }
}

fun formatTime(hour: Int, minute: Int): String {
    val h12 = if (hour % 12 == 0) 12 else hour % 12
    val ampm = if (hour < 12) "AM" else "PM"
    return String.format(Locale.US, "%d:%02d %s", h12, minute, ampm)
}

fun formatMinutes(m: Int): String = formatTime((m / 60) % 24, m % 60)

fun formatClock(millis: Long): String {
    val c = Calendar.getInstance().apply { timeInMillis = millis }
    return formatTime(c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE))
}

fun nowMinutes(): Int {
    val c = Calendar.getInstance()
    return c.get(Calendar.HOUR_OF_DAY) * 60 + c.get(Calendar.MINUTE)
}
