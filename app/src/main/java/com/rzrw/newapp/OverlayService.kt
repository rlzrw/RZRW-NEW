package com.example.overlay

import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast

class OverlayService : Service() {

    private lateinit var wm: WindowManager
    private var bubble: TextView? = null
    private var menu: ScrollView? = null
    private var menuOpen = false

    private fun dp(v: Int): Int =
        (v * resources.displayMetrics.density).toInt()

    private fun bg(color: String, radius: Int): GradientDrawable =
        GradientDrawable().apply {
            setColor(Color.parseColor(color))
            cornerRadius = dp(radius).toFloat()
        }

    private fun text(
        s: String,
        size: Float,
        color: String,
        bold: Boolean = false
    ): TextView = TextView(this).apply {
        text = s
        textSize = size
        setTextColor(Color.parseColor(color))
        if (bold) setTypeface(typeface, android.graphics.Typeface.BOLD)
    }

    private fun overlayType(): Int =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        else
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        showBubble()
        buildMenu()
    }

    private fun showBubble() {
        val view = text("M", 18f, "#0B0B10", true).apply {
            gravity = Gravity.CENTER
            background = bg("#FFFFFF", 99)
        }
        bubble = view
        val params = WindowManager.LayoutParams(
            dp(56), dp(56), overlayType(),
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = dp(16)
            y = dp(120)
        }
        var downX = 0f
        var downY = 0f
        var startX = 0
        var startY = 0
        var moved = false
        view.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    downX = event.rawX
                    downY = event.rawY
                    startX = params.x
                    startY = params.y
                    moved = false
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = (event.rawX - downX).toInt()
                    val dy = (event.rawY - downY).toInt()
                    if (kotlin.math.abs(dx) > 10 ||
                        kotlin.math.abs(dy) > 10) moved = true
                    params.x = startX + dx
                    params.y = startY + dy
                    wm.updateViewLayout(view, params)
                    true
                }
                MotionEvent.ACTION_UP -> {
                    if (!moved) toggleMenu()
                    true
                }
                else -> false
            }
        }
        wm.addView(view, params)
    }

    private fun toggleMenu() {
        val m = menu ?: return
        menuOpen = !menuOpen
        m.visibility = if (menuOpen) View.VISIBLE else View.GONE
    }

    private fun section(title: String): TextView =
        text(title, 11f, "#777784", true).apply {
            setPadding(dp(4), dp(16), 0, dp(6))
            letterSpacing = 0.15f
        }

    private fun featureRow(name: String): LinearLayout {
        val state = text("OFF", 11f, "#777784", true)
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = bg("#17171F", 12)
            setPadding(dp(14), dp(10), dp(14), dp(10))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(6) }
        }
        row.addView(text(name, 14f, "#FFFFFF").apply {
            layoutParams = LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        })
        row.addView(state.apply {
            setPadding(0, 0, dp(8), 0)
        })
        row.addView(Switch(this).apply {
            setOnCheckedChangeListener { btn, checked ->
                btn.isEnabled = false
                state.text = "..."
                state.setTextColor(Color.parseColor("#F59E0B"))
                Handler(Looper.getMainLooper()).postDelayed({
                    state.text = if (checked) "ON" else "OFF"
                    state.setTextColor(Color.parseColor(
                        if (checked) "#22C55E" else "#777784"))
                    btn.isEnabled = true
                    Toast.makeText(this@OverlayService,
                        "$name ${if (checked) "ON" else "OFF"}",
                        Toast.LENGTH_SHORT).show()
                }, 2000)
            }
        })
        return row
    }

    private fun buildMenu() {
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = bg("#0B0B10", 20)
            setPadding(dp(18), dp(18), dp(18), dp(18))
        }
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        header.addView(text("MOD MENU", 18f, "#FFFFFF", true).apply {
            layoutParams = LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        })
        header.addView(text("X", 16f, "#777784", true).apply {
            setPadding(dp(10), dp(4), dp(4), dp(4))
            setOnClickListener { toggleMenu() }
        })
        content.addView(header)
        content.addView(text("v1.0  •  tap M to hide", 11f, "#777784"))
        content.addView(section("AIMBOT"))
        content.addView(featureRow("Aim Assist"))
        content.addView(featureRow("Aim Lock"))
        content.addView(featureRow("Headshot Rate"))
        content.addView(section("VISUAL"))
        content.addView(featureRow("ESP Box"))
        content.addView(featureRow("ESP Line"))
        content.addView(featureRow("ESP Health"))
        content.addView(section("MISC"))
        content.addView(featureRow("Map Hack"))
        content.addView(featureRow("No Recoil"))
        content.addView(featureRow("Unlock FPS"))
        content.addView(text("LOGIN  •  BUKA MOBILE LEGENDS",
            13f, "#0B0B10", true).apply {
            gravity = Gravity.CENTER
            background = bg("#FFFFFF", 12)
            setPadding(0, dp(14), 0, dp(14))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(14) }
            setOnClickListener {
                val intent = packageManager
                    .getLaunchIntentForPackage("com.mobile.legends")
                if (intent != null) {
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    startActivity(intent)
                } else {
                    Toast.makeText(this@OverlayService,
                        "Mobile Legends tidak terinstall",
                        Toast.LENGTH_SHORT).show()
                }
            }
        })
        content.addView(text("INJECT NOW", 14f, "#0B0B10", true).apply {
            gravity = Gravity.CENTER
            background = bg("#22C55E", 12)
            setPadding(0, dp(15), 0, dp(15))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(10) }
            setOnClickListener { view ->
                val btn = view as TextView
                btn.isEnabled = false
                var sisa = 12
                btn.text = "PROSES... $sisa"
                val handler = Handler(Looper.getMainLooper())
                val hitung = object : Runnable {
                    override fun run() {
                        sisa--
                        if (sisa > 0) {
                            btn.text = "PROSES... $sisa"
                            handler.postDelayed(this, 1000)
                        } else {
                            btn.text = "INJECT BERHASIL"
                            btn.isEnabled = true
                            Toast.makeText(this@OverlayService,
                                "Inject selesai",
                                Toast.LENGTH_SHORT).show()
                            handler.postDelayed(
                                { btn.text = "INJECT NOW" }, 2000)
                        }
                    }
                }
                handler.postDelayed(hitung, 1000)
            }
        })
        menu = ScrollView(this).apply {
            visibility = View.GONE
            addView(content)
        }
        val params = WindowManager.LayoutParams(
            dp(300), WindowManager.LayoutParams.WRAP_CONTENT,
            overlayType(),
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = dp(16)
            y = dp(190)
        }
        wm.addView(menu, params)
    }

    override fun onDestroy() {
        super.onDestroy()
        bubble?.let { wm.removeView(it) }
        menu?.let { wm.removeView(it) }
    }
}
