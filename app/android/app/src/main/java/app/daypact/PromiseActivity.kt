package app.daypact

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import android.text.InputType
import android.widget.CheckBox
import android.widget.Toast

/**
 * Promise setup. Only set this up on your own phone, for yourself.
 */
class PromiseActivity : Activity() {
    override fun onResume() { super.onResume(); render() }

    private fun render() {
        val s = Store(this)
        val col = column()
        col.addView(text("Promise", Tokens.T_TITLE, Tokens.INK, bold = true))
        col.addView(text(
            "Pause apps that distract you, until your routine is done. Your verifier unlocks it. " +
                "If they are away, it opens by itself. Only set this up on your own phone.",
            Tokens.T_SMALL, Tokens.INK_SOFT))

        if (s.pauseActive()) {
            col.addView(card().apply {
                background = rounded(Tokens.RED_SOFT, stroke = Tokens.RED)
                val r = s.routine(s.pauseRoutineId)
                addView(text("Paused now", Tokens.T_BODY, Tokens.RED, bold = true))
                addView(text("Until ${r?.name ?: "routine"} is checked. Opens by itself at ${formatClock(s.pauseEndsAt)}.", Tokens.T_SMALL, Tokens.RED))
                setOnClickListener { startActivity(Intent(context, PauseActivity::class.java)) }
            })
        }

        // Step 1: permission
        val on = Promise.serviceEnabled(this)
        col.addView(section("1. Allow DayPact to see which app is open",
            "It only sees the app's name, never what is inside. " +
                "If Android says \"Restricted setting\": open App info, tap the 3 dots, then \"Allow restricted settings\"."))
        col.addView(bigButton(if (on) "\u2713  Allowed" else "Open Accessibility settings", primary = !on) {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        })
        if (!on) col.addView(bigButton("Open App info", primary = false) {
            startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName")))
        })

        // Step 2: apps
        col.addView(section("2. Apps to pause", "Calls, SMS, Settings and DayPact are never paused."))
        col.addView(bigButton("Choose apps (${s.pausedApps.size})", primary = false) { chooseApps() })

        // Step 3: verifier
        col.addView(section("3. Verifier", "Someone you trust. They make a secret password and type it on your phone, or tell it to you."))
        val name = input(s.verifierName, "Verifier's name", InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_WORDS)
        col.addView(name)
        col.addView(bigButton(if (s.hasVerifierPassword()) "Change secret password" else "Verifier: set secret password", primary = false) {
            s.verifierName = name.text.toString().trim(); setPassword()
        })

        // Step 4: auto open
        col.addView(section("4. Opens by itself after"))
        col.addView(stepper("If the verifier is away", s.autoOpenMinutes, 5, 45, 60, { "$it minutes" }) { s.autoOpenMinutes = it })

        col.addView(section("5. Turn it on for a routine", "Open a routine and switch on \"Promise\"."))
        col.addView(bigButton("Save", primary = true) {
            s.verifierName = name.text.toString().trim()
            Toast.makeText(this, "Saved", Toast.LENGTH_SHORT).show(); finish()
        }.marginTop(Tokens.S4))
        screen(col)
    }

    private fun setPassword() {
        val p1 = input("", "Secret password", InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD)
        AlertDialog.Builder(this)
            .setTitle("Verifier: type a secret password")
            .setMessage("Keep it secret. Share it only if you want to.")
            .setView(column(Tokens.S3).apply { addView(p1) })
            .setPositiveButton("Save") { _, _ ->
                val p = p1.text.toString()
                if (p.trim().length < 4) Toast.makeText(this, "Use at least 4 characters", Toast.LENGTH_LONG).show()
                else { Store(this).setVerifierPassword(p); Toast.makeText(this, "Password saved", Toast.LENGTH_SHORT).show(); render() }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun chooseApps() {
        val s = Store(this)
        val pm = packageManager
        val skip = Promise.essentials(this)
        val apps = pm.queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), PackageManager.MATCH_ALL)
            .map { it.activityInfo.packageName to it.loadLabel(pm).toString() }
            .filter { it.first !in skip }
            .distinctBy { it.first }
            .sortedBy { it.second.lowercase() }
        val chosen = s.pausedApps.toMutableSet()
        val list = column(Tokens.S3)
        apps.forEach { (pkg, label) ->
            list.addView(CheckBox(this).apply {
                text = label; textSize = Tokens.T_BODY; isChecked = pkg in chosen
                setOnCheckedChangeListener { _, c -> if (c) chosen += pkg else chosen -= pkg }
            })
        }
        AlertDialog.Builder(this)
            .setTitle("Apps to pause")
            .setView(android.widget.ScrollView(this).apply { addView(list) })
            .setPositiveButton("Save") { _, _ -> s.pausedApps = chosen; render() }
            .setNegativeButton("Cancel", null)
            .show()
    }
}
