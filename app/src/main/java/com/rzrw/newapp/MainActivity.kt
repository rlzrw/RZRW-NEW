package com.rzrw.newapp

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.core.content.ContextCompat

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 64, 48, 48)
            setBackgroundColor(0xFF0B0B10.toInt())
        }

        root.addView(TextView(this).apply {
            text = "MOD MENU"
            textSize = 26f
            setTextColor(0xFFFFFFFF.toInt())
            setTypeface(typeface, android.graphics.Typeface.BOLD)
        })

        root.addView(TextView(this).apply {
            text = "Overlay untuk Mobile Legends"
            textSize = 14f
            setTextColor(0xFF777784.toInt())
            setPadding(0, 8, 0, 32)
        })

        root.addView(Button(this).apply {
            text = "IZINKAN OVERLAY"
            setOnClickListener {
                if (!Settings.canDrawOverlays(this@MainActivity)) {
                    val intent = Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:$packageName")
                    )
                    startActivity(intent)
                } else {
                    Toast.makeText(
                        this@MainActivity,
                        "Izin overlay sudah aktif",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        })

        root.addView(Button(this).apply {
            text = "START OVERLAY"
            setOnClickListener {
                if (Settings.canDrawOverlays(this@MainActivity)) {
                    startService(
                        Intent(
                            this@MainActivity,
                            OverlayService::class.java
                        )
                    )
                    Toast.makeText(
                        this@MainActivity,
                        "Overlay aktif, tap tombol M",
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    Toast.makeText(
                        this@MainActivity,
                        "Izinkan overlay dulu",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        })

        root.addView(Button(this).apply {
            text = "STOP OVERLAY"
            setOnClickListener {
                stopService(
                    Intent(
                        this@MainActivity,
                        OverlayService::class.java
                    )
                )
                Toast.makeText(
                    this@MainActivity,
                    "Overlay berhenti",
                    Toast.LENGTH_SHORT
                ).show()
            }
        })

        root.addView(Button(this).apply {
            text = "LOGIN - BUKA MOBILE LEGENDS"
            setOnClickListener {
                val intent = packageManager
                    .getLaunchIntentForPackage("com.mobile.legends")
                if (intent != null) {
                    startActivity(intent)
                } else {
                    Toast.makeText(
                        this@MainActivity,
                        "Mobile Legends tidak terinstall",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        })

        setContentView(root)
    }
}
