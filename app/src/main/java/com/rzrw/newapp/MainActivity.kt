package com.rzrw.newapp

import android.content.Intent
import android.graphics.Color
import android.graphics.Outline
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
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
import org.json.JSONArray
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {

    private lateinit var statusIzin: TextView
    private lateinit var statusOverlay: TextView
    private lateinit var tombolMulai: TextView
    private lateinit var jamText: TextView
    private lateinit var isiUtama: LinearLayout
    private lateinit var riwayatBox: LinearLayout
    private lateinit var statusKeyText: TextView
    private lateinit var statusServerText: TextView
    private lateinit var inputKey: EditText
    private val serverButtons = mutableListOf<TextView>()
    private var overlayNyala = false
    private var videoView: VideoView? = null
    private val handler = Handler(Looper.getMainLooper())
    private val prefs by lazy {
        getSharedPreferences("rzrw_project", MODE_PRIVATE) }
    private val keyBenar = "RZRW-FREE-XCMOD-1234"

    private fun dp(v: Int): Int =
        (v * resources.displayMetrics.density).toInt()
    private fun bgStroke(color: String, stroke: String,
        radius: Int): GradientDrawable = GradientDrawable().apply {
            setColor(Color.parseColor(color))
            setStroke(dp(1), Color.parseColor(stroke))
            cornerRadius = dp(radius).toFloat() }
    private fun bg(color: String, radius: Int): GradientDrawable =
        GradientDrawable().apply {
            setColor(Color.parseColor(color))
            cornerRadius = dp(radius).toFloat() }
    private fun gradient(colors: Array<String>,
        radius: Int): GradientDrawable = GradientDrawable(
        GradientDrawable.Orientation.LEFT_RIGHT,
        colors.map { Color.parseColor(it) }.toIntArray()
    ).apply { cornerRadius = dp(radius).toFloat() }
    private fun teks(s: String, size: Float, color: String,
        bold: Boolean = false): TextView = TextView(this).apply {
            text = s; textSize = size
            setTextColor(Color.parseColor(color))
            if (bold) setTypeface(typeface, Typeface.BOLD) }
    private fun teksTengah(s: String, size: Float, color: String,
        bold: Boolean = false): TextView =
        teks(s, size, color, bold).apply { gravity = Gravity.CENTER }
    private fun jarak(tinggi: Int): View = View(this).apply {
        layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(tinggi)) }
    private fun judulBagian(s: String): TextView =
        teks("-  $s", 10f, "#60A5FA", true).apply {
            letterSpacing = 0.25f
            setPadding(dp(2), dp(24), 0, dp(8)) }
    private fun kartu(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = bgStroke("#15151E", "#23232F", 16)
        setPadding(dp(14), dp(12), dp(14), dp(12))
        layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT) }
    private fun tombolBesar(label: String,
        drawable: GradientDrawable, warnaTeks: String,
        aksi: () -> Unit): TextView =
        teksTengah(label, 15f, warnaTeks, true).apply {
            background = drawable
            setPadding(0, dp(17), 0, dp(17))
            letterSpacing = 0.12f
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(12) }
            setOnClickListener { aksi() } }
    private fun logoBadge(label: String): TextView =
        teksTengah(label, 11f, "#FFFFFF", true).apply {
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.parseColor("#3A3A46"),
                    Color.parseColor("#1E3A5F"),
                    Color.parseColor("#2563EB"))).apply {
                cornerRadius = dp(12).toFloat()
                setStroke(dp(1), Color.parseColor("#4B5563")) }
            layoutParams = LinearLayout.LayoutParams(dp(38), dp(38)) }
    private fun toast(s: String) {
        Toast.makeText(this, s, Toast.LENGTH_SHORT).show() }
    private fun keyAktif(): Boolean =
        prefs.getBoolean("key_aktif", false)
    private fun serverPilihan(): String =
        prefs.getString("server_pilihan", "ORIGINAL") ?: "ORIGINAL"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        bangunTampilan()
        mulaiJam()
    }
    override fun onResume() {
        super.onResume()
        try { perbaruiStatus() } catch (e: Exception) { }
        try { refreshRiwayat() } catch (e: Exception) { }
        try { refreshKeyServer() } catch (e: Exception) { }
        try { videoView?.start() } catch (e: Exception) { }
    }
    override fun onPause() {
        super.onPause()
        try { videoView?.pause() } catch (e: Exception) { }
    }
    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        try { videoView?.stopPlayback() } catch (e: Exception) { }
        super.onDestroy()
    }

    private fun mulaiJam() {
        val jalan = object : Runnable {
            override fun run() {
                try {
                    val format = SimpleDateFormat(
                        "EEEE, dd MMM yyyy  •  HH:mm:ss",
                        Locale.getDefault())
                    jamText.text = format.format(Date())
                } catch (e: Exception) { }
                handler.postDelayed(this, 1000)
            }
        }
        handler.post(jalan)
    }

    // ===== SISTEM KEY & PILIH SERVER =====
    private fun refreshKeyServer() {
        if (::statusKeyText.isInitialized) {
            if (keyAktif()) {
                statusKeyText.text = "● KEY: AKTIF"
                statusKeyText.setTextColor(
                    Color.parseColor("#60A5FA"))
            } else {
                statusKeyText.text = "● KEY: BELUM AKTIF"
                statusKeyText.setTextColor(
                    Color.parseColor("#F59E0B"))
            }
        }
        if (::statusServerText.isInitialized) {
            statusServerText.text =
                "● SERVER: ${serverPilihan()} SERVER"
            statusServerText.setTextColor(
                Color.parseColor("#60A5FA"))
        }
        serverButtons.forEachIndexed { i, btn ->
            val nama = if (i == 0) "ORIGINAL" else "ADVANCE"
            val aktif = serverPilihan() == nama
            btn.background = if (aktif)
                gradient(arrayOf("#2563EB", "#1E40AF"), 14)
                else bgStroke("#15151E", "#23232F", 14)
            btn.setTextColor(Color.parseColor(
                if (aktif) "#FFFFFF" else "#9CA3AF")) }
        perbaruiStatus()
    }

    private fun aktifkanKey() {
        val isi = inputKey.text.toString().trim()
        if (isi.isEmpty()) {
            toast("ISI KEY DULU")
            return
        }
        if (isi == keyBenar) {
            prefs.edit().putBoolean("key_aktif", true).apply()
            refreshKeyServer()
            toast("KEY AKTIF, SELAMAT DATANG")
        } else {
            prefs.edit().putBoolean("key_aktif", false).apply()
            refreshKeyServer()
            toast("KEY SALAH")
        }
    }

    private fun pilihServer(nama: String) {
        prefs.edit().putString("server_pilihan", nama).apply()
        refreshKeyServer()
        toast("SERVER: $nama SERVER")
    }

    private fun refreshRiwayat() {
        if (!::riwayatBox.isInitialized) return
        riwayatBox.removeAllViews()
        val list = try {
            JSONArray(prefs.getString("riwayat_inject", "[]"))
        } catch (e: Exception) { JSONArray() }
        if (list.length() == 0) {
            val kosong = kartu()
            kosong.addView(teksTengah("Belum ada riwayat inject",
                13f, "#FFFFFF", true))
            kosong.addView(teksTengah(
                "Suntik dulu dari menu overlay, nanti kecatat di sini",
                11f, "#777784").apply {
                    setPadding(0, dp(5), 0, 0) })
            riwayatBox.addView(kosong)
            return
        }
        riwayatBox.addView(teks(
            "Total ${list.length()} kali inject",
            11f, "#60A5FA", true).apply {
                setPadding(dp(2), 0, 0, dp(8)) })
        for (idx in list.length() - 1 downTo 0) {
            val obj = list.optJSONObject(idx) ?: continue
            val nomor = idx + 1
            val kartuRiwayat = kartu().apply {
                (layoutParams as LinearLayout.LayoutParams)
                    .bottomMargin = dp(8) }
            val atas = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL }
            atas.addView(logoBadge("#$nomor").apply {
                (layoutParams as LinearLayout.LayoutParams)
                    .rightMargin = dp(11) })
            val tengah = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f) }
            tengah.addView(teks("Inject Berhasil",
                14f, "#FFFFFF", true))
            tengah.addView(teks(
                obj.optString("waktu", "-"), 11f, "#777784"))
            atas.addView(tengah)
            atas.addView(teksTengah(
                obj.optString("persen", "100%"),
                11f, "#FFFFFF", true).apply {
                    background = gradient(
                        arrayOf("#3B82F6", "#1D4ED8"), 99)
                    setPadding(dp(13), dp(6), dp(13), dp(6)) })
            kartuRiwayat.addView(atas)
            val fiturNyala = obj.optString("fitur", "")
            kartuRiwayat.addView(teks(
                if (fiturNyala.isEmpty())
                    "Fitur nyala: tidak ada"
                else "Fitur nyala: $fiturNyala",
                11f, "#9CA3AF").apply {
                    setPadding(0, dp(10), 0, 0) })
            kartuRiwayat.addView(teks(
                "Status: ${obj.optString("status", "BERHASIL")}",
                11f, "#60A5FA", true).apply {
                    setPadding(0, dp(4), 0, 0) })
            kartuRiwayat.setOnClickListener {
                toast("Inject #$nomor  •  " +
                    obj.optString("waktu", "-")) }
            riwayatBox.addView(kartuRiwayat)
        }
        riwayatBox.addView(teksTengah("HAPUS SEMUA RIWAYAT",
            12f, "#F87171", true).apply {
                background = bgStroke("#2A1218", "#5B1A22", 14)
                setPadding(0, dp(14), 0, dp(14))
                letterSpacing = 0.1f
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { topMargin = dp(4) }
                setOnClickListener {
                    prefs.edit().remove("riwayat_inject").apply()
                    refreshRiwayat()
                    toast("RIWAYAT INJECT DIHAPUS") } })
    }

    private fun bangunTampilan() {
        val akar = FrameLayout(this).apply {
            setBackgroundColor(Color.parseColor("#0B0B10")) }

        try {
            val idVideo = resources.getIdentifier(
                "video_tanpa_recordify", "raw", packageName)
            if (idVideo != 0) {
                val video = VideoView(this).apply {
                    layoutParams = FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.MATCH_PARENT,
                        FrameLayout.LayoutParams.MATCH_PARENT)
                    setVideoURI(Uri.parse(
                        "android.resource://$packageName/$idVideo"))
                    setOnPreparedListener { mp ->
                        mp.isLooping = true
                        mp.setVolume(0f, 0f)
                        start() }
                    setOnErrorListener { _, _, _ -> true } }
                videoView = video
                akar.addView(video)
                akar.addView(View(this).apply {
                    setBackgroundColor(Color.parseColor("#880B0B10"))
                    layoutParams = FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.MATCH_PARENT,
                        FrameLayout.LayoutParams.MATCH_PARENT) })
            }
        } catch (e: Exception) { }

        val isi = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(22), dp(36), dp(22), dp(36)) }
        isiUtama = isi

        try {
            val logo = ImageView(this).apply {
                setImageResource(R.drawable.rzrw_logo)
                scaleType = ImageView.ScaleType.CENTER_CROP
                outlineProvider = object : ViewOutlineProvider() {
                    override fun getOutline(view: View,
                        outline: Outline) {
                        outline.setOval(0, 0,
                            view.width, view.height) } }
                clipToOutline = true
                elevation = dp(12).toFloat()
                layoutParams = LinearLayout.LayoutParams(
                    dp(118), dp(118)) }
            isi.addView(logo)
        } catch (e: Exception) {
            isi.addView(logoBadge("RZ").apply {
                layoutParams = LinearLayout.LayoutParams(
                    dp(118), dp(118)) })
        }
        isi.addView(teksTengah("RZRW MOD", 32f, "#FFFFFF", true)
            .apply { setPadding(0, dp(18), 0, 0) })
        isi.addView(teksTengah("LOVE MLBB", 12f, "#60A5FA", true)
            .apply { letterSpacing = 0.35f
                setPadding(0, dp(4), 0, 0) })
        isi.addView(teksTengah("● AKTIF  •  v7.3  •  MLBB",
            10f, "#9CA3AF", true).apply {
                letterSpacing = 0.12f
                setPadding(0, dp(8), 0, 0) })
        jamText = teksTengah("", 11f, "#777784").apply {
            setPadding(0, dp(6), 0, 0) }
        isi.addView(jamText)

        isi.addView(judulBagian("PROFIL"))
        val kartuProfil = kartu()
        val barisProfil = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL }
        barisProfil.addView(logoBadge("RZ").apply {
            (layoutParams as LinearLayout.LayoutParams)
                .rightMargin = dp(12) })
        val teksProfil = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f) }
        teksProfil.addView(teks("Pengguna RZRW", 15f, "#FFFFFF", true))
        teksProfil.addView(teks("Member  •  Akses semua fitur",
            11f, "#60A5FA"))
        barisProfil.addView(teksProfil)
        barisProfil.addView(teksTengah("PRO", 10f, "#FFFFFF", true)
            .apply {
                background = gradient(
                    arrayOf("#3B82F6", "#1D4ED8"), 99)
                setPadding(dp(14), dp(6), dp(14), dp(6)) })
        kartuProfil.addView(barisProfil)
        isi.addView(kartuProfil)

        // ===== SISTEM KEY =====
        isi.addView(judulBagian("SISTEM KEY"))
        val kartuKey = kartu()
        statusKeyText = teks("", 13f, "#F59E0B", true)
        kartuKey.addView(statusKeyText)
        kartuKey.addView(teks(
            "Masukin key buat buka tombol MULAI",
            11f, "#777784").apply { setPadding(0, dp(5), 0, 0) })
        inputKey = EditText(this).apply {
            hint = "Masukin key di sini"
            setHintTextColor(Color.parseColor("#555560"))
            setTextColor(Color.parseColor("#FFFFFF"))
            textSize = 15f
            inputType = InputType.TYPE_CLASS_TEXT
            background = bgStroke("#101018", "#23232F", 14)
            setPadding(dp(14), dp(14), dp(14), dp(14))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(12) }
            if (keyAktif()) setText(keyBenar) }
        kartuKey.addView(inputKey)
        kartuKey.addView(teksTengah("AKTIFKAN KEY",
            14f, "#FFFFFF", true).apply {
                background = gradient(
                    arrayOf("#3B82F6", "#1D4ED8"), 14)
                setPadding(0, dp(15), 0, dp(15))
                letterSpacing = 0.12f
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { topMargin = dp(10) }
                setOnClickListener { aktifkanKey() } })
        kartuKey.addView(teksTengah("HAPUS KEY",
            12f, "#F87171", true).apply {
                background = bgStroke("#2A1218", "#5B1A22", 14)
                setPadding(0, dp(13), 0, dp(13))
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { topMargin = dp(8) }
                setOnClickListener {
                    prefs.edit().putBoolean("key_aktif", false)
                        .apply()
                    inputKey.setText("")
                    refreshKeyServer()
                    toast("KEY DIHAPUS") } })
        isi.addView(kartuKey)

        // ===== PILIH SERVER =====
        isi.addView(judulBagian("PILIH SERVER"))
        val kartuServerPilih = kartu()
        statusServerText = teks("", 13f, "#60A5FA", true)
        kartuServerPilih.addView(statusServerText)
        kartuServerPilih.addView(teks(
            "Pilih server MLBB yang kamu pakai",
            11f, "#777784").apply { setPadding(0, dp(5), 0, 0) })
        serverButtons.clear()
        val barisServer = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(12) } }
        listOf("ORIGINAL", "ADVANCE").forEachIndexed { i, nama ->
            val btn = teksTengah("$nama SERVER", 12f,
                "#9CA3AF", true).apply {
                setPadding(0, dp(15), 0, dp(15))
                letterSpacing = 0.06f
                layoutParams = LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
                ).apply { if (i == 0) rightMargin = dp(8) }
                setOnClickListener { pilihServer(nama) } }
            serverButtons.add(btn)
            barisServer.addView(btn) }
        kartuServerPilih.addView(barisServer)
        kartuServerPilih.addView(teks(
            "Original: server biasa  •  Advance: server tes",
            11f, "#777784").apply { setPadding(0, dp(10), 0, 0) })
        isi.addView(kartuServerPilih)

        isi.addView(judulBagian("STATUS"))
        val kartuStatus = kartu()
        statusIzin = teks("", 13f, "#9CA3AF", true)
        statusOverlay = teks("", 13f, "#9CA3AF", true).apply {
            setPadding(0, dp(8), 0, 0) }
        kartuStatus.addView(statusIzin)
        kartuStatus.addView(statusOverlay)
        kartuStatus.addView(teks(
            "Izin overlay wajib nyala biar logo melayang bisa muncul " +
            "di atas Mobile Legends",
            11f, "#777784").apply { setPadding(0, dp(10), 0, 0) })
        isi.addView(kartuStatus)

        isi.addView(judulBagian("SERVER"))
        val kartuServer = kartu()
        val server = listOf(
            "Server Utama" to "● ONLINE",
            "Server Cadangan" to "● ONLINE",
            "Server VPN" to "● ONLINE",
            "Versi MLBB" to "TERDETEKSI",
            "Pembaruan" to "SUDAH TERBARU")
        server.forEach { (kiri, kanan) ->
            val baris = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                setPadding(0, dp(5), 0, dp(5)) }
            baris.addView(teks(kiri, 12f, "#777784").apply {
                layoutParams = LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f) })
            baris.addView(teks(kanan, 12f, "#60A5FA", true))
            kartuServer.addView(baris) }
        isi.addView(kartuServer)

        isi.addView(judulBagian("STATISTIK"))
        val jumlahProyek = try {
            JSONArray(prefs.getString("projects", "[]")).length()
        } catch (e: Exception) { 0 }
        val jumlahInject = try {
            JSONArray(prefs.getString(
                "riwayat_inject", "[]")).length()
        } catch (e: Exception) { 0 }
        val statistik = listOf(
            "14" to "Total Fitur",
            jumlahInject.toString() to "Total Inject",
            jumlahProyek.toString() to "Proyek Tersimpan",
            "7.3" to "Versi")
        val barisStat = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL }
        statistik.forEachIndexed { idx, (angka, label) ->
            val kotak = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                background = bgStroke("#15151E", "#23232F", 16)
                setPadding(dp(6), dp(14), dp(6), dp(14))
                layoutParams = LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
                ).apply { if (idx < 3) rightMargin = dp(8) } }
            kotak.addView(teksTengah(angka, 20f, "#FFFFFF", true))
            kotak.addView(teksTengah(label, 9f, "#777784").apply {
                setPadding(0, dp(3), 0, 0) })
            barisStat.addView(kotak) }
        isi.addView(barisStat)

        isi.addView(judulBagian("RIWAYAT INJECT"))
        riwayatBox = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL }
        isi.addView(riwayatBox)
        refreshRiwayat()

        isi.addView(judulBagian("MENU UTAMA"))
        tombolMulai = tombolBesar("MULAI",
            gradient(arrayOf("#3B82F6", "#1D4ED8"), 16),
            "#FFFFFF") { pencetMulai() }
        tombolMulai.layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT)
        isi.addView(tombolMulai)
        isi.addView(tombolBesar("IZIN TAMPIL DI ATAS APLIKASI LAIN",
            bgStroke("#15151E", "#374151", 16), "#FFFFFF") {
            bukaPengaturanIzin() })
        isi.addView(tombolBesar("BUKA MOBILE LEGENDS",
            bgStroke("#FFFFFF", "#FFFFFF", 16), "#0B0B10") {
            bukaMlbb() })
        isi.addView(tombolBesar("MULAI + LANGSUNG BUKA MLBB",
            gradient(arrayOf("#2563EB", "#1E40AF"), 16),
            "#FFFFFF") {
            if (!keyAktif()) toast("AKTIFKAN KEY DULU")
            else if (!izinOverlayAda()) bukaPengaturanIzin()
            else { nyalakanOverlay(); bukaMlbb() } })
        isi.addView(tombolBesar("MATIKAN OVERLAY",
            bgStroke("#2A1218", "#5B1A22", 16), "#F87171") {
            matikanOverlay() })
        isi.addView(tombolBesar("CEK ULANG STATUS",
            bgStroke("#15151E", "#23232F", 16), "#9CA3AF") {
            perbaruiStatus(); refreshRiwayat(); refreshKeyServer()
            toast("STATUS DIPERBARUI") })

        isi.addView(judulBagian("AKSI CEPAT"))
        val aksiCepat = listOf(
            "MULAI" to { pencetMulai() },
            "MLBB" to { bukaMlbb() },
            "IZIN" to { bukaPengaturanIzin() },
            "MATIKAN" to { matikanOverlay() })
        val barisAksi = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL }
        aksiCepat.forEachIndexed { idx, (label, aksi) ->
            barisAksi.addView(
                teksTengah(label, 11f, "#FFFFFF", true).apply {
                    background = bgStroke("#15151E", "#374151", 14)
                    setPadding(0, dp(14), 0, dp(14))
                    layoutParams = LinearLayout.LayoutParams(
                        0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
                    ).apply { if (idx < 3) rightMargin = dp(8) }
                    setOnClickListener { aksi() } }) }
        isi.addView(barisAksi)

        isi.addView(judulBagian("FITUR DI MENU OVERLAY"))
        val fitur = listOf(
            Triple("EE", "Easy Enemy", "Musuh gampang"),
            Triple("FS", "Fast Search", "Cari lawan cepat"),
            Triple("BT", "Bot Team", "Tim bot"),
            Triple("BS", "Bug Server", "Server error"),
            Triple("LT", "Low Tier Enemy", "Musuh tier rendah"),
            Triple("BN", "Bad Enemy Network", "Jaringan musuh jelek"),
            Triple("NE", "Noob Enemy", "Musuh pemula"),
            Triple("ND", "No Delay Match", "Tanpa nunggu"),
            Triple("NA", "No AFK Team", "Tim nggak AFK"),
            Triple("SP", "Stable Ping", "Ping stabil"),
            Triple("EH", "Enemy High Ping", "Ping musuh tinggi"),
            Triple("SG", "Smooth Gameplay", "Gameplay mulus"),
            Triple("VPN", "VPN Active", "VPN nyala"),
            Triple("BP", "Bypass", "Lewati deteksi"))
        var i = 0
        while (i < fitur.size) {
            val baris = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = dp(8) } }
            baris.addView(kartuFitur(fitur[i]).apply {
                layoutParams = LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
                ).apply { rightMargin = dp(8) } })
            if (i + 1 < fitur.size) {
                baris.addView(kartuFitur(fitur[i + 1]).apply {
                    layoutParams = LinearLayout.LayoutParams(
                        0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f) })
            } else {
                baris.addView(View(this).apply {
                    layoutParams = LinearLayout.LayoutParams(
                        0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f) })
            }
            isi.addView(baris)
            i += 2
        }

        isi.addView(judulBagian("TEMA WARNA MENU"))
        val tema = listOf(
            "BIRU" to "#2563EB", "UNGU" to "#7C3AED",
            "MERAH" to "#DC2626", "HIJAU" to "#16A34A")
        val barisTema = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL }
        tema.forEachIndexed { idx, (label, warna) ->
            barisTema.addView(
                teksTengah(label, 11f, "#FFFFFF", true).apply {
                    background = bg(warna, 14)
                    setPadding(0, dp(14), 0, dp(14))
                    layoutParams = LinearLayout.LayoutParams(
                        0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
                    ).apply { if (idx < 3) rightMargin = dp(8) }
                    setOnClickListener {
                        prefs.edit().putString("tema", label).apply()
                        toast("TEMA $label DIPILIH") } }) }
        isi.addView(barisTema)

        isi.addView(judulBagian("PRATINJAU TRANSPARANSI LAYAR INI"))
        val barisAlpha = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL }
        listOf(1f to "100%", 0.8f to "80%",
            0.6f to "60%", 0.4f to "40%")
            .forEachIndexed { idx, (nilai, label) ->
                barisAlpha.addView(
                    teksTengah(label, 12f, "#FFFFFF", true).apply {
                        background = bgStroke("#15151E", "#374151", 14)
                        setPadding(0, dp(13), 0, dp(13))
                        layoutParams = LinearLayout.LayoutParams(
                            0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
                        ).apply { if (idx < 3) rightMargin = dp(8) }
                        setOnClickListener {
                            isiUtama.alpha = nilai
                            toast("TRANSPARANSI $label")
                            handler.postDelayed({
                                isiUtama.alpha = 1f }, 2500) } }) }
        isi.addView(barisAlpha)

        isi.addView(judulBagian("CARA PAKAI"))
        val kartuCara = kartu()
        val langkah = listOf(
            "1. Masukin key, pencet AKTIFKAN KEY",
            "2. Pilih ORIGINAL SERVER atau ADVANCE SERVER",
            "3. Pencet IZIN TAMPIL DI ATAS APLIKASI LAIN",
            "4. Nyalakan izin buat RZRW MOD, terus kembali",
            "5. Pencet MULAI, logo kecil bakal melayang",
            "6. Pencet logo melayang buat buka menu overlay",
            "7. Tab BERANDA buat nyalakan fitur match",
            "8. Isi ID Ruangan, ID Akun, ID Server kalau perlu",
            "9. Tunggu 2 detik tiap nyalakan fitur",
            "10. Pencet SUNTIK SEKARANG, tunggu sampai 100%",
            "11. Riwayat inject otomatis kecatat di layar utama",
            "12. Pencet MASUK MLBB, langsung main",
            "13. Tab LAINNYA buat ukuran, transparansi, FPS, proyek",
            "14. Tab VPN buat VPN Active dan Bypass",
            "15. Menu bisa digeser, tahan bagian atasnya",
            "16. Tombol - buat sembunyiin menu",
            "17. Tombol ✕ buat matikan overlay sepenuhnya")
        langkah.forEach { s ->
            kartuCara.addView(teks(s, 12f, "#D1D5DB").apply {
                setPadding(0, dp(4), 0, dp(4)) }) }
        isi.addView(kartuCara)

        isi.addView(judulBagian("TIPS"))
        val kartuTips = kartu()
        val tips = listOf(
            "Key cuma perlu diaktifkan sekali, sesudah itu kesimpan",
            "Pilih server sesuai MLBB yang kamu buka",
            "Nyalakan fitur sebelum masuk match",
            "Cek RIWAYAT INJECT buat lihat fitur terakhir yang nyala",
            "Simpan proyek biar nggak setting ulang tiap main",
            "Nyalakan Simpan Otomatis di tab LAINNYA",
            "Menu kegedean? Ganti ukuran Kecil di tab LAINNYA",
            "Menu nutupin layar? Turunkan transparansi ke 60%",
            "Pengen lihat FPS? Nyalakan Tampilkan FPS",
            "Logo melayang bisa digeser ke mana aja",
            "Selesai main, pencet ✕ biar overlay mati total")
        tips.forEach { s ->
            kartuTips.addView(teks("•  $s", 12f, "#D1D5DB").apply {
                setPadding(0, dp(4), 0, dp(4)) }) }
        isi.addView(kartuTips)

        isi.addView(judulBagian("TANYA JAWAB - PENCET BUAT BUKA"))
        val faq = listOf(
            "Key-nya apa?" to
                "Key gratisnya RZRW-FREE-XCMOD-1234, " +
                "masukin persis kayak gitu, huruf besar semua.",
            "Tombol MULAI nggak bisa?" to
                "Key belum aktif. Masukin key dulu, " +
                "pencet AKTIFKAN KEY.",
            "Original sama Advance bedanya apa?" to
                "Original server biasa, Advance server tes. " +
                "Pilih yang sesuai sama MLBB kamu.",
            "Background gerak nggak muncul?" to
                "Nama file video di res/raw harus " +
                "video_tanpa_recordify.mp4",
            "Riwayat inject kok kosong?" to
                "Belum pernah suntik sampai 100%.",
            "Logo melayang nggak muncul?" to
                "Izin overlay belum nyala.",
            "Fitur lama nyalanya?" to
                "Emang 2 detik tiap fitur.",
            "Proyek tersimpan di mana?" to
                "Di tab LAINNYA, bagian PROYEK TERSIMPAN.",
            "VPN buat apa?" to
                "Tab VPN isinya VPN Active dan Bypass.",
            "Gimana matikan total?" to
                "Pencet ✕ di menu overlay, atau tombol " +
                "MATIKAN OVERLAY di layar ini.")
        faq.forEach { (tanya, jawab) ->
            val kartuFaq = kartu().apply {
                (layoutParams as LinearLayout.LayoutParams)
                    .bottomMargin = dp(8) }
            val isiJawab = teks(jawab, 12f, "#9CA3AF").apply {
                visibility = View.GONE
                setPadding(0, dp(8), 0, 0) }
            kartuFaq.addView(teks(tanya, 13f, "#FFFFFF", true))
            kartuFaq.addView(isiJawab)
            kartuFaq.setOnClickListener {
                isiJawab.visibility =
                    if (isiJawab.visibility == View.VISIBLE)
                        View.GONE else View.VISIBLE }
            isi.addView(kartuFaq) }

        isi.addView(judulBagian("RIWAYAT PEMBARUAN"))
        val kartuLog = kartu()
        val log = listOf(
            "v7.3" to "Sistem key dan pilih Original / Advance server",
            "v7.2" to "Menu RIWAYAT INJECT, background gerak diperbaiki",
            "v7.1" to "Noob Enemy, Stable Ping, Enemy High Ping, " +
                "Smooth Gameplay, No Delay Match, No AFK Team",
            "v7.0" to "Tab VPN, VPN Active, Bypass",
            "v6.0" to "Simpan proyek, muat, hapus",
            "v5.0" to "Ukuran menu dan transparansi",
            "v4.0" to "Tampilkan FPS",
            "v3.0" to "Suntik 0-100% pakai progress bar",
            "v2.0" to "Loading 0-100%, video background",
            "v1.0" to "Easy Enemy, Fast Search, Bot Team")
        log.forEach { (versi, catatan) ->
            val baris = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                setPadding(0, dp(6), 0, dp(6)) }
            baris.addView(teksTengah(versi, 10f, "#FFFFFF", true)
                .apply {
                    background = bg("#1E3A5F", 99)
                    setPadding(dp(10), dp(4), dp(10), dp(4))
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply { rightMargin = dp(10) } })
            baris.addView(teks(catatan, 12f, "#D1D5DB").apply {
                layoutParams = LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f) })
            kartuLog.addView(baris) }
        isi.addView(kartuLog)

        isi.addView(judulBagian("INFO APLIKASI"))
        val kartuInfo = kartu()
        val info = listOf(
            "Nama" to "RZRW MOD",
            "Versi" to "7.3",
            "Game" to "Mobile Legends",
            "Sistem key" to "Ada",
            "Pilih server" to "Original / Advance",
            "Tab menu" to "BERANDA, LAINNYA, VPN",
            "Total fitur" to "14 fitur",
            "Riwayat inject" to "Ada, di layar utama",
            "Background" to "video_tanpa_recordify",
            "Simpan proyek" to "Ada, di tab LAINNYA",
            "Simpan otomatis" to "Ada, di tab LAINNYA",
            "Tampilkan FPS" to "Ada, di tab LAINNYA",
            "Ukuran menu" to "Kecil, Sedang, Besar",
            "Transparansi" to "100%, 80%, 60%, 40%",
            "Data" to "ID Ruangan, Akun, Server",
            "Suntik" to "0-100% progress bar",
            "Loading awal" to "0-100%",
            "Logo melayang" to "Bisa digeser",
            "Menu overlay" to "Bisa digeser")
        info.forEach { (kiri, kanan) ->
            val baris = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                setPadding(0, dp(5), 0, dp(5)) }
            baris.addView(teks(kiri, 12f, "#777784").apply {
                layoutParams = LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f) })
            baris.addView(teks(kanan, 12f, "#FFFFFF", true))
            kartuInfo.addView(baris) }
        isi.addView(kartuInfo)

        isi.addView(jarak(28))
        isi.addView(teksTengah("RZRW MOD (LOVE MLBB)",
            9f, "#6B7280", true).apply { letterSpacing = 0.25f })
        isi.addView(teksTengah("Dibuat buat main bareng, bukan buat ribut",
            10f, "#555560").apply { setPadding(0, dp(6), 0, 0) })

        akar.addView(ScrollView(this).apply {
            isVerticalScrollBarEnabled = false
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT)
            addView(isi) })
        setContentView(akar)
        refreshKeyServer()
        perbaruiStatus()
    }

    private fun kartuFitur(
        data: Triple<String, String, String>): LinearLayout {
        val kartu = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = bgStroke("#15151E", "#23232F", 16)
            setPadding(dp(12), dp(10), dp(12), dp(10)) }
        val atas = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL }
        atas.addView(logoBadge(data.first))
        atas.addView(View(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f) })
        atas.addView(teksTengah("SIAP", 9f, "#60A5FA", true).apply {
            background = bg("#101018", 99)
            setPadding(dp(9), dp(3), dp(9), dp(3)) })
        kartu.addView(atas)
        kartu.addView(teks(data.second, 13f, "#FFFFFF", true).apply {
            setPadding(0, dp(9), 0, 0) })
        kartu.addView(teks(data.third, 11f, "#777784").apply {
            setPadding(0, dp(2), 0, 0) })
        kartu.setOnClickListener {
            toast("${data.second}: ${data.third}. " +
                "Nyalakan dari menu overlay ya") }
        return kartu
    }

    private fun izinOverlayAda(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M)
            Settings.canDrawOverlays(this)
        else true
    }

    private fun perbaruiStatus() {
        if (!::statusIzin.isInitialized) return
        if (izinOverlayAda()) {
            statusIzin.text = "● IZIN OVERLAY: SUDAH DIIZINKAN"
            statusIzin.setTextColor(Color.parseColor("#60A5FA"))
        } else {
            statusIzin.text = "● IZIN OVERLAY: BELUM DIIZINKAN"
            statusIzin.setTextColor(Color.parseColor("#F59E0B"))
        }
        tombolMulai.text = when {
            !keyAktif() -> "AKTIFKAN KEY DULU"
            !izinOverlayAda() -> "KASIH IZIN DULU"
            else -> "MULAI" }
        if (overlayNyala) {
            statusOverlay.text =
                "● OVERLAY: NYALA  •  ${serverPilihan()} SERVER"
            statusOverlay.setTextColor(Color.parseColor("#60A5FA"))
        } else {
            statusOverlay.text =
                "● OVERLAY: MATI  •  ${serverPilihan()} SERVER"
            statusOverlay.setTextColor(Color.parseColor("#777784"))
        }
    }

    private fun pencetMulai() {
        if (!keyAktif()) {
            toast("AKTIFKAN KEY DULU")
            return
        }
        if (!izinOverlayAda()) {
            bukaPengaturanIzin()
            return
        }
        nyalakanOverlay()
    }

    private fun nyalakanOverlay() {
        try {
            startService(Intent(this, OverlayService::class.java))
            overlayNyala = true
            perbaruiStatus()
            Toast.makeText(this,
                "OVERLAY NYALA (${serverPilihan()} SERVER), " +
                "PENCET LOGO MELAYANG",
                Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            overlayNyala = false
            perbaruiStatus()
            toast("GAGAL NYALAIN OVERLAY")
        }
    }

    private fun matikanOverlay() {
        try {
            stopService(Intent(this, OverlayService::class.java))
            overlayNyala = false
            perbaruiStatus()
            toast("OVERLAY DIMATIKAN")
        } catch (e: Exception) { }
    }

    private fun bukaPengaturanIzin() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                startActivity(Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:$packageName")))
            }
        } catch (e: Exception) {
            try {
                startActivity(Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION))
            } catch (e2: Exception) {
                Toast.makeText(this,
                    "Buka Pengaturan HP, cari izin tampil di atas aplikasi lain",
                    Toast.LENGTH_LONG).show() }
        }
    }

    private fun bukaMlbb() {
        val packages = listOf("com.mobile.legends",
            "mobile.legends.com", "com.mobile.legends.usa",
            "com.mobile.legends.india")
        for (pkg in packages) {
            try {
                val launch =
                    packageManager.getLaunchIntentForPackage(pkg)
                if (launch != null) {
                    launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    startActivity(launch)
                    return
                }
                val cari = Intent(Intent.ACTION_MAIN).apply {
                    addCategory(Intent.CATEGORY_LAUNCHER)
                    setPackage(pkg) }
                val hasil = packageManager
                    .queryIntentActivities(cari, 0)
                if (hasil.isNotEmpty()) {
                    val info = hasil[0].activityInfo
                    startActivity(Intent(Intent.ACTION_MAIN).apply {
                        addCategory(Intent.CATEGORY_LAUNCHER)
                        setClassName(info.packageName, info.name)
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) })
                    return
                }
            } catch (e: Exception) { }
        }
        try {
            startActivity(Intent(Intent.ACTION_VIEW,
                Uri.parse("market://details?id=com.mobile.legends"))
                .apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) })
        } catch (e: Exception) {
            toast("Mobile Legends tidak ditemukan") }
    }
}
