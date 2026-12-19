package app.daypact

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.text.InputType
import android.widget.EditText
import android.widget.ScrollView
import android.widget.Toast

class SettingsActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val store = Store(this)
        val col = column()
        col.addView(text("Settings", Tokens.T_TITLE, Tokens.INK, bold = true))

        fun field(title: String, help: String, value: String, hint: String, type: Int): EditText {
            col.addView(text(title, Tokens.T_BODY, Tokens.INK, bold = true).marginTop(Tokens.S4))
            col.addView(text(help, Tokens.T_SMALL, Tokens.INK_SOFT))
            val e = EditText(this).apply {
                setText(value); this.hint = hint; textSize = Tokens.T_BODY; inputType = type
                background = rounded(Tokens.SURFACE, 12, Tokens.LINE)
                setPadding(dp(Tokens.S3), dp(Tokens.S3), dp(Tokens.S3), dp(Tokens.S3))
            }
            col.addView(e.marginTop(Tokens.S2))
            return e
        }

        val name = field("Whose phone is this?", "Shown on the big card, like \"Amma, it is time\".",
            store.personName, "Amma", InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_WORDS)
        val phone = field("Family phone number (optional)",
            "Gets an SMS when a routine is Done, or if it is not done 30 minutes after the time. Sent from this phone's own SMS.",
            store.familyPhone, "+91 98xxxxxxxx", InputType.TYPE_CLASS_PHONE)
        val word = field("Word on the button", "Use Mom's word, in her language. The check mark always shows.",
            store.doneWord, "Done", InputType.TYPE_CLASS_TEXT)

        col.addView(bigButton("Save") {
            store.personName = name.text.toString().trim()
            store.familyPhone = phone.text.toString().trim()
            store.doneWord = word.text.toString().trim()
            if (store.familyPhone.isNotBlank() &&
                checkSelfPermission(Manifest.permission.SEND_SMS) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(arrayOf(Manifest.permission.SEND_SMS), 1)
            } else {
                Toast.makeText(this, "Saved", Toast.LENGTH_SHORT).show(); finish()
            }
        }.marginTop(Tokens.S5))

        col.addView(text("Phone keeps killing the alarm?", Tokens.T_BODY, Tokens.INK, bold = true).marginTop(Tokens.S5))
        col.addView(text(
            "Some phones (Xiaomi, Redmi, Oppo, Vivo, Realme, OnePlus, Samsung) stop apps to save battery. " +
                "Open app info, then turn on Autostart and set Battery to \"No restrictions\".",
            Tokens.T_SMALL, Tokens.INK_SOFT
        ))
        col.addView(bigButton("Open app info", primary = false) {
            startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName")))
        })

        setContentView(ScrollView(this).apply { setBackgroundColor(Tokens.BG); addView(col) })
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        Toast.makeText(this, "Saved", Toast.LENGTH_SHORT).show()
        finish()
    }
}
