package app.daypact

import android.app.Activity
import android.app.TimePickerDialog
import android.content.ContentValues
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.text.InputType
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Toast

/**
 * Add or change one routine: what, what time, and a photo. Done once by a family member.
 */
class EditRoutineActivity : Activity() {

    private lateinit var store: Store
    private var id = -1
    private var hour = 8
    private var minute = 0
    private var photoPath: String? = null
    private var enabled = true
    private var days = Routine.ALL_DAYS
    private var waitMinutes = 0
    private var promise = false
    private lateinit var waitText: EditText
    private var cameraUri: Uri? = null

    private lateinit var nameField: EditText
    private lateinit var timeButton: android.widget.Button
    private lateinit var preview: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        store = Store(this)
        val existing = store.routine(intent.getIntExtra(Alarms.EXTRA_ID, -1))
        if (existing != null) {
            id = existing.id; hour = existing.hour; minute = existing.minute
            photoPath = existing.photoPath; enabled = existing.enabled
            days = existing.days; waitMinutes = existing.waitMinutes; promise = existing.promise
        }
        build(existing)
    }

    private fun build(existing: Routine?) {
        val col = column()
        col.addView(text(if (existing == null) "New routine" else "Change routine", Tokens.T_TITLE, Tokens.INK, bold = true))

        col.addView(text("What", Tokens.T_BODY, Tokens.INK, bold = true).marginTop(Tokens.S4))
        col.addView(text("Use the words Mom uses. Any language.", Tokens.T_SMALL, Tokens.INK_SOFT))
        nameField = EditText(this).apply {
            setText(existing?.name ?: "")
            hint = "Thyroid tablet"
            textSize = Tokens.T_BODY
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
            background = rounded(Tokens.SURFACE, 12, Tokens.LINE)
            setPadding(dp(Tokens.S3), dp(Tokens.S3), dp(Tokens.S3), dp(Tokens.S3))
        }
        col.addView(nameField.marginTop(Tokens.S2))

        col.addView(text("Time", Tokens.T_BODY, Tokens.INK, bold = true).marginTop(Tokens.S4))
        timeButton = bigButton(formatTime(hour, minute), primary = false) {
            TimePickerDialog(this, { _, h, m ->
                hour = h; minute = m; timeButton.text = formatTime(h, m)
            }, hour, minute, false).show()
        }
        col.addView(timeButton)
        col.addView(text("Days", Tokens.T_SMALL, Tokens.INK_SOFT).marginTop(Tokens.S3))
        col.addView(dayPicker(days) { days = it })

        col.addView(text("Photo", Tokens.T_BODY, Tokens.INK, bold = true).marginTop(Tokens.S4))
        col.addView(text("Photo of the tablet strip, glass or plate. Mom sees this big.", Tokens.T_SMALL, Tokens.INK_SOFT))
        preview = ImageView(this).apply {
            scaleType = ImageView.ScaleType.CENTER_CROP
            background = rounded(Tokens.SURFACE, 16, Tokens.LINE)
            clipToOutline = true
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(200)).apply {
                topMargin = dp(Tokens.S2)
            }
        }
        showPreview()
        col.addView(preview)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            col.addView(bigButton("Take photo", primary = false) { takePhoto() })
        }
        col.addView(bigButton("Choose from gallery", primary = false) {
            startActivityForResult(Intent(Intent.ACTION_GET_CONTENT).setType("image/*"), REQ_PICK)
        })

        col.addView(section("Then wait (optional)",
            "After Done, ring again after the minutes you set. For example, the gap your doctor told you before food."))
        col.addView(stepper("Wait", waitMinutes, 5, 0, 240, { if (it == 0) "Off" else "$it minutes" }) { waitMinutes = it })
        waitText = input(existing?.waitText ?: "", "What to say then, e.g. You can eat now", InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES)
        col.addView(waitText)

        col.addView(switchRow("Promise", "Pause your chosen apps from this time until your verifier unlocks. Set it up in Promise.", promise) { promise = it })

        if (existing != null) {
            col.addView(bigButton(if (enabled) "Turn off for now" else "Turn on", primary = false) {
                enabled = !enabled; save()
            }.marginTop(Tokens.S4))
        }

        col.addView(bigButton("Save") { save() }.marginTop(Tokens.S5))

        if (existing != null) {
            col.addView(bigButton("Delete", primary = false) {
                Alarms.cancel(this, existing.id)
                store.delete(existing.id)
                finish()
            })
        }

        setContentView(ScrollView(this).apply { setBackgroundColor(Tokens.BG); addView(col) })
    }

    private fun showPreview() {
        val bmp = photoPath?.let { Photos.load(it, 800) }
        if (bmp != null) preview.setImageBitmap(bmp) else preview.setImageDrawable(null)
    }

    /** Camera writes into the phone's Pictures; we copy it in, then remove that copy. */
    private fun takePhoto() {
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, "daypact_${System.currentTimeMillis()}.jpg")
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
        }
        cameraUri = contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
        try {
            startActivityForResult(Intent(MediaStore.ACTION_IMAGE_CAPTURE).putExtra(MediaStore.EXTRA_OUTPUT, cameraUri), REQ_CAMERA)
        } catch (_: Exception) {
            Toast.makeText(this, "No camera app found", Toast.LENGTH_LONG).show()
        }
    }

    @Deprecated("Simple and enough here")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        val uri = when (requestCode) {
            REQ_PICK -> data?.data
            REQ_CAMERA -> cameraUri
            else -> null
        }
        if (resultCode == RESULT_OK && uri != null) {
            if (id == -1) id = store.newId()
            val path = Photos.importFrom(this, uri, id)
            if (path != null) { photoPath = path; showPreview() }
            else Toast.makeText(this, "Could not read that photo", Toast.LENGTH_LONG).show()
        }
        if (requestCode == REQ_CAMERA) cameraUri?.let { try { contentResolver.delete(it, null, null) } catch (_: Exception) {} }
    }

    private fun save() {
        val name = nameField.text.toString().trim()
        if (name.isEmpty()) {
            Toast.makeText(this, "Write what it is first", Toast.LENGTH_LONG).show(); return
        }
        if (id == -1) id = store.newId()
        val r = Routine(id, name, hour, minute, photoPath, enabled, days, waitMinutes,
            waitText.text.toString().trim(), promise)
        store.save(r)
        Alarms.schedule(this, r)
        Toast.makeText(this, if (enabled) "Saved. It will ring at ${r.timeLabel()}" else "Saved. Turned off", Toast.LENGTH_LONG).show()
        finish()
    }

    companion object {
        private const val REQ_PICK = 1
        private const val REQ_CAMERA = 2
    }
}
