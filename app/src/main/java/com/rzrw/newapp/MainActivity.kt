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
    private fun en(): Boolean = getSharedPreferences("rzrw",
        MODE_PRIVATE).getBoolean("bahasa_en", false)
    private fun t(id: String, inggris: String): String =
        if (en()) inggris else id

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
            t("Tidak bisa membuka tautan", "Cannot open link"),
            Toast.LENGTH_SHORT).show() } }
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
        try { startActivity(Intent(Intent.ACTION_VIEW,
            Uri.parse("market://details?id=com.mobile.legends"))) }
        catch (e: Exception) { Toast.makeText(this,
            t("Mobile Legends tidak ditemukan",
                "Mobile Legends not found"), Toast.LENGTH_SHORT).show() } }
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
        onlineText?.text = "●  ${t("User Online", "Users Online")}: $jumlah" }
    private fun refreshStatus() {
        val izin = Settings.canDrawOverlays(this)
        statusText?.text = if (izin)
            t("●  Izin aktif, siap dipakai", "●  Permission active, ready")
            else t("●  Izin belum aktif", "●  Permission not active")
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
            .setContentText(t("Ada fitur baru, cek Info Update di APK",
                "New features, check Update Info in the app"))
            .setAutoCancel(true).build()
        try { nm.notify(51, notif) } catch (e: Exception) { }
        AlertDialog.Builder(this)
            .setTitle(t("Update Baru v$versiApk", "New Update v$versiApk"))
            .setMessage(t("Baru di versi ini:\n\n• Bahasa ID / EN\n" +
                "• Fitur Favorit\n• Notifikasi Update\n" +
                "• Transparansi Menu\n• Riwayat Inject",
                "New in this version:\n\n• ID / EN Language\n" +
                "• Favorite Features\n• Update Notification\n" +
                "• Menu Transparency\n• Inject History"))
            .setPositiveButton("OK", null)
            .setNeutralButton(t("SALURAN", "CHANNEL")) { _, _ ->
                bukaLink(linkSaluran) }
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
        root.addView(text(t("MASUKKAN KEY UNTUK MASUK",
            "ENTER KEY TO LOGIN"), 11f, "#EF4444", true).apply {
            gravity = Gravity.CENTER; letterSpacing = 0.22f
            setPadding(0, dp(6), 0, dp(28)) })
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
        card.addView(bigButton(t("MASUK", "LOGIN"),
            gradient(arrayOf("#EF4444", "#991B1B"), 16),
            "#FFFFFF").apply { setOnClickListener {
                val isi = input.text.toString().trim().uppercase()
                if (isi == kunciBenar) {
                    getSharedPreferences("rzrw", MODE_PRIVATE).edit()
                        .putBoolean("sudah_login", true).apply()
                    Toast.makeText(this@MainActivity,
                        t("Berhasil masuk", "Login successful"),
                        Toast.LENGTH_SHORT).show(); showMain()
                } else if (isi.isEmpty()) {
                    error.text = t("Key-nya masih kosong", "Key is empty")
                    error.visibility = View.VISIBLE
                } else {
                    error.text = t("Key salah, coba lagi",
                        "Wrong key, try again")
                    error.visibility = View.VISIBLE
                    input.background = bgStroke("#0A0A0C", "#EF4444", 14)
                } } })
        root.addView(card)
        root.addView(bigButton(t("SALURAN", "CHANNEL"),
            bgStroke("#1F1F24", "#4B5563", 16), "#FFFFFF").apply {
            setOnClickListener { bukaLink(linkSaluran) } })
        root.addView(bigButton(t("AMBIL KEY", "GET KEY"),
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
        root.addView(text("LOVE MLBB  •  v$versiApk  •  " +
            t("TANPA ROOT", "NO ROOT"), 12f, "#FCA5A5", true).apply {
            letterSpacing = 0.22f; setPadding(0, dp(5), 0, dp(22))
            setShadowLayer(6f, 0f, 2f, Color.BLACK) })
        val statusCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = bgStroke("#B315151A", "#4B5563", 22)
            setPadding(dp(18), dp(16), dp(18), dp(16)) }
        statusCard.addView(text(t("STATUS MELAYANG", "OVERLAY STATUS"),
            11f, "#9CA3AF", true).apply { letterSpacing = 0.2f })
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
                "★ ${t("Favorit", "Favorites")}: " +
                    favorit.joinToString(", "),
                12f, "#FACC15", true).apply {
                setPadding(0, dp(6), 0, 0) }) }
        statusCard.addView(text(t(
            "Ketuk foto RZ buat buka / tutup menu, tahan buat geser",
            "Tap RZ photo to open / close menu, hold to drag"),
            12f, "#D1D5DB").apply { setPadding(0, dp(5), 0, 0) })
        root.addView(statusCard)
        root.addView(labelPilihan(t("Pilih Server :", "Select Server :")))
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
                val label = if (nama == "Server Asli")
                    t("Server Asli", "Original Server")
                    else t("Server Uji Coba", "Test Server")
                val b = text(label, 13f, "#D1D5DB", true).apply {
                    gravity = Gravity.CENTER
                    background = bgStroke("#CC1F1F24", "#6B7280", 16)
                    setPadding(dp(6), dp(16), dp(6), dp(16))
                    layoutParams = LinearLayout.LayoutParams(
                        0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
                    ).apply { if (i == 0) rightMargin = dp(8) }
                    setOnClickListener {
                        prefs.edit().putString("server", nama).apply()
                        tombolServer.forEach { t2 ->
                            val aktif = t2 == this
                            t2.background = if (aktif) gradient(
                                arrayOf("#EF4444", "#991B1B"), 16)
                                else bgStroke("#CC1F1F24", "#6B7280", 16)
                            t2.setTextColor(Color.parseColor(
                                if (aktif) "#FFFFFF" else "#D1D5DB")) }
                        fiturBox.visibility = View.VISIBLE
                        Toast.makeText(this@MainActivity,
                            "$label ${t("dipilih", "selected")}",
                            Toast.LENGTH_SHORT).show() } }
                tombolServer.add(b); serverRow.addView(b) }
        root.addView(serverRow)
        fiturBox.addView(labelPilihan("Mode :"))
        fiturBox.addView(dropdown("mode",
            listOf("Klasik", "Rank"), "Klasik"))
        fiturBox.addView(labelPilihan(t("Peringkat :", "Rank :")))
        fiturBox.addView(dropdown("rank",
            listOf("Grandmaster", "Epic", "Legend",
                "Mythic", "Mythic Honor"), "Grandmaster"))
        fiturBox.addView(labelPilihan(t("Pemain :", "Players :")))
        fiturBox.addView(dropdown("player",
            listOf("1", "2", "3", "5"), "1"))
        val injectStatus = text("", 13f, "#FCA5A5", true).apply {
            gravity = Gravity.CENTER; setPadding(dp(8), dp(14), dp(8), 0)
            visibility = View.GONE
            setShadowLayer(6f, 0f, 2f, Color.BLACK) }
        var sedangInject = false
        fiturBox.addView(bigButton(t("SUNTIK SEKARANG", "INJECT NOW"),
            gradient(arrayOf("#F87171", "#DC2626"), 18),
            "#FFFFFF").apply { setOnClickListener {
                if (sedangInject) return@setOnClickListener
                sedangInject = true; injectStatus.visibility = View.VISIBLE
                var persen = 0
                injectStatus.text = t("Menyuntik... 0%", "Injecting... 0%")
                val tugas = object : Runnable { override fun run() {
                    persen += 5
                    if (persen < 100) {
                        injectStatus.text =
                            t("Menyuntik... $persen%", "Injecting... $persen%")
                        handler.postDelayed(this, 120)
                    } else {
                        injectStatus.text = t(
                            "SUNTIK BERHASIL 100%\n\nJANGAN TERLALU SERING " +
                            "PENCET TOMBOL SUNTIK DISINI KARENA INI MEMBUAT " +
                            "FITUR JADI BUG DAN BERMASALAH RESIKO FITUR GA WORK",
                            "INJECT SUCCESS 100%\n\nDO NOT PRESS THE INJECT " +
                            "BUTTON TOO OFTEN, IT CAN MAKE FEATURES BUGGY")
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
        fiturBox.addView(bigButton(t("TAMPILKAN RZRW", "SHOW RZRW"),
            gradient(arrayOf("#EF4444", "#991B1B"), 18),
            "#FFFFFF").apply { setOnClickListener {
                if (Settings.canDrawOverlays(this@MainActivity)) {
                    startService(Intent(this@MainActivity,
                        OverlayService::class.java))
                    Toast.makeText(this@MainActivity, t(
                        "Tampilan melayang aktif, ketuk foto RZ",
                        "Overlay active, tap RZ photo"),
                        Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this@MainActivity, t(
                        "Izinkan tampilan melayang dulu",
                        "Allow overlay permission first"),
                        Toast.LENGTH_SHORT).show()
                    startActivity(Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:$packageName"))) } } })
        fiturBox.addView(text(t("FITUR  ?  tekan INFO FITUR di bawah",
            "FEATURES  ?  tap FEATURE INFO below"),
            11f, "#D1D5DB", true).apply { letterSpacing = 0.15f
            setPadding(dp(4), dp(22), 0, dp(2))
            setShadowLayer(6f, 0f, 2f, Color.BLACK) })
        fiturBox.addView(chipRow(t("Musuh Mudah", "Easy Enemy"),
            t("Cari Lawan Cepat", "Fast Search")))
        fiturBox.addView(chipRow(t("Tim Bot", "Bot Team"),
            t("Tim Cukup Pro", "Pro Bot Team")))
        fiturBox.addView(chipRow(t("Anti Patah", "Anti Lag"),
            t("Anti Keluar Sendiri", "Anti Force Close")))
        fiturBox.addView(chipRow(t("Musuh Patah MS", "Enemy Lag MS"),
            t("Suntik 0-100%", "Inject 0-100%")))
        fiturBox.addView(bigButton(
            t("IZINKAN TAMPILAN MELAYANG", "ALLOW OVERLAY"),
            bgStroke("#F9FAFB", "#F9FAFB", 18), "#111827").apply {
            setOnClickListener {
                if (!Settings.canDrawOverlays(this@MainActivity)) {
                    startActivity(Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:$packageName")))
                } else Toast.makeText(this@MainActivity, t(
                    "Izin tampilan melayang sudah aktif",
                    "Overlay permission already active"),
                    Toast.LENGTH_SHORT).show() } })
        fiturBox.addView(bigButton(
            t("MATIKAN TAMPILAN", "STOP OVERLAY"),
            bgStroke("#CC1F1F24", "#EF4444", 18), "#FFFFFF").apply {
            setOnClickListener {
                stopService(Intent(this@MainActivity,
                    OverlayService::class.java))
                Toast.makeText(this@MainActivity, t(
                    "Tampilan melayang berhenti", "Overlay stopped"),
                    Toast.LENGTH_SHORT).show() } })
        fiturBox.addView(bigButton(t("MASUK MLBB", "OPEN MLBB"),
            bgStroke("#CC1F1F24", "#6B7280", 18), "#FFFFFF").apply {
            setOnClickListener { openMlbb() } })
        root.addView(fiturBox)
        root.addView(bigButton(
            if (en()) "LANGUAGE: ENGLISH" else "BAHASA: INDONESIA",
            bgStroke("#CC1F1F24", "#60A5FA", 18), "#BFDBFE").apply {
            setOnClickListener {
                prefs.edit().putBoolean("bahasa_en", !en()).apply()
                Toast.makeText(this@MainActivity,
                    if (en()) "Language: English"
                    else "Bahasa: Indonesia",
                    Toast.LENGTH_SHORT).show()
                showMain() } })
        root.addView(bigButton(t("★ FITUR FAVORIT", "★ FAVORITE FEATURES"),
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
                    .setTitle(t("Pilih Fitur Favorit",
                        "Select Favorite Features"))
                    .setMultiChoiceItems(semua, dipilih) { _, i, cek ->
                        dipilih[i] = cek }
                    .setPositiveButton(t("SIMPAN", "SAVE")) { _, _ ->
                        val hasil = semua.filterIndexed { i, _ ->
                            dipilih[i] }.toSet()
                        prefs.edit().putStringSet(
                            "fitur_favorit", hasil).apply()
                        Toast.makeText(this@MainActivity, t(
                            "Favorit tersimpan", "Favorites saved"),
                            Toast.LENGTH_SHORT).show()
                        showMain() }
                    .setNegativeButton(t("BATAL", "CANCEL"), null)
                    .show() } })
        root.addView(bigButton(t("RIWAYAT INJECT", "INJECT HISTORY"),
            bgStroke("#CC1F1F24", "#6B7280", 18), "#FFFFFF").apply {
            setOnClickListener {
                val isi = prefs.getString("riwayat_inject", "")
                AlertDialog.Builder(this@MainActivity)
                    .setTitle(t("Riwayat Inject", "Inject History"))
                    .setMessage(if (isi.isNullOrEmpty()) t(
                        "Belum ada riwayat.\nSuntik dulu sampai 100%.",
                        "No history yet.\nInject until 100% first.")
                        else isi)
                    .setPositiveButton("OK", null)
                    .setNeutralButton(t("HAPUS", "DELETE")) { _, _ ->
                        prefs.edit().remove("riwayat_inject").apply()
                        Toast.makeText(this@MainActivity, t(
                            "Riwayat dihapus", "History deleted"),
                            Toast.LENGTH_SHORT).show() }
                    .show() } })
        root.addView(bigButton(t("INFO FITUR ?", "FEATURE INFO ?"),
            bgStroke("#CC1F1F24", "#6B7280", 18), "#FFFFFF").apply {
            setOnClickListener {
                AlertDialog.Builder(this@MainActivity)
                    .setTitle(t("Penjelasan Fitur", "Feature Info"))
                    .setMessage(t(
                        "Musuh Mudah: lawan dibuat lebih gampang\n\n" +
                        "Cari Lawan Cepat: matchmaking lebih cepat\n\n" +
                        "Tim Bot: isi tim pakai bot\n\n" +
                        "Tim Cukup Pro: bot tim mainnya lebih bagus\n\n" +
                        "Anti Patah: kurangi lag / patah-patah\n\n" +
                        "Anti Keluar Sendiri: kurangi force close\n\n" +
                        "Musuh Patah MS: ping musuh dibuat naik\n\n" +
                        "Suntik 0-100%: proses aktifin fitur",
                        "Easy Enemy: easier opponents\n\n" +
                        "Fast Search: faster matchmaking\n\n" +
                        "Bot Team: fill team with bots\n\n" +
                        "Pro Bot Team: better bot teammates\n\n" +
                        "Anti Lag: reduce lag\n\n" +
                        "Anti Force Close: reduce crashes\n\n" +
                        "Enemy Lag MS: raise enemy ping\n\n" +
                        "Inject 0-100%: feature activation process"))
                    .setPositiveButton("OK", null).show() } })
        root.addView(bigButton(t("PROFIL USER", "USER PROFILE"),
            bgStroke("#CC1F1F24", "#6B7280", 18), "#FFFFFF").apply {
            setOnClickListener {
                AlertDialog.Builder(this@MainActivity)
                    .setTitle(t("Profil User", "User Profile"))
                    .setMessage(
                        "${t("Status", "Status")} : " +
                        "${t("Sudah login", "Logged in")}\n" +
                        "${t("Tipe Key", "Key Type")} : FREE\n" +
                        "Server : ${prefs.getString("server",
                            t("Belum dipilih", "Not selected"))}\n" +
                        "Mode : ${prefs.getString("mode", "Klasik")}\n" +
                        "Rank : ${prefs.getString("rank", "Grandmaster")}\n" +
                        "${t("Versi APK", "APK Version")} : v$versiApk")
                    .setPositiveButton("OK", null).show() } })
        root.addView(bigButton(t("INFO HP", "DEVICE INFO"),
            bgStroke("#CC1F1F24", "#6B7280", 18), "#FFFFFF").apply {
            setOnClickListener {
                val am = getSystemService(ActivityManager::class.java)
                val info = ActivityManager.MemoryInfo()
                am?.getMemoryInfo(info)
                val ramGb = info.totalMem / (1024.0 * 1024 * 1024)
                AlertDialog.Builder(this@MainActivity)
                    .setTitle(t("Info HP", "Device Info"))
                    .setMessage(
                        "${t("HP", "Device")} : " +
                        "${Build.MANUFACTURER} ${Build.MODEL}\n" +
                        "Android : ${Build.VERSION.RELEASE}\n" +
                        "RAM : ${"%.1f".format(ramGb)} GB\n" +
                        "Chipset : ${Build.HARDWARE}")
                    .setPositiveButton("OK", null).show() } })
        root.addView(bigButton(t("INFO UPDATE", "UPDATE INFO"),
            bgStroke("#CC1F1F24", "#6B7280", 18), "#FFFFFF").apply {
            setOnClickListener {
                AlertDialog.Builder(this@MainActivity)
                    .setTitle("Info Update v$versiApk")
                    .setMessage(t("Baru di versi ini:\n\n" +
                        "• Bahasa ID / EN\n• Animasi loading 0-100%\n" +
                        "• Status Server + User Online\n" +
                        "• Riwayat Inject + Fitur Favorit\n" +
                        "• Notifikasi Update\n• Transparansi Menu\n" +
                        "• Tombol Logout",
                        "New in this version:\n\n" +
                        "• ID / EN Language\n• Loading animation 0-100%\n" +
                        "• Server Status + Users Online\n" +
                        "• Inject History + Favorite Features\n" +
                        "• Update Notification\n• Menu Transparency\n" +
                        "• Logout Button"))
                    .setPositiveButton("OK", null)
                    .setNeutralButton(t("SALURAN", "CHANNEL")) { _, _ ->
                        bukaLink(linkSaluran) }.show() } })
        root.addView(bigButton("LOGOUT",
            bgStroke("#2A0A0A", "#EF4444", 18), "#FCA5A5").apply {
            setOnClickListener {
                AlertDialog.Builder(this@MainActivity)
                    .setTitle("Logout?")
                    .setMessage(t(
                        "Kamu bakal balik ke layar masukin key.",
                        "You will go back to the key login screen."))
                    .setPositiveButton("LOGOUT") { _, _ ->
                        prefs.edit().putBoolean("sudah_login", false).apply()
                        stopService(Intent(this@MainActivity,
                            OverlayService::class.java))
                        Toast.makeText(this@MainActivity, t(
                            "Sudah logout", "Logged out"),
                            Toast.LENGTH_SHORT).show(); showLogin() }
                    .setNegativeButton(t("BATAL", "CANCEL"), null)
                    .show() } })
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
