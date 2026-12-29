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
import android.view.Choreographer
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.EditText
import android.widget.FrameLayout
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
    private var bubble: TextView? = null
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
    private var loading = false

    private val featureState = mutableMapOf<String, Boolean>()
    private val inputFields = mutableMapOf<String, EditText>()
    private val switches = mutableMapOf<String, Switch>()
    private val stateLabels = mutableMapOf<String, TextView>()
    private val cards = mutableMapOf<String, LinearLayout>()
    private var autoSave = true
    private var showFps = false
    private var fpsRunning = false

    private val prefs by lazy {
        getSharedPreferences("rzrw_project", MODE_PRIVATE)
    }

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

    private fun logoBadge(label: String): TextView =
        text(label, 11f, "#FFFFFF", true).apply {
            gravity = Gravity.CENTER
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(
                    Color.parseColor("#3A3A46"),
                    Color.parseColor("#1E3A5F"),
                    Color.parseColor("#2563EB")
                )
            ).apply {
                cornerRadius = dp(12).toFloat()
                setStroke(dp(1), Color.parseColor("#4B5563"))
            }
            layoutParams = LinearLayout.LayoutParams(dp(38), dp(38))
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
        loadLast()
        showBubble()
        buildMenu()
        if (showFps) startFps()
    }

    private fun loadLast() {
        val raw = prefs.getString("terakhir", null) ?: return
        try {
            val obj = JSONObject(raw)
            autoSave = obj.optBoolean("autoSave", true)
            showFps = obj.optBoolean("showFps", false)
            val fitur = obj.optJSONObject("fitur") ?: JSONObject()
            fitur.keys().forEach {
                featureState[it] = fitur.optBoolean(it, false)
            }
        } catch (e: Exception) { }
    }

    private fun snapshot(name: String): JSONObject {
        val fitur = JSONObject()
        featureState.forEach { (k, v) -> fitur.put(k, v) }
        val data = JSONObject()
        inputFields.forEach { (k, v) -> data.put(k, v.text.toString()) }
        return JSONObject().apply {
            put("nama", name)
            put("waktu", SimpleDateFormat(
                "dd MMM HH:mm", Locale.getDefault()).format(Date()))
            put("autoSave", autoSave)
            put("showFps", showFps)
            put("fitur", fitur)
            put("data", data)
        }
    }

    private fun saveLast() {
        prefs.edit().putString(
            "terakhir", snapshot("Terakhir").toString()).apply()
    }

    private fun maybeAutoSave() {
        if (autoSave && !loading) saveLast()
    }

    private fun saveProject() {
        val list = JSONArray(prefs.getString("projects", "[]"))
        val name = "Project ${list.length() + 1}"
        list.put(snapshot(name))
        prefs.edit().putString("projects", list.toString()).apply()
        saveLast()
        refreshProjects()
        showBanner("${name.uppercase()} TERSIMPAN", true)
    }

    private fun setToggleUi(name: String, on: Boolean) {
        switches[name]?.isChecked = on
        stateLabels[name]?.apply {
            text = if (on) "ON" else "OFF"
            setTextColor(Color.parseColor(
                if (on) "#60A5FA" else "#777784"))
        }
        cards[name]?.background = bgStroke(
            "#15151E", if (on) "#2563EB" else "#23232F", 16)
    }

    private fun loadProject(obj: JSONObject) {
        loading = true
        val fitur = obj.optJSONObject("fitur") ?: JSONObject()
        val semuaFitur = listOf(
            "Easy Enemy", "Fast Matching", "Bot Team", "Tim Quite Pro",
            "Anti Lag", "Anti Crash", "Enemy Lag (MS Network)",
            "VPN Aktif", "Bypass"
        )
        semuaFitur.forEach { name ->
            val on = fitur.optBoolean(name, false)
            featureState[name] = on
            setToggleUi(name, on)
        }
        val data = obj.optJSONObject("data") ?: JSONObject()
        inputFields.forEach { (label, field) ->
            field.setText(data.optString(label, ""))
        }
        autoSave = obj.optBoolean("autoSave", true)
        setToggleUi("Auto Save", autoSave)
        showFps = obj.optBoolean("showFps", false)
        setToggleUi("Tampilkan FPS", showFps)
        if (showFps) startFps() else stopFps()
        loading = false
        saveLast()
        pilihTab(true)
        showBanner(
            "${obj.optString("nama", "PROJECT").uppercase()} LOADED",
            true)
    }

    private fun showBubble() {
        val view = text("RZ", 11f, "#FFFFFF", true).apply {
            gravity = Gravity.CENTER
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(
                    Color.parseColor("#2A2A35"),
                    Color.parseColor("#111827"),
                    Color.parseColor("#2563EB")
                )
            ).apply {
                shape = GradientDrawable.OVAL
                setStroke(dp(2), Color.parseColor("#9CA3AF"))
            }
            elevation = dp(12).toFloat()
        }
        bubble = view
        val params = WindowManager.LayoutParams(
            dp(38), dp(38), overlayType(),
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
                    if (kotlin.math.abs(dx) > 8 ||
                        kotlin.math.abs(dy) > 8) moved = true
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
        saveLast()
        stopFps()
        bubble?.let { wm.removeView(it) }
        menu?.let { wm.removeView(it) }
        bubble = null
        menu = null
        stopSelf()
    }

    private fun showBanner(message: String, on: Boolean) {
        banner?.apply {
            text = message
            setTextColor(Color.parseColor("#FFFFFF"))
            background = if (on)
                gradient(arrayOf("#2563EB", "#1E40AF"), 12)
            else bgStroke("#1C1C28", "#2A2A38", 12)
        }
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    private fun startFps() {
        if (fpsView != null) return
        val view = text("FPS --", 12f, "#FFFFFF", true).apply {
            gravity = Gravity.CENTER
            background = bgStroke("#0B0B10", "#2563EB", 99)
            setPadding(dp(14), dp(7), dp(14), dp(7))
        }
        fpsView = view
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            overlayType(),
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.END
            x = dp(12)
            y = dp(36)
        }
        wm.addView(view, params)
        fpsRunning = true
        var frames = 0
        var last = System.nanoTime()
        val callback = object : Choreographer.FrameCallback {
            override fun doFrame(frameTimeNanos: Long) {
                if (!fpsRunning) return
                frames++
                val selisih = frameTimeNanos - last
                if (selisih >= 1_000_000_000L) {
                    view.text = "FPS ${frames * 1_000_000_000L / selisih}"
                    frames = 0
                    last = frameTimeNanos
                }
                Choreographer.getInstance().postFrameCallback(this)
            }
        }
        Choreographer.getInstance().postFrameCallback(callback)
    }

    private fun stopFps() {
        fpsRunning = false
        fpsView?.let { wm.removeView(it) }
        fpsView = null
    }

    private fun section(title: String): TextView =
        text("-  $title", 10f, "#60A5FA", true).apply {
            setPadding(dp(2), dp(12), 0, dp(6))
            letterSpacing = 0.25f
        }

    private fun pair(a: View, b: View?): LinearLayout =
        LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(8) }
            addView(a.apply {
                layoutParams = LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
                ).apply { rightMargin = dp(8) }
            })
            if (b != null) {
                addView(b.apply {
                    layoutParams = LinearLayout.LayoutParams(
                        0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                })
            } else {
                addView(View(this@OverlayService).apply {
                    layoutParams = LinearLayout.LayoutParams(
                        0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                })
            }
        }

    private fun featureCard(
        logo: String, name: String
    ): LinearLayout {
        val awal = featureState[name] ?: false
        val state = text(
            if (awal) "ON" else "OFF", 10f,
            if (awal) "#60A5FA" else "#777784", true).apply {
            gravity = Gravity.CENTER
            background = bg("#101018", 99)
            setPadding(dp(9), dp(3), dp(9), dp(3))
        }
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = bgStroke(
                "#15151E", if (awal) "#2563EB" else "#23232F", 16)
            setPadding(dp(12), dp(10), dp(12), dp(10))
        }
        val top = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        top.addView(logoBadge(logo))
        top.addView(View(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        })
        top.addView(state)
        card.addView(top)
        val bottom = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(8), 0, 0)
        }
        bottom.addView(text(name, 13f, "#FFFFFF", true).apply {
            layoutParams = LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        })
        val sw = Switch(this).apply {
            isChecked = awal
            setOnCheckedChangeListener { btn, checked ->
                if (loading) return@setOnCheckedChangeListener
                btn.isEnabled = false
                state.text = "..."
                state.setTextColor(Color.parseColor("#F59E0B"))
                showBanner(
                    "${name.uppercase()} ${if (checked) "ON" else "OFF"}...",
                    checked)
                Handler(Looper.getMainLooper()).postDelayed({
                    featureState[name] = checked
                    setToggleUi(name, checked)
                    btn.isEnabled = true
                    maybeAutoSave()
                    showBanner(
                        "${name.uppercase()} " +
                            if (checked) "ON" else "OFF",
                        checked)
                }, 2000)
            }
        }
        bottom.addView(sw)
        card.addView(bottom)
        switches[name] = sw
        stateLabels[name] = state
        cards[name] = card
        return card
    }

    private fun simpleCard(
        logo: String, name: String, awal: Boolean,
        onChange: (Boolean) -> Unit
    ): LinearLayout {
        val state = text(
            if (awal) "ON" else "OFF", 10f,
            if (awal) "#60A5FA" else "#777784", true).apply {
            gravity = Gravity.CENTER
            background = bg("#101018", 99)
            setPadding(dp(9), dp(3), dp(9), dp(3))
        }
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = bgStroke(
                "#15151E", if (awal) "#2563EB" else "#23232F", 16)
            setPadding(dp(12), dp(10), dp(12), dp(10))
        }
        val top = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        top.addView(logoBadge(logo))
        top.addView(View(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        })
        top.addView(state)
        card.addView(top)
        val bottom = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(8), 0, 0)
        }
        bottom.addView(text(name, 13f, "#FFFFFF", true).apply {
            layoutParams = LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        })
        val sw = Switch(this).apply {
            isChecked = awal
            setOnCheckedChangeListener { _, checked ->
                if (loading) return@setOnCheckedChangeListener
                setToggleUi(name, checked)
                onChange(checked)
                showBanner(
                    "${name.uppercase()} " +
                        if (checked) "ON" else "OFF",
                    checked)
            }
        }
        bottom.addView(sw)
        card.addView(bottom)
        switches[name] = sw
        stateLabels[name] = state
        cards[name] = card
        return card
    }

    private fun inputCard(label: String): LinearLayout {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = bgStroke("#15151E", "#23232F", 16)
            setPadding(dp(12), dp(9), dp(12), dp(9))
            layoutParams = LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
            ).apply { rightMargin = dp(8) }
        }
        box.addView(text(label, 9f, "#60A5FA", true).apply {
            letterSpacing = 0.15f
        })
        val field = EditText(this).apply {
            hint = "Isi sendiri"
            setHintTextColor(Color.parseColor("#555560"))
            setTextColor(Color.parseColor("#FFFFFF"))
            textSize = 14f
            inputType = InputType.TYPE_CLASS_NUMBER
            background = null
            setPadding(0, dp(3), 0, dp(1))
            try {
                val raw = prefs.getString("terakhir", null)
                if (raw != null) {
                    val data = JSONObject(raw).optJSONObject("data")
                    setText(data?.optString(label, "") ?: "")
                }
            } catch (e: Exception) { }
            setOnFocusChangeListener { _, fokus ->
                if (!fokus) maybeAutoSave()
            }
        }
        inputFields[label] = field
        box.addView(field)
        return box
    }

    private fun bigButton(
        label: String, drawable: GradientDrawable, textColor: String
    ): TextView = text(label, 13f, textColor, true).apply {
        gravity = Gravity.CENTER
        background = drawable
        setPadding(0, dp(14), 0, dp(14))
        letterSpacing = 0.08f
    }

    private fun refreshProjects() {
        val box = projectBox ?: return
        box.removeAllViews()
        val list = JSONArray(prefs.getString("projects", "[]"))
        if (list.length() == 0) {
            box.addView(text(
                "Belum ada project tersimpan", 12f, "#777784").apply {
                gravity = Gravity.CENTER
                setPadding(0, dp(12), 0, dp(12))
            })
            return
        }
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
                setOnClickListener { loadProject(obj) }
            }
            row.addView(logoBadge("P${i + 1}").apply {
                (layoutParams as LinearLayout.LayoutParams)
                    .rightMargin = dp(10)
            })
            val labels = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            }
            labels.addView(text(
                obj.optString("nama", "Project"), 13f, "#FFFFFF", true))
            labels.addView(text(
                "Tersimpan ${obj.optString("waktu", "")}",
                11f, "#777784"))
            row.addView(labels)
            row.addView(text("LOAD", 11f, "#FFFFFF", true).apply {
                background = gradient(arrayOf("#3B82F6", "#1D4ED8"), 99)
                setPadding(dp(14), dp(8), dp(14), dp(8))
                setOnClickListener { loadProject(obj) }
            })
            box.addView(row)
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
                launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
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
                    setClassName(info.packageName, info.name)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                })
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
    }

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
    }

    private fun makeDraggable(header: View) {
        var downX = 0f
        var downY = 0f
        var startX = 0
        var startY = 0
        header.setOnTouchListener { _, event ->
            val params = menuParams ?: return@setOnTouchListener false
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    downX = event.rawX
                    downY = event.rawY
                    startX = params.x
                    startY = params.y
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    params.x = startX + (event.rawX - downX).toInt()
                    params.y = startY + (event.rawY - downY).toInt()
                    menu?.let { wm.updateViewLayout(it, params) }
                    true
                }
                else -> false
            }
        }
    }

    private fun buildMenu() {
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = bgStroke("#0B0B10", "#1F2937", 24)
            setPadding(dp(14), dp(14), dp(14), dp(14))
            visibility = View.GONE
        }
        menu = content

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = gradient(arrayOf("#1F2937", "#0B0B10"), 18)
            setPadding(dp(12), dp(10), dp(10), dp(10))
        }
        header.addView(text("RZ", 12f, "#FFFFFF", true).apply {
            gravity = Gravity.CENTER
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(
                    Color.parseColor("#2A2A35"),
                    Color.parseColor("#111827"),
                    Color.parseColor("#2563EB")
                )
            ).apply {
                shape = GradientDrawable.OVAL
                setStroke(dp(2), Color.parseColor("#9CA3AF"))
            }
            layoutParams = LinearLayout.LayoutParams(dp(42), dp(42))
                .apply { rightMargin = dp(10) }
        })
        val titles = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        titles.addView(text("RZRW MOD", 18f, "#FFFFFF", true))
        titles.addView(text(
            "● ONLINE  •  v7.1  •  MLBB  •  TAHAN BUAT GESER",
            9f, "#60A5FA", true).apply {
            letterSpacing = 0.1f
            setPadding(0, dp(2), 0, 0)
        })
        header.addView(titles)
        header.addView(text("-", 15f, "#FFFFFF", true).apply {
            gravity = Gravity.CENTER
            background = bgStroke("#1C1C28", "#374151", 99)
            layoutParams = LinearLayout.LayoutParams(dp(38), dp(38))
                .apply { rightMargin = dp(7) }
            setOnClickListener { toggleMenu() }
        })
        header.addView(text("✕", 13f, "#F87171", true).apply {
            gravity = Gravity.CENTER
            background = bgStroke("#2A1218", "#5B1A22", 99)
            layoutParams = LinearLayout.LayoutParams(dp(38), dp(38))
            setOnClickListener { closeAll() }
        })
        content.addView(header)
        makeDraggable(header)

        banner = text("PILIH FITUR DI BAWAH", 12f, "#9CA3AF", true).apply {
            gravity = Gravity.CENTER
            background = bgStroke("#101018", "#23232F", 12)
            setPadding(0, dp(10), 0, dp(10))
            letterSpacing = 0.12f
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(10) }
        }
        content.addView(banner)

        val tabs = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(10) }
        }
        tabHome = text("HOME", 12f, "#FFFFFF", true).apply {
            gravity = Gravity.CENTER
            setPadding(0, dp(11), 0, dp(11))
            letterSpacing = 0.15f
            layoutParams = LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
            ).apply { rightMargin = dp(8) }
            setOnClickListener { pilihTab(true) }
        }
        tabOther = text("LAINNYA", 12f, "#9CA3AF", true).apply {
            gravity = Gravity.CENTER
            setPadding(0, dp(11), 0, dp(11))
            letterSpacing = 0.15f
            layoutParams = LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
            ).apply { rightMargin = dp(8) }
            setOnClickListener { pilihTab(false) }
        }
        tabVpn = text("VPN", 12f, "#9CA3AF", true).apply {
            gravity = Gravity.CENTER
            setPadding(0, dp(11), 0, dp(11))
            letterSpacing = 0.15f
            layoutParams = LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            setOnClickListener { pilihTabVpn() }
        }
        tabs.addView(tabHome)
        tabs.addView(tabOther)
        tabs.addView(tabVpn)
        content.addView(tabs)

        val homeInner = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        homeInner.addView(section("MATCH"))
        homeInner.addView(pair(
            featureCard("EE", "Easy Enemy"),
            featureCard("FM", "Fast Matching")))
        homeInner.addView(pair(
            featureCard("BT", "Bot Team"),
            featureCard("TP", "Tim Quite Pro")))
        homeInner.addView(section("PERFORMANCE"))
        homeInner.addView(pair(
            featureCard("AL", "Anti Lag"),
            featureCard("AC", "Anti Crash")))
        homeInner.addView(pair(
            featureCard("EL", "Enemy Lag (MS Network)"), null))
        homeInner.addView(section("DATA"))
        homeInner.addView(LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            addView(inputCard("ID ROOM"))
            addView(inputCard("ACCOUNT ID"))
            addView(inputCard("ID SERVER").apply {
                (layoutParams as LinearLayout.LayoutParams)
                    .rightMargin = 0
            })
        })
        homeBox = ScrollView(this).apply {
            isVerticalScrollBarEnabled = false
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f)
            addView(homeInner)
        }
        content.addView(homeBox)

        val otherInner = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        otherInner.addView(section("TAMPILAN & PROJECT"))
        otherInner.addView(pair(
            simpleCard("FPS", "Tampilkan FPS", showFps) { checked ->
                showFps = checked
                if (checked) startFps() else stopFps()
                maybeAutoSave()
            },
            simpleCard("AS", "Auto Save", autoSave) { checked ->
                autoSave = checked
                saveLast()
            }))
        otherInner.addView(bigButton("SAVE PROJECT",
            gradient(arrayOf("#3B82F6", "#1D4ED8"), 16),
            "#FFFFFF").apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT)
            setOnClickListener { saveProject() }
        })
        otherInner.addView(section("PROJECT TERSIMPAN - PENCET BUAT LOAD"))
        projectBox = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        otherInner.addView(projectBox)
        otherBox = ScrollView(this).apply {
            isVerticalScrollBarEnabled = false
            visibility = View.GONE
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f)
            addView(otherInner)
        }
        content.addView(otherBox)

        val vpnInner = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        vpnInner.addView(section("VPN"))
        vpnInner.addView(pair(
            simpleCard("VPN", "VPN Aktif",
                featureState["VPN Aktif"] ?: false) { checked ->
                featureState["VPN Aktif"] = checked
                if (checked) {
                    startActivity(Intent(this@OverlayService,
                        VpnPermissionActivity::class.java).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    })
                } else {
                    startService(Intent(this@OverlayService,
                        LocalVpnService::class.java).apply {
                        action = "STOP"
                    })
                }
                maybeAutoSave()
            },
            simpleCard("BP", "Bypass",
                featureState["Bypass"] ?: false) { checked ->
                featureState["Bypass"] = checked
                maybeAutoSave()
            }))
        vpnBox = ScrollView(this).apply {
            isVerticalScrollBarEnabled = false
            visibility = View.GONE
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f)
            addView(vpnInner)
        }
        content.addView(vpnBox)
        refreshProjects()
        pilihTab(true)

        val progressTrack = FrameLayout(this).apply {
            background = bg("#1C1C28", 99)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(8)
            ).apply { topMargin = dp(10) }
            visibility = View.GONE
        }
        val progressFill = View(this).apply {
            background = gradient(arrayOf("#60A5FA", "#2563EB"), 99)
            layoutParams = FrameLayout.LayoutParams(0, dp(8))
        }
        progressTrack.addView(progressFill)
        content.addView(progressTrack)

        val bottom = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(10) }
        }
        bottom.addView(bigButton("LOGIN MLBB",
            bgStroke("#FFFFFF", "#FFFFFF", 16), "#0B0B10").apply {
            layoutParams = LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
            ).apply { rightMargin = dp(8) }
            setOnClickListener { openMlbb() }
        })
        bottom.addView(bigButton("INJECT NOW",
            gradient(arrayOf("#3B82F6", "#1D4ED8"), 16),
            "#FFFFFF").apply {
            layoutParams = LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            setOnClickListener { view ->
                val btn = view as TextView
                btn.isEnabled = false
                progressTrack.visibility = View.VISIBLE
                var persen = 0
                btn.text = "INJECTING... 0%"
                showBanner("INJECTING... 0%", true)
                val handler = Handler(Looper.getMainLooper())
                val jalan = object : Runnable {
                    override fun run() {
                        persen += (1..3).random()
                        if (persen < 100) {
                            btn.text = "INJECTING... $persen%"
                            banner?.text = "INJECTING... $persen%"
                            progressTrack.post {
                                progressFill.layoutParams =
                                    FrameLayout.LayoutParams(
                                        progressTrack.width * persen / 100,
                                        dp(8))
                            }
                            handler.postDelayed(this, 180)
                        } else {
                            btn.text = "INJECT 100%"
                            progressFill.layoutParams =
                                FrameLayout.LayoutParams(
                                    progressTrack.width, dp(8))
                            showBanner("INJECT BERHASIL 100%", true)
                            saveLast()
                            btn.isEnabled = true
                            handler.postDelayed({
                                btn.text = "INJECT NOW"
                                progressTrack.visibility = View.GONE
                            }, 2500)
                        }
                    }
                }
                handler.postDelayed(jalan, 180)
            }
        })
        content.addView(bottom)
        content.addView(text(
            "RZRW MOD (LOVE MLBB)", 9f, "#6B7280", true).apply {
            gravity = Gravity.CENTER
            letterSpacing = 0.25f
            setPadding(0, dp(10), 0, 0)
        })

        val layar = resources.displayMetrics
        val lebar = minOf(dp(520), (layar.widthPixels * 0.94).toInt())
        val tinggi = minOf(dp(400), (layar.heightPixels * 0.62).toInt())
        menuParams = WindowManager.LayoutParams(
            lebar, tinggi, overlayType(),
            WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = (layar.widthPixels - lebar) / 2
            y = dp(48)
        }
        wm.addView(content, menuParams)
    }

    override fun onDestroy() {
        super.onDestroy()
        saveLast()
        stopFps()
        bubble?.let { wm.removeView(it) }
        menu?.let { wm.removeView(it) }
    }
}
