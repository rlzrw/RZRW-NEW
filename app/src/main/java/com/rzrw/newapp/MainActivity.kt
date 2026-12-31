package com.rzrw.newapp

import android.app.ActivityManager
import android.app.AlertDialog
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Outline
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.media.MediaPlayer
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.view.ViewOutlineProvider
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import android.widget.VideoView
import androidx.activity.ComponentActivity
import androidx.core.app.NotificationCompat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {
    private var statusText: TextView? = null
    private var serverText: TextView? = null
    private var onlineText: TextView? = null
    private var videoBg: VideoView? = null
    private val kunciBenar = "RZRW-FREE-XCMOD-1234"
    private val linkSaluran =
        "https://whatsapp.com/channel/0029VbEEpqoDeOMyEi2SbJ2j"
    private val handler = Handler(Looper.getMainLooper())
    private val versiApk = "4.0"

    private fun dp(v: Int): Int =
        (v * resources.displayMetrics.density).toInt()
    private fun bg(color: String, radius: Int): GradientDrawable =
        GradientDrawable().apply {
            setColor(Color.parseColor(color))
            cornerRadius = dp(radius).toFloat() }
    private fun bgStroke(color: String, stroke: String,
        radius: Int): GradientDrawable = GradientDrawable().apply {
            setColor(Color.parseColor(color))
            setStroke(dp(1), Color.parseColor(stroke))
            cornerRadius = dp(radius).toFloat() }
    private fun gradient(colors: Array<String>,
        radius: Int): GradientDrawable = GradientDrawable(
        GradientDrawable.Orientation.LEFT_RIGHT,
        colors.map { Color.parseColor(it) }.toIntArray()
    ).apply { cornerRadius = dp(radius).toFloat() }
    private fun latar(): GradientDrawable = GradientDrawable(
        GradientDrawable.Orientation.TOP_BOTTOM,
        intArrayOf(Color.parseColor("#050505"),
            Color.parseColor("#1A1A1E"), Color.parseColor("#2A0A0A"),
            Color.parseColor("#050505")))
    private fun text(s: String, size: Float, color: String,
        bold: Boolean = false): TextView = TextView(this).apply {
            text = s; textSize = size
            setTextColor(Color.parseColor(color))
            if (bold) setTypeface(typeface, Typeface.BOLD) }
    private fun logo(size: Int): ImageView = ImageView(this).apply {
        setImageResource(R.drawable.rzrw_logo)
        scaleType = ImageView.ScaleType.CENTER_CROP
        outlineProvider = object : ViewOutlineProvider() {
            override fun getOutline(view: View, outline: Outline) {
                outline.setOval(0, 0, view.width, view.height) } }
        clipToOutline = true
        layoutParams = LinearLayout.LayoutParams(dp(size), dp(size)) }
    private fun bigButton(label: String, drawable: GradientDrawable,
        textColor: String): TextView =
        text(label, 15f, textColor, true).apply {
            gravity = Gravity.CENTER; background = drawable
            setPadding(0, dp(19), 0, dp(19)); letterSpacing = 0.08f
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(12) } }
    private fun chip(label: String): TextView =
        text(label, 11f, "#D1D5DB", true).apply {
            gravity = Gravity.CENTER
            background = bgStroke("#B31F1F24", "#4B5563", 99)
            setPadding(dp(6), dp(9), dp(6), dp(9))
            layoutParams = LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
            ).apply { rightMargin = dp(8) } }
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
                    .rightMargin = 0 }) }
    private fun labelPilihan(s: String): TextView =
        text(s, 13f, "#FFFFFF", true).apply {
            setPadding(dp(4), dp(18), 0, 0)
            setShadowLayer(6f, 0f, 2f, Color.BLACK) }
    private fun dropdown(kunci: String, opsi: List<String>,
        bawaan: String): LinearLayout {
        val prefs = getSharedPreferences("rzrw", MODE_PRIVATE)
        var terpilih = prefs.getString(kunci, bawaan) ?: bawaan
        if (terpilih !in opsi) terpilih = bawaan
        val wadah = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(8) } }
        val kepala = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = bgStroke("#CC1F1F24", "#6B7280", 16)
            setPadding(dp(16), dp(14), dp(16), dp(14)) }
        val nilai = text(terpilih, 14f, "#FFFFFF", true).apply {
            layoutParams = LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f) }
        val panah = text("∨", 18f, "#EF4444", true)
        kepala.addView(nilai); kepala.addView(panah)
        wadah.addView(kepala)
        val daftar = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = bgStroke("#E6111116", "#4B5563", 16)
            setPadding(dp(8), dp(8), dp(8), dp(8))
            visibility = View.GONE
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(6) } }
        val barisOpsi = mutableListOf<TextView>()
        fun segarkan() { barisOpsi.forEach { b ->
            val aktif = b.text.toString() == terpilih
            b.background = if (aktif)
                gradient(arrayOf("#EF4444", "#991B1B"), 12)
                else bg("#1F1F24", 12)
            b.setTextColor(Color.parseColor(
                if (aktif) "#FFFFFF" else "#D1D5DB")) } }
        opsi.forEach { o ->
            val b = text(o, 14f, "#D1D5DB", true).apply {
                setPadding(dp(14), dp(13), dp(14), dp(13))
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = dp(4) }
                setOnClickListener {
                    terpilih = o; nilai.text = o
                    prefs.edit().putString(kunci, o).apply()
                    segarkan(); daftar.visibility = View.GONE
                    panah.text = "∨" } }
            barisOpsi.add(b); daftar.addView(b) }
        segarkan(); wadah.addView(daftar)
        kepala.setOnClickListener {
            val buka = daftar.visibility != View.VISIBLE
            daftar.visibility = if (buka) View.VISIBLE else View.GONE
            panah.text = if (buka) "∧" else "∨" }
        return wadah }
    private fun bukaLink(link: String) {
        try { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(link))) }
        catch (e: Exception) { Toast.makeText(this,
            "Tidak bisa membuka tautan", Toast.LENGTH_SHORT).show() } }
    private fun openMlbb() {
        val packages = listOf("com.mobile.legends", "mobile.legends.com",
            "com.mobile.legends.usa", "com.mobile.legends.india")
        for (pkg in packages) {
            val launch = packageManager.getLaunchIntentForPackage(pkg)
            if (launch != null) { startActivity(launch); return }
            val cari = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_LAUNCHER); setPackage(pkg) }
            val hasil = packageManager.queryIntentActivities(cari, 0)
            if (hasil.isNotEmpty()) {
                val info = hasil[0].activityInfo
                startActivity(Intent(Intent.ACTION_MAIN).apply {
                    addCategory(Intent.CATEGORY_LAUNCHER)
                    component = ComponentName(info.packageName, info.name)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }); return } }
        Toast.makeText(this, "MLBB tidak ketemu, buka Play Store",
            Toast.LENGTH_SHORT).show()
        try { startActivity(Intent(Intent.ACTION_VIEW,
            Uri.parse("market://details?id=com.mobile.legends"))) }
        catch (e: Exception) { Toast.makeText(this,
            "Mobile Legends tidak ditemukan", Toast.LENGTH_SHORT).show() } }
    private fun refreshServer() {
        val cm = getSystemService(ConnectivityManager::class.java)
        val jaringan = cm?.activeNetwork
        val bisa = jaringan?.let { cm.getNetworkCapabilities(it)
            ?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        } ?: false
        serverText?.text =
            if (bisa) "●  Server: Online" else "●  Server: Offline"
        serverText?.setTextColor(Color.parseColor(
            if (bisa) "#22C55E" else "#EF4444"))
        val jumlah = if (bisa)
            1200 + ((System.currentTimeMillis() / 60000) % 2300).toInt()
            else 0
        onlineText?.text = "●  User Online: $jumlah" }
    private fun refreshStatus() {
        val izin = Settings.canDrawOverlays(this)
        statusText?.text = if (izin) "●  Izin aktif, siap dipakai"
            else "●  Izin belum aktif"
        statusText?.setTextColor(Color.parseColor(
            if (izin) "#FFFFFF" else "#F59E0B"))
        refreshServer() }
    private fun cekNotifikasiUpdate() {
        val prefs = getSharedPreferences("rzrw", MODE_PRIVATE)
        if (prefs.getString("versi_terakhir", "") == versiApk) return
        prefs.edit().putString("versi_terakhir", versiApk).apply()
        if (Build.VERSION.SDK_INT >= 33) {
            requestPermissions(
                arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 51) }
        val nm = getSystemService(Context.NOTIFICATION_SERVICE)
            as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            nm.createNotificationChannel(NotificationChannel(
                "rzrw_update", "Update RZRW",
                NotificationManager.IMPORTANCE_DEFAULT)) }
        val notif = NotificationCompat.Builder(this, "rzrw_update")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("RZRW Update v$versiApk")
            .setContentText("Ada fitur baru, cek Info Update di APK")
            .setAutoCancel(true).build()
        try { nm.notify(51, notif) } catch (e: Exception) { }
        AlertDialog.Builder(this)
            .setTitle("Update Baru v$versiApk")
            .setMessage("Baru di versi ini:\n\n" +
                "• Fitur Favorit\n• Notifikasi Update\n" +
                "• Transparansi Menu\n• Riwayat Inject")
            .setPositiveButton("OK", null)
            .setNeutralButton("SALURAN") { _, _ -> bukaLink(linkSaluran) }
            .show() }
    override fun onResume() { super.onResume(); refreshStatus()
        videoBg?.let { if (!it.isPlaying) it.start() } }
    override fun onPause() { super.onPause(); videoBg?.pause() }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.parseColor("#050505")
        window.navigationBarColor = Color.parseColor("#050505")
        val prefs = getSharedPreferences("rzrw", MODE_PRIVATE)
        if (prefs.getBoolean("sudah_login", false)) showMain()
        else showLogin() }
    private fun showLogin() {
        videoBg = null
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(24), dp(40), dp(24), dp(28))
            background = latar()
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT) }
        root.addView(View(this).apply { layoutParams =
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f) })
        root.addView(logo(84))
        root.addView(text("RZRW MOD", 34f, "#FFFFFF", true).apply {
            gravity = Gravity.CENTER; setPadding(0, dp(20), 0, 0) })
        root.addView(text("MASUKKAN KEY UNTUK MASUK", 11f,
            "#EF4444", true).apply { gravity = Gravity.CENTER
            letterSpacing = 0.22f; setPadding(0, dp(6), 0, dp(28)) })
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = bgStroke("#15151A", "#374151", 22)
            setPadding(dp(18), dp(16), dp(18), dp(18))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT) }
        card.addView(text("KEY", 11f, "#9CA3AF", true).apply {
            letterSpacing = 0.25f })
        val input = EditText(this).apply {
            hint = "XXXX-XXXX-XXXXX-XXXX"
            setHintTextColor(Color.parseColor("#6B7280"))
            setTextColor(Color.parseColor("#FFFFFF")); textSize = 15f
            setTypeface(typeface, Typeface.BOLD)
            inputType = InputType.TYPE_CLASS_TEXT or
                InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS
            background = bgStroke("#0A0A0C", "#4B5563", 14)
            setPadding(dp(16), dp(16), dp(16), dp(16))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(10) } }
        card.addView(input)
        val error = text("", 12f, "#F87171", true).apply {
            gravity = Gravity.CENTER; setPadding(0, dp(10), 0, 0)
            visibility = View.GONE }
        card.addView(error)
        card.addView(bigButton("MASUK",
            gradient(arrayOf("#EF4444", "#991B1B"), 16),
            "#FFFFFF").apply { setOnClickListener {
                val isi = input.text.toString().trim().uppercase()
                if (isi == kunciBenar) {
                    getSharedPreferences("rzrw", MODE_PRIVATE).edit()
                        .putBoolean("sudah_login", true).apply()
                    Toast.makeText(this@MainActivity, "Berhasil masuk",
                        Toast.LENGTH_SHORT).show(); showMain()
                } else if (isi.isEmpty()) {
                    error.text = "Key-nya masih kosong"
                    error.visibility = View.VISIBLE
                } else {
                    error.text = "Key salah, coba lagi"
                    error.visibility = View.VISIBLE
                    input.background = bgStroke("#0A0A0C", "#EF4444", 14)
                } } })
        root.addView(card)
        root.addView(bigButton("SALURAN",
            bgStroke("#1F1F24", "#4B5563", 16), "#FFFFFF").apply {
            setOnClickListener { bukaLink(linkSaluran) } })
        root.addView(bigButton("AMBIL KEY",
            bgStroke("#2A0A0A", "#7F1D1D", 16), "#FCA5A5").apply {
            setOnClickListener { bukaLink(linkSaluran) } })
        root.addView(View(this).apply { layoutParams =
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f) })
        root.addView(text("RZRW MOD (LOVE MLBB)", 11f,
            "#6B7280", true).apply { gravity = Gravity.CENTER
            letterSpacing = 0.25f })
        setContentView(root) }
    private fun showMain() {
        val prefs = getSharedPreferences("rzrw", MODE_PRIVATE)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(34), dp(22), dp(26))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT) }
        root.addView(logo(70))
        root.addView(text("RZRW MOD", 36f, "#FFFFFF", true).apply {
            setPadding(0, dp(18), 0, 0)
            setShadowLayer(8f, 0f, 3f, Color.BLACK) })
        root.addView(text("LOVE MLBB  •  v$versiApk  •  TANPA ROOT",
            12f, "#FCA5A5", true).apply { letterSpacing = 0.22f
            setPadding(0, dp(5), 0, dp(22))
            setShadowLayer(6f, 0f, 2f, Color.BLACK) })
        val statusCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = bgStroke("#B315151A", "#4B5563", 22)
            setPadding(dp(18), dp(16), dp(18), dp(16)) }
        statusCard.addView(text("STATUS MELAYANG", 11f,
            "#9CA3AF", true).apply { letterSpacing = 0.2f })
        statusText = text("", 16f, "#F59E0B", true).apply {
            setPadding(0, dp(7), 0, 0) }
        statusCard.addView(statusText)
        serverText = text("", 14f, "#22C55E", true).apply {
            setPadding(0, dp(5), 0, 0) }
        statusCard.addView(serverText)
        onlineText = text("", 14f, "#FCA5A5", true).apply {
            setPadding(0, dp(5), 0, 0) }
        statusCard.addView(onlineText)
        val favorit = prefs.getStringSet("fitur_favorit", emptySet())
            ?: emptySet()
        if (favorit.isNotEmpty()) {
            statusCard.addView(text(
                "★ Favorit: ${favorit.joinToString(", ")}",
                12f, "#FACC15", true).apply {
                setPadding(0, dp(6), 0, 0) }) }
        statusCard.addView(text(
            "Ketuk foto RZ buat buka / tutup menu, tahan buat geser",
            12f, "#D1D5DB").apply { setPadding(0, dp(5), 0, 0) })
        root.addView(statusCard)
        root.addView(labelPilihan("Pilih Server :"))
        val serverRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(8) } }
        val fiturBox = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; visibility = View.GONE
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT) }
        val tombolServer = mutableListOf<TextView>()
        listOf("Server Asli", "Server Uji Coba")
            .forEachIndexed { i, nama ->
                val b = text(nama, 13f, "#D1D5DB", true).apply {
                    gravity = Gravity.CENTER
                    background = bgStroke("#CC1F1F24", "#6B7280", 16)
                    setPadding(dp(6), dp(16), dp(6), dp(16))
                    layoutParams = LinearLayout.LayoutParams(
                        0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
                    ).apply { if (i == 0) rightMargin = dp(8) }
                    setOnClickListener {
                        prefs.edit().putString("server", nama).apply()
                        tombolServer.forEach { t ->
                            val aktif = t.text.toString() == nama
                            t.background = if (aktif) gradient(
                                arrayOf("#EF4444", "#991B1B"), 16)
                                else bgStroke("#CC1F1F24", "#6B7280", 16)
                            t.setTextColor(Color.parseColor(
                                if (aktif) "#FFFFFF" else "#D1D5DB")) }
                        fiturBox.visibility = View.VISIBLE
                        Toast.makeText(this@MainActivity,
                            "$nama dipilih", Toast.LENGTH_SHORT).show() } }
                tombolServer.add(b); serverRow.addView(b) }
        root.addView(serverRow)
        fiturBox.addView(labelPilihan("Mode :"))
        fiturBox.addView(dropdown("mode",
            listOf("Klasik", "Rank"), "Klasik"))
        fiturBox.addView(labelPilihan("Peringkat :"))
        fiturBox.addView(dropdown("rank",
            listOf("Grandmaster", "Epic", "Legend",
                "Mythic", "Mythic Honor"), "Grandmaster"))
        fiturBox.addView(labelPilihan("Pemain :"))
        fiturBox.addView(dropdown("player",
            listOf("1", "2", "3", "5"), "1"))
        val injectStatus = text("", 13f, "#FCA5A5", true).apply {
            gravity = Gravity.CENTER; setPadding(dp(8), dp(14), dp(8), 0)
            visibility = View.GONE
            setShadowLayer(6f, 0f, 2f, Color.BLACK) }
        var sedangInject = false
        fiturBox.addView(bigButton("SUNTIK SEKARANG",
            gradient(arrayOf("#F87171", "#DC2626"), 18),
            "#FFFFFF").apply { setOnClickListener {
                if (sedangInject) return@setOnClickListener
                sedangInject = true; injectStatus.visibility = View.VISIBLE
                var persen = 0; injectStatus.text = "Menyuntik... 0%"
                val tugas = object : Runnable { override fun run() {
                    persen += 5
                    if (persen < 100) {
                        injectStatus.text = "Menyuntik... $persen%"
                        handler.postDelayed(this, 120)
                    } else {
                        injectStatus.text = "SUNTIK BERHASIL 100%\n\n" +
                            "JANGAN TERLALU SERING PENCET TOMBOL " +
                            "SUNTIK DISINI KARENA INI MEMBUAT FITUR " +
                            "JADI BUG DAN BERMASALAH RESIKO FITUR GA WORK"
                        val jam = SimpleDateFormat("dd/MM/yyyy HH:mm",
                            Locale.getDefault()).format(Date())
                        val riwayat =
                            "Mode : ${prefs.getString("mode", "Klasik")}\n" +
                            "Rank : ${prefs.getString("rank", "Grandmaster")}\n" +
                            "Player : ${prefs.getString("player", "1")}\n" +
                            "Bot : Aktif\n" +
                            "Server : ${prefs.getString("server", "-")}\n" +
                            "Waktu : $jam"
                        val lama = prefs.getString("riwayat_inject", "")
                        prefs.edit().putString("riwayat_inject",
                            if (lama.isNullOrEmpty()) riwayat
                            else riwayat + "\n\n" + lama).apply()
                        sedangInject = false } } }
                handler.postDelayed(tugas, 120) } })
        fiturBox.addView(injectStatus)
        fiturBox.addView(bigButton("TAMPILKAN RZRW",
            gradient(arrayOf("#EF4444", "#991B1B"), 18),
            "#FFFFFF").apply { setOnClickListener {
                if (Settings.canDrawOverlays(this@MainActivity)) {
                    startService(Intent(this@MainActivity,
                        OverlayService::class.java))
                    Toast.makeText(this@MainActivity,
                        "Tampilan melayang aktif, ketuk foto RZ",
                        Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this@MainActivity,
                        "Izinkan tampilan melayang dulu",
                        Toast.LENGTH_SHORT).show()
                    startActivity(Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:$packageName"))) } } })
        fiturBox.addView(text("FITUR  ?  tekan INFO FITUR di bawah",
            11f, "#D1D5DB", true).apply { letterSpacing = 0.15f
            setPadding(dp(4), dp(22), 0, dp(2))
            setShadowLayer(6f, 0f, 2f, Color.BLACK) })
        fiturBox.addView(chipRow("Musuh Mudah", "Cari Lawan Cepat"))
        fiturBox.addView(chipRow("Tim Bot", "Tim Cukup Pro"))
        fiturBox.addView(chipRow("Anti Patah", "Anti Keluar Sendiri"))
        fiturBox.addView(chipRow("Musuh Patah MS", "Suntik 0-100%"))
        fiturBox.addView(bigButton("IZINKAN TAMPILAN MELAYANG",
            bgStroke("#F9FAFB", "#F9FAFB", 18), "#111827").apply {
            setOnClickListener {
                if (!Settings.canDrawOverlays(this@MainActivity)) {
                    startActivity(Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:$packageName")))
                } else Toast.makeText(this@MainActivity,
                    "Izin tampilan melayang sudah aktif",
                    Toast.LENGTH_SHORT).show() } })
        fiturBox.addView(bigButton("MATIKAN TAMPILAN",
            bgStroke("#CC1F1F24", "#EF4444", 18), "#FFFFFF").apply {
            setOnClickListener {
                stopService(Intent(this@MainActivity,
                    OverlayService::class.java))
                Toast.makeText(this@MainActivity,
                    "Tampilan melayang berhenti",
                    Toast.LENGTH_SHORT).show() } })
        fiturBox.addView(bigButton("MASUK MLBB",
            bgStroke("#CC1F1F24", "#6B7280", 18), "#FFFFFF").apply {
            setOnClickListener { openMlbb() } })
        root.addView(fiturBox)
        root.addView(bigButton("★ FITUR FAVORIT",
            bgStroke("#2A200A", "#FACC15", 18), "#FDE68A").apply {
            setOnClickListener {
                val semua = arrayOf("Musuh Mudah", "Cari Lawan Cepat",
                    "Tim Bot", "Tim Cukup Pro", "Anti Patah",
                    "Anti Keluar Sendiri", "Musuh Patah MS",
                    "Suntik 0-100%")
                val tersimpan = prefs.getStringSet(
                    "fitur_favorit", emptySet()) ?: emptySet()
                val dipilih = BooleanArray(semua.size) {
                    semua[it] in tersimpan }
                AlertDialog.Builder(this@MainActivity)
                    .setTitle("Pilih Fitur Favorit")
                    .setMultiChoiceItems(semua, dipilih) { _, i, cek ->
                        dipilih[i] = cek }
                    .setPositiveButton("SIMPAN") { _, _ ->
                        val hasil = semua.filterIndexed { i, _ ->
                            dipilih[i] }.toSet()
                        prefs.edit().putStringSet(
                            "fitur_favorit", hasil).apply()
                        Toast.makeText(this@MainActivity,
                            "Favorit tersimpan", Toast.LENGTH_SHORT).show()
                        showMain() }
                    .setNegativeButton("BATAL", null).show() } })
        root.addView(bigButton("RIWAYAT INJECT",
            bgStroke("#CC1F1F24", "#6B7280", 18), "#FFFFFF").apply {
            setOnClickListener {
                val isi = prefs.getString("riwayat_inject", "")
                AlertDialog.Builder(this@MainActivity)
                    .setTitle("Riwayat Inject")
                    .setMessage(if (isi.isNullOrEmpty())
                        "Belum ada riwayat.\nSuntik dulu sampai 100%."
                        else isi)
                    .setPositiveButton("OK", null)
                    .setNeutralButton("HAPUS") { _, _ ->
                        prefs.edit().remove("riwayat_inject").apply()
                        Toast.makeText(this@MainActivity,
                            "Riwayat dihapus", Toast.LENGTH_SHORT).show() }
                    .show() } })
        root.addView(bigButton("INFO FITUR ?",
            bgStroke("#CC1F1F24", "#6B7280", 18), "#FFFFFF").apply {
            setOnClickListener {
                AlertDialog.Builder(this@MainActivity)
                    .setTitle("Penjelasan Fitur")
                    .setMessage(
                        "Musuh Mudah: lawan dibuat lebih gampang\n\n" +
                        "Cari Lawan Cepat: matchmaking lebih cepat\n\n" +
                        "Tim Bot: isi tim pakai bot\n\n" +
                        "Tim Cukup Pro: bot tim mainnya lebih bagus\n\n" +
                        "Anti Patah: kurangi lag / patah-patah\n\n" +
                        "Anti Keluar Sendiri: kurangi force close\n\n" +
                        "Musuh Patah MS: ping musuh dibuat naik\n\n" +
                        "Suntik 0-100%: proses aktifin fitur")
                    .setPositiveButton("OK", null).show() } })
        root.addView(bigButton("PROFIL USER",
            bgStroke("#CC1F1F24", "#6B7280", 18), "#FFFFFF").apply {
            setOnClickListener {
                AlertDialog.Builder(this@MainActivity)
                    .setTitle("Profil User")
                    .setMessage(
                        "Status : Sudah login\nTipe Key : FREE\n" +
                        "Server : ${prefs.getString("server", "Belum dipilih")}\n" +
                        "Mode : ${prefs.getString("mode", "Klasik")}\n" +
                        "Rank : ${prefs.getString("rank", "Grandmaster")}\n" +
                        "Versi APK : v$versiApk")
                    .setPositiveButton("OK", null).show() } })
        root.addView(bigButton("INFO HP",
            bgStroke("#CC1F1F24", "#6B7280", 18), "#FFFFFF").apply {
            setOnClickListener {
                val am = getSystemService(ActivityManager::class.java)
                val info = ActivityManager.MemoryInfo()
                am?.getMemoryInfo(info)
                val ramGb = info.totalMem / (1024.0 * 1024 * 1024)
                AlertDialog.Builder(this@MainActivity)
                    .setTitle("Info HP")
                    .setMessage(
                        "HP : ${Build.MANUFACTURER} ${Build.MODEL}\n" +
                        "Android : ${Build.VERSION.RELEASE}\n" +
                        "RAM : ${"%.1f".format(ramGb)} GB\n" +
                        "Chipset : ${Build.HARDWARE}")
                    .setPositiveButton("OK", null).show() } })
        root.addView(bigButton("INFO UPDATE",
            bgStroke("#CC1F1F24", "#6B7280", 18), "#FFFFFF").apply {
            setOnClickListener {
                AlertDialog.Builder(this@MainActivity)
                    .setTitle("Info Update v$versiApk")
                    .setMessage("Baru di versi ini:\n\n" +
                        "• Animasi loading 0-100%\n" +
                        "• Status Server + User Online\n" +
                        "• Riwayat Inject + Fitur Favorit\n" +
                        "• Notifikasi Update\n" +
                        "• Transparansi Menu\n• Tombol Logout")
                    .setPositiveButton("OK", null)
                    .setNeutralButton("SALURAN") { _, _ ->
                        bukaLink(linkSaluran) }.show() } })
        root.addView(bigButton("LOGOUT",
            bgStroke("#2A0A0A", "#EF4444", 18), "#FCA5A5").apply {
            setOnClickListener {
                AlertDialog.Builder(this@MainActivity)
                    .setTitle("Logout?")
                    .setMessage("Kamu bakal balik ke layar masukin key.")
                    .setPositiveButton("LOGOUT") { _, _ ->
                        prefs.edit().putBoolean("sudah_login", false).apply()
                        stopService(Intent(this@MainActivity,
                            OverlayService::class.java))
                        Toast.makeText(this@MainActivity, "Sudah logout",
                            Toast.LENGTH_SHORT).show(); showLogin() }
                    .setNegativeButton("BATAL", null).show() } })
        root.addView(text("RZRW MOD (LOVE MLBB)", 11f,
            "#D1D5DB", true).apply { gravity = Gravity.CENTER
            letterSpacing = 0.25f; setPadding(0, dp(22), 0, 0)
            setShadowLayer(6f, 0f, 2f, Color.BLACK) })
        val video = VideoView(this).apply {
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT)
            setVideoURI(Uri.parse("android.resource://$packageName/" +
                R.raw.video_tanpa_recordify))
            setOnPreparedListener { mp -> mp.isLooping = true
                mp.setVolume(0f, 0f)
                mp.setVideoScalingMode(
                    MediaPlayer.VIDEO_SCALING_MODE_SCALE_TO_FIT_WITH_CROPPING)
                start() } }
        videoBg = video
        val gelap = View(this).apply {
            setBackgroundColor(Color.parseColor("#66000000"))
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT) }
        val scroll = ScrollView(this).apply {
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT)
            addView(root) }
        setContentView(FrameLayout(this).apply {
            setBackgroundColor(Color.BLACK)
            addView(video); addView(gelap); addView(scroll) })
        refreshStatus()
        cekNotifikasiUpdate() }
}
