package app.daypact

import android.app.Activity
import android.content.Intent
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Outline
import android.graphics.Typeface
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewOutlineProvider
import android.view.WindowManager
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout

/**
 * The big card Mom sees. One photo, one name, one huge Done button. No typing.
 */
class RingActivity : Activity() {

    private var id = -1
    private var day = ""
    private var mode = Alarms.MODE_TASK

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        wakeOverLockScreen()
        load(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        load(intent)
    }

    @Suppress("DEPRECATION")
    private fun wakeOverLockScreen() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            window.addFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON)
        }
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }

    private fun load(i: Intent) {
        id = i.getIntExtra(Alarms.EXTRA_ID, -1)
        day = i.getStringExtra(Alarms.EXTRA_DAY) ?: Store.today()
        mode = i.getStringExtra(Alarms.EXTRA_MODE) ?: Alarms.MODE_TASK
        val spec = RingSpecs.of(this, id, mode)
        if (spec == null) { finish(); return }
        setContentView(build(spec))
    }

    private fun build(r: RingSpec): View {
        val root = column(Tokens.S4).apply {
            setBackgroundColor(Tokens.BG)
            gravity = Gravity.CENTER_HORIZONTAL
        }

        root.addView(text(r.lead, Tokens.T_BODY, Tokens.INK_SOFT).apply {
            gravity = Gravity.CENTER
        })
        root.addView(text(r.timeText, Tokens.T_HUGE, Tokens.INK, bold = true).apply {
            gravity = Gravity.CENTER
        })

        // Photo of the tablet strip / glass / plate. Takes the free space.
        val photo = ImageView(this).apply {
            scaleType = ImageView.ScaleType.CENTER_CROP
            background = rounded(Tokens.SURFACE, 24, Tokens.LINE)
            clipToOutline = true
            outlineProvider = object : ViewOutlineProvider() {
                override fun getOutline(v: View, o: Outline) = o.setRoundRect(0, 0, v.width, v.height, dp(24).toFloat())
            }
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f).apply {
                topMargin = dp(Tokens.S4)
            }
        }
        val bmp = r.photoPath?.let { Photos.load(it, 1400) }
        if (bmp != null) {
            photo.setImageBitmap(bmp); root.addView(photo)
        } else if (r.emoji != null) {
            root.addView(text(r.emoji, 120f).apply {
                gravity = Gravity.CENTER
                background = rounded(Tokens.SURFACE, 24, Tokens.LINE)
                layoutParams = photo.layoutParams
            })
        } else {
            photo.setImageResource(R.drawable.ic_bell)
            photo.scaleType = ImageView.ScaleType.CENTER_INSIDE
            photo.setColorFilter(Tokens.LINE)
            root.addView(photo)
        }

        root.addView(text(r.title, Tokens.T_HUGE, Tokens.INK, bold = true).apply {
            gravity = Gravity.CENTER
            maxLines = 3
        }.marginTop(Tokens.S4))

        // The one button. Huge, green, check mark first so the word matters less.
        root.addView(Button(this).apply {
            text = r.primary
            isAllCaps = false
            textSize = if (r.primary.length > 12) 28f else 36f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            stateListAnimator = null
            background = rounded(Tokens.GREEN, 28)
            contentDescription = r.primary
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(128)).apply {
                topMargin = dp(Tokens.S4)
            }
            setOnClickListener { tap(primary = true) }
        })
        if (r.secondary != null) {
            root.addView(bigButton(r.secondary, primary = false) { tap(primary = false) })
        }
        return root
    }

    private fun tap(primary: Boolean) {
        if (primary) Done.primary(this, id, day, mode) else Done.secondary(this, id, day, mode)
        // Show the next ringing routine if two were due together, else close.
        val next = RingService.active(this).firstOrNull()
        if (next != null) {
            load(Intent().putExtra(Alarms.EXTRA_ID, next.id).putExtra(Alarms.EXTRA_DAY, next.day).putExtra(Alarms.EXTRA_MODE, next.mode))
        } else {
            setContentView(column().apply {
                setBackgroundColor(Tokens.GREEN_SOFT)
                gravity = Gravity.CENTER
                addView(text("\u2713", 96f, Tokens.GREEN, bold = true).apply { gravity = Gravity.CENTER })
                addView(text("Saved", Tokens.T_HUGE, Tokens.GREEN, bold = true).apply { gravity = Gravity.CENTER })
            })
            window.decorView.postDelayed({ finishAndRemoveTask() }, 1500)
        }
    }
}
