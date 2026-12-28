package com.rzrw.newapp

import android.app.Service
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.IBinder
import android.text.InputType
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import kotlin.math.abs

class OverlayService : Service() {

    private lateinit var wm: WindowManager
    private var bubble: TextView? = null
    private var menu: ScrollView? = null
    private var menuParams: WindowManager.LayoutParams? = null

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private fun bg(color: String, radius: Int, stroke: String? = null) =
        GradientDrawable().apply {
            setColor(Color.parseColor(color))
            cornerRadius = dp(radius).toFloat()
            if (stroke != null) setStroke(dp(1), Color.parseColor(stroke))
        }

    private fun text(s: String, size: Float, color: String, bold: Boolean = false) =
        TextView(this).apply {
            text = s
            textSize = size
            setTextColor(Color.parseColor(color))
            if (bold) setTypeface(typeface, Typeface.BOLD)
        }

    private fun overlayType() =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        else @Suppress("DEPRECATION") WindowManager.LayoutParams.TYPE_PHONE

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        showBubble()
        buildMenu()
    }

    private fun showBubble() {
        if (bubble != null) return
        val params = WindowManager.LayoutParams(
            dp(56), dp(56), overlayType(),
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply { gravity = Gravity.TOP or Gravity.START; x = dp(12); y = dp(180) }

        bubble = text("RZ", 17f, "#FFFFFF", true).apply {
            gravity = Gravity.CENTER
            background = bg("#8B5CF6", 28, "#C4B5FD")
            elevation = dp(8).toFloat()
        }

        var downX = 0f; var downY = 0f; var startX = 0; var startY = 0
        bubble?.setOnTouchListener { _, e ->
            when (e.action) {
                MotionEvent.ACTION_DOWN -> {
                    downX = e.rawX; downY = e.rawY
                    startX = params.x; startY = params.y; true
                }
                MotionEvent.ACTION_MOVE -> {
                    params.x = startX + (e.rawX - downX).toInt()
                    params.y = startY + (e.rawY - downY).toInt()
                    wm.updateViewLayout(bubble, params); true
                }
                MotionEvent.ACTION_UP -> {
                    if (abs(e.rawX - downX) < dp(8) && abs(e.rawY - downY) < dp(8)) {
                        toggleMenu(params.x, params.y)
                    }
                    true
                }
                else -> false
            }
        }
        wm.addView(bubble, params)
    }

    private fun featureRow(name: String): LinearLayout {
        val state = text("OFF", 11f, "#777784", true)
        val sw = Switch(this).apply {
            isChecked = false
            showText = false
            thumbTintList = ColorStateList(
                arrayOf(intArrayOf(android.R.attr.state_checked), intArrayOf()),
                intArrayOf(Color.WHITE, Color.parseColor("#9A9AA8"))
            )
            trackTintList = ColorStateList(
                arrayOf(intArrayOf(android.R.attr.state_checked), intArrayOf()),
                intArrayOf(Color.parseColor("#8B5CF6"), Color.parseColor("#2A2A36"))
            )
            setOnCheckedChangeListener { _, checked ->
                state.text = if (checked) "ON" else "OFF"
                state.setTextColor(Color.parseColor(
                    if (checked) "#22C55E" else "#777784"))
                Toast.makeText(this@OverlayService,
                    "$name ${if (checked) "ON" else "OFF"}",
                    Toast.LENGTH_SHORT).show()
            }
        }
        return LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = bg("#15151D", 12, "#23232F")
            setPadding(dp(14), dp(8), dp(10), dp(8))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(8) }
            addView(text(name, 13f, "#EDEDF2", true).apply {
                layoutParams = LinearLayout.LayoutParams(0,
                    LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            })
            addView(state)
            addView(sw)
        }
    }

    private fun input(hintText: String): EditText =
        EditText(this).apply {
            hint = hintText
            textSize = 13f
            setTextColor(Color.WHITE)
            setHintTextColor(Color.parseColor("#666674"))
            background = bg("#101017", 12, "#2A2A36")
            setPadding(dp(14), dp(12), dp(14), dp(12))
            inputType = InputType.TYPE_CLASS_NUMBER
            isLongClickable = true
            setTextIsSelectable(true)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(8) }
        }

    private fun buildMenu() {
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = bg("#0E0E14", 20, "#2E2E3E")
            setPadding(dp(16), dp(14), dp(16), dp(16))
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            addView(text("RZRW", 18f, "#FFFFFF", true).apply {
                layoutParams = LinearLayout.LayoutParams(0,
                    LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            })
            addView(text("● BOT ON  ", 11f, "#22C55E", true))
            addView(text("—", 20f, "#FFFFFF", true).apply {
                gravity = Gravity.CENTER
                background = bg("#1C1C26", 10)
                setPadding(dp(12), dp(2), dp(12), dp(6))
                setOnClickListener { hideMenu() }
            })
        }
        content.addView(header)
        content.addView(text("OVERLAY MENU", 10f, "#8B5CF6", true).apply {
            letterSpacing = 0.15f
        })

        listOf("EASY ENEMY", "RANK BOOSTER", "ANTI LAG",
            "ANTI CRASH", "DARK SYSTEM TIM").forEach {
            content.addView(featureRow(it))
        }

        content.addView(text("DATA ROOM", 11f, "#9A9AA8", true).apply {
            setPadding(0, dp(16), 0, 0)
        })
        content.addView(input("ID Room"))
        content.addView(input("Account ID"))
        content.addView(input("Server ID"))

        content.addView(text("LOGIN MOBILE LEGENDS", 13f, "#FFFFFF", true).apply {
            gravity = Gravity.CENTER
            background = bg("#8B5CF6", 12)
            setPadding(0, dp(14), 0, dp(14))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(14) }
            setOnClickListener {
                val intent = packageManager
                    .getLaunchIntentForPackage("com.mobile.legends")
                    ?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                if (intent != null) startActivity(intent)
                else Toast.makeText(this@OverlayService,
                    "Mobile Legends tidak terinstall", Toast.LENGTH_SHORT).show()
            }
        })

        menu = ScrollView(this).apply {
            visibility = View.GONE
            addView(content)
        }
        menuParams = WindowManager.LayoutParams(
            dp(300), WindowManager.LayoutParams.WRAP_CONTENT,
            overlayType(),
            WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT
        ).apply { gravity = Gravity.TOP or Gravity.START; x = dp(12); y = dp(120) }

        wm.addView(menu, menuParams)
    }

    private fun toggleMenu(x: Int, y: Int) {
        if (menu?.visibility == View.VISIBLE) hideMenu()
        else {
            menuParams?.x = x.coerceAtLeast(dp(8))
            menuParams?.y = (y + dp(64)).coerceAtLeast(dp(8))
            menu?.visibility = View.VISIBLE
            wm.updateViewLayout(menu, menuParams)
        }
    }

    private fun hideMenu() { menu?.visibility = View.GONE }

    override fun onDestroy() {
        bubble?.let { runCatching { wm.removeView(it) } }
        menu?.let { runCatching { wm.removeView(it) } }
        bubble = null; menu = null
        super.onDestroy()
    }
}
