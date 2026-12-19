package app.daypact

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.widget.Toast

/** Covers a paused app. Shows how to open it: verifier password, or wait. */
class PauseActivity : Activity() {
    override fun onResume() { super.onResume(); render() }

    private fun render() {
        val s = Store(this)
        if (!s.pauseActive()) { finish(); return }
        val r = s.routine(s.pauseRoutineId)
        val col = column().apply { gravity = Gravity.CENTER_HORIZONTAL }
        col.addView(text("\u23F8", 72f).apply { gravity = Gravity.CENTER })
        col.addView(text("Paused for now", Tokens.T_TITLE, Tokens.INK, bold = true).apply { gravity = Gravity.CENTER })
        col.addView(text("Your promise: ${r?.name ?: "your routine"}", Tokens.T_BODY, Tokens.INK).apply { gravity = Gravity.CENTER }.marginTop(Tokens.S2))
        col.addView(text("Opens by itself at ${formatClock(s.pauseEndsAt)}", Tokens.T_BODY, Tokens.INK_SOFT).apply { gravity = Gravity.CENTER })

        if (r != null && s.statusFor(r.id, Store.today())?.status != Store.DONE) {
            col.addView(bigButton("\u2713  ${s.doneWord}") {
                Done.primary(this, r.id, Store.today(), Alarms.MODE_TASK); render()
            }.marginTop(Tokens.S4))
        }

        val who = s.verifierName.ifBlank { "Verifier" }
        col.addView(section("$who: type the secret password"))
        val pass = input("", "Secret password", InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD)
        col.addView(pass)
        col.addView(bigButton("Unlock", primary = false) {
            if (Promise.unlock(this, pass.text.toString())) {
                Toast.makeText(this, "Unlocked", Toast.LENGTH_SHORT).show(); finish()
            } else Toast.makeText(this, "Wrong password", Toast.LENGTH_SHORT).show()
        })
        col.addView(bigButton("Go to home screen", primary = false) {
            startActivity(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            finish()
        })
        col.addView(text("Calls, SMS and Settings always work. You can always remove DayPact.",
            Tokens.T_SMALL, Tokens.INK_SOFT).apply { gravity = Gravity.CENTER }.marginTop(Tokens.S4))
        screen(col)
    }

    @Deprecated("Back goes home, not into the paused app")
    override fun onBackPressed() {
        startActivity(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        finish()
    }
}
