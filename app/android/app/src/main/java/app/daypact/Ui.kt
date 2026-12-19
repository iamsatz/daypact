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
