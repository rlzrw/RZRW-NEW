package com.rzrw.newapp

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.ComponentActivity

class LoadingActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_loading)

        val bar = findViewById<ProgressBar>(R.id.loadingBar)
        val pct = findViewById<TextView>(R.id.loadingPct)
        var progress = 0
        val handler = Handler(Looper.getMainLooper())

        val runnable = object : Runnable {
            override fun run() {
                progress++
                bar.progress = progress
                pct.text = "$progress%"

                if (progress < 100) {
                    handler.postDelayed(this, 30)
                } else {
                    startActivity(
                        Intent(this@LoadingActivity,
                            MainActivity::class.java))
                    finish()
                }
            }
        }
        handler.post(runnable)
    }
}
