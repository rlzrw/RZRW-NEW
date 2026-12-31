package com.rzrw.newapp

import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.Outline
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.text.InputType
import android.view.Choreographer
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewOutlineProvider
import android.view.WindowManager
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class OverlayService : Service() {
    private lateinit var wm: WindowManager
    private var bubble: ImageView? = null
    private var menu: LinearLayout? = null
    private var menuParams: WindowManager.LayoutParams? = null
    private var fpsView: TextView? = null
    private var menuOpen = false
    private var banner: TextView? = null
    private var homeBox: ScrollView? = null
    private var otherBox: ScrollView? = null
    private var vpnBox: ScrollView? = null
    private var tabHome: TextView? = null
    private var tabOther: TextView? = null
    private var tabVpn: TextView? = null
    private var projectBox: LinearLayout? = null
    private var riwayatBox: LinearLayout? = null
    private var statusFiturText: TextView? = null
    private var statusVpnText: TextView? = null
    private var loading = false
    private var ukuranMenu = 1
    private var transparansi = 1f
    private val ukuranButtons = mutableListOf<TextView>()
    private val transparansiButtons = mutableListOf<TextView>()
    private val featureState = mutableMapOf<String, Boolean>()
    private val inputFields = mutableMapOf<String, EditText>()
    private val switches = mutableMapOf<String, Switch>()
    private val stateLabels = mutableMapOf<String, TextView>()
    private val cards = mutableMapOf<String, LinearLayout>()
    private var autoSave = true
    private var showFps = false
    private var fpsRunning = false
    private val semuaFiturMatch = listOf(
        "Easy Enemy", "Fast Search", "Bot Team", "Bug Server",
        "Low Tier Enemy", "Bad Enemy Network", "Noob Enemy",
        "No Delay Match", "No AFK Team", "Stable Ping",
        "Enemy High Ping", "Smooth Gameplay")
    private val prefs by lazy {
        getSharedPreferences("rzrw_project", MODE_PRIVATE) }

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
    private fun text(s: String, size: Float, color: String,
        bold: Boolean = false): TextView = TextView(this).apply {
            text = s; textSize = size
            setTextColor(Color.parseColor(color))
            if (bold) setTypeface(typeface, Typeface.BOLD) }
    private fun logoFoto(size: Int): ImageView = ImageView(this).apply {
        setImageResource(R.drawable.rzrw_logo)
        scaleType = ImageView.ScaleType.CENTER_CROP
        outlineProvider = object : ViewOutlineProvider() {
            override fun getOutline(view: View, outline: Outline) {
                outline.setOval(0, 0, view.width, view.height) } }
        clipToOutline = true
        layoutParams = LinearLayout.LayoutParams(dp(size), dp(size)) }
    private fun logoBadge(label: String): TextView =
        text(label, 11f, "#FFFFFF", true).apply {
            gravity = Gravity.CENTER
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.parseColor("#3A3A46"),
                    Color.parseColor("#1E3A5F"),
                    Color.parseColor("#2563EB"))).apply {
                cornerRadius = dp(12).toFloat()
                setStroke(dp(1), Color.parseColor("#4B5563")) }
            layoutParams = LinearLayout.LayoutParams(dp(38), dp(38)) }
    private fun overlayType(): Int =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        else @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
    override fun onBind(intent: Intent?): IBinder? = null
    override fun onCreate() {
        super.onCreate()
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        ukuranMenu = prefs.getInt("ukuranMenu", 1)
        transparansi = prefs.getFloat("transparansi", 1f)
        loadLast(); showBubble(); buildMenu()
        menu?.alpha = transparansi
        if (showFps) startFps() }
    private fun loadLast() {
        val raw = prefs.getString("terakhir", null) ?: return
        try { val obj = JSONObject(raw)
            autoSave = obj.optBoolean("autoSave", true)
            showFps = obj.optBoolean("showFps", false)
            val fitur = obj.optJSONObject("fitur") ?: JSONObject()
            fitur.keys().forEach {
                featureState[it] = fitur.optBoolean(it, false) }
        } catch (e: Exception) { } }
    private fun snapshot(name: String): JSONObject {
        val fitur = JSONObject()
        featureState.forEach { (k, v) -> fitur.put(k, v) }
        val data = JSONObject()
        inputFields.forEach { (k, v) -> data.put(k, v.text.toString()) }
        return JSONObject().apply {
            put("nama", name)
            put("waktu", SimpleDateFormat("dd MMM HH:mm",
                Locale.getDefault()).format(Date()))
            put("autoSave", autoSave); put("showFps", showFps)
            put("fitur", fitur); put("data", data) } }
    private fun saveLast() { prefs.edit().putString(
        "terakhir", snapshot("Terakhir").toString()).apply() }
    private fun catatRiwayatInject() {
        try {
            val list = JSONArray(
                prefs.getString("riwayat_inject", "[]"))
            val fiturNyala = featureState
                .filter { it.value }.keys.joinToString(", ")
            list.put(JSONObject().apply {
                put("waktu", SimpleDateFormat(
                    "dd MMM yyyy  •  HH:mm:ss",
                    Locale.getDefault()).format(Date()))
                put("persen", "100%")
                put("status", "BERHASIL")
                put("fitur", fiturNyala) })
            prefs.edit().putString(
                "riwayat_inject", list.toString()).apply()
            refreshRiwayat()
        } catch (e: Exception) { } }
    private fun maybeAutoSave() { if (autoSave && !loading) saveLast() }
    private fun saveProject() {
        val list = JSONArray(prefs.getString("projects", "[]"))
        val name = "Proyek ${list.length() + 1}"
        list.put(snapshot(name))
        prefs.edit().putString("projects", list.toString()).apply()
        saveLast(); refreshProjects()
        showBanner("${name.uppercase()} TERSIMPAN", true) }
    private fun deleteProject(index: Int) {
        val list = JSONArray(prefs.getString("projects", "[]"))
        if (index < 0 || index >= list.length()) return
        val nama = list.optJSONObject(index)
            ?.optString("nama", "Proyek") ?: "Proyek"
        list.remove(index)
        prefs.edit().putString("projects", list.toString()).apply()
        refreshProjects()
        showBanner("${nama.uppercase()} DIHAPUS", false) }
    private fun menuLebar(): Int {
        val layar = resources.displayMetrics
        val target = when (ukuranMenu) {
            0 -> dp(420); 2 -> dp(640); else -> dp(520) }
        return minOf(target, (layar.widthPixels * 0.96).toInt()) }
    private fun menuTinggi(): Int {
        val layar = resources.displayMetrics
        val target = when (ukuranMenu) {
            0 -> dp(320); 2 -> dp(500); else -> dp(400) }
        return minOf(target, (layar.heightPixels * 0.78).toInt()) }
    private fun refreshUkuranButtons() {
        ukuranButtons.forEachIndexed { i, btn ->
            val aktif = i == ukuranMenu
            btn.background = if (aktif)
                gradient(arrayOf("#2563EB", "#1E40AF"), 12)
                else bgStroke("#15151E", "#23232F", 12)
            btn.setTextColor(Color.parseColor(
                if (aktif) "#FFFFFF" else "#9CA3AF")) } }
    private fun setUkuranMenu(value: Int) {
        ukuranMenu = value
        prefs.edit().putInt("ukuranMenu", value).apply()
        refreshUkuranButtons()
        val params = menuParams ?: return
        val layar = resources.displayMetrics
        params.width = menuLebar(); params.height = menuTinggi()
        params.x = (layar.widthPixels - params.width) / 2
        if (params.y + params.height > layar.heightPixels)
            params.y = maxOf(0, layar.heightPixels - params.height)
        menu?.let { try { wm.updateViewLayout(it, params) }
            catch (e: Exception) { } }
        val nama = when (value) {
            0 -> "KECIL"; 2 -> "BESAR"; else -> "SEDANG" }
        showBanner("UKURAN MENU $nama", true) }
    private fun setToggleUi(name: String, on: Boolean) {
        switches[name]?.isChecked = on
        stateLabels[name]?.apply {
            text = if (on) "NYALA" else "MATI"
            setTextColor(Color.parseColor(
                if (on) "#60A5FA" else "#777784")) }
        cards[name]?.background = bgStroke(
            "#15151E", if (on) "#2563EB" else "#23232F", 16)
        refreshStatusFitur() }
    private fun refreshStatusFitur() {
        val nyala = semuaFiturMatch.count { featureState[it] == true }
        statusFiturText?.text =
            "● $nyala DARI ${semuaFiturMatch.size} FITUR NYALA"
        statusFiturText?.setTextColor(Color.parseColor(
            if (nyala > 0) "#60A5FA" else "#777784"))
        val vpnNyala = featureState["VPN Active"] == true
        statusVpnText?.text =
            if (vpnNyala) "● VPN: NYALA" else "● VPN: MATI"
        statusVpnText?.setTextColor(Color.parseColor(
            if (vpnNyala) "#60A5FA" else "#777784")) }
    private fun setSemuaFitur(on: Boolean) {
        loading = true
        semuaFiturMatch.forEach { name ->
            featureState[name] = on
            setToggleUi(name, on) }
        loading = false
        refreshStatusFitur(); maybeAutoSave()
        showBanner(
            if (on) "SEMUA FITUR NYALA" else "SEMUA FITUR MATI", on) }
    private fun pakaiPreset(nama: String, fitur: List<String>) {
        loading = true
        semuaFiturMatch.forEach { name ->
            val on = fitur.contains(name)
            featureState[name] = on
            setToggleUi(name, on) }
        loading = false
        refreshStatusFitur(); maybeAutoSave()
        showBanner("PRESET $nama DIPAKAI", true) }
    private fun loadProject(obj: JSONObject) {
        loading = true
        val fitur = obj.optJSONObject("fitur") ?: JSONObject()
        (semuaFiturMatch + listOf("VPN Active", "Bypass"))
            .forEach { name ->
                val on = fitur.optBoolean(name, false)
                featureState[name] = on; setToggleUi(name, on) }
        val data = obj.optJSONObject("data") ?: JSONObject()
        inputFields.forEach { (label, field) ->
            field.setText(data.optString(label, "")) }
        autoSave = obj.optBoolean("autoSave", true)
        setToggleUi("Simpan Otomatis", autoSave)
        showFps = obj.optBoolean("showFps", false)
        setToggleUi("Tampilkan FPS", showFps)
        if (showFps) startFps() else stopFps()
        loading = false; saveLast(); pilihTab(true)
        refreshStatusFitur()
        showBanner("${obj.optString("nama", "PROYEK").uppercase()} DIMUAT",
            true) }
    private fun showBubble() {
        val view = logoFoto(38).apply { elevation = dp(12).toFloat() }
        bubble = view
        val params = WindowManager.LayoutParams(dp(38), dp(38),
            overlayType(),
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT).apply {
            gravity = Gravity.TOP or Gravity.START
            x = dp(14); y = dp(110) }
        var downX = 0f; var downY = 0f
        var startX = 0; var startY = 0; var moved = false
        view.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    downX = event.rawX; downY = event.rawY
                    startX = params.x; startY = params.y
                    moved = false; true }
                MotionEvent.ACTION_MOVE -> {
                    val dx = (event.rawX - downX).toInt()
                    val dy = (event.rawY - downY).toInt()
                    if (kotlin.math.abs(dx) > 8 ||
                        kotlin.math.abs(dy) > 8) moved = true
                    params.x = startX + dx; params.y = startY + dy
                    wm.updateViewLayout(view, params); true }
                MotionEvent.ACTION_UP -> {
                    if (!moved) toggleMenu(); true }
                else -> false } }
        wm.addView(view, params) }
    private fun toggleMenu() {
        val m = menu ?: return
        menuOpen = !menuOpen
        m.visibility = if (menuOpen) View.VISIBLE else View.GONE
        if (menuOpen) { refreshProjects(); refreshRiwayat()
            refreshStatusFitur() } }
    private fun closeAll() {
        saveLast(); stopFps()
        bubble?.let { wm.removeView(it) }
        menu?.let { wm.removeView(it) }
        bubble = null; menu = null; stopSelf() }
    private fun showBanner(message: String, on: Boolean) {
        banner?.apply { text = message
            setTextColor(Color.parseColor("#FFFFFF"))
            background = if (on)
                gradient(arrayOf("#2563EB", "#1E40AF"), 12)
                else bgStroke("#1C1C28", "#2A2A38", 12) }
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show() }
    private fun startFps() {
        if (fpsView != null) return
        val view = text("FPS --", 12f, "#FFFFFF", true).apply {
            gravity = Gravity.CENTER
            background = bgStroke("#0B0B10", "#2563EB", 99)
            setPadding(dp(14), dp(7), dp(14), dp(7)) }
        fpsView = view
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT, overlayType(),
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
            PixelFormat.TRANSLUCENT).apply {
            gravity = Gravity.TOP or Gravity.END
            x = dp(12); y = dp(36) }
        wm.addView(view, params); fpsRunning = true
        var frames = 0; var last = System.nanoTime()
        val callback = object : Choreographer.FrameCallback {
            override fun doFrame(frameTimeNanos: Long) {
                if (!fpsRunning) return
                frames++
                val selisih = frameTimeNanos - last
                if (selisih >= 1_000_000_000L) {
                    view.text = "FPS ${frames * 1_000_000_000L / selisih}"
                    frames = 0; last = frameTimeNanos }
                Choreographer.getInstance().postFrameCallback(this) } }
        Choreographer.getInstance().postFrameCallback(callback) }
    private fun stopFps() {
        fpsRunning = false
        fpsView?.let { wm.removeView(it) }; fpsView = null }
    private fun section(title: String): TextView =
        text("-  $title", 10f, "#60A5FA", true).apply {
            setPadding(dp(2), dp(12), 0, dp(6)); letterSpacing = 0.25f }
    private fun pair(a: View, b: View?): LinearLayout =
        LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(8) }
            addView(a.apply { layoutParams = LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
            ).apply { rightMargin = dp(8) } })
            if (b != null) addView(b.apply {
                layoutParams = LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f) })
            else addView(View(this@OverlayService).apply {
                layoutParams = LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f) }) }
    private fun tombolKecil(label: String, aktif: Boolean,
        aksi: () -> Unit): TextView =
        text(label, 11f, if (aktif) "#FFFFFF" else "#9CA3AF", true)
            .apply {
                gravity = Gravity.CENTER
                background = if (aktif)
                    gradient(arrayOf("#2563EB", "#1E40AF"), 12)
                    else bgStroke("#15151E", "#23232F", 12)
                setPadding(0, dp(12), 0, dp(12))
                letterSpacing = 0.06f
                setOnClickListener { aksi() } }
    private fun barisTombol(daftar: List<Pair<String, () -> Unit>>):
        LinearLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(8) }
            daftar.forEachIndexed { i, (label, aksi) ->
                addView(tombolKecil(label, false, aksi).apply {
                    layoutParams = LinearLayout.LayoutParams(
                        0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
                    ).apply {
                        if (i < daftar.size - 1) rightMargin = dp(8) } }) } }
    private fun kartuInfo(daftar: List<Pair<String, String>>):
        LinearLayout {
        val kartu = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = bgStroke("#15151E", "#23232F", 16)
            setPadding(dp(14), dp(10), dp(14), dp(10))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(8) } }
        daftar.forEach { (kiri, kanan) ->
            val baris = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                setPadding(0, dp(5), 0, dp(5)) }
            baris.addView(text(kiri, 12f, "#777784").apply {
                layoutParams = LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f) })
            baris.addView(text(kanan, 12f, "#FFFFFF", true))
            kartu.addView(baris) }
        return kartu }
    private fun kartuTeks(daftar: List<String>): LinearLayout {
        val kartu = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = bgStroke("#15151E", "#23232F", 16)
            setPadding(dp(14), dp(10), dp(14), dp(10))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(8) } }
        daftar.forEach { s ->
            kartu.addView(text(s, 12f, "#D1D5DB").apply {
                setPadding(0, dp(4), 0, dp(4)) }) }
        return kartu }
    private fun featureCard(logo: String, name: String): LinearLayout {
        val awal = featureState[name] ?: false
        val state = text(if (awal) "NYALA" else "MATI", 10f,
            if (awal) "#60A5FA" else "#777784", true).apply {
            gravity = Gravity.CENTER; background = bg("#101018", 99)
            setPadding(dp(9), dp(3), dp(9), dp(3)) }
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = bgStroke("#15151E",
                if (awal) "#2563EB" else "#23232F", 16)
            setPadding(dp(12), dp(10), dp(12), dp(10)) }
        val top = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL }
        top.addView(logoBadge(logo))
        top.addView(View(this).apply { layoutParams =
            LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f) })
        top.addView(state); card.addView(top)
        val bottom = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(8), 0, 0) }
        bottom.addView(text(name, 13f, "#FFFFFF", true).apply {
            layoutParams = LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f) })
        val sw = Switch(this).apply {
            isChecked = awal
            setOnCheckedChangeListener { btn, checked ->
                if (loading) return@setOnCheckedChangeListener
                btn.isEnabled = false; state.text = "..."
                state.setTextColor(Color.parseColor("#F59E0B"))
                showBanner("${name.uppercase()} " +
                    "${if (checked) "NYALA" else "MATI"}...", checked)
                Handler(Looper.getMainLooper()).postDelayed({
                    featureState[name] = checked
                    setToggleUi(name, checked); btn.isEnabled = true
                    maybeAutoSave()
                    showBanner("${name.uppercase()} " +
                        if (checked) "NYALA" else "MATI", checked)
                }, 2000) } }
        bottom.addView(sw); card.addView(bottom)
        switches[name] = sw; stateLabels[name] = state
        cards[name] = card; return card }
    private fun simpleCard(logo: String, name: String, awal: Boolean,
        onChange: (Boolean) -> Unit): LinearLayout {
        val state = text(if (awal) "NYALA" else "MATI", 10f,
            if (awal) "#60A5FA" else "#777784", true).apply {
            gravity = Gravity.CENTER; background = bg("#101018", 99)
            setPadding(dp(9), dp(3), dp(9), dp(3)) }
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = bgStroke("#15151E",
                if (awal) "#2563EB" else "#23232F", 16)
            setPadding(dp(12), dp(10), dp(12), dp(10)) }
        val top = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL }
        top.addView(logoBadge(logo))
        top.addView(View(this).apply { layoutParams =
            LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f) })
        top.addView(state); card.addView(top)
        val bottom = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(8), 0, 0) }
        bottom.addView(text(name, 13f, "#FFFFFF", true).apply {
            layoutParams = LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f) })
        val sw = Switch(this).apply {
            isChecked = awal
            setOnCheckedChangeListener { _, checked ->
                if (loading) return@setOnCheckedChangeListener
                setToggleUi(name, checked); onChange(checked)
                showBanner("${name.uppercase()} " +
                    if (checked) "NYALA" else "MATI", checked) } }
        bottom.addView(sw); card.addView(bottom)
        switches[name] = sw; stateLabels[name] = state
        cards[name] = card; return card }
    private fun inputCard(label: String): LinearLayout {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = bgStroke("#15151E", "#23232F", 16)
            setPadding(dp(12), dp(9), dp(12), dp(9))
            layoutParams = LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
            ).apply { rightMargin = dp(8) } }
        box.addView(text(label, 9f, "#60A5FA", true).apply {
            letterSpacing = 0.15f })
        val field = EditText(this).apply {
            hint = "Isi sendiri"
            setHintTextColor(Color.parseColor("#555560"))
            setTextColor(Color.parseColor("#FFFFFF")); textSize = 14f
            inputType = InputType.TYPE_CLASS_NUMBER; background = null
            setPadding(0, dp(3), 0, dp(1))
            try { val raw = prefs.getString("terakhir", null)
                if (raw != null) {
                    val data = JSONObject(raw).optJSONObject("data")
                    setText(data?.optString(label, "") ?: "") }
            } catch (e: Exception) { }
            setOnFocusChangeListener { _, fokus ->
                if (!fokus) maybeAutoSave() } }
        inputFields[label] = field; box.addView(field); return box }
    private fun bigButton(label: String, drawable: GradientDrawable,
        textColor: String): TextView =
        text(label, 13f, textColor, true).apply {
            gravity = Gravity.CENTER; background = drawable
            setPadding(0, dp(14), 0, dp(14)); letterSpacing = 0.08f }
    private fun refreshProjects() {
        val box = projectBox ?: return
        box.removeAllViews()
        val list = JSONArray(prefs.getString("projects", "[]"))
        if (list.length() == 0) {
            box.addView(text("Belum ada proyek tersimpan", 12f,
                "#777784").apply { gravity = Gravity.CENTER
                setPadding(0, dp(12), 0, dp(12)) }); return }
        for (i in 0 until list.length()) {
            val obj = list.optJSONObject(i) ?: continue
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                background = bgStroke("#15151E", "#23232F", 14)
                setPadding(dp(12), dp(10), dp(12), dp(10))
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = dp(8) }
                setOnClickListener { loadProject(obj) } }
            row.addView(logoBadge("P${i + 1}").apply {
                (layoutParams as LinearLayout.LayoutParams)
                    .rightMargin = dp(10) })
            val labels = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f) }
            labels.addView(text(obj.optString("nama", "Proyek"),
                13f, "#FFFFFF", true))
            labels.addView(text(
                "Tersimpan ${obj.optString("waktu", "")}",
                11f, "#777784"))
            row.addView(labels)
            row.addView(text("MUAT", 11f, "#FFFFFF", true).apply {
                background = gradient(arrayOf("#3B82F6", "#1D4ED8"), 99)
                setPadding(dp(14), dp(8), dp(14), dp(8))
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { rightMargin = dp(7) }
                setOnClickListener { loadProject(obj) } })
            row.addView(text("HAPUS", 11f, "#F87171", true).apply {
                background = bgStroke("#2A1218", "#5B1A22", 99)
                setPadding(dp(14), dp(8), dp(14), dp(8))
                setOnClickListener { deleteProject(i) } })
            box.addView(row) } }
    private fun refreshRiwayat() {
        val box = riwayatBox ?: return
        box.removeAllViews()
        val list = try {
            JSONArray(prefs.getString("riwayat_inject", "[]"))
        } catch (e: Exception) { JSONArray() }
        if (list.length() == 0) {
            box.addView(text("Belum ada riwayat inject", 12f,
                "#777784").apply { gravity = Gravity.CENTER
                setPadding(0, dp(12), 0, dp(12)) }); return }
        box.addView(text("Total ${list.length()} kali inject",
            11f, "#60A5FA", true).apply {
                setPadding(dp(2), 0, 0, dp(8)) })
        for (idx in list.length() - 1 downTo 0) {
            val obj = list.optJSONObject(idx) ?: continue
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                background = bgStroke("#15151E", "#23232F", 14)
                setPadding(dp(12), dp(10), dp(12), dp(10))
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = dp(8) } }
            row.addView(logoBadge("#${idx + 1}").apply {
                (layoutParams as LinearLayout.LayoutParams)
                    .rightMargin = dp(10) })
            val labels = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f) }
            labels.addView(text("Inject Berhasil 100%",
                13f, "#FFFFFF", true))
            labels.addView(text(obj.optString("waktu", "-"),
                11f, "#777784"))
            val fiturNyala = obj.optString("fitur", "")
            labels.addView(text(
                if (fiturNyala.isEmpty()) "Fitur nyala: tidak ada"
                else "Fitur nyala: $fiturNyala",
                11f, "#9CA3AF"))
            row.addView(labels)
            box.addView(row) }
        box.addView(text("HAPUS SEMUA RIWAYAT", 11f,
            "#F87171", true).apply {
            gravity = Gravity.CENTER
            background = bgStroke("#2A1218", "#5B1A22", 14)
            setPadding(0, dp(13), 0, dp(13))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT)
            setOnClickListener {
                prefs.edit().remove("riwayat_inject").apply()
                refreshRiwayat()
                showBanner("RIWAYAT INJECT DIHAPUS", false) } }) }
    private fun openMlbb() {
        val packages = listOf("com.mobile.legends", "mobile.legends.com",
            "com.mobile.legends.usa", "com.mobile.legends.india")
        for (pkg in packages) {
            val launch = packageManager.getLaunchIntentForPackage(pkg)
            if (launch != null) {
                launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                startActivity(launch); return }
            val cari = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_LAUNCHER); setPackage(pkg) }
            val hasil = packageManager.queryIntentActivities(cari, 0)
            if (hasil.isNotEmpty()) {
                val info = hasil[0].activityInfo
                startActivity(Intent(Intent.ACTION_MAIN).apply {
                    addCategory(Intent.CATEGORY_LAUNCHER)
                    setClassName(info.packageName, info.name)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }); return } }
        try { val intent = Intent(Intent.ACTION_VIEW,
                Uri.parse("market://details?id=com.mobile.legends"))
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(this, "Mobile Legends tidak ditemukan",
                Toast.LENGTH_SHORT).show() } }
    private fun pilihTab(home: Boolean) {
        vpnBox?.visibility = View.GONE
        tabVpn?.background = bgStroke("#15151E", "#23232F", 12)
        tabVpn?.setTextColor(Color.parseColor("#9CA3AF"))
        homeBox?.visibility = if (home) View.VISIBLE else View.GONE
        otherBox?.visibility = if (home) View.GONE else View.VISIBLE
        tabHome?.background = if (home)
            gradient(arrayOf("#2563EB", "#1E40AF"), 12)
            else bgStroke("#15151E", "#23232F", 12)
        tabOther?.background = if (!home)
            gradient(arrayOf("#2563EB", "#1E40AF"), 12)
            else bgStroke("#15151E", "#23232F", 12)
        tabHome?.setTextColor(Color.parseColor(
            if (home) "#FFFFFF" else "#9CA3AF"))
        tabOther?.setTextColor(Color.parseColor(
            if (!home) "#FFFFFF" else "#9CA3AF"))
        if (!home) { refreshProjects(); refreshRiwayat() } }
    private fun pilihTabVpn() {
        homeBox?.visibility = View.GONE
        otherBox?.visibility = View.GONE
        vpnBox?.visibility = View.VISIBLE
        tabVpn?.background = gradient(arrayOf("#2563EB", "#1E40AF"), 12)
        tabVpn?.setTextColor(Color.parseColor("#FFFFFF"))
        tabHome?.background = bgStroke("#15151E", "#23232F", 12)
        tabHome?.setTextColor(Color.parseColor("#9CA3AF"))
        tabOther?.background = bgStroke("#15151E", "#23232F", 12)
        tabOther?.setTextColor(Color.parseColor("#9CA3AF"))
        refreshStatusFitur() }
    private fun makeDraggable(header: View) {
        var downX = 0f; var downY = 0f; var startX = 0; var startY = 0
        header.setOnTouchListener { _, event ->
            val params = menuParams ?: return@setOnTouchListener false
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    downX = event.rawX; downY = event.rawY
                    startX = params.x; startY = params.y; true }
                MotionEvent.ACTION_MOVE -> {
                    params.x = startX + (event.rawX - downX).toInt()
                    params.y = startY + (event.rawY - downY).toInt()
                    menu?.let { wm.updateViewLayout(it, params) }; true }
                else -> false } } }
    private fun buildMenu() {
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = bgStroke("#0B0B10", "#1F2937", 24)
            setPadding(dp(14), dp(14), dp(14), dp(14))
            visibility = View.GONE }
        menu = content
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = gradient(arrayOf("#1F2937", "#0B0B10"), 18)
            setPadding(dp(12), dp(10), dp(10), dp(10)) }
        header.addView(logoFoto(42).apply {
            (layoutParams as LinearLayout.LayoutParams)
                .rightMargin = dp(10) })
        val titles = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f) }
        titles.addView(text("RZRW MOD", 18f, "#FFFFFF", true))
        titles.addView(text("● AKTIF  •  v7.2  •  MLBB  •  TAHAN BUAT GESER",
            9f, "#60A5FA", true).apply {
            letterSpacing = 0.1f; setPadding(0, dp(2), 0, 0) })
        header.addView(titles)
        header.addView(text("-", 15f, "#FFFFFF", true).apply {
            gravity = Gravity.CENTER
            background = bgStroke("#1C1C28", "#374151", 99)
            layoutParams = LinearLayout.LayoutParams(dp(38), dp(38))
                .apply { rightMargin = dp(7) }
            setOnClickListener { toggleMenu() } })
        header.addView(text("✕", 13f, "#F87171", true).apply {
            gravity = Gravity.CENTER
            background = bgStroke("#2A1218", "#5B1A22", 99)
            layoutParams = LinearLayout.LayoutParams(dp(38), dp(38))
            setOnClickListener { closeAll() } })
        content.addView(header); makeDraggable(header)
        banner = text("PILIH FITUR DI BAWAH", 12f, "#9CA3AF", true).apply {
            gravity = Gravity.CENTER
            background = bgStroke("#101018", "#23232F", 12)
            setPadding(0, dp(10), 0, dp(10)); letterSpacing = 0.12f
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(10) } }
        content.addView(banner)
        val tabs = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(10) } }
        tabHome = text("BERANDA", 12f, "#FFFFFF", true).apply {
            gravity = Gravity.CENTER; setPadding(0, dp(11), 0, dp(11))
            letterSpacing = 0.15f
            layoutParams = LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
            ).apply { rightMargin = dp(8) }
            setOnClickListener { pilihTab(true) } }
        tabOther = text("LAINNYA", 12f, "#9CA3AF", true).apply {
            gravity = Gravity.CENTER; setPadding(0, dp(11), 0, dp(11))
            letterSpacing = 0.15f
            layoutParams = LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
            ).apply { rightMargin = dp(8) }
            setOnClickListener { pilihTab(false) } }
        tabVpn = text("VPN", 12f, "#9CA3AF", true).apply {
            gravity = Gravity.CENTER; setPadding(0, dp(11), 0, dp(11))
            letterSpacing = 0.15f
            layoutParams = LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            setOnClickListener { pilihTabVpn() } }
        tabs.addView(tabHome); tabs.addView(tabOther); tabs.addView(tabVpn)
        content.addView(tabs)

        // ===== TAB BERANDA =====
        val homeInner = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL }
        homeInner.addView(section("STATUS FITUR"))
        val kartuStatus = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = bgStroke("#15151E", "#23232F", 16)
            setPadding(dp(14), dp(11), dp(14), dp(11))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(8) } }
        statusFiturText = text("", 13f, "#777784", true)
        kartuStatus.addView(statusFiturText)
        kartuStatus.addView(text(
            "Nyalakan fitur, terus pencet SUNTIK SEKARANG",
            11f, "#777784").apply { setPadding(0, dp(5), 0, 0) })
        homeInner.addView(kartuStatus)
        homeInner.addView(barisTombol(listOf(
            "NYALAKAN SEMUA" to { setSemuaFitur(true) },
            "MATIKAN SEMUA" to { setSemuaFitur(false) })))
        homeInner.addView(section("PRESET CEPAT"))
        homeInner.addView(barisTombol(listOf(
            "PRESET RANK" to { pakaiPreset("RANK", listOf(
                "Easy Enemy", "Noob Enemy", "No AFK Team",
                "Stable Ping", "Smooth Gameplay")) },
            "PRESET CEPAT" to { pakaiPreset("CEPAT", listOf(
                "Fast Search", "No Delay Match",
                "Stable Ping", "Smooth Gameplay")) },
            "PRESET SANTAI" to { pakaiPreset("SANTAI", listOf(
                "Bot Team", "Low Tier Enemy",
                "Smooth Gameplay")) })))
        homeInner.addView(section("MATCH"))
        homeInner.addView(pair(featureCard("EE", "Easy Enemy"),
            featureCard("FS", "Fast Search")))
        homeInner.addView(pair(featureCard("BT", "Bot Team"),
            featureCard("BS", "Bug Server")))
        homeInner.addView(pair(featureCard("LT", "Low Tier Enemy"),
            featureCard("BN", "Bad Enemy Network")))
        homeInner.addView(pair(featureCard("NE", "Noob Enemy"),
            featureCard("ND", "No Delay Match")))
        homeInner.addView(pair(featureCard("NA", "No AFK Team"),
            featureCard("SP", "Stable Ping")))
        homeInner.addView(pair(featureCard("EH", "Enemy High Ping"),
            featureCard("SG", "Smooth Gameplay")))
        homeInner.addView(section("DATA"))
        homeInner.addView(LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            addView(inputCard("ID RUANGAN"))
            addView(inputCard("ID AKUN"))
            addView(inputCard("ID SERVER").apply {
                (layoutParams as LinearLayout.LayoutParams)
                    .rightMargin = 0 }) })
        homeInner.addView(section("KETERANGAN FITUR"))
        homeInner.addView(kartuInfo(listOf(
            "Easy Enemy" to "Musuh gampang",
            "Fast Search" to "Cari lawan cepat",
            "Bot Team" to "Tim bot",
            "Bug Server" to "Server error",
            "Low Tier Enemy" to "Musuh tier rendah",
            "Bad Enemy Network" to "Jaringan musuh jelek",
            "Noob Enemy" to "Musuh pemula",
            "No Delay Match" to "Tanpa nunggu",
            "No AFK Team" to "Tim nggak AFK",
            "Stable Ping" to "Ping stabil",
            "Enemy High Ping" to "Ping musuh tinggi",
            "Smooth Gameplay" to "Gameplay mulus")))
        homeBox = ScrollView(this).apply {
            isVerticalScrollBarEnabled = false
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f)
            addView(homeInner) }
        content.addView(homeBox)

        // ===== TAB LAINNYA =====
        val otherInner = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL }
        otherInner.addView(section("UKURAN MENU"))
        ukuranButtons.clear()
        otherInner.addView(LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            listOf("KECIL", "SEDANG", "BESAR")
                .forEachIndexed { i, label ->
                    val btn = text(label, 12f, "#9CA3AF", true).apply {
                        gravity = Gravity.CENTER
                        setPadding(0, dp(12), 0, dp(12))
                        letterSpacing = 0.1f
                        layoutParams = LinearLayout.LayoutParams(
                            0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
                        ).apply { if (i < 2) rightMargin = dp(8) }
                        setOnClickListener { setUkuranMenu(i) } }
                    ukuranButtons.add(btn); addView(btn) } })
        refreshUkuranButtons()
        otherInner.addView(section("TRANSPARANSI MENU"))
        transparansiButtons.clear()
        otherInner.addView(LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            listOf(1f to "100%", 0.8f to "80%",
                0.6f to "60%", 0.4f to "40%")
                .forEachIndexed { i, (nilai, label) ->
                    val btn = text(label, 12f, "#9CA3AF", true).apply {
                        gravity = Gravity.CENTER
                        background = if (transparansi == nilai)
                            gradient(arrayOf("#2563EB", "#1E40AF"), 12)
                            else bgStroke("#15151E", "#23232F", 12)
                        setTextColor(Color.parseColor(
                            if (transparansi == nilai) "#FFFFFF"
                            else "#9CA3AF"))
                        setPadding(0, dp(12), 0, dp(12))
                        layoutParams = LinearLayout.LayoutParams(
                            0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
                        ).apply { if (i < 3) rightMargin = dp(8) }
                        setOnClickListener {
                            transparansi = nilai
                            prefs.edit().putFloat(
                                "transparansi", nilai).apply()
                            menu?.alpha = nilai
                            transparansiButtons.forEachIndexed { j, b ->
                                val aktif = j == i
                                b.background = if (aktif) gradient(
                                    arrayOf("#2563EB", "#1E40AF"), 12)
                                    else bgStroke("#15151E", "#23232F", 12)
                                b.setTextColor(Color.parseColor(
                                    if (aktif) "#FFFFFF" else "#9CA3AF")) }
                            showBanner("TRANSPARANSI $label", true) } }
                    transparansiButtons.add(btn); addView(btn) } })
        otherInner.addView(section("TAMPILAN & PROYEK"))
        otherInner.addView(pair(
            simpleCard("FPS", "Tampilkan FPS", showFps) { checked ->
                showFps = checked
                if (checked) startFps() else stopFps()
                maybeAutoSave() },
            simpleCard("SO", "Simpan Otomatis", autoSave) { checked ->
                autoSave = checked; saveLast() }))
        otherInner.addView(bigButton("SIMPAN PROYEK",
            gradient(arrayOf("#3B82F6", "#1D4ED8"), 16),
            "#FFFFFF").apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT)
            setOnClickListener { saveProject() } })
        otherInner.addView(section("PROYEK TERSIMPAN - PENCET BUAT MUAT"))
        projectBox = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL }
        otherInner.addView(projectBox)
        otherInner.addView(section("RIWAYAT INJECT"))
        riwayatBox = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL }
        otherInner.addView(riwayatBox)
        otherInner.addView(section("INFO MENU"))
        otherInner.addView(kartuInfo(listOf(
            "Nama" to "RZRW MOD",
            "Versi" to "7.2",
            "Tab" to "BERANDA, LAINNYA, VPN",
            "Fitur match" to "12 fitur",
            "Fitur VPN" to "2 fitur",
            "Preset" to "Rank, Cepat, Santai",
            "Riwayat inject" to "Ada",
            "Simpan proyek" to "Ada",
            "Tampilkan FPS" to "Ada")))
        otherInner.addView(section("TIPS"))
        otherInner.addView(kartuTeks(listOf(
            "•  Pakai PRESET RANK biar cepat setting",
            "•  NYALAKAN SEMUA buat nyalakan 12 fitur sekaligus",
            "•  Simpan proyek sesudah setting enak",
            "•  Menu kegedean? Pilih ukuran KECIL",
            "•  Menu nutupin layar? Transparansi 60%",
            "•  Riwayat inject juga ada di layar utama APK",
            "•  Tombol - buat sembunyiin menu",
            "•  Tombol ✕ buat matikan overlay total")))
        otherBox = ScrollView(this).apply {
            isVerticalScrollBarEnabled = false; visibility = View.GONE
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f)
            addView(otherInner) }
        content.addView(otherBox)

        // ===== TAB VPN =====
        val vpnInner = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL }
        vpnInner.addView(section("STATUS VPN"))
        val kartuVpn = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = bgStroke("#15151E", "#23232F", 16)
            setPadding(dp(14), dp(11), dp(14), dp(11))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(8) } }
        statusVpnText = text("", 13f, "#777784", true)
        kartuVpn.addView(statusVpnText)
        kartuVpn.addView(text(
            "Nyalakan VPN Active, izinkan permintaan VPN dari HP",
            11f, "#777784").apply { setPadding(0, dp(5), 0, 0) })
        vpnInner.addView(kartuVpn)
        vpnInner.addView(section("VPN"))
        vpnInner.addView(pair(
            simpleCard("VPN", "VPN Active",
                featureState["VPN Active"] ?: false) { checked ->
                featureState["VPN Active"] = checked
                if (checked) {
                    startActivity(Intent(this@OverlayService,
                        VpnPermissionActivity::class.java).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or
                            Intent.FLAG_ACTIVITY_MULTIPLE_TASK or
                            Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS or
                            Intent.FLAG_ACTIVITY_NO_HISTORY) })
                } else {
                    startService(Intent(this@OverlayService,
                        LocalVpnService::class.java).apply {
                        action = "STOP" }) }
                refreshStatusFitur(); maybeAutoSave() },
            simpleCard("BP", "Bypass",
                featureState["Bypass"] ?: false) { checked ->
                featureState["Bypass"] = checked; maybeAutoSave() }))
        vpnInner.addView(section("SERVER VPN"))
        val serverVpn = listOf(
            "Indonesia" to "● ONLINE  •  12 ms",
            "Singapore" to "● ONLINE  •  28 ms",
            "Malaysia" to "● ONLINE  •  35 ms",
            "Thailand" to "● ONLINE  •  48 ms",
            "Vietnam" to "● ONLINE  •  55 ms",
            "Filipina" to "● ONLINE  •  62 ms",
            "Jepang" to "● ONLINE  •  85 ms",
            "Korea" to "● ONLINE  •  92 ms")
        serverVpn.forEach { (negara, status) ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                background = bgStroke("#15151E", "#23232F", 14)
                setPadding(dp(12), dp(10), dp(12), dp(10))
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = dp(8) }
                setOnClickListener {
                    prefs.edit().putString(
                        "server_vpn", negara).apply()
                    showBanner(
                        "SERVER VPN: ${negara.uppercase()}", true) } }
            row.addView(logoBadge(negara.take(2).uppercase()).apply {
                (layoutParams as LinearLayout.LayoutParams)
                    .rightMargin = dp(10) })
            val labels = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f) }
            labels.addView(text(negara, 13f, "#FFFFFF", true))
            labels.addView(text(status, 11f, "#60A5FA"))
            row.addView(labels)
            row.addView(text("PILIH", 11f, "#FFFFFF", true).apply {
                background = gradient(arrayOf("#3B82F6", "#1D4ED8"), 99)
                setPadding(dp(14), dp(8), dp(14), dp(8)) })
            vpnInner.addView(row) }
        vpnInner.addView(section("KETERANGAN VPN"))
        vpnInner.addView(kartuTeks(listOf(
            "•  VPN Active: nyalakan VPN lokal RZRW",
            "•  Bypass: lewati deteksi jaringan",
            "•  Pilih server terdekat biar ping kecil",
            "•  Matikan VPN Active buat berhenti total",
            "•  Izin VPN cuma diminta sekali")))
        vpnBox = ScrollView(this).apply {
            isVerticalScrollBarEnabled = false; visibility = View.GONE
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f)
            addView(vpnInner) }
        content.addView(vpnBox)
        refreshProjects(); refreshRiwayat(); refreshStatusFitur()
        pilihTab(true)

        // ===== BAWAH: PROGRESS + TOMBOL =====
        val progressTrack = FrameLayout(this).apply {
            background = bg("#1C1C28", 99)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(8)
            ).apply { topMargin = dp(10) }
            visibility = View.GONE }
        val progressFill = View(this).apply {
            background = gradient(arrayOf("#60A5FA", "#2563EB"), 99)
            layoutParams = FrameLayout.LayoutParams(0, dp(8)) }
        progressTrack.addView(progressFill)
        content.addView(progressTrack)
        val bottom = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(10) } }
        bottom.addView(bigButton("MASUK MLBB",
            bgStroke("#FFFFFF", "#FFFFFF", 16), "#0B0B10").apply {
            layoutParams = LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
            ).apply { rightMargin = dp(8) }
            setOnClickListener { openMlbb() } })
        bottom.addView(bigButton("SUNTIK SEKARANG",
            gradient(arrayOf("#3B82F6", "#1D4ED8"), 16),
            "#FFFFFF").apply {
            layoutParams = LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            setOnClickListener { view ->
                val btn = view as TextView
                btn.isEnabled = false
                progressTrack.visibility = View.VISIBLE
                var persen = 0
                btn.text = "MENYUNTIK... 0%"
                showBanner("MENYUNTIK... 0%", true)
                val handler = Handler(Looper.getMainLooper())
                val jalan = object : Runnable {
                    override fun run() {
                        persen += (1..3).random()
                        if (persen < 100) {
                            btn.text = "MENYUNTIK... $persen%"
                            banner?.text = "MENYUNTIK... $persen%"
                            progressTrack.post {
                                progressFill.layoutParams =
                                    FrameLayout.LayoutParams(
                                        progressTrack.width * persen / 100,
                                        dp(8)) }
                            handler.postDelayed(this, 180)
                        } else {
                            btn.text = "SUNTIK 100%"
                            progressFill.layoutParams =
                                FrameLayout.LayoutParams(
                                    progressTrack.width, dp(8))
                            showBanner("SUNTIK BERHASIL 100%", true)
                            saveLast(); catatRiwayatInject()
                            btn.isEnabled = true
                            handler.postDelayed({
                                btn.text = "SUNTIK SEKARANG"
                                progressTrack.visibility = View.GONE
                            }, 2500) } } }
                handler.postDelayed(jalan, 180) } })
        content.addView(bottom)
        content.addView(text("RZRW MOD (LOVE MLBB)", 9f,
            "#6B7280", true).apply {
            gravity = Gravity.CENTER; letterSpacing = 0.25f
            setPadding(0, dp(10), 0, 0) })
        val layar = resources.displayMetrics
        val lebar = menuLebar(); val tinggi = menuTinggi()
        menuParams = WindowManager.LayoutParams(lebar, tinggi,
            overlayType(),
            WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT).apply {
            gravity = Gravity.TOP or Gravity.START
            x = (layar.widthPixels - lebar) / 2; y = dp(48) }
        wm.addView(content, menuParams) }
    override fun onDestroy() {
        super.onDestroy(); saveLast(); stopFps()
        bubble?.let { wm.removeView(it) }
        menu?.let { wm.removeView(it) } }
}
