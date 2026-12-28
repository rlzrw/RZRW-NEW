package com.rzrw.newapp

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var statusText: TextView
    private lateinit var botText: TextView
    private lateinit var statusDot: TextView
    private lateinit var botDot: TextView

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

    private fun button(s: String, bgColor: String, textColor: String) =
        Button(this).apply {
            text = s
            textSize = 14f
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(Color.parseColor(textColor))
            background = bg(bgColor, 14)
            stateListAnimator = null
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(54)
            ).apply { topMargin = dp(12) }
        }

    private fun statusRow(label: String): Pair<LinearLayout, Pair<TextView, TextView>> {
        val dot = text("●", 12f, "#EF4444")
        val value = text("OFF", 13f, "#EF4444", true)
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = bg("#15151D", 14, "#262633")
            setPadding(dp(16), dp(14), dp(16), dp(14))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(10) }
            addView(dot)
            addView(text("  $label", 14f, "#EDEDF2", true).apply {
                layoutParams = LinearLayout.LayoutParams(0,
                    LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            })
            addView(value)
        }
        return row to (dot to value)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(28), dp(20), dp(28))
            setBackgroundColor(Color.parseColor("#0B0B10"))
        }

        root.addView(text("RZRW", 34f, "#FFFFFF", true))
        root.addView(text("NEW  •  OVERLAY PANEL", 12f, "#8B5CF6", true).apply {
            letterSpacing = 0.15f
        })

        val (statusRow, statusViews) = statusRow("STATUS")
        statusDot = statusViews.first; statusText = statusViews.second
        val (botRow, botViews) = statusRow("BOT")
        botDot = botViews.first; botText = botViews.second
        root.addView(statusRow)
        root.addView(botRow)

        root.addView(button("IZINKAN OVERLAY", "#8B5CF6", "#FFFFFF").apply {
            setOnClickListener {
                if (Settings.canDrawOverlays(this@MainActivity)) {
                    Toast.makeText(this@MainActivity,
                        "Overlay sudah diizinkan", Toast.LENGTH_SHORT).show()
                } else {
                    startActivity(Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:$packageName")
                    ))
                }
            }
        })

        root.addView(button("START OVERLAY", "#FFFFFF", "#0B0B10").apply {
            setOnClickListener {
                if (!Settings.canDrawOverlays(this@MainActivity)) {
                    Toast.makeText(this@MainActivity,
                        "Izinkan overlay dulu", Toast.LENGTH_SHORT).show()
                } else {
                    startService(Intent(this@MainActivity, OverlayService::class.java))
