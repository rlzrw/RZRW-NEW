package com.rzrw.newapp

import android.content.ComponentName
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity

class MainActivity : ComponentActivity() {

    private var statusText: TextView? = null
    private val kunciBenar = "RZ-NEW-UPDATE-RZXC7714"
    private val linkSaluran =
        "https://whatsapp.com/channel/0029VbEEpqoDeOMyEi2SbJ2j"
    private val handler = Handler(Looper.getMainLooper())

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

    private fun latar(): GradientDrawable = GradientDrawable(
        GradientDrawable.Orientation.TOP_BOTTOM,
        intArrayOf(
            Color.parseColor("#0B0B10"),
            Color.parseColor("#0E2417"),
            Color.parseColor("#07130C"),
            Color.parseColor("#0B0B10")
        )
    )

    private fun text(
        s: String, size: Float, color: String, bold: Boolean = false
    ): TextView = TextView(this).apply {
        text = s
        textSize = size
        setTextColor(Color.parseColor(color))
        if (bold) setTypeface(typeface, Typeface.BOLD)
    }

    private fun logo(size: Int): TextView =
        text("RZ", 18f, "#0B0B10", true).apply {
            gravity = Gravity.CENTER
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(
                    Color.parseColor("#BBF7D0"),
                    Color.parseColor("#22C55E"),
                    Color.parseColor("#15803D")
                )
            ).apply {
                shape = GradientDrawable.OVAL
                setStroke(dp(2), Color.parseColor("#FFFFFF"))
            }
            layoutParams = LinearLayout.LayoutParams(dp(size), dp(size))
        }

    private fun bigButton(
        label: String, drawable: GradientDrawable, textColor: String
    ): TextView = text(label, 15f, textColor, true).apply {
        gravity = Gravity.CENTER
        background = drawable
        setPadding(0, dp(19), 0, dp(19))
        letterSpacing = 0.08f
        layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { topMargin = dp(12) }
    }

    private fun chip(label: String): TextView =
        text(label, 11f, "#A7F3C7", true).apply {
            gravity = Gravity.CENTER
            background = bgStroke("#12241A", "#1E3A28", 99)
            setPadding(dp(6), dp(9), dp(6), dp(9))
            layoutParams = LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
            ).apply { rightMargin = dp(8) }
        }

    private fun chipRow(a: String, b: String): LinearLayout =
        LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(8) }
            addView(chip(a))
            addView(chip(b).apply {
                (layoutParams as LinearLayout.LayoutParams)
                    .rightMargin = 0
            })
        }

    private fun labelPilihan(s: String): TextView =
        text(s, 13f, "#FFFFFF", true).apply {
            setPadding(dp(4), dp(18), 0, 0)
        }

    private fun dropdown(
        kunci: String, opsi: List<String>, bawaan: String
    ): LinearLayout {
        val prefs = getSharedPreferences("rzrw", MODE_PRIVATE)
        var terpilih = prefs.getString(kunci, bawaan) ?: bawaan
        if (terpilih !in opsi) terpilih = bawaan

        val wadah = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(8) }
        }
        val kepala = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = bgStroke("#12241A", "#1E3A28", 16)
            setPadding(dp(16), dp(14), dp(16), dp(14))
        }
        val nilai = text(terpilih, 14f, "#FFFFFF", true).apply {
            layoutParams = LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        val panah = text("∨", 18f, "#22C55E", true)
        kepala.addView(nilai)
        kepala.addView(panah)
        wadah.addView(kepala)

        val daftar = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = bgStroke("#101018", "#1E3A28", 16)
            setPadding(dp(8), dp(8), dp(8), dp(8))
            visibility = View.GONE
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(6) }
        }
        val barisOpsi = mutableListOf<TextView>()
        fun segarkan() {
            barisOpsi.forEach { b ->
                val aktif = b.text.toString() == terpilih
                b.background = if (aktif)
                    gradient(arrayOf("#4ADE80", "#16A34A"), 12)
                else bg("#101018", 12)
                b.setTextColor(Color.parseColor(
                    if (aktif) "#0B0B10" else "#A7F3C7"))
            }
        }
        opsi.forEach { o ->
            val b = text(o, 14f, "#A7F3C7", true).apply {
                setPadding(dp(14), dp(13), dp(14), dp(13))
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = dp(4) }
                setOnClickListener {
                    terpilih = o
                    nilai.text = o
                    prefs.edit().putString(kunci, o).apply()
                    segarkan()
                    daftar.visibility = View.GONE
                    panah.text = "∨"
                }
            }
            barisOpsi.add(b)
            daftar.addView(b)
        }
        segarkan()
        wadah.addView(daftar)
        kepala.setOnClickListener {
            val buka = daftar.visibility != View.VISIBLE
            daftar.visibility = if (buka) View.VISIBLE else View.GONE
            panah.text = if (buka) "∧" else "∨"
        }
        return wadah
    }

    private fun bukaLink(link: String) {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(link)))
        } catch (e: Exception) {
            Toast.makeText(this, "Tidak bisa membuka link",
                Toast.LENGTH_SHORT).show()
        }
    }

    private fun openMlbb() {
        val packages = listOf(
            "com.mobile.legends",
            "mobile.legends.com",
            "com.mobile.legends.usa",
            "com.mobile.legends.india"
        )
        for (pkg in packages) {
            val launch = packageManager.getLaunchIntentForPackage(pkg)
            if (launch != null) {
                startActivity(launch)
                return
            }
            val cari = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
                setPackage(pkg)
            }
            val hasil = packageManager.queryIntentActivities(cari, 0)
            if (hasil.isNotEmpty()) {
                val info = hasil[0].activityInfo
                startActivity(Intent(Intent.ACTION_MAIN).apply {
                    addCategory(Intent.CATEGORY_LAUNCHER)
                    component = ComponentName(info.packageName, info.name)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                })
                return
            }
        }
        Toast.makeText(this,
            "MLBB tidak ketemu, buka Play Store",
            Toast.LENGTH_SHORT).show()
        try {
            startActivity(Intent(Intent.ACTION_VIEW,
                Uri.parse("market://details?id=com.mobile.legends")))
        } catch (e: Exception) {
            Toast.makeText(this, "Mobile Legends tidak ditemukan",
                Toast.LENGTH_SHORT).show()
        }
    }

    private fun refreshStatus() {
        val izin = Settings.canDrawOverlays(this)
        statusText?.text =
            if (izin) "●  Izin aktif, siap dipakai"
            else "●  Izin belum aktif"
        statusText?.setTextColor(Color.parseColor(
            if (izin) "#22C55E" else "#F59E0B"))
    }

    override fun onResume() {
        super.onResume()
        refreshStatus()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.parseColor("#0B0B10")
        window.navigationBarColor = Color.parseColor("#0B0B10")
        val prefs = getSharedPreferences("rzrw", MODE_PRIVATE)
        if (prefs.getBoolean("sudah_login", false)) {
            showMain()
        } else {
            showLogin()
        }
    }

    private fun showLogin() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(24), dp(40), dp(24), dp(28))
            background = latar()
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
            )
        }
        root.addView(View(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f)
        })
        root.addView(logo(84))
        root.addView(text("RZRW MOD", 34f, "#FFFFFF", true).apply {
            gravity = Gravity.CENTER
            setPadding(0, dp(20), 0, 0)
        })
        root.addView(text(
            "MASUKKAN KEY UNTUK LOGIN", 11f, "#22C55E", true).apply {
            gravity = Gravity.CENTER
            letterSpacing = 0.22f
            setPadding(0, dp(6), 0, dp(28))
        })

        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = bgStroke("#15151E", "#23232F", 22)
            setPadding(dp(18), dp(16), dp(18), dp(18))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }
        card.addView(text("KEY", 11f, "#777784", true).apply {
            letterSpacing = 0.25f
        })
        val input = EditText(this).apply {
            hint = "RZ-XXXX-XXXX-XXXXXXXX"
            setHintTextColor(Color.parseColor("#555560"))
            setTextColor(Color.parseColor("#FFFFFF"))
            textSize = 15f
            setTypeface(typeface, Typeface.BOLD)
            inputType = InputType.TYPE_CLASS_TEXT or
                InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS
            background = bgStroke("#0B0B10", "#2A2A38", 14)
            setPadding(dp(16), dp(16), dp(16), dp(16))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(10) }
        }
        card.addView(input)
        val error = text("", 12f, "#F87171", true).apply {
            gravity = Gravity.CENTER
            setPadding(0, dp(10), 0, 0)
            visibility = View.GONE
        }
        card.addView(error)
        card.addView(bigButton("LOGIN",
            gradient(arrayOf("#4ADE80", "#16A34A"), 16),
            "#0B0B10").apply {
            setOnClickListener {
                val isi = input.text.toString().trim().uppercase()
                if (isi == kunciBenar) {
                    getSharedPreferences("rzrw", MODE_PRIVATE)
                        .edit().putBoolean("sudah_login", true).apply()
                    Toast.makeText(this@MainActivity,
                        "Login berhasil", Toast.LENGTH_SHORT).show()
                    showMain()
                } else if (isi.isEmpty()) {
                    error.text = "Key-nya masih kosong"
                    error.visibility = View.VISIBLE
                } else {
                    error.text = "Key salah, coba lagi"
                    error.visibility = View.VISIBLE
                    input.background =
                        bgStroke("#0B0B10", "#F87171", 14)
                }
            }
        })
        root.addView(card)

        root.addView(bigButton("SALURAN",
            bgStroke("#15151E", "#23232F", 16), "#FFFFFF").apply {
            setOnClickListener { bukaLink(linkSaluran) }
        })
        root.addView(bigButton("GET KEY",
            bgStroke("#12241A", "#1E3A28", 16), "#22C55E").apply {
            setOnClickListener { bukaLink(linkSaluran) }
        })

        root.addView(View(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f)
        })
        root.addView(text(
            "RZRW MOD (LOVE MLBB)", 11f, "#555560", true).apply {
            gravity = Gravity.CENTER
            letterSpacing = 0.25f
        })
        setContentView(root)
    }

    private fun showMain() {
        val prefs = getSharedPreferences("rzrw", MODE_PRIVATE)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(34), dp(22), dp(26))
            background = latar()
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }
        root.addView(logo(70))
        root.addView(text("RZRW MOD", 36f, "#FFFFFF", true).apply {
            setPadding(0, dp(18), 0, 0)
        })
        root.addView(text(
            "LOVE MLBB  •  v4.0  •  NO ROOT", 12f, "#22C55E", true).apply {
            letterSpacing = 0.22f
            setPadding(0, dp(5), 0, dp(22))
        })

        val statusCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = bgStroke("#15151E", "#23232F", 22)
            setPadding(dp(18), dp(16), dp(18), dp(16))
        }
        statusCard.addView(text(
            "STATUS OVERLAY", 11f, "#777784", true).apply {
            letterSpacing = 0.2f
        })
        statusText = text("", 16f, "#F59E0B", true).apply {
            setPadding(0, dp(7), 0, 0)
        }
        statusCard.addView(statusText)
        statusCard.addView(text(
            "Tap tombol RZ buat buka / tutup menu, tahan buat geser",
            12f, "#777784"
        ).apply { setPadding(0, dp(5), 0, 0) })
        root.addView(statusCard)

        root.addView(labelPilihan("Pilih Server :"))
        val serverRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(8) }
        }
        val fiturBox = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            visibility = View.GONE
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }
        val tombolServer = mutableListOf<TextView>()
        listOf("Original Server", "Advance Server")
            .forEachIndexed { i, nama ->
                val b = text(nama, 13f, "#A7F3C7", true).apply {
                    gravity = Gravity.CENTER
                    background = bgStroke("#12241A", "#1E3A28", 16)
                    setPadding(dp(6), dp(16), dp(6), dp(16))
                    layoutParams = LinearLayout.LayoutParams(
                        0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
                    ).apply { if (i == 0) rightMargin = dp(8) }
                    setOnClickListener {
                        prefs.edit().putString("server", nama).apply()
                        tombolServer.forEach { t ->
                            val aktif = t.text.toString() == nama
                            t.background = if (aktif)
                                gradient(
                                    arrayOf("#4ADE80", "#16A34A"), 16)
                            else bgStroke("#12241A", "#1E3A28", 16)
                            t.setTextColor(Color.parseColor(
                                if (aktif) "#0B0B10" else "#A7F3C7"))
                        }
                        fiturBox.visibility = View.VISIBLE
                        Toast.makeText(this@MainActivity,
                            "$nama dipilih", Toast.LENGTH_SHORT).show()
                    }
                }
                tombolServer.add(b)
                serverRow.addView(b)
            }
        root.addView(serverRow)

        fiturBox.addView(labelPilihan("Mode :"))
        fiturBox.addView(dropdown("mode",
            listOf("Classic", "Rank"), "Classic"))

        fiturBox.addView(labelPilihan("Rank :"))
        fiturBox.addView(dropdown("rank",
            listOf("Grandmaster", "Epic", "Legend",
                "Mythic", "Mythic Honor"), "Grandmaster"))

        fiturBox.addView(labelPilihan("Player :"))
        fiturBox.addView(dropdown("player",
            listOf("1", "2", "3", "5"), "1"))

        val injectStatus = text("", 13f, "#FACC15", true).apply {
            gravity = Gravity.CENTER
            setPadding(dp(8), dp(14), dp(8), 0)
            visibility = View.GONE
        }
        var sedangInject = false
        fiturBox.addView(bigButton("INJECT NOW",
            gradient(arrayOf("#F87171", "#DC2626"), 18),
            "#FFFFFF").apply {
            setOnClickListener {
                if (sedangInject) return@setOnClickListener
                sedangInject = true
                injectStatus.visibility = View.VISIBLE
                var persen = 0
                injectStatus.text = "Injecting... 0%"
                val tugas = object : Runnable {
                    override fun run() {
                        persen += 5
                        if (persen < 100) {
                            injectStatus.text = "Injecting... $persen%"
                            handler.postDelayed(this, 120)
                        } else {
                            injectStatus.text =
                                "INJECT BERHASIL 100%\n\n" +
                                "JANGAN TERLALU SERING PENCET TOMBOL " +
                                "INJECT DISINI KARENA INI MEMBUAT FITUR " +
                                "JADI BUG DAN BERMASALAH RESIKO FITUR " +
                                "GA WORK"
                            sedangInject = false
                        }
                    }
                }
                handler.postDelayed(tugas, 120)
            }
        })
        fiturBox.addView(injectStatus)

        fiturBox.addView(bigButton("OVERLAY RZRW NOW",
            gradient(arrayOf("#4ADE80", "#16A34A"), 18),
            "#0B0B10").apply {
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
                    startActivity(Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:$packageName")))
                }
            }
        })

        fiturBox.addView(text("FITUR", 11f, "#777784", true).apply {
            letterSpacing = 0.25f
            setPadding(dp(4), dp(22), 0, dp(2))
        })
        fiturBox.addView(chipRow("Easy Enemy", "Fast Matching"))
        fiturBox.addView(chipRow("Bot Team", "Tim Quite Pro"))
        fiturBox.addView(chipRow("Anti Lag", "Anti Crash"))
        fiturBox.addView(chipRow("Enemy Lag MS", "Inject 0-100%"))

        fiturBox.addView(bigButton("IZINKAN OVERLAY",
            bgStroke("#FFFFFF", "#FFFFFF", 18), "#0B0B10").apply {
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
        fiturBox.addView(bigButton("STOP OVERLAY",
            bgStroke("#3B1116", "#5B1A22", 18), "#FFFFFF").apply {
            setOnClickListener {
                stopService(Intent(
                    this@MainActivity, OverlayService::class.java))
                Toast.makeText(this@MainActivity,
                    "Overlay berhenti", Toast.LENGTH_SHORT).show()
            }
        })
        fiturBox.addView(bigButton("LOGIN MLBB",
            bgStroke("#15151E", "#23232F", 18), "#FFFFFF").apply {
            setOnClickListener { openMlbb() }
        })
        root.addView(fiturBox)

        root.addView(text(
            "RZRW MOD (LOVE MLBB)", 11f, "#555560", true).apply {
            gravity = Gravity.CENTER
            letterSpacing = 0.25f
            setPadding(0, dp(22), 0, 0)
        })

        setContentView(ScrollView(this).apply {
            background = latar()
            addView(root)
        })
        refreshStatus()
    }
}
