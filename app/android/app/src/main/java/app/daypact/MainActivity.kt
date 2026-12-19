package app.daypact

import android.Manifest
import android.app.Activity
import android.app.NotificationManager
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/**
 * Home screen. For the family member who sets things up, and for checking today.
 */
class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        RingService.ensureChannel(this)
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1)
        }
        Alarms.scheduleAll(this)
    }

    override fun onResume() {
        super.onResume()
        visible = true
        render()
    }

    override fun onPause() {
        visible = false
        super.onPause()
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        render()
    }

    private fun render() {
        val store = Store(this)
        val routines = store.routines()
        val col = column()

        col.addView(text("DayPact", Tokens.T_TITLE, Tokens.INK, bold = true))
        val who = store.personName
        col.addView(text(if (who.isBlank()) "Routines on this phone" else "Routines for $who", Tokens.T_SMALL, Tokens.INK_SOFT))

        problems().forEach { (msg, fix) ->
            col.addView(card().apply {
                background = rounded(Tokens.RED_SOFT, stroke = Tokens.RED)
                addView(text(msg, Tokens.T_SMALL, Tokens.RED, bold = true))
                addView(text("Tap to fix", Tokens.T_SMALL, Tokens.RED))
                setOnClickListener { fix() }
            })
        }

        col.addView(text("Today", Tokens.T_BODY, Tokens.INK, bold = true).marginTop(Tokens.S4))
        if (routines.isEmpty()) {
            col.addView(card().apply {
                addView(text("No routines yet.", Tokens.T_BODY))
                addView(text("Add one: what to take, what time, and a photo.", Tokens.T_SMALL, Tokens.INK_SOFT))
            })
        }
        val today = Store.today()
        val dow = Calendar.getInstance().get(Calendar.DAY_OF_WEEK)
        routines.filter { it.ringsOn(dow) }.forEach { r -> col.addView(routineRow(r, store.statusFor(r.id, today))) }
        routines.filterNot { it.ringsOn(dow) }.takeIf { it.isNotEmpty() }?.let { rest ->
            col.addView(text("Not today: " + rest.joinToString(", ") { it.name }, Tokens.T_SMALL, Tokens.INK_SOFT).marginTop(Tokens.S2))
        }

        col.addView(bigButton("+  Add routine") {
            startActivity(Intent(this, EditRoutineActivity::class.java))
        })

        // Other routines: water, fasting, fever log, promise
        col.addView(text("More", Tokens.T_BODY, Tokens.INK, bold = true).marginTop(Tokens.S5))
        col.addView(moduleRow("\uD83D\uDCA7", "Water",
            if (store.waterOn) "${store.glasses()} of ${store.waterGoal} glasses today" else "Off", WaterActivity::class.java))
        col.addView(moduleRow("\uD83C\uDF7D\uFE0F", "Fasting",
            if (store.fastOn) FastActivity.status(store).let { "${it.first}. ${it.second}" } else "Off", FastActivity::class.java))
        val lastFever = store.fever().firstOrNull()
        col.addView(moduleRow("\uD83C\uDF21\uFE0F", "Fever log",
            lastFever?.let { "Last: ${formatClock(it.at)} ${it.person}".trim() } ?: "No entries", FeverActivity::class.java))
        col.addView(moduleRow("\u23F8", "Promise",
            if (store.pauseActive()) "Paused until ${formatClock(store.pauseEndsAt)}" else "Pause apps until done", PromiseActivity::class.java))
        if (routines.isNotEmpty()) {
            col.addView(bigButton("Test ring now", primary = false) {
                RingService.start(this, routines.first().id, Done.TEST_DAY)
            })
        }
        col.addView(bigButton("Settings", primary = false) {
            startActivity(Intent(this, SettingsActivity::class.java))
        })

        if (routines.isNotEmpty()) {
            col.addView(text("Last 7 days", Tokens.T_BODY, Tokens.INK, bold = true).marginTop(Tokens.S5))
            col.addView(history(store, routines))
        }

        col.addView(text(
            "DayPact only records and shows. It does not give medical advice.",
            Tokens.T_SMALL, Tokens.INK_SOFT
        ).marginTop(Tokens.S5))

        setContentView(ScrollView(this).apply {
            setBackgroundColor(Tokens.BG)
            addView(col)
        })
    }

    private fun routineRow(r: Routine, entry: LogEntry?): View {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = rounded(Tokens.SURFACE, stroke = Tokens.LINE)
            setPadding(dp(Tokens.S3), dp(Tokens.S3), dp(Tokens.S3), dp(Tokens.S3))
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                topMargin = dp(Tokens.S2 + Tokens.S1)
            }
            setOnClickListener {
                startActivity(Intent(this@MainActivity, EditRoutineActivity::class.java).putExtra(Alarms.EXTRA_ID, r.id))
            }
        }
        val thumb = ImageView(this).apply {
            scaleType = ImageView.ScaleType.CENTER_CROP
            background = rounded(Tokens.BG, 12)
            clipToOutline = true
            layoutParams = LinearLayout.LayoutParams(dp(64), dp(64))
            r.photoPath?.let { Photos.load(it, 200) }?.let { setImageBitmap(it) }
        }
        row.addView(thumb)

        val mid = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(Tokens.S3), 0, dp(Tokens.S2), 0)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            addView(text(r.name, Tokens.T_BODY, Tokens.INK, bold = true))
            addView(text(r.timeLabel() + if (!r.enabled) "  (off)" else "", Tokens.T_SMALL, Tokens.INK_SOFT))
        }
        row.addView(mid)

        val now = Calendar.getInstance()
        val passed = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE) >= r.hour * 60 + r.minute
        val (label, color, fill) = when {
            entry?.status == Store.DONE -> Triple("Done ${formatClock(entry.at)}", Tokens.GREEN, Tokens.GREEN_SOFT)
            entry?.status == Store.MISSED -> Triple("Not done", Tokens.RED, Tokens.RED_SOFT)
            passed -> Triple("Waiting", Tokens.AMBER, Tokens.BG)
            else -> Triple("Later", Tokens.INK_SOFT, Tokens.BG)
        }
        row.addView(TextView(this).apply {
            text = label
            textSize = Tokens.T_SMALL
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(color)
            background = rounded(fill, 999)
            setPadding(dp(12), dp(6), dp(12), dp(6))
        })
        return row
    }

    private fun moduleRow(icon: String, title: String, sub: String, target: Class<*>): View =
        LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = rounded(Tokens.SURFACE, stroke = Tokens.LINE)
            setPadding(dp(Tokens.S3), dp(Tokens.S3), dp(Tokens.S3), dp(Tokens.S3))
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                topMargin = dp(Tokens.S2 + Tokens.S1)
            }
            addView(text(icon, Tokens.T_TITLE).apply { layoutParams = LinearLayout.LayoutParams(dp(48), LinearLayout.LayoutParams.WRAP_CONTENT) })
            addView(LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                addView(text(title, Tokens.T_BODY, Tokens.INK, bold = true))
                addView(text(sub, Tokens.T_SMALL, Tokens.INK_SOFT))
            })
            addView(text("\u203A", Tokens.T_TITLE, Tokens.INK_SOFT))
            setOnClickListener { startActivity(Intent(this@MainActivity, target)) }
        }

    /** One line per day: 3 of 4 done, plus which were not done. */
    private fun history(store: Store, routines: List<Routine>): View {
        val box = card()
        val fmtKey = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val fmtShow = SimpleDateFormat("EEE d MMM", Locale.getDefault())
        val log = store.log()
        for (back in 1..7) {
            val c = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -back) }
            val key = fmtKey.format(c.time)
            val dayLog = log.filter { it.day == key }
            if (dayLog.isEmpty()) continue
            val done = dayLog.count { it.status == Store.DONE }
            val missedNames = dayLog.filter { it.status == Store.MISSED }
                .mapNotNull { e -> routines.firstOrNull { it.id == e.routineId }?.name }
            val line = "${fmtShow.format(c.time)}:  $done done" +
                if (missedNames.isEmpty()) "" else ",  not done: ${missedNames.joinToString(", ")}"
            box.addView(text(line, Tokens.T_SMALL, if (missedNames.isEmpty()) Tokens.INK else Tokens.RED).marginTop(Tokens.S1))
        }
        if (box.childCount == 0) box.addView(text("Nothing yet. It fills in day by day.", Tokens.T_SMALL, Tokens.INK_SOFT))
        return box
    }

    /** Things that would stop the phone from ringing, each with a fix. */
    private fun problems(): List<Pair<String, () -> Unit>> {
        val list = mutableListOf<Pair<String, () -> Unit>>()
        val appSettings = {
            startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName")))
        }
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            list += "Notifications are off. The card cannot show." to appSettings
        }
        if (!Alarms.canRingOnTime(this)) {
            list += "Alarms are off. It may ring late." to {
                startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:$packageName")))
            }
        }
        if (Build.VERSION.SDK_INT >= 34 &&
            !getSystemService(NotificationManager::class.java).canUseFullScreenIntent()) {
            list += "Full screen card is off. Only a small notice will show." to {
                startActivity(Intent(Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT, Uri.parse("package:$packageName")))
            }
        }
        val store = Store(this)
        if (store.routines().any { it.promise } && !Promise.serviceEnabled(this)) {
            list += "Promise is on for a routine, but app pausing is not allowed yet." to {
                startActivity(Intent(this, PromiseActivity::class.java))
            }
        }
        if (store.familyPhone.isNotBlank() && !Family.canSend(this)) {
            list += "SMS to family is not allowed yet." to {
                requestPermissions(arrayOf(Manifest.permission.SEND_SMS), 2)
            }
        }
        return list
    }

    companion object {
        @Volatile var visible = false
    }
}
