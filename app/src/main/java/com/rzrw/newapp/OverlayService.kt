package com.rzrw.newapp

import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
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

    private fun bgStroke(
        color: String, stroke: String, radius: Int
    ): GradientDrawable = GradientDrawable().apply {
        setColor(Color.parseColor(color))
        setStroke(dp(1), Color.parseColor(stroke))
        cornerRadius = dp(radius).toFloat()
    }

    private fun gradient(
        colors: Array<String>, radius: Int
    ): GradientDrawable = GradientDrawable(
        GradientDrawable.Orientation.LEFT_RIGHT,
        colors.map { Color.parseColor(it) }.toIntArray()
    ).apply { cornerRadius = dp(radius).toFloat() }

    private fun text(
        s: String, size: Float, color: String, bold: Boolean = false
    ): TextView = TextView(this).apply {
        text = s
        textSize = size
        setTextColor(Color.parseColor(color))
        if (bold) setTypeface(typeface, Typeface.BOLD)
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
        val view = text("RZ", 15f, "#0B0B10", true).apply {
            gravity = Gravity.CENTER
            background = gradient(
                arrayOf("#4ADE80", "#22C55E", "#16A34A"), 99)
            elevation = dp(10).toFloat()
        }
        bubble = view
        val params = WindowManager.LayoutParams(
            dp(58), dp(58), overlayType(),
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = dp(14)
            y = dp(110)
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

    private fun closeAll() {
        bubble?.let { wm.removeView(it) }
        menu?.let { wm.removeView(it) }
        bubble = null
        menu = null
        stopSelf()
    }

    private fun section(title: String): TextView =
        text("—  $title", 11f, "#22C55E", true).apply {
            setPadding(dp(4), dp(20), 0, dp(8))
            letterSpacing = 0.25f
        }

    private fun featureRow(
        icon: String, name: String, desc: String
    ): LinearLayout {
        val state = text("OFF", 10f, "#777784", true).apply {
            gravity = Gravity.CENTER
            background = bg("#101018", 99)
            setPadding(dp(10), dp(4), dp(10), dp(4))
        }
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = bgStroke("#15151E", "#23232F", 18)
            setPadding(dp(14), dp(12), dp(14), dp(12))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(8) }
        }
        row.addView(text(icon, 16f, "#22C55E", true).apply {
            gravity = Gravity.CENTER
            background = bg("#12241A", 14)
            layoutParams = LinearLayout.LayoutParams(dp(42), dp(42))
                .apply { rightMargin = dp(12) }
        })
        val labels = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        labels.addView(text(name, 15f, "#FFFFFF", true))
        labels.addView(text(desc, 11f, "#777784"))
        row.addView(labels)
        row.addView(state.apply {
            (layoutParams as? LinearLayout.LayoutParams)
            setPadding(dp(10), dp(4), dp(10), dp(4))
        })
        row.addView(Switch(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { leftMargin = dp(8) }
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

    private fun inputRow(label: String, hintText: String): LinearLayout {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = bgStroke("#15151E", "#23232F", 18)
            setPadding(dp(16), dp(10), dp(16), dp(10))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(8) }
        }
        box.addView(text(label, 10f, "#22C55E", true).apply {
            letterSpacing = 0.2f
        })
        box.addView(EditText(this).apply {
            hint = hintText
            setHintTextColor(Color.parseColor("#555560"))
            setTextColor(Color.parseColor("#FFFFFF"))
            textSize = 16f
            inputType = InputType.TYPE_CLASS_NUMBER
            background = null
            setPadding(0, dp(4), 0, dp(2))
        })
        return box
    }

    private fun bigButton(
        label: String, drawable: GradientDrawable, textColor: String
    ): TextView = text(label, 14f, textColor, true).apply {
        gravity = Gravity.CENTER
        background = drawable
        setPadding(0, dp(17), 0, dp(17))
        letterSpacing = 0.1f
        layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { topMargin = dp(10) }
    }

    private fun openMlbb() {
        val packages = listOf(
            "com.mobile.legends",
            "mobile.legends.com",
            "com.mobile.legends.usa",
            "com.mobile.legends.india"
        )
        for (pkg in packages) {
            val intent = packageManager.getLaunchIntentForPackage(pkg)
            if (intent != null) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                startActivity(intent)
                return
            }
        }
        try {
            val intent = Intent(Intent.ACTION_VIEW,
                Uri.parse("market://details?id=com.mobile.legends"))
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(this, "Mobile Legends tidak ditemukan",
                Toast.LENGTH_SHORT).show()
        }
    }

    private fun buildMenu() {
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = bgStroke("#0B0B10", "#1E3A28", 26)
            setPadding(dp(18), dp(18), dp(18), dp(18))
        }
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = gradient(
                arrayOf("#12241A", "#0B0B10"), 20)
            setPadding(dp(16), dp(14), dp(12), dp(14))
        }
        val titles = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        titles.addView(text("RZRW MOD", 21f, "#FFFFFF", true))
        titles.addView(text(
            "● ONLINE  •  v3.0  •  MLBB", 10f, "#22C55E", true).apply {
            letterSpacing = 0.15f
            setPadding(0, dp(3), 0, 0)
        })
        header.addView(titles)
        header.addView(text("−", 20f, "#FFFFFF", true).apply {
            gravity = Gravity.CENTER
            background = bg("#1C1C28", 12)
            layoutParams = LinearLayout.LayoutParams(dp(40), dp(40))
                .apply { rightMargin = dp(8) }
            setOnClickListener { toggleMenu() }
        })
        header.addView(text("X", 14f, "#F87171", true).apply {
            gravity = Gravity.CENTER
            background = bg("#3B1116", 12)
            layoutParams = LinearLayout.LayoutParams(dp(40), dp(40))
            setOnClickListener { closeAll() }
        })
        content.addView(header)

        content.addView(section("MATCH"))
        content.addView(featureRow("◎", "Easy Enemy", "Musuh lebih mudah"))
        content.addView(featureRow(
            "⚡", "Fast Matching", "Cari match lebih cepat"))
        content.addView(featureRow("♟", "Bot Team", "Tim diisi bot"))
        content.addView(featureRow(
            "★", "Tim Quite Pro", "Tim quite pro"))

        content.addView(section("PERFORMANCE"))
        content.addView(featureRow("◐", "Anti Lag", "Game lebih lancar"))
        content.addView(featureRow(
            "⛨", "Anti Crash", "Cegah keluar sendiri"))
        content.addView(featureRow(
            "≋", "Enemy Lag (MS Network)", "Ping musuh naik"))

        content.addView(section("DATA"))
        content.addView(inputRow("ID ROOM", "Isi ID room sendiri"))
        content.addView(inputRow("ACCOUNT ID", "Isi Account ID sendiri"))
        content.addView(inputRow("ID SERVER", "Isi ID server sendiri"))

        content.addView(bigButton("LOGIN MLBB",
            bgStroke("#FFFFFF", "#FFFFFF", 18), "#0B0B10").apply {
            setOnClickListener { openMlbb() }
        })
        content.addView(bigButton("INJECT NOW",
            gradient(arrayOf("#4ADE80", "#16A34A"), 18),
            "#0B0B10").apply {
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
                            btn.text = "✓ INJECT BERHASIL"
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
        content.addView(text(
            "RZRW MOD (LOVE MLBB)", 10f, "#555560", true).apply {
            gravity = Gravity.CENTER
            letterSpacing = 0.25f
            setPadding(0, dp(18), 0, dp(2))
        })

        menu = ScrollView(this).apply {
            visibility = View.GONE
            isVerticalScrollBarEnabled = false
            addView(content)
        }
        val layar = resources.displayMetrics
        val lebar = minOf(dp(350), layar.widthPixels - dp(20))
        val tinggi = minOf(dp(560), layar.heightPixels - dp(90))
        val params = WindowManager.LayoutParams(
            lebar, tinggi, overlayType(),
            WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            y = dp(56)
        }
        wm.addView(menu, params)
    }

    override fun onDestroy() {
        super.onDestroy()
        bubble?.let { wm.removeView(it) }
        menu?.let { wm.removeView(it) }
    }
}