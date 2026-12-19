package app.daypact

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

/**
 * Design tokens. Change colors and sizes here, the whole app follows.
 * Light mode only. Large type, because the main user is an older parent.
 */
object Tokens {
    val BG = Color.parseColor("#FBF7F0")        // warm paper white
    val SURFACE = Color.parseColor("#FFFFFF")
    val INK = Color.parseColor("#1C1B19")       // main text
    val INK_SOFT = Color.parseColor("#5E5A53")  // secondary text
    val LINE = Color.parseColor("#E6E0D6")
    val GREEN = Color.parseColor("#1E7A46")     // Done
    val GREEN_SOFT = Color.parseColor("#E3F1E8")
    val AMBER = Color.parseColor("#9A5B00")     // waiting
    val RED = Color.parseColor("#B3261E")       // not done
    val RED_SOFT = Color.parseColor("#FBE9E7")

    // Spacing scale (dp): 4, 8, 16, 24, 32
    const val S1 = 4; const val S2 = 8; const val S3 = 16; const val S4 = 24; const val S5 = 32

    // Type scale (sp)
    const val T_SMALL = 16f
    const val T_BODY = 20f
    const val T_TITLE = 28f
    const val T_HUGE = 40f
}

fun Context.dp(v: Int): Int =
    TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v.toFloat(), resources.displayMetrics).toInt()

fun Context.text(s: String, size: Float = Tokens.T_BODY, color: Int = Tokens.INK, bold: Boolean = false) =
    TextView(this).apply {
        text = s
        textSize = size
        setTextColor(color)
        if (bold) typeface = Typeface.DEFAULT_BOLD
        setLineSpacing(0f, 1.15f)
    }

fun Context.rounded(fill: Int, radiusDp: Int = 16, stroke: Int? = null) = GradientDrawable().apply {
    setColor(fill)
    cornerRadius = dp(radiusDp).toFloat()
    if (stroke != null) setStroke(dp(1), stroke)
}

/** Big filled button. primary = green, otherwise outlined. */
fun Context.bigButton(label: String, primary: Boolean = true, heightDp: Int = 64, onClick: () -> Unit) =
    Button(this).apply {
        text = label
        isAllCaps = false
        textSize = Tokens.T_BODY
        typeface = Typeface.DEFAULT_BOLD
        stateListAnimator = null
        setTextColor(if (primary) Color.WHITE else Tokens.INK)
        background = if (primary) rounded(Tokens.GREEN) else rounded(Tokens.SURFACE, stroke = Tokens.LINE)
        minHeight = dp(heightDp)
        layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(heightDp)).apply {
            topMargin = dp(Tokens.S3)
        }
        setOnClickListener { onClick() }
    }

fun Context.column(paddingDp: Int = Tokens.S4) = LinearLayout(this).apply {
    orientation = LinearLayout.VERTICAL
    setPadding(dp(paddingDp), dp(paddingDp), dp(paddingDp), dp(paddingDp))
}

fun Context.card() = LinearLayout(this).apply {
    orientation = LinearLayout.VERTICAL
    background = rounded(Tokens.SURFACE, stroke = Tokens.LINE)
    setPadding(dp(Tokens.S3), dp(Tokens.S3), dp(Tokens.S3), dp(Tokens.S3))
    gravity = Gravity.START
    layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
        topMargin = dp(Tokens.S3)
    }
}

fun View.marginTop(dpv: Int): View {
    val lp = (layoutParams as? LinearLayout.LayoutParams)
        ?: LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
    lp.topMargin = context.dp(dpv)
    layoutParams = lp
    return this
}

/** A row: label, then  [ - ]  value  [ + ]. For numbers without typing. */
fun Context.stepper(label: String, value: Int, step: Int, min: Int, max: Int, format: (Int) -> String, onChange: (Int) -> Unit): LinearLayout {
    var v = value
    val box = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
            topMargin = dp(Tokens.S3)
        }
    }
    box.addView(text(label, Tokens.T_SMALL, Tokens.INK_SOFT))
    val row = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        background = rounded(Tokens.SURFACE, 12, Tokens.LINE)
        layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(56)).apply { topMargin = dp(Tokens.S1) }
    }
    val shown = text(format(v), Tokens.T_BODY, Tokens.INK, bold = true).apply {
        gravity = Gravity.CENTER
        layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f)
    }
    fun btn(sign: String, delta: Int) = text(sign, Tokens.T_TITLE, Tokens.GREEN, bold = true).apply {
        gravity = Gravity.CENTER
        layoutParams = LinearLayout.LayoutParams(dp(64), LinearLayout.LayoutParams.MATCH_PARENT)
        setOnClickListener {
            v = (v + delta).coerceIn(min, max); shown.text = format(v); onChange(v)
        }
    }
    row.addView(btn("\u2212", -step)); row.addView(shown); row.addView(btn("+", step))
    box.addView(row)
    return box
}

/** On / off switch row with a label. */
fun Context.switchRow(label: String, help: String?, on: Boolean, onChange: (Boolean) -> Unit): LinearLayout =
    LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
            topMargin = dp(Tokens.S3)
        }
        val texts = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            addView(text(label, Tokens.T_BODY, Tokens.INK, bold = true))
            if (help != null) addView(text(help, Tokens.T_SMALL, Tokens.INK_SOFT))
        }
        addView(texts)
        addView(android.widget.Switch(context).apply {
            isChecked = on
            setOnCheckedChangeListener { _, c -> onChange(c) }
        })
    }

/** Seven round day toggles: S M T W T F S. */
fun Context.dayPicker(days: Int, onChange: (Int) -> Unit): LinearLayout {
    var d = days
    val names = listOf("S", "M", "T", "W", "T", "F", "S")
    val row = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
            topMargin = dp(Tokens.S2)
        }
    }
    names.forEachIndexed { i, n ->
        val t = text(n, Tokens.T_BODY, Tokens.INK, bold = true).apply {
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(0, dp(44), 1f).apply { marginEnd = if (i < 6) dp(6) else 0 }
        }
        fun paint() {
            val on = d and (1 shl i) != 0
            t.background = if (on) rounded(Tokens.GREEN, 999) else rounded(Tokens.SURFACE, 999, Tokens.LINE)
            t.setTextColor(if (on) Color.WHITE else Tokens.INK_SOFT)
        }
        paint()
        t.setOnClickListener { d = d xor (1 shl i); paint(); onChange(d) }
        row.addView(t)
    }
    return row
}

fun Context.input(value: String, hint: String, type: Int): android.widget.EditText =
    android.widget.EditText(this).apply {
        setText(value); this.hint = hint; textSize = Tokens.T_BODY; inputType = type
        background = rounded(Tokens.SURFACE, 12, Tokens.LINE)
        setPadding(dp(Tokens.S3), dp(Tokens.S3), dp(Tokens.S3), dp(Tokens.S3))
        layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
            topMargin = dp(Tokens.S2)
        }
    }

fun Context.section(title: String, help: String? = null): LinearLayout = LinearLayout(this).apply {
    orientation = LinearLayout.VERTICAL
    layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
        topMargin = dp(Tokens.S4)
    }
    addView(text(title, Tokens.T_BODY, Tokens.INK, bold = true))
    if (help != null) addView(text(help, Tokens.T_SMALL, Tokens.INK_SOFT))
}

fun android.app.Activity.screen(col: LinearLayout) =
    setContentView(android.widget.ScrollView(this).apply { setBackgroundColor(Tokens.BG); addView(col) })
