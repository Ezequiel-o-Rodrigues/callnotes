package com.callnotes.ui

import android.app.Activity
import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

internal object UiStyle {
    val background = Color.rgb(246, 248, 252)
    val surface = Color.WHITE
    val primary = Color.rgb(37, 99, 180)
    val primarySoft = Color.rgb(231, 240, 252)
    val text = Color.rgb(31, 42, 58)
    val secondaryText = Color.rgb(92, 108, 128)
    val border = Color.rgb(224, 231, 240)
    val warning = Color.rgb(165, 104, 35)
    val warningSoft = Color.rgb(250, 241, 222)
    val danger = Color.rgb(167, 69, 69)
    val dangerSoft = Color.rgb(250, 233, 232)
    val success = Color.rgb(42, 119, 89)
    val successSoft = Color.rgb(229, 243, 235)

    fun applyWindowStyle(activity: Activity) {
        activity.window.statusBarColor = background
        activity.window.navigationBarColor = background
        activity.window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
    }

    fun Context.dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    fun Context.rounded(color: Int, radius: Int = 20, strokeColor: Int? = null): GradientDrawable =
        GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
            if (strokeColor != null) setStroke(dp(1), strokeColor)
        }

    fun Context.column(padding: Int = 0): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        if (padding > 0) setPadding(dp(padding), dp(padding), dp(padding), dp(padding))
    }

    fun Context.text(
        value: CharSequence,
        size: Float,
        color: Int = text,
        bold: Boolean = false,
        centered: Boolean = true
    ): TextView = TextView(this).apply {
        text = value
        textSize = size
        setTextColor(color)
        gravity = if (centered) Gravity.CENTER else Gravity.CENTER_VERTICAL
        textAlignment = if (centered) View.TEXT_ALIGNMENT_CENTER else View.TEXT_ALIGNMENT_VIEW_START
        if (bold) setTypeface(typeface, android.graphics.Typeface.BOLD)
        includeFontPadding = false
    }

    fun Context.button(
        label: String,
        primaryButton: Boolean = false,
        outlined: Boolean = false,
        action: () -> Unit
    ): Button = Button(this).apply {
        text = label
        isAllCaps = false
        textSize = 15f
        setTextColor(if (primaryButton) Color.WHITE else primary)
        gravity = Gravity.CENTER
        minHeight = dp(52)
        minimumHeight = dp(52)
        setPadding(dp(16), dp(10), dp(16), dp(10))
        val shape = rounded(
            color = if (primaryButton) primary else surface,
            radius = 16,
            strokeColor = if (outlined || !primaryButton) border else null
        )
        background = RippleDrawable(
            ColorStateList.valueOf(if (primaryButton) primarySoft else border),
            shape,
            null
        )
        stateListAnimator = null
        elevation = 0f
        setOnClickListener { action() }
    }

    fun View.withMargins(
        width: Int = ViewGroup.LayoutParams.MATCH_PARENT,
        height: Int = ViewGroup.LayoutParams.WRAP_CONTENT,
        top: Int = 0,
        bottom: Int = 0
    ): View = apply {
        layoutParams = LinearLayout.LayoutParams(width, height).apply {
            topMargin = context.dp(top)
            bottomMargin = context.dp(bottom)
        }
    }
}
