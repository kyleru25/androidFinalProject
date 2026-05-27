package com.example.kyleexpedia

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

open class BaseActivity : Activity() {
    protected val repo: FirebaseRepository by lazy { FirebaseRepository() }

    protected fun setupSystemBars() {
        window.statusBarColor = expediaDarkBlue
        window.navigationBarColor = Color.WHITE
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        }
    }

    protected val expediaBlue: Int = Color.rgb(0, 59, 149)
    protected val expediaDarkBlue: Int = Color.rgb(0, 32, 91)
    protected val expediaYellow: Int = Color.rgb(255, 204, 0)
    protected val pageBackground: Int = Color.rgb(246, 248, 252)
    protected val cardStroke: Int = Color.rgb(220, 228, 242)
    protected val textDark: Int = Color.rgb(28, 38, 54)
    protected val textMuted: Int = Color.rgb(92, 108, 132)
    protected val successGreen: Int = Color.rgb(0, 125, 92)
    protected val dangerRed: Int = Color.rgb(184, 41, 47)

    protected fun setScrollContent(): LinearLayout {
        window.statusBarColor = expediaDarkBlue
        window.navigationBarColor = Color.WHITE
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        }

        val scrollView = ScrollView(this).apply {
            setBackgroundColor(pageBackground)
            isFillViewport = true
            isVerticalScrollBarEnabled = false
        }
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(14), dp(16), dp(26))
            setBackgroundColor(pageBackground)
        }
        scrollView.addView(
            root,
            ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        )
        setContentView(scrollView)
        return root
    }

    protected fun header(parent: LinearLayout, text: String, subtitle: String? = null) {
        val hero = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(18), dp(18), dp(18))
            background = rounded(expediaBlue, dp(22))
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) elevation = dp(5).toFloat()
        }
        parent.addView(hero, matchWrap().apply { setMargins(0, 0, 0, dp(16)) })

        val brandRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        hero.addView(brandRow)

        TextView(this).apply {
            this.text = "✈"
            textSize = 18f
            gravity = Gravity.CENTER
            setTextColor(expediaDarkBlue)
            background = rounded(Color.WHITE, dp(18))
            brandRow.addView(this, LinearLayout.LayoutParams(dp(36), dp(36)).apply { setMargins(0, 0, dp(10), 0) })
        }

        TextView(this).apply {
            this.text = "Kyle Expedia"
            textSize = 15f
            letterSpacing = 0.03f
            setTypeface(Typeface.DEFAULT_BOLD)
            setTextColor(Color.WHITE)
            brandRow.addView(this, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        }

        TextView(this).apply {
            this.text = "Flights"
            textSize = 12f
            setTypeface(Typeface.DEFAULT_BOLD)
            setTextColor(Color.WHITE)
            setPadding(dp(10), dp(6), dp(10), dp(6))
            background = rounded(Color.argb(45, 255, 255, 255), dp(18))
            brandRow.addView(this)
        }

        TextView(this).apply {
            this.text = text
            textSize = 28f
            setTypeface(Typeface.DEFAULT_BOLD)
            setTextColor(Color.WHITE)
            setPadding(0, dp(18), 0, 0)
            hero.addView(this)
        }

        if (!subtitle.isNullOrBlank()) {
            TextView(this).apply {
                this.text = subtitle
                textSize = 14f
                setTextColor(Color.rgb(225, 236, 255))
                setPadding(0, dp(6), 0, 0)
                setLineSpacing(2f, 1.05f)
                hero.addView(this)
            }
        }
    }

    protected fun section(parent: LinearLayout, text: String) {
        TextView(this).apply {
            this.text = text
            textSize = 20f
            setTypeface(Typeface.DEFAULT_BOLD)
            setTextColor(textDark)
            setPadding(0, dp(16), 0, dp(8))
            parent.addView(this)
        }
    }

    protected fun smallText(parent: LinearLayout, text: String) {
        TextView(this).apply {
            this.text = text
            textSize = 14f
            setTextColor(textMuted)
            setPadding(0, dp(3), 0, dp(3))
            setLineSpacing(2f, 1.05f)
            parent.addView(this)
        }
    }

    protected fun input(parent: LinearLayout, hint: String, password: Boolean = false, number: Boolean = false): EditText {
        return EditText(this).apply {
            this.hint = hint
            textSize = 15f
            setTextColor(textDark)
            setHintTextColor(Color.rgb(119, 135, 160))
            setSingleLine(true)
            minHeight = dp(52)
            setPadding(dp(14), 0, dp(14), 0)
            background = rounded(Color.WHITE, dp(14), cardStroke, dp(1))
            imeOptions = EditorInfo.IME_ACTION_NEXT
            inputType = when {
                password -> InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
                number -> InputType.TYPE_CLASS_NUMBER
                hint.contains("email", ignoreCase = true) -> InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
                hint.contains("date", ignoreCase = true) -> InputType.TYPE_CLASS_DATETIME or InputType.TYPE_DATETIME_VARIATION_DATE
                hint.contains("time", ignoreCase = true) -> InputType.TYPE_CLASS_DATETIME or InputType.TYPE_DATETIME_VARIATION_TIME
                else -> InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_WORDS
            }
            val params = matchWrap()
            params.setMargins(0, dp(6), 0, dp(8))
            parent.addView(this, params)
        }
    }

    protected fun button(parent: LinearLayout, text: String, onClick: () -> Unit): Button {
        return styledButton(parent, text, expediaYellow, expediaDarkBlue, null, onClick)
    }

    protected fun secondaryButton(parent: LinearLayout, text: String, onClick: () -> Unit): Button {
        return styledButton(parent, text, Color.WHITE, expediaBlue, expediaBlue, onClick)
    }

    private fun styledButton(
        parent: LinearLayout,
        text: String,
        backgroundColor: Int,
        textColor: Int,
        strokeColor: Int?,
        onClick: () -> Unit
    ): Button {
        return Button(this).apply {
            this.text = text
            isAllCaps = false
            textSize = 15f
            setTypeface(Typeface.DEFAULT_BOLD)
            setTextColor(textColor)
            minHeight = dp(50)
            background = rounded(backgroundColor, dp(16), strokeColor ?: backgroundColor, if (strokeColor == null) 0 else dp(1))
            setOnClickListener { onClick() }
            val params = matchWrap()
            params.setMargins(0, dp(8), 0, dp(4))
            parent.addView(this, params)
        }
    }

    protected fun rowButtons(parent: LinearLayout, leftText: String, rightText: String, left: () -> Unit, right: () -> Unit) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(0, dp(6), 0, 0)
        }
        val lp = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
            setMargins(dp(3), dp(4), dp(3), dp(4))
        }
        Button(this).apply {
            text = leftText
            isAllCaps = false
            textSize = 14f
            setTypeface(Typeface.DEFAULT_BOLD)
            setTextColor(Color.WHITE)
            background = rounded(successGreen, dp(14))
            setOnClickListener { left() }
            row.addView(this, lp)
        }
        Button(this).apply {
            text = rightText
            isAllCaps = false
            textSize = 14f
            setTypeface(Typeface.DEFAULT_BOLD)
            setTextColor(Color.WHITE)
            background = rounded(dangerRed, dp(14))
            setOnClickListener { right() }
            row.addView(this, lp)
        }
        parent.addView(row)
    }

    protected fun card(parent: LinearLayout, title: String, body: String = ""): LinearLayout {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(16), dp(16), dp(16))
            background = rounded(Color.WHITE, dp(20), cardStroke, dp(1))
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) elevation = dp(3).toFloat()
        }
        parent.addView(card, matchWrap().apply { setMargins(0, dp(6), 0, dp(12)) })

        TextView(this).apply {
            text = title
            textSize = 17f
            setTypeface(Typeface.DEFAULT_BOLD)
            setTextColor(textDark)
            card.addView(this)
        }
        if (body.isNotBlank()) {
            TextView(this).apply {
                text = body
                textSize = 14f
                setTextColor(textMuted)
                setPadding(0, dp(7), 0, 0)
                setLineSpacing(3f, 1.08f)
                card.addView(this)
            }
        }
        return card
    }

    protected fun miniCard(parent: LinearLayout, emoji: String, title: String, subtitle: String) {
        val item = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(10), dp(12), dp(10), dp(12))
            background = rounded(Color.WHITE, dp(18), cardStroke, dp(1))
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) item.elevation = dp(2).toFloat()
        parent.addView(item, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply { setMargins(dp(4), dp(4), dp(4), dp(4)) })

        TextView(this).apply {
            text = emoji
            textSize = 24f
            gravity = Gravity.CENTER
            item.addView(this)
        }
        TextView(this).apply {
            text = title
            textSize = 13f
            setTypeface(Typeface.DEFAULT_BOLD)
            setTextColor(textDark)
            gravity = Gravity.CENTER
            item.addView(this)
        }
        TextView(this).apply {
            text = subtitle
            textSize = 11f
            setTextColor(textMuted)
            gravity = Gravity.CENTER
            item.addView(this)
        }
    }

    protected fun travelTabs(parent: LinearLayout, active: String = "Flights") {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, 0, 0, dp(10))
        }
        parent.addView(row)
        listOf("Flights", "Stays", "Cars").forEach { label ->
            TextView(this).apply {
                text = label
                textSize = 13f
                setTypeface(Typeface.DEFAULT_BOLD)
                setTextColor(if (label == active) Color.WHITE else expediaBlue)
                gravity = Gravity.CENTER
                setPadding(dp(14), dp(9), dp(14), dp(9))
                background = if (label == active) rounded(expediaBlue, dp(18)) else rounded(Color.WHITE, dp(18), cardStroke, dp(1))
                row.addView(this, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply { setMargins(dp(3), 0, dp(3), 0) })
            }
        }
    }

    protected fun statusPill(parent: LinearLayout, text: String, status: String = text) {
        val normalized = status.lowercase()
        val fill = when {
            normalized.contains("approved") || normalized.contains("active") || normalized.contains("paid") || normalized.contains("available") -> Color.rgb(224, 247, 238)
            normalized.contains("pending") || normalized.contains("unpaid") -> Color.rgb(255, 244, 204)
            normalized.contains("rejected") || normalized.contains("full") -> Color.rgb(255, 229, 232)
            else -> Color.rgb(232, 238, 249)
        }
        val textColor = when {
            normalized.contains("approved") || normalized.contains("active") || normalized.contains("paid") || normalized.contains("available") -> Color.rgb(0, 105, 76)
            normalized.contains("pending") || normalized.contains("unpaid") -> Color.rgb(112, 77, 0)
            normalized.contains("rejected") || normalized.contains("full") -> Color.rgb(151, 33, 40)
            else -> expediaBlue
        }
        TextView(this).apply {
            this.text = text
            textSize = 12f
            setTypeface(Typeface.DEFAULT_BOLD)
            setTextColor(textColor)
            setPadding(dp(10), dp(6), dp(10), dp(6))
            background = rounded(fill, dp(16))
            parent.addView(this, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { setMargins(0, dp(8), dp(6), dp(2)) })
        }
    }

    protected fun infoRow(parent: LinearLayout, label: String, value: String) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(5), 0, dp(5))
        }
        parent.addView(row)
        TextView(this).apply {
            text = label
            textSize = 13f
            setTextColor(textMuted)
            row.addView(this, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 0.40f))
        }
        TextView(this).apply {
            text = value
            textSize = 13f
            setTypeface(Typeface.DEFAULT_BOLD)
            setTextColor(textDark)
            gravity = Gravity.END
            row.addView(this, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 0.60f))
        }
    }

    protected fun emptyState(parent: LinearLayout, message: String) {
        val empty = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(18), dp(22), dp(18), dp(22))
            background = rounded(Color.WHITE, dp(20), cardStroke, dp(1))
        }
        parent.addView(empty, matchWrap().apply { setMargins(0, dp(6), 0, dp(12)) })
        TextView(this).apply {
            text = "☁"
            textSize = 34f
            gravity = Gravity.CENTER
            empty.addView(this)
        }
        TextView(this).apply {
            text = message
            textSize = 14f
            setTextColor(textMuted)
            gravity = Gravity.CENTER
            setPadding(0, dp(4), 0, 0)
            empty.addView(this)
        }
    }

    protected fun clear(layout: LinearLayout) {
        layout.removeAllViews()
    }

    protected fun toast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }

    protected fun messageDialog(title: String, message: String) {
        AlertDialog.Builder(this)
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton("OK", null)
            .show()
    }

    protected fun go(target: Class<out Activity>) {
        startActivity(Intent(this, target))
    }

    protected fun spacer(parent: LinearLayout, heightDp: Int = 10) {
        View(this).apply {
            parent.addView(this, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(heightDp)))
        }
    }

    protected fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    private fun rounded(color: Int, radius: Int, strokeColor: Int = color, strokeWidth: Int = 0): GradientDrawable {
        return GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = radius.toFloat()
            setColor(color)
            if (strokeWidth > 0) setStroke(strokeWidth, strokeColor)
        }
    }

    private fun matchWrap(): LinearLayout.LayoutParams {
        return LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
    }
}
