package app.daypact

import android.app.Activity
import android.content.Intent
import android.text.InputType
import android.widget.LinearLayout
import android.widget.Toast
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Fever log. Records what was measured and given, with the time. Share to WhatsApp so the
 * other parent sees it. DayPact never says if a number is high or normal.
 */
class FeverActivity : Activity() {
    override fun onResume() { super.onResume(); render() }

    private fun render() {
        val s = Store(this)
        val col = column()
        col.addView(text("Fever log", Tokens.T_TITLE, Tokens.INK, bold = true))
        col.addView(text("Records only. For advice, ask your doctor.", Tokens.T_SMALL, Tokens.INK_SOFT))

        val last = s.fever().firstOrNull()
        col.addView(section("Who"))
        val who = input(last?.person ?: "", "Child's name", InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_WORDS)
        col.addView(who)

        col.addView(section("Temperature"))
        val unitRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val temp = input("", "e.g. 38.2", InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL).apply {
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { topMargin = dp(Tokens.S2) }
        }
        unitRow.addView(temp)
        unitRow.addView(bigButton(s.feverUnit, primary = false, heightDp = 60) {
            s.feverUnit = if (s.feverUnit == "°C") "°F" else "°C"; render()
        }.apply {
            layoutParams = LinearLayout.LayoutParams(dp(88), dp(60)).apply { marginStart = dp(Tokens.S2); topMargin = dp(Tokens.S2) }
        })
        col.addView(unitRow)

        col.addView(section("Medicine given (optional)", "Write what the doctor told you, as it is."))
        val med = input("", "Name and amount", InputType.TYPE_CLASS_TEXT)
        col.addView(med)
        col.addView(section("Note (optional)"))
        val note = input("", "e.g. ate a little, slept", InputType.TYPE_CLASS_TEXT)
        col.addView(note)

        col.addView(bigButton("Save now (${formatClock(System.currentTimeMillis())})") {
            if (temp.text.isBlank() && med.text.isBlank()) {
                Toast.makeText(this, "Add a temperature or a medicine", Toast.LENGTH_LONG).show(); return@bigButton
            }
            s.addFever(FeverEntry(System.currentTimeMillis(), who.text.toString().trim(), temp.text.toString().trim(),
                s.feverUnit, med.text.toString().trim(), note.text.toString().trim()))
            Toast.makeText(this, "Saved", Toast.LENGTH_SHORT).show()
            render()
        }.marginTop(Tokens.S4))

        val entries = s.fever()
        if (entries.isNotEmpty()) {
            col.addView(bigButton("Share last 24 hours on WhatsApp", primary = false) { share(entries) })
            col.addView(section("History"))
            entries.take(50).forEach { e ->
                col.addView(card().apply {
                    addView(text("${when_(e.at)}  ${e.person}", Tokens.T_SMALL, Tokens.INK_SOFT))
                    if (e.temp.isNotBlank()) addView(text("${e.temp} ${e.unit}", Tokens.T_TITLE, Tokens.INK, bold = true))
                    if (e.medicine.isNotBlank()) addView(text("Given: ${e.medicine}", Tokens.T_BODY))
                    if (e.note.isNotBlank()) addView(text(e.note, Tokens.T_SMALL, Tokens.INK_SOFT))
                    setOnLongClickListener {
                        s.deleteFever(e.at); Toast.makeText(context, "Deleted", Toast.LENGTH_SHORT).show(); render(); true
                    }
                })
            }
            col.addView(text("Long press a line to delete it.", Tokens.T_SMALL, Tokens.INK_SOFT).marginTop(Tokens.S3))
        }
        screen(col)
    }

    private fun when_(t: Long) = SimpleDateFormat("EEE d MMM, h:mm a", Locale.getDefault()).format(Date(t))

    private fun share(all: List<FeverEntry>) {
        val since = System.currentTimeMillis() - 24L * 3600_000
        val lines = all.filter { it.at >= since }.sortedBy { it.at }.joinToString("\n") { e ->
            listOfNotNull(
                when_(e.at),
                e.person.ifBlank { null },
                e.temp.ifBlank { null }?.let { "$it ${e.unit}" },
                e.medicine.ifBlank { null }?.let { "given $it" },
                e.note.ifBlank { null },
            ).joinToString(", ")
        }.ifBlank { "No entries in the last 24 hours." }
        val text = "Fever log (last 24 hours)\n$lines\n\nSent from DayPact"
        val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text)
        val wa = Intent(send).setPackage("com.whatsapp")
        try { startActivity(wa) } catch (_: Exception) { startActivity(Intent.createChooser(send, "Share")) }
    }
}
