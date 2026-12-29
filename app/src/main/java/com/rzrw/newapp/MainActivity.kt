package com.rzrw.newapp

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity

class MainActivity : ComponentActivity() {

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

    private fun text(
        s: String, size: Float, color: String, bold: Boolean = false
    ): TextView = TextView(this).apply {
        text = s
        textSize = size
        setTextColor(Color.parseColor(color))
        if (bold) setTypeface(typeface, Typeface.BOLD)
    }

    private fun bigButton(
        label: String, bgColor: String, textColor: String
    ): TextView = text(label, 15f, textColor, true).apply {
        gravity = Gravity.CENTER
        background = bg(bgColor, 18)
        setPadding(0, dp(18), 0, dp(18))
        letterSpacing = 0.08f
        layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { topMargin = dp(12) }
    }

    private fun openMlbb() {
        val packages = listOf(
            "com.mobile.legends",
            "com.mobile.legends.usa",
            "com.mobile.legends.india"
        )
        for (pkg in packages) {
            val intent = packageManager.getLaunchIntentForPackage(pkg)
            if (intent != null) {
                startActivity(intent)
                return
            }
        }
        try {
            startActivity(Intent(Intent.ACTION_VIEW,
                Uri.parse("market://details?id=com.mobile.legends")))
        } catch (e: Exception) {
            Toast.makeText(this, "Mobile Legends tidak ditemukan",
                Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(36), dp(22), dp(28))
            background = GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                intArrayOf(
                    Color.parseColor("#0B0B10"),
                    Color.parseColor("#0E1A12"),
                    Color.parseColor("#0B0B10")
                )
            )
        }

        root.addView(text("RZ", 15f, "#0B0B10", true).apply {
            gravity = Gravity.CENTER
            background = bgStroke("#22C55E", "#FFFFFF", 99)
            layoutParams = LinearLayout.LayoutParams(dp(58), dp(58))
        })
        root.addView(text("RZRW MOD", 32f, "#FFFFFF", true).apply {
            setPadding(0, dp(18), 0, 0)
        })
        root.addView(text(
            "LOVE MLBB  •  v2.0", 12f, "#22C55E", true).apply {
            letterSpacing = 0.25f
            setPadding(0, dp(4), 0, dp(24))
        })

        val statusCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = bgStroke("#17171F", "#262633", 20)
            setPadding(dp(18), dp(16), dp(18), dp(16))
        }
        statusCard.addView(text(
            "STATUS OVERLAY", 11f, "#777784", true).apply {
            letterSpacing = 0.2f
        })
        val izin = Settings.canDrawOverlays(this)
        statusCard.addView(text(
            if (izin) "●  Izin aktif, siap dipakai"
            else "●  Izin belum aktif",
            16f, if (izin) "#22C55E" else "#F59E0B", true
        ).apply { setPadding(0, dp(6), 0, 0) })
        statusCard.addView(text(
            "Tap tombol RZ buat buka / tutup menu",
            12f, "#777784"
        ).apply { setPadding(0, dp(4), 0, 0) })
        root.addView(statusCard)

        root.addView(bigButton(
            "IZINKAN OVERLAY", "#FFFFFF", "#0B0B10").apply {
            setOnClickListener {
                if (!Settings.canDrawOverlays(this@MainActivity)) {
                    startActivity(Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:$packageName")))
                } else {
                    Toast.makeText(this@MainActivity,
                        "Izin overlay sudah aktif",
                        Toast.LENGTH_SHORT).show()
                }
            }
        })
        root.addView(bigButton(
            "START OVERLAY", "#22C55E", "#0B0B10").apply {
            setOnClickListener {
                if (Settings.canDrawOverlays(this@MainActivity)) {
                    startService(Intent(
                        this@MainActivity, OverlayService::class.java))
                    Toast.makeText(this@MainActivity,
                        "Overlay aktif, tap tombol RZ",
                        Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this@MainActivity,
                        "Izinkan overlay dulu",
                        Toast.LENGTH_SHORT).show()
                }
            }
        })
        root.addView(bigButton(
            "STOP OVERLAY", "#3B1116", "#FFFFFF").apply {
            setOnClickListener {
                stopService(Intent(
                    this@MainActivity, OverlayService::class.java))
                Toast.makeText(this@MainActivity,
                    "Overlay berhenti", Toast.LENGTH_SHORT).show()
            }
        })
        root.addView(bigButton(
            "LOGIN MLBB", "#17171F", "#FFFFFF").apply {
            background = bgStroke("#17171F", "#262633", 18)
            setOnClickListener { openMlbb() }
        })
        root.addView(text(
            "RZRW MOD (LOVE MLBB)", 11f, "#555560", true).apply {
            gravity = Gravity.CENTER
            letterSpacing = 0.2f
            setPadding(0, dp(28), 0, 0)
        })

        setContentView(ScrollView(this).apply {
            isVerticalScrollBarEnabled = false
            addView(root)
        })
    }
}
