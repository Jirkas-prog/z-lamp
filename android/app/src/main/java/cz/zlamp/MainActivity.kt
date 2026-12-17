@file:Suppress("DEPRECATION")
package cz.zlamp

import android.Manifest
import android.app.*
import android.bluetooth.BluetoothAdapter
import android.companion.AssociationRequest
import android.companion.BluetoothDeviceFilter
import android.companion.CompanionDeviceManager
import android.content.*
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.content.res.ColorStateList
import android.location.LocationManager
import android.net.Uri
import android.os.*
import android.provider.Settings
import android.text.InputType
import android.text.SpannableString
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.view.*
import android.widget.*
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.roundToInt

class MainActivity : Activity() {
    override fun attachBaseContext(base: Context) { super.attachBaseContext(Language.wrap(base)) }
    private fun chooseLanguage() {
        AlertDialog.Builder(this).setTitle(R.string.choose_language)
            .setSingleChoiceItems(arrayOf("Čeština", "English"), if (Language.code(this) == "en") 1 else 0) { dialog, index ->
                Language.set(this, if (index == 1) "en" else "cs")
                dialog.dismiss()
                recreate()
            }.setCancelable(Language.chosen(this)).show()
    }
    private val ink = Color.rgb(241, 246, 233)
    private val muted = Color.rgb(159, 178, 174)
    private val mint = Color.rgb(215, 250, 120)
    private val panelColor = Color.rgb(19, 24, 27)
    private val backgroundColor = Color.rgb(9, 13, 15)
    private val prefs by lazy { getSharedPreferences("appearance", MODE_PRIVATE) }
    private val handler = Handler(Looper.getMainLooper())
    private val app get() = application as LampApp
    private var arrivalDialog: AlertDialog? = null
    private lateinit var client: BleClient
    private lateinit var body: LinearLayout
    private lateinit var statusView: TextView
    private lateinit var connectButton: Button
    private lateinit var nav: LinearLayout
    private lateinit var scroll: ScrollView
    private var pairStep = 0
    private var pairMessage: TextView? = null
    private var pairProgress: ProgressBar? = null
    private var pairRetry: Button? = null
    private var scanButton: Button? = null
    private var scanStarted = false
    private var pendingAddress = ""
    private var pendingName = ""
    private var whitePanel: LinearLayout? = null
    private var colorPanel: LinearLayout? = null
    private var whiteButton: Button? = null
    private var colorButton: Button? = null
    private var powerButton: Button? = null
    private var colorPreview: View? = null
    private var lightSurface: LightArtwork? = null
    private var favoriteList: LinearLayout? = null
    private var colorMode = false
    private var loadedSelection = ""
    private var deviceList: LinearLayout? = null
    private var pendingPermission: (() -> Unit)? = null
    private var active = false
    private var alive = true
    private var tab = "lights"
    private var selected = "all"
    private var reading = false
    private var refreshQueued = false
    private var editingUntil = 0L
    private var dragging = false
    private var overviewToken = 0
    private var detailIndex = 0
    private var demo: DemoLamp? = null
    private val lights = linkedMapOf<String, JSONObject>()
    private val groups = linkedMapOf<String, JSONObject>()
    private val scenes = linkedMapOf<String, JSONObject>()
    private var network = JSONObject()
    private var currentValues = defaults()
    private var wheel: ColorWheel? = null
    private var controls: LinearLayout? = null
    private val sliders = linkedMapOf<String, Pair<SeekBar, TextView>>()
    private var lightCards: LinearLayout? = null
    private var stateLabel: TextView? = null
    private var targets: Spinner? = null
    private var selecting = false
    private var displayedTargets = emptyList<Pair<String, String>>()
    private var sceneList: LinearLayout? = null
    private val devices = linkedMapOf<String, String>()
    private val modes = listOf(tr(R.string.ui_517), tr(R.string.ui_125), tr(R.string.ui_126), tr(R.string.ui_127), tr(R.string.ui_516), tr(R.string.ui_128), tr(R.string.ui_129), tr(R.string.ui_130), tr(R.string.ui_131), tr(R.string.ui_132), tr(R.string.ui_133), tr(R.string.ui_134), tr(R.string.ui_135))
    private val connected get() = demo != null || client.ready
    private fun dp(n: Int) = (n*resources.displayMetrics.density).roundToInt()
    private fun defaults() = JSONObject().put("on", false).put("level", 127).put("kelvin", 2700).put("hue", 0).put("saturation", 0)
    private fun json(vararg pairs: Pair<String, Any?>) = JSONObject().also { o -> pairs.forEach { o.put(it.first, it.second) } }
    private fun rounded(color: Int, radius: Int = 24) = GradientDrawable().apply { setColor(color); cornerRadius = dp(radius).toFloat() }
    private fun column() = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
    private fun label(text: String, size: Float = 16f, color: Int = ink) = TextView(this).apply { this.text = text; textSize = size; setTextColor(color); setPadding(0, dp(6), 0, dp(6)) }
    private fun icon(kind: String, color: Int = mint, size: Int = 22) = LampIcon(kind, color).apply { setBounds(0, 0, dp(size), dp(size)) }
    private fun styleButton(view: Button, primary: Boolean = false, quiet: Boolean = false) {
        view.setTextColor(if (primary) backgroundColor else ink)
        view.backgroundTintList = null
        val surface = if (primary) GradientDrawable(GradientDrawable.Orientation.TL_BR, intArrayOf(mint, Color.rgb(172, 223, 120))).apply { cornerRadius = dp(18).toFloat() }
            else rounded(if (quiet) Color.TRANSPARENT else Color.rgb(27, 35, 37), 18).apply { if (!quiet) setStroke(dp(1), Color.rgb(49, 62, 61)) }
        view.background = RippleDrawable(ColorStateList.valueOf(0x447FBD94), surface, null)
        view.isSelected = primary
    }
    private fun button(text: String, symbol: String? = null, primary: Boolean = false, job: () -> Unit) = Button(this).apply {
        this.text = text; isAllCaps = false; minHeight = dp(52); minimumWidth = 0; minWidth = 0; textSize = 14f
        typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL); letterSpacing = .01f
        setPadding(dp(14), dp(10), dp(14), dp(10)); stateListAnimator = null
        layoutParams = LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(4); bottomMargin = dp(4) }
        styleButton(this, primary)
        if (symbol != null) { setCompoundDrawablesRelative(icon(symbol, if (primary) backgroundColor else mint), null, null, null); compoundDrawablePadding = dp(8) }
        setOnClickListener { performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY); job() }
    }
    private fun row(vararg views: View) = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        views.forEachIndexed { i, v -> addView(v, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply { if (i < views.lastIndex) marginEnd = dp(8); topMargin = dp(4); bottomMargin = dp(4) }) }
    }
    private fun card(): LinearLayout = column().apply {
        background = rounded(panelColor, 28).apply { setStroke(dp(1), Color.rgb(40, 50, 51)) }; setPadding(dp(18), dp(16), dp(18), dp(18))
        body.addView(this, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(14) })
    }
    private fun heading(parent: LinearLayout, text: String) { parent.addView(label(text, 26f).apply { typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL); letterSpacing = -.035f }) }
    private fun eyebrow(parent: LinearLayout, text: String) { parent.addView(label(text, 10f, mint).apply { letterSpacing = .16f; typeface = Typeface.create("monospace", Typeface.NORMAL) }) }
    private fun artwork(tone: Int = mint, second: Int = Color.rgb(101,226,224), orb: Boolean = false) = LightArtwork(resources.displayMetrics.density, orb).apply { this.tone = tone; this.second = second }
    private fun toast(text: String) { if (alive) Toast.makeText(this, text, Toast.LENGTH_LONG).show() }
    private fun error(e: Throwable) { toast(e.message ?: tr(R.string.ui_136)) }
    override fun onCreate(saved: Bundle?) {
        super.onCreate(saved)
        client = app.client
        selected = saved?.getString("selected") ?: "all"
        pairStep = saved?.getInt("pairStep") ?: 0
        pendingAddress = saved?.getString("pendingAddress").orEmpty(); pendingName = saved?.getString("pendingName").orEmpty()
        colorMode = saved?.getBoolean("colorMode") ?: false
        val root = column().apply { setBackgroundColor(backgroundColor) }
        root.setOnApplyWindowInsetsListener { v, insets ->
            if (Build.VERSION.SDK_INT >= 30) {
                val i = insets.getInsets(WindowInsets.Type.systemBars() or WindowInsets.Type.displayCutout())
                v.setPadding(i.left, i.top, i.right, i.bottom)
            } else v.setPadding(insets.systemWindowInsetLeft, insets.systemWindowInsetTop, insets.systemWindowInsetRight, insets.systemWindowInsetBottom)
            insets
        }
        val header = column().apply { setPadding(dp(22), dp(8), dp(22), dp(8)) }
        connectButton = button(tr(R.string.ui_137), "bluetooth") { showConnection() }
        header.addView(row(label(tr(R.string.ui_121), 31f).apply {
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL); letterSpacing = -.06f
            text = SpannableString(tr(R.string.ui_121)).apply { setSpan(ForegroundColorSpan(mint),0,1,Spanned.SPAN_EXCLUSIVE_EXCLUSIVE) }
        }, connectButton))
        statusView = label(client.status, 13f, muted).apply { accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE }
        header.addView(statusView); root.addView(header)
        body = column().apply { setPadding(dp(16), dp(6), dp(16), dp(12)) }
        scroll = ScrollView(this).apply { isFillViewport = true; isVerticalScrollBarEnabled = false; addView(body) }
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        nav = row(button(tr(R.string.ui_138)) { show("lights") }, button(tr(R.string.ui_139)) { show("scenes") }, button(tr(R.string.ui_140)) { show("settings") })
        nav.setPadding(dp(6), dp(2), dp(6), dp(2)); nav.background = rounded(Color.rgb(21, 29, 30), 26).apply { setStroke(dp(1), Color.rgb(43, 57, 56)) }
        root.addView(FrameLayout(this).apply {
            setPadding(dp(12), dp(6), dp(12), dp(8)); addView(nav, FrameLayout.LayoutParams(-1, -2))
        }); setContentView(root)
        client.onStatus = { if (alive) {
            statusView.text = when { demo != null -> tr(R.string.ui_141); client.ready -> tr(R.string.ui_142, client.savedName); client.scanning -> tr(R.string.ui_052); client.connecting -> tr(R.string.ui_143); else -> tr(R.string.ui_047) }
            if (!connected && !client.connecting) { overviewToken++; reading = false }
            updateEnabled(); updatePairing()
        } }
        client.onReady = { if (alive) { lights.clear(); groups.clear(); scenes.clear(); network = JSONObject(); loadedSelection = ""; show("lights"); refresh() } }
        client.onChanged = { if (alive && active) scheduleRefresh() }
        client.onStatus?.invoke(client.status)
        if (saved?.getBoolean("demo") == true) startDemo()
        else if (client.ready) { show(saved?.getString("tab") ?: "lights"); refresh() }
        else showConnection(if (client.connecting) 2 else pairStep.coerceAtMost(1))
        if (intent.getBooleanExtra("arrival", false)) arrivalSettings()
        if (intent.getBooleanExtra("tile", false) || intent.action == android.service.quicksettings.TileService.ACTION_QS_TILE_PREFERENCES) tileSettings()
        if (!Language.chosen(this)) chooseLanguage()
    }
    override fun onStart() { super.onStart(); active = true; app.uiVisible = true
        app.calibrating = arrivalDialog?.isShowing == true
        if (app.arrivalPrefs.getBoolean("enabled", false) && !app.arrivalRunning && ArrivalService.permitted(this)) {
            try { ArrivalService.start(this) } catch (e: RuntimeException) { app.arrivalStatus = tr(R.string.ui_144, e.message) }
        }
         if (::client.isInitialized) {
        if (connected) scheduleRefresh()
        else if (!client.connecting && !client.scanning) statusView.text = tr(R.string.ui_047)
        updatePairing()
    } }
    override fun onStop() { active = false; app.uiVisible = false; app.choosingLamp = false; app.calibrating = false; app.arrival.resetSignal(); client.stopScan(); updatePairing(); super.onStop() }
    override fun onSaveInstanceState(out: Bundle) { out.putString("selected", selected); out.putString("tab", tab); out.putInt("pairStep", pairStep); out.putString("pendingAddress", pendingAddress); out.putString("pendingName", pendingName); out.putBoolean("colorMode", colorMode); out.putBoolean("demo", demo != null); super.onSaveInstanceState(out) }
    override fun onBackPressed() {
        when { tab == "connect" && client.autoConnecting -> super.onBackPressed(); tab == "connect" && client.connecting -> { ArrivalService.stop(this); client.disconnect(); showConnection(1) }; tab == "connect" && pairStep > 0 -> showConnection(pairStep-1); tab == "connect" && connected -> show("lights"); tab != "lights" && tab != "connect" -> show("lights"); else -> super.onBackPressed() }
    }
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent); setIntent(intent)
        if (intent.getBooleanExtra("arrival", false)) arrivalSettings()
        if (intent.getBooleanExtra("tile", false) || intent.action == android.service.quicksettings.TileService.ACTION_QS_TILE_PREFERENCES) tileSettings()
    }
    override fun onDestroy() {
        alive = false; handler.removeCallbacksAndMessages(null); client.onReady = null; client.onChanged = null; client.onStatus = null
        arrivalDialog?.dismiss()
        if (!isChangingConfigurations && !app.companionPresent && !app.arrivalPrefs.getBoolean("enabled", false) && !app.tileBusy && !app.alarmBusy && !app.tileListening) client.disconnect()
        super.onDestroy()
    }
    private fun withBluetooth(scan: Boolean = false, action: () -> Unit) {
        if (!client.available) { toast(tr(R.string.ui_145)); return }
        val needed = if (Build.VERSION.SDK_INT >= 31) arrayOf(Manifest.permission.BLUETOOTH_SCAN, Manifest.permission.BLUETOOTH_CONNECT)
            else if (scan) arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION) else emptyArray()
        val missing = needed.filter { checkSelfPermission(it) != PackageManager.PERMISSION_GRANTED }
        if (missing.isNotEmpty()) { pendingPermission = { withBluetooth(scan, action) }; requestPermissions(missing.toTypedArray(), 7); return }
        if (!client.bluetoothEnabled) { pendingPermission = { withBluetooth(scan, action) }; startActivityForResult(Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE), 8); return }
        if (scan && Build.VERSION.SDK_INT < 31) {
            val manager = getSystemService(LocationManager::class.java)
            val enabled = if (Build.VERSION.SDK_INT >= 28) manager.isLocationEnabled else manager.isProviderEnabled(LocationManager.GPS_PROVIDER) || manager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
            if (!enabled) { toast(tr(R.string.ui_146)); startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)); return }
        }
        try { action() } catch (_: SecurityException) { toast(tr(R.string.ui_147)) }
    }
    override fun onRequestPermissionsResult(code: Int, permissions: Array<out String>, grants: IntArray) {
        super.onRequestPermissionsResult(code, permissions, grants)
        if (code == 7) { val next = pendingPermission; pendingPermission = null; if (grants.isNotEmpty() && grants.all { it == PackageManager.PERMISSION_GRANTED }) next?.invoke() else toast(tr(R.string.ui_148)) }
    }
    override fun onActivityResult(request: Int, result: Int, data: Intent?) {
        super.onActivityResult(request, result, data)
        if (request == 8) { val next = pendingPermission; pendingPermission = null; if (result == RESULT_OK) next?.invoke() }
        if (request == 9) {
            val settings = getSharedPreferences("companion", MODE_PRIVATE)
            val address = settings.getString("pending", "").orEmpty()
            settings.edit().remove("pending").apply()
            if (result == RESULT_OK && address.isNotBlank() && Build.VERSION.SDK_INT >= 31) {
                try { CompanionLink.enable(this, address); toast(tr(R.string.ui_149)) }
                catch (e: Exception) { error(e) }
            }
        }
    }
    private fun showConnection(step: Int = 0) {
        app.choosingLamp = step == 1
        pairStep = step; tab = "connect"; resetView(); nav.visibility = View.GONE
        if (step != 1) client.stopScan()
        val hero = card()
        hero.background = artwork()
        val insignia = label(tr(R.string.ui_150), 10f, mint).apply {
            typeface = Typeface.MONOSPACE; letterSpacing = .12f; gravity = Gravity.CENTER_VERTICAL
            setCompoundDrawablesRelative(null, null, icon("brand", mint, 44), null); compoundDrawablePadding = dp(10)
        }; hero.addView(insignia)
        heading(hero, when (step) { 1 -> tr(R.string.ui_151); 2 -> tr(R.string.ui_152); else -> tr(R.string.ui_153) })
        hero.addView(label(when (step) { 1 -> tr(R.string.ui_154); 2 -> tr(R.string.ui_155); else -> tr(R.string.ui_156) }, 16f, muted))
        val steps = row(*listOf(tr(R.string.ui_157), tr(R.string.ui_158), tr(R.string.ui_528)).mapIndexed { i, title -> label(title, 12f, if (i == step) ink else muted).apply {
            gravity = Gravity.CENTER; setPadding(dp(4), dp(12), dp(4), dp(12)); isSelected = i == step
            background = rounded(if (i == step) Color.rgb(48, 64, 41) else Color.TRANSPARENT, 12).apply { if (i == step) setStroke(dp(1), Color.rgb(112, 145, 71)) }
        } }.toTypedArray()); hero.addView(steps)
        if (connected) hero.addView(button(tr(R.string.ui_159), "chevron") { show("lights") })
        val c = card()
        when (step) {
            0 -> {
                if (client.savedAddress.isNotBlank()) {
                    eyebrow(c, tr(R.string.ui_160))
                    c.addView(button(tr(R.string.ui_161, client.savedName), "bluetooth", true) { connectTo(client.savedAddress, client.savedName) })
                    c.addView(label(tr(R.string.ui_162), 13f, muted))
                }
                heading(c, tr(R.string.ui_163))
                c.addView(label(tr(R.string.ui_164), 15f, muted))
                c.addView(button(tr(R.string.ui_165), "bluetooth", true) { showConnection(1); scanLamps() })
            }
            1 -> {
                heading(c, tr(R.string.ui_166))
                pairProgress = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply { isIndeterminate = true }; c.addView(pairProgress, LinearLayout.LayoutParams(-1, dp(4)))
                pairMessage = label(tr(R.string.ui_167), 14f, muted); c.addView(pairMessage)
                deviceList = column(); c.addView(deviceList); renderDevices()
                scanButton = button(tr(R.string.ui_168), "bluetooth", true) { scanLamps() }; c.addView(scanButton)
                c.addView(button(tr(R.string.ui_169)) { showConnection(0) })
            }
            else -> {
                heading(c, pendingName.ifBlank { tr(R.string.ui_170) })
                pairProgress = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply { isIndeterminate = true }; c.addView(pairProgress, LinearLayout.LayoutParams(-1, dp(4)))
                pairMessage = label(client.status, 15f); c.addView(pairMessage)
                c.addView(label(tr(R.string.ui_171), 14f, muted))
                pairRetry = button(tr(R.string.ui_172), "bluetooth", true) { if (pendingAddress.isNotBlank()) connectTo(pendingAddress, pendingName) else showConnection(1) }; c.addView(pairRetry)
                c.addView(button(tr(R.string.ui_173)) { client.disconnect(); showConnection(1) })
            }
        }
        val help = card()
        if (step > 0) help.addView(button(tr(R.string.ui_174)) { pairingHelp() })
        if (client.savedAddress.isNotBlank()) help.addView(button(tr(R.string.ui_175), "bluetooth") { companionSettings() })
        help.addView(button(tr(R.string.ui_024), "bluetooth") { arrivalSettings() })
        help.addView(button(tr(R.string.ui_176), "bulb") { startDemo() })
        help.addView(button(tr(R.string.language)) { chooseLanguage() })
        updatePairing()
    }
    private fun connectTo(address: String, name: String) {
        withBluetooth {
            if (address != client.savedAddress) { ArrivalService.stop(this); CompanionLink.disable(this, forget = true) }
            demo = null; pendingAddress = address; pendingName = name
            if (client.ready && client.connectionAddress == address) { show("lights"); refresh() }
            else { showConnection(2); client.connect(address); updatePairing() }
        }
    }
    private fun scanLamps() {
        withBluetooth(scan = true) {
            app.choosingLamp = true; demo = null; client.disconnect(); scanStarted = true; devices.clear(); renderDevices()
            client.scan { device, name, rssi ->
                devices[device.address] = tr(R.string.ui_247, name, if (rssi >= -65) tr(R.string.ui_177) else if (rssi >= -82) tr(R.string.ui_178) else tr(R.string.ui_179))
                renderDevices(); updatePairing()

            }
        }
    }
    private fun renderDevices() {
        deviceList?.let { list -> list.removeAllViews(); devices.forEach { (address, title) ->
            list.addView(button(title, "bulb") { connectTo(address, title.substringBefore('\n')) }.apply { gravity = Gravity.START or Gravity.CENTER_VERTICAL })
        } }
    }
    private fun updatePairing() {
        if (tab != "connect") return
        pairProgress?.visibility = if (client.scanning || client.connecting) View.VISIBLE else View.GONE
        scanButton?.isEnabled = !client.scanning
        scanButton?.text = if (client.scanning) tr(R.string.ui_180) else if (scanStarted) tr(R.string.ui_518) else tr(R.string.ui_168)
        pairRetry?.visibility = if (client.connecting || client.ready) View.GONE else View.VISIBLE
        pairMessage?.text = if (pairStep == 2) client.status else when {
            client.scanning -> if (devices.isEmpty()) tr(R.string.ui_181) else tr(R.string.ui_182)
            !scanStarted -> tr(R.string.ui_183)
            client.status.startsWith(tr(R.string.ui_184)) -> client.status
            devices.isEmpty() -> tr(R.string.ui_185)
            else -> tr(R.string.ui_523, devices.size)
        }
        pairMessage?.accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
    }
    internal fun pairingUri(value: String): Uri {
        val raw = value.trim()
        val uri = Uri.parse(if (raw.contains("://")) raw else "http://$raw")
        val host = uri.host.orEmpty()
        require(uri.scheme in listOf("http", "https") && host.isNotBlank() && uri.userInfo == null &&
            Regex("[a-zA-Z0-9.-]+").matches(host) && (uri.port == -1 || uri.port in 1..65535)) { tr(R.string.ui_186) }
        if (host.all { it.isDigit() || it == '.' }) require(host.split('.').size == 4 && host.split('.').all { it.toIntOrNull()?.let { n -> n in 0..255 } == true }) { tr(R.string.ui_187) }
        return uri.buildUpon().path("/").clearQuery().fragment("bluetooth").build()
    }
    private fun openPairingWeb() {
        val c = column()
        c.addView(label(tr(R.string.ui_188), 15f, muted))
        val address = edit(c, tr(R.string.ui_511), prefs.getString("webAddress", "").orEmpty()).apply { hint = tr(R.string.ui_189); inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_URI }
        lateinit var dialog: AlertDialog
        c.addView(button(tr(R.string.ui_190), "web", true) {
            try {
                val uri = pairingUri(address.text.toString()); startActivity(Intent(Intent.ACTION_VIEW, uri))
                prefs.edit().putString("webAddress", uri.buildUpon().fragment(null).build().toString()).apply(); dialog.dismiss()
            } catch (_: ActivityNotFoundException) { toast(tr(R.string.ui_191)) }
            catch (e: IllegalArgumentException) { address.error = e.message }
        })
        dialog = form(tr(R.string.ui_535), c)
    }
    private fun pairingHelp() {
        val c = column()
        c.addView(label(tr(R.string.ui_192), 15f, muted))
        c.addView(button(tr(R.string.ui_193), "settings") { startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName"))) })
        c.addView(button(tr(R.string.ui_194), "bluetooth") { startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS)) })
        form(tr(R.string.ui_195), c)
    }
    internal fun startDemo() {
        ArrivalService.stop(this); CompanionLink.disable(this); client.disconnect(); demo = DemoLamp(); lights.clear(); groups.clear(); scenes.clear(); loadedSelection = ""
        statusView.text = tr(R.string.ui_141); show("lights"); refresh()
    }
    private fun resetView() {
        body.removeAllViews(); scroll.scrollTo(0, 0); controls = null; wheel = null; lightCards = null; targets = null; stateLabel = null; sceneList = null; deviceList = null; sliders.clear()
        pairMessage = null; pairProgress = null; pairRetry = null; scanButton = null; whitePanel = null; colorPanel = null; whiteButton = null; colorButton = null; powerButton = null; colorPreview = null; favoriteList = null; lightSurface = null
        dragging = false
    }
    private fun show(which: String) {
        if (!connected && lights.isEmpty() && which != "settings") { showConnection(); return }
        tab = which; resetView(); nav.visibility = View.VISIBLE
        listOf("lights" to "bulb", "scenes" to "scenes", "settings" to "settings").forEachIndexed { index, item ->
            (nav.getChildAt(index) as Button).apply {
                styleButton(this, quiet = true); isSelected = which == item.first
                setTextColor(if (isSelected) mint else muted); textSize = 12f
                setPadding(dp(4), dp(10), dp(4), dp(10))
                background = RippleDrawable(ColorStateList.valueOf(0x447FBD94), rounded(if (isSelected) Color.rgb(47, 63, 38) else Color.TRANSPARENT, 22).apply { if (isSelected) setStroke(dp(1), Color.rgb(95, 116, 60)) }, null)
                setCompoundDrawables(null, icon(item.second, if (isSelected) mint else muted), null, null); compoundDrawablePadding = dp(4)
            }
        }
        when (which) { "lights" -> showLights(); "scenes" -> showScenes(); else -> showSettings() }
        updateEnabled()
    }
    private fun updateEnabled() {
        connectButton.text = if (connected) tr(R.string.ui_196) else tr(R.string.ui_137)
        fun enabled(view: View) { view.isEnabled = connected; if (view is ViewGroup) for (i in 0 until view.childCount) enabled(view.getChildAt(i)) }
        controls?.let { enabled(it); it.alpha = if (connected) 1f else .45f }
        if (!connected && tab != "connect") stateLabel?.text = tr(R.string.ui_197)
    }
    private fun call(op: String, args: JSONObject = JSONObject(), done: (JSONObject) -> Unit = {}) {
        if (!connected) { toast(tr(R.string.ui_198)); return }
        val preview = demo
        if (preview != null) { try { done(preview.handle(op, args)) } catch (e: Exception) { error(e) }; return }
        client.request(op, args) { result -> if (alive) result.onSuccess(done).onFailure(::error) }
    }
    private fun mutate(op: String, args: JSONObject, done: () -> Unit = {}) { call(op, args) { toast(if (demo != null) tr(R.string.ui_199) else if (op == "remove" || op == "startup") tr(R.string.ui_200) else tr(R.string.ui_201)); done(); refresh() } }
    private fun scheduleRefresh() {
        if (refreshQueued) return
        refreshQueued = true
        handler.postDelayed({ refreshQueued = false; if (active && connected) refresh() }, 1500)
    }
    private fun page(op: String, offset: Int = 0, collected: MutableList<JSONObject> = mutableListOf(), done: (List<JSONObject>) -> Unit) {
        val token = overviewToken
        val callback: (Result<JSONObject>) -> Unit = callback@{ result ->
            if (!alive || token != overviewToken) return@callback
            result.onFailure { reading = false; error(it) }.onSuccess { data ->
                try {
                    val items = data.getJSONArray("items"); require(items.length() <= 4 && collected.size+items.length() <= 17)
                    for (i in 0 until items.length()) collected.add(items.getJSONObject(i))
                    if (data.isNull("next")) done(collected)
                    else { val next = data.getInt("next"); require(next > offset && next <= 17); page(op, next, collected, done) }
                } catch (e: Exception) { reading = false; error(e) }
            }
        }
        if (demo != null) callback(runCatching { demo!!.handle(op, json("offset" to offset)) })
        else client.request(op, json("offset" to offset), callback)
    }
    private fun refresh() {
        if (!connected || reading) return
        reading = true; overviewToken++
        page("list_lights") { items ->
            val ids = items.map { it.getString("id") }.toSet(); lights.keys.retainAll(ids)
            items.forEach { summary -> val id = summary.getString("id"); val old = lights[id] ?: JSONObject(); summary.keys().forEach { old.put(it, summary.get(it)) }; lights[id] = old }
            page("list_groups") { gs ->
                groups.clear(); gs.forEach { groups[it.getString("id")] = it }
                page("list_scenes") { ss ->
                    scenes.clear(); ss.forEach { scenes[it.getString("id")] = it }; reading = false
                    updateTargets(); renderCards(); renderScenes(); readSelected()
                    if (tab == "scenes") readSceneDetails()
                    if (tab == "settings") readNetwork()
                    val other = lights.keys.toList().getOrNull((detailIndex++ % maxOf(1, lights.size)))
                    if (other != null && other != selected) readLight(other) { renderCards() }
                }
            }
        }
    }
    private fun readLight(id: String, done: (JSONObject) -> Unit) { call("get_light", json("id" to id)) { light -> lights[id] = light; done(light) } }
    private fun readSelected() {
        val selection = selected
        fun apply(light: JSONObject) {
            if (selection != selected) return
            if (!dragging) sliders["kelvin"]?.first?.let { slider ->
                val lower = if (selected in lights) light.optInt("minKelvin", 2000).coerceIn(2000, 6500) else 2000
                val upper = if (selected in lights) light.optInt("maxKelvin", 6500).coerceIn(lower, 6500) else 6500
                slider.max = 6500; slider.min = lower; slider.max = upper
            }
            if (!dragging && SystemClock.elapsedRealtime() > editingUntil) {
                val wanted = JSONObject((light.optJSONObject("wanted") ?: defaults()).toString())
                if (loadedSelection != selected || wanted.optInt("saturation") != currentValues.optInt("saturation")) colorMode = wanted.optInt("saturation") > 0
                currentValues = wanted; loadedSelection = selected; renderControls()
            }
            val on = light.optBoolean("on"); val actual = if (!light.optBoolean("reported")) tr(R.string.ui_202) else if (on) tr(R.string.ui_203, percent(light.optInt("level"))) else tr(R.string.ui_544)
            stateLabel?.text = if (selected == "all" || selected in groups) tr(R.string.ui_204, light.optString("name"))
                else if (!light.optBoolean("online")) tr(R.string.ui_205) else tr(R.string.ui_206, actual)
            renderCards()
        }
        when {
            selected in lights -> readLight(selected, ::apply)
            selected in groups -> call("get_group", json("id" to selected)) { g -> groups[g.getString("id")] = g; val id = g.optJSONArray("members")?.optString(0).orEmpty(); if (id.isNotEmpty()) readLight(id, ::apply) }
            else -> lights.keys.firstOrNull { it != "display" }?.let { readLight(it, ::apply) }
        }
    }
    private fun targetItems(): List<Pair<String, String>> = listOf("all" to tr(R.string.ui_207)) + groups.map { it.key to tr(R.string.ui_530, it.value.optString("name")) } + lights.map { it.key to it.value.optString("name") }
    private fun spinner(names: List<String>) = Spinner(this).apply {
        adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_dropdown_item, names); minimumHeight = dp(52)
        backgroundTintList = ColorStateList.valueOf(mint)
    }
    private fun updateTargets() {
        val items = targetItems(); if (items.none { it.first == selected }) selected = "all"
        targets?.let { s ->
            selecting = true
            if (displayedTargets != items) { displayedTargets = items; s.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, items.map { it.second }) }
            s.setSelection(items.indexOfFirst { it.first == selected }); selecting = false
        }
    }
    private fun select(id: String) { selected = id; editingUntil = 0; updateTargets(); renderFavorites(); readSelected() }
    private fun percent(level: Int) = (level*100f/254).roundToInt().coerceIn(1, 100)
    private fun showLights() {
        val c = card(); controls = c
        lightSurface = artwork(); c.background = lightSurface
        eyebrow(c, tr(R.string.ui_208))
        displayedTargets = emptyList(); targets = spinner(targetItems().map { it.second }); c.addView(targets); updateTargets()
        targets!!.contentDescription = tr(R.string.ui_209)
        targets!!.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onNothingSelected(parent: AdapterView<*>?) {}
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val target = displayedTargets.getOrNull(position)?.first ?: return
                if (!selecting && target != selected) select(target)
            }
        }
        val powerRow = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL; setPadding(0, dp(10), 0, dp(4)) }
        colorPreview = View(this).apply { background = artwork(orb = true); contentDescription = tr(R.string.ui_210); importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO }
        powerRow.addView(colorPreview, LinearLayout.LayoutParams(dp(72), dp(72)).apply { marginEnd = dp(12) })
        powerButton = button(tr(R.string.ui_211), "power", true) { patch(json("on" to !currentValues.optBoolean("on"))) }
        powerRow.addView(powerButton, LinearLayout.LayoutParams(0, -2, 1f)); c.addView(powerRow)
        stateLabel = label(tr(R.string.ui_212), 13f, muted); c.addView(stateLabel)
        addSlider(c, "level", tr(R.string.ui_519), 1, 100) { "$it %" }
        whiteButton = button(tr(R.string.ui_213), "sun") { colorMode = false; patch(json("saturation" to 0)) }
        colorButton = button(tr(R.string.ui_214), "scenes") { colorMode = true; patch(json("saturation" to (currentValues.optInt("saturation").takeIf { it > 0 } ?: 100))) }
        c.addView(row(whiteButton!!, colorButton!!))
        whitePanel = column(); c.addView(whitePanel)
        addSlider(whitePanel!!, "kelvin", tr(R.string.ui_215), 2000, 6500) { tr(R.string.ui_231, it) }
        whitePanel!!.addView(row(button(tr(R.string.ui_216)) { patch(json("kelvin" to 2700, "saturation" to 0)); colorMode = false; renderControls() }, button(tr(R.string.ui_217)) { patch(json("kelvin" to 4000, "saturation" to 0)); colorMode = false; renderControls() }, button(tr(R.string.ui_218)) { patch(json("kelvin" to 6500, "saturation" to 0)); colorMode = false; renderControls() }))
        colorPanel = column(); c.addView(colorPanel)
        wheel = ColorWheel(this).apply {
            onColor = { h, s, done -> dragging = !done; patch(json("hue" to h, "saturation" to s)) }
        }; colorPanel!!.addView(wheel)
        addSlider(colorPanel!!, "saturation", tr(R.string.ui_531), 0, 100) { "$it %" }
        colorPanel!!.addView(button(tr(R.string.ui_219)) { patch(json("saturation" to 100)) })
        val exact = column().apply { visibility = View.GONE }
        colorPanel!!.addView(row(button(tr(R.string.ui_220)) { exact.visibility = if (exact.visibility == View.VISIBLE) View.GONE else View.VISIBLE }, button(tr(R.string.ui_221)) { whiteMixEditor() }))
        addSlider(exact, "hue", tr(R.string.ui_222), 0, 359) { "$it°" }; colorPanel!!.addView(exact)
        favoriteList = column(); c.addView(favoriteList); renderFavorites()
        c.addView(button(tr(R.string.ui_223), "settings") { if (selected in lights) lightSettings(selected) else toast(tr(R.string.ui_224)) })
        c.addView(button(tr(R.string.ui_225), "settings") { timerSettings() })
        val cards = card(); eyebrow(cards, tr(R.string.ui_226)); heading(cards, tr(R.string.ui_227)); lightCards = column(); cards.addView(lightCards)
        cards.addView(row(button(tr(R.string.ui_228)) { refresh() }, button(tr(R.string.ui_229)) { groupList() }))
        renderControls(); renderCards(); if (connected) readSelected()
    }
    private fun addSlider(parent: LinearLayout, key: String, title: String, min: Int, max: Int, format: (Int) -> String) {
        val caption = label(title, if (key == "level") 38f else 16f).apply { typeface = Typeface.create("sans-serif-light", Typeface.NORMAL) }
        if (key == "level") parent.addView(row(label(title.uppercase(), 11f, muted).apply { typeface = Typeface.MONOSPACE; letterSpacing = .16f }, caption.apply { gravity = Gravity.END; letterSpacing = -.06f }))
        else parent.addView(caption)
        val captionText: (Int) -> String = { if (key == "level") format(it) else "$title   ${format(it)}" }
        val seek = LightSlider(this, key).apply { this.min = min; this.max = max; contentDescription = title; keyProgressIncrement = if (key == "kelvin") 50 else 1 }
        parent.addView(seek); sliders[key] = seek to caption
        seek.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onStartTrackingTouch(s: SeekBar) { dragging = true }
            override fun onStopTrackingTouch(s: SeekBar) { dragging = false; editingUntil = SystemClock.elapsedRealtime()+1500; scheduleRefresh() }
            override fun onProgressChanged(s: SeekBar, value: Int, user: Boolean) {
                caption.text = captionText(value)
                if (user) patch(json(key to if (key == "level") (value*254f/100).roundToInt().coerceIn(1, 254) else value))
            }
        })
        caption.tag = captionText
    }
    private fun renderControls() {
        sliders.forEach { (key, pair) ->
            val value = if (key == "level") percent(currentValues.optInt(key, 127)) else currentValues.optInt(key)
            pair.first.progress = value
            @Suppress("UNCHECKED_CAST") val caption = pair.second.tag as (Int) -> String
            pair.second.text = caption(pair.first.progress)
        }
        wheel?.apply { hue = currentValues.optInt("hue").toFloat(); saturation = currentValues.optInt("saturation").toFloat(); kelvin = currentValues.optInt("kelvin", 2700); invalidate() }
        val pure = Color.HSVToColor(floatArrayOf(currentValues.optInt("hue").toFloat(), 1f, 1f))
        (sliders["saturation"]?.first as? LightSlider)?.tint = pure
        (sliders["level"]?.first as? LightSlider)?.tint = if (currentValues.optInt("saturation") == 0) Color.rgb(246, 201, 132) else pure
        val preview = previewColor(currentValues)
        (colorPreview?.background as? LightArtwork)?.tone = preview
        lightSurface?.tone = preview
        lightSurface?.second = LightArtwork.mix(preview, Color.rgb(101, 226, 224), .4f)
        powerButton?.apply {
            val on = currentValues.optBoolean("on"); text = if (on) tr(R.string.ui_543) else tr(R.string.ui_211); styleButton(this, on)
            setCompoundDrawablesRelative(icon("power", if (on) backgroundColor else mint), null, null, null)
        }
        whiteButton?.let { styleButton(it, !colorMode); it.setCompoundDrawablesRelative(icon("sun", if (!colorMode) backgroundColor else mint), null, null, null) }
        colorButton?.let { styleButton(it, colorMode); it.setCompoundDrawablesRelative(icon("scenes", if (colorMode) backgroundColor else mint), null, null, null) }
        whitePanel?.visibility = if (!colorMode) View.VISIBLE else View.GONE
        colorPanel?.visibility = if (colorMode) View.VISIBLE else View.GONE
    }
    private fun whiteMixEditor() {
        val c = column()
        c.addView(label(tr(R.string.ui_230), 15f, muted))
        val caption = label(tr(R.string.ui_231, currentValues.optInt("kelvin", 2700)), 22f); c.addView(caption)
        val slider = LightSlider(this, "kelvin").apply {
            max = 6500; min = sliders["kelvin"]?.first?.min ?: 2000; max = sliders["kelvin"]?.first?.max ?: 6500
            progress = currentValues.optInt("kelvin", 2700); contentDescription = tr(R.string.ui_232); keyProgressIncrement = 50
        }
        slider.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onStartTrackingTouch(s: SeekBar) { dragging = true }
            override fun onStopTrackingTouch(s: SeekBar) { dragging = false; scheduleRefresh() }
            override fun onProgressChanged(s: SeekBar, value: Int, user: Boolean) { caption.text = tr(R.string.ui_231, value); if (user) patch(json("kelvin" to value)) }
        })
        c.addView(slider); form(tr(R.string.ui_221), c).setOnDismissListener { dragging = false }
    }
    private fun previewColor(values: JSONObject): Int {
        val color = Color.HSVToColor(floatArrayOf(values.optInt("hue").toFloat(), 1f, 1f))
        val white = ColorWheel.white(values.optInt("kelvin", 2700)); val s = values.optInt("saturation") / 100f
        fun mix(a: Int, b: Int) = (a*s + b*(1-s)).roundToInt().coerceIn(0,255)
        return Color.rgb(mix(Color.red(color),Color.red(white)),mix(Color.green(color),Color.green(white)),mix(Color.blue(color),Color.blue(white)))
    }
    private fun favoriteKey() = "favorites:${if (demo != null) "demo" else client.savedAddress}:$selected"
    private fun favorites(): JSONArray = runCatching { JSONArray(prefs.getString(favoriteKey(), "[]")) }.getOrDefault(JSONArray())
    private fun renderFavorites() {
        val list = favoriteList ?: return; list.removeAllViews(); list.addView(label(tr(R.string.ui_233), 14f, muted))
        val strip = LinearLayout(this)
        fun swatch(title: String, values: JSONObject, remove: (() -> Unit)? = null) {
            val c = column().apply { gravity = Gravity.CENTER_HORIZONTAL }
            val color = previewColor(values)
            val b = button("", primary = false) { colorMode = values.optInt("saturation") > 0; patch(JSONObject(values.toString())) }.apply {
                contentDescription = "$title · ${if (values.optInt("saturation") == 0) "${values.optInt("kelvin")} kelvin" else tr(R.string.ui_234, values.optInt("hue"))}"
                background = RippleDrawable(ColorStateList.valueOf(0x66FFFFFF), artwork(color, orb = true), rounded(Color.WHITE,24))
                if (remove != null) setOnLongClickListener { confirm(tr(R.string.ui_235, title), remove); true }
            }
            c.addView(b, LinearLayout.LayoutParams(dp(48), dp(48)))
            c.addView(label(title, 11f, muted).apply { gravity = Gravity.CENTER; maxLines = 1 })
            strip.addView(c, LinearLayout.LayoutParams(dp(66), -2))
        }
        listOf(tr(R.string.ui_236) to json("saturation" to 0, "kelvin" to 4000), tr(R.string.ui_237) to json("saturation" to 0, "kelvin" to 2200), tr(R.string.ui_132) to json("hue" to 215, "saturation" to 100), tr(R.string.ui_238) to json("hue" to 320, "saturation" to 100)).forEach { swatch(it.first, it.second) }
        val saved = favorites()
        for (i in 0 until saved.length()) {
            val item = saved.optJSONObject(i) ?: continue; val values = item.optJSONObject("values") ?: continue
            swatch(item.optString("name", tr(R.string.ui_521)), values) { val current = favorites(); current.remove(i); prefs.edit().putString(favoriteKey(), current.toString()).apply(); renderFavorites() }
        }
        list.addView(HorizontalScrollView(this).apply { isHorizontalScrollBarEnabled = false; addView(strip) })
        list.addView(button(tr(R.string.ui_239), "heart") {
            val key = favoriteKey(); val savedColors = favorites(); val values = JSONObject(currentValues.toString()).apply { remove("on") }
            if (savedColors.length() >= 6) { toast(tr(R.string.ui_240)); return@button }
            val c = column(); val title = edit(c, tr(R.string.ui_241), tr(R.string.ui_522))
            c.addView(label(tr(R.string.ui_242), 14f, muted))
            lateinit var dialog: AlertDialog
            dialog = form(tr(R.string.ui_243), c) { savedColors.put(json("name" to name(title), "values" to values)); prefs.edit().putString(key, savedColors.toString()).apply(); renderFavorites(); dialog.dismiss() }
        })
    }
    private fun patch(value: JSONObject) {
        if (!connected) return
        val target = selected // Freeze the target at the gesture; later selection never retargets queued writes.
        value.keys().forEach { currentValues.put(it, value.get(it)) }; renderControls(); editingUntil = SystemClock.elapsedRealtime()+1500
        if (demo != null) { call("control", json("target" to target, "patch" to value)) { readSelected() }; return }
        client.control(target, value) { result -> if (alive) { result.onFailure(::error); scheduleRefresh() } }
    }
    private fun renderCards() {
        val parent = lightCards ?: return; parent.removeAllViews()
        if (lights.isEmpty()) parent.addView(label(tr(R.string.ui_244), 14f, muted))
        lights.forEach { (id, l) ->
            val status = if (!l.optBoolean("online")) tr(R.string.ui_245) else if (!l.has("wanted")) tr(R.string.ui_246) else if (l.optBoolean("on")) tr(R.string.ui_203, percent(l.optInt("level"))) else tr(R.string.ui_544)
            val line = button(tr(R.string.ui_247, l.optString("name"), status), "bulb") { select(id) }.apply {
                gravity = Gravity.START or Gravity.CENTER_VERTICAL; isSelected = selected == id
                val color = if (l.optBoolean("on") && l.has("wanted")) previewColor(l.getJSONObject("wanted")) else muted
                setCompoundDrawablesRelative(icon("bulb", color, 28), null, icon("chevron", muted, 16), null)
                if (isSelected) background = RippleDrawable(ColorStateList.valueOf(0x447FBD94), rounded(Color.rgb(36, 50, 38), 18).apply { setStroke(dp(1), Color.rgb(115, 145, 73)) }, null)
            }
            parent.addView(line)
        }
    }
    private fun showScenes() {
        val c = card(); controls = c; eyebrow(c, tr(R.string.ui_248)); heading(c, tr(R.string.ui_249))
        c.addView(label(tr(R.string.ui_250), 15f, muted))
        c.addView(button(tr(R.string.ui_251), "plus", true) { sceneEditor(null) })
        c.addView(button(tr(R.string.ui_252), "stop") { call("scene/stop") { toast(tr(R.string.ui_254)); scheduleRefresh() } })
        sceneList = column(); c.addView(sceneList); renderScenes(); readSceneDetails()
    }
    private fun readSceneDetails() {
        val ids = scenes.keys.toList(); val token = overviewToken
        fun next(index: Int) {
            if (tab != "scenes" || token != overviewToken || index >= ids.size) return
            call("get_scene", json("id" to ids[index])) { scene ->
                if (token == overviewToken && ids[index] in scenes) { scenes[ids[index]] = scene; renderScenes(); next(index+1) }
            }
        }
        next(0)
    }
    private fun renderScenes() {
        val list = sceneList ?: return; list.removeAllViews()
        scenes.forEach { (id, s) ->
            val sceneCard = column().apply { setPadding(dp(16), dp(18), dp(16), dp(14)) }
            val palette = s.optJSONArray("hues")
            val firstColor = if (palette != null && palette.length() > 0) Color.HSVToColor(floatArrayOf(palette.optInt(0).toFloat(), 1f, 1f)) else mint
            val lastColor = if (palette != null && palette.length() > 1) Color.HSVToColor(floatArrayOf(palette.optInt(palette.length()-1).toFloat(), 1f, 1f)) else Color.rgb(101,226,224)
            sceneCard.background = artwork(firstColor, lastColor)
            val dots = LinearLayout(this)
            if (palette != null) for (i in 0 until palette.length()) dots.addView(View(this).apply { background = artwork(Color.HSVToColor(floatArrayOf(palette.optInt(i).toFloat(), 1f, 1f)), orb = true) },
                LinearLayout.LayoutParams(if (palette.length() >= 6) 0 else dp(42), dp(42), if (palette.length() >= 6) 1f else 0f).apply { marginEnd = dp(2) })
            else dots.addView(label("✦", 26f, mint))
            sceneCard.addView(dots); sceneCard.addView(label(s.optString("name"), 21f).apply { typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL) })
            sceneCard.addView(label(if (s.has("mode")) modes.getOrElse(s.optInt("mode")) { tr(R.string.ui_255) } else tr(R.string.ui_256), 13f, muted))
            sceneCard.addView(row(button(tr(R.string.ui_257), "play", true) { call("scene/run", json("id" to id)) { toast(if (demo != null) tr(R.string.ui_259) else tr(R.string.ui_260)) } }, button(tr(R.string.ui_261), "settings") { call("get_scene", json("id" to id)) { sceneEditor(it) } }))
            list.addView(sceneCard, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(16) })
        }
        if (scenes.isEmpty()) list.addView(label(tr(R.string.ui_262), 15f, muted))
    }
    private fun edit(parent: LinearLayout, title: String, value: String, numeric: Boolean = false): EditText {
        parent.addView(label(title, 14f, muted))
        return EditText(this).apply {
            setText(value); setTextColor(ink); setSingleLine(true); contentDescription = title
            background = rounded(Color.rgb(24, 33, 35), 14).apply { setStroke(dp(1), Color.rgb(65, 83, 74)) }; setPadding(dp(14), dp(10), dp(14), dp(10)); setHintTextColor(muted)
            inputType = if (numeric) InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL else InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
            parent.addView(this, LinearLayout.LayoutParams(-1, dp(52)))
        }
    }
    private fun form(title: String, content: LinearLayout, save: (() -> Unit)? = null): AlertDialog {
        content.setPadding(dp(20), dp(10), dp(20), dp(16))
        val dialog = AlertDialog.Builder(this).setTitle(title).setView(ScrollView(this).apply { addView(content) }).setNegativeButton(tr(R.string.ui_263), null)
            .apply { if (save != null) setPositiveButton(tr(R.string.ui_264), null) }.create()
        dialog.setOnShowListener { if (save != null) dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener { try { save() } catch (e: Exception) { error(e) } } }
        dialog.show(); dialog.window?.setBackgroundDrawable(rounded(panelColor)); return dialog
    }
    private fun checkedLights(parent: LinearLayout, selectedIds: Set<String>): List<Pair<String, CheckBox>> {
        return lights.map { (id, l) -> id to CheckBox(this).apply { text = l.optString("name"); minHeight = dp(48); isChecked = id in selectedIds; parent.addView(this) } }
    }
    private fun name(field: EditText): String = field.text.toString().trim().also { require(it.isNotEmpty() && it.toByteArray().size <= 32 && it.none { c -> c.code < 32 }) { tr(R.string.ui_265) } }
    private fun groupList() {
        val c = column(); lateinit var dialog: AlertDialog
        c.addView(button(tr(R.string.ui_266)) { groupEditor(null) })
        groups.forEach { (id, g) -> c.addView(button(g.optString("name")) { call("get_group", json("id" to id)) { groupEditor(it) }; dialog.dismiss() }) }
        dialog = form(tr(R.string.ui_267), c)
    }
    private fun groupEditor(group: JSONObject?) {
        val c = column(); val title = edit(c, tr(R.string.ui_268), group?.optString("name") ?: "")
        val members = group?.optJSONArray("members")?.let { a -> (0 until a.length()).map { a.getString(it) }.toSet() } ?: emptySet()
        val checks = checkedLights(c, members); lateinit var dialog: AlertDialog
        if (group != null) c.addView(button(tr(R.string.ui_269)) { confirm(tr(R.string.ui_270, group.optString("name"))) { mutate("group", json("id" to group.getString("id"), "delete" to true)) { dialog.dismiss() } } })
        dialog = form(tr(R.string.ui_529), c) {
            val ids = checks.filter { it.second.isChecked }.map { it.first }; require(ids.isNotEmpty()) { tr(R.string.ui_102) }
            val args = json("name" to name(title), "members" to JSONArray(ids)); group?.let { args.put("id", it.getString("id")) }
            mutate("group", args) { dialog.dismiss() }
        }
    }
    private fun sceneEditor(scene: JSONObject?) {
        val c = column(); val title = edit(c, tr(R.string.ui_271), scene?.optString("name") ?: tr(R.string.ui_251))
        c.addView(label(tr(R.string.ui_272), 14f, muted)); val mode = spinner(modes); mode.setSelection(scene?.optInt("mode") ?: 12); c.addView(mode)
        val brightness = edit(c, tr(R.string.ui_520), percent(scene?.optInt("level") ?: 127).toString(), true)
        val hold = edit(c, tr(R.string.ui_273), ((scene?.optInt("hold") ?: 0)/10.0).toString(), true)
        val fade = edit(c, tr(R.string.ui_274), ((scene?.optInt("fade") ?: 30)/10.0).toString(), true)
        val hues = edit(c, tr(R.string.ui_275), scene?.optJSONArray("hues")?.let { a -> (0 until a.length()).joinToString(", ") { a.getInt(it).toString() } } ?: "240, 320")
        c.addView(button(tr(R.string.ui_276)) { paletteEditor(hues) })
        c.addView(label(tr(R.string.ui_277), 13f, muted))
        val useIr = CheckBox(this).apply { text = tr(R.string.ui_278); isChecked = scene?.optBoolean("useIr") ?: false; minHeight = dp(48) }; c.addView(useIr)
        val stagger = CheckBox(this).apply { text = tr(R.string.ui_279); isChecked = scene?.optBoolean("stagger") ?: false; minHeight = dp(48) }; c.addView(stagger)
        val memberBox = column(); c.addView(memberBox); memberBox.addView(label(tr(R.string.ui_280), 15f))
        val existing = scene?.optJSONArray("members")
        val offsets = mutableMapOf<String, Int>(); if (existing != null) for (i in 0 until existing.length()) { val a = existing.getJSONArray(i); offsets[a.getString(0)] = a.getInt(1) }
        val memberRows = column(); memberBox.addView(memberRows)
        data class Member(val id: String, val check: CheckBox, val step: EditText)
        val order = (offsets.keys + lights.keys).distinct().filter { it in lights }.map { id ->
            Member(id, CheckBox(this).apply { text = lights[id]!!.optString("name"); isChecked = if (scene == null) id != "display" else id in offsets; minHeight = dp(48) },
                EditText(this).apply { inputType = InputType.TYPE_CLASS_NUMBER; setText(((offsets[id] ?: 0)+1).toString()); contentDescription = tr(R.string.ui_281, lights[id]!!.optString("name")) })
        }.toMutableList()
        fun redrawMembers() {
            memberRows.removeAllViews()
            order.forEachIndexed { i, m ->
                (m.check.parent as? ViewGroup)?.removeView(m.check); (m.step.parent as? ViewGroup)?.removeView(m.step)
                val line = LinearLayout(this)
                line.addView(m.check, LinearLayout.LayoutParams(0, -2, 1f))
                line.addView(m.step, LinearLayout.LayoutParams(dp(52), dp(52)))
                line.addView(button("↑") { if (i > 0) { order.removeAt(i); order.add(i-1, m); redrawMembers() } }.apply { contentDescription = tr(R.string.ui_282, m.check.text) }, LinearLayout.LayoutParams(dp(56), dp(52)))
                memberRows.addView(line)
            }
        }
        redrawMembers(); memberBox.visibility = if (useIr.isChecked) View.GONE else View.VISIBLE; stagger.visibility = if (useIr.isChecked) View.VISIBLE else View.GONE
        useIr.setOnCheckedChangeListener { _, enabled -> memberBox.visibility = if (enabled) View.GONE else View.VISIBLE; stagger.visibility = if (enabled) View.VISIBLE else View.GONE }
        lateinit var dialog: AlertDialog
        if (scene != null) c.addView(button(tr(R.string.ui_283)) { confirm(tr(R.string.ui_284, scene.optString("name"))) { mutate("scenes", json("id" to scene.getString("id"), "delete" to true)) { dialog.dismiss() } } })
        dialog = form(tr(R.string.ui_285), c) {
            val level = brightness.text.toString().toIntOrNull(); require(level != null && level in 1..100) { tr(R.string.ui_286) }
            fun time(input: EditText, max: Int): Int { val value = input.text.toString().replace(',', '.').toDoubleOrNull(); require(value != null && value.isFinite() && value >= 0 && value <= max) { tr(R.string.ui_287) }; return (value*10).roundToInt() }
            val colors = hues.text.toString().split(',').map { it.trim().toIntOrNull() }
            require(colors.size in 2..8 && colors.all { it != null && it in 0..359 }) { tr(R.string.ui_288) }
            val members = JSONArray(); order.filter { it.check.isChecked }.forEach { m -> val n = m.step.text.toString().toIntOrNull(); require(n != null && n in 1..32) { tr(R.string.ui_289) }; members.put(JSONArray(listOf(m.id, n-1))) }
            require(useIr.isChecked || members.length() > 0) { tr(R.string.ui_290) }
            val holdDs = time(hold, 60); val fadeDs = time(fade, 10); require(holdDs+fadeDs >= 5) { tr(R.string.ui_291) }
            val args = json("name" to name(title), "mode" to mode.selectedItemPosition, "level" to (level*254f/100).roundToInt().coerceIn(1, 254), "hold" to holdDs, "fade" to fadeDs,
                "hues" to JSONArray(colors), "members" to members, "useIr" to useIr.isChecked, "stagger" to stagger.isChecked)
            scene?.let { args.put("id", it.getString("id")) }; mutate("scenes", args) { dialog.dismiss() }
        }
    }
    private fun paletteEditor(field: EditText) {
        val palette = field.text.toString().split(',').mapNotNull { it.trim().toIntOrNull()?.takeIf { n -> n in 0..359 } }.take(8).toMutableList()
        if (palette.size < 2) { palette.clear(); palette.addAll(listOf(240, 320)) }
        val c = column(); var index = 0
        c.addView(label(tr(R.string.ui_292), 14f, muted))
        val pick = spinner(palette.indices.map { tr(R.string.ui_513, it+1) }); c.addView(pick)
        val preview = label("", 20f); preview.gravity = Gravity.CENTER; preview.setPadding(0, dp(16), 0, dp(16)); c.addView(preview)
        val wheel = ColorWheel(this).apply { hue = palette[0].toFloat(); saturation = 100f }; c.addView(wheel)
        val hue = LightSlider(this, "hue").apply { max = 359; contentDescription = tr(R.string.ui_293) }; c.addView(hue)
        fun render() {
            val value = palette[index]; wheel.hue = value.toFloat(); wheel.saturation = 100f; wheel.invalidate(); hue.progress = value
            preview.text = tr(R.string.ui_546, index+1, value); preview.background = rounded(Color.HSVToColor(floatArrayOf(value.toFloat(), 1f, .5f)), 12)
        }
        fun list() { pick.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, palette.indices.map { tr(R.string.ui_513, it+1) }); pick.setSelection(index); render() }
        pick.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onNothingSelected(parent: AdapterView<*>?) {}
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) { index = position.coerceIn(palette.indices); render() }
        }
        wheel.onColor = { h, _, _ -> palette[index] = h; render() }
        hue.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onStartTrackingTouch(s: SeekBar) {}
            override fun onStopTrackingTouch(s: SeekBar) {}
            override fun onProgressChanged(s: SeekBar, value: Int, user: Boolean) { if (user) { palette[index] = value; render() } }
        })
        c.addView(row(button(tr(R.string.ui_294)) { if (palette.size < 8) { palette.add((palette.last()+60)%360); index = palette.lastIndex; list() } else toast(tr(R.string.ui_295)) },
            button(tr(R.string.ui_296)) { if (palette.size > 2) { palette.removeAt(index); index = minOf(index, palette.lastIndex); list() } else toast(tr(R.string.ui_297)) }))
        render(); lateinit var dialog: AlertDialog
        dialog = form(tr(R.string.ui_298), c) { field.setText(palette.joinToString(", ")); dialog.dismiss() }
    }
    private fun confirm(message: String, action: () -> Unit) { AlertDialog.Builder(this).setMessage(message).setNegativeButton(tr(R.string.ui_299), null).setPositiveButton(tr(R.string.ui_525)) { _, _ -> action() }.show() }
    private fun lightSettings(id: String) {
        readLight(id) { light ->
            val c = column(); val title = edit(c, tr(R.string.ui_300), light.optString("name")); lateinit var dialog: AlertDialog
            c.addView(button(tr(R.string.ui_301)) { try { mutate("rename", json("id" to id, "name" to name(title))) } catch (e: Exception) { error(e) } })
            if (id != "display") {
                c.addView(label(tr(R.string.ui_302, light.optString("manufacturer"), light.optString("model"), id), 13f, muted))
                if (light.optBoolean("removing")) c.addView(label(tr(R.string.ui_303), 14f))
                val powerStates = listOf(tr(R.string.ui_304), tr(R.string.ui_305), tr(R.string.ui_306), tr(R.string.ui_307), tr(R.string.ui_308))
                c.addView(label(powerStates[light.optInt("powerStatus").coerceIn(0, 4)], 13f, muted))
                for (key in listOf("removeError", "powerError")) if (light.optString(key).isNotEmpty()) c.addView(label(tr(R.string.ui_310, light.optString(key)), 14f))
                c.addView(button(tr(R.string.ui_311)) { call("identify", json("id" to id)) { toast(tr(R.string.ui_312)) } })
                val transition = edit(c, tr(R.string.ui_313), (light.optInt("transition", 3)/10.0).toString(), true)
                val legacy = CheckBox(this).apply { text = tr(R.string.ui_314); isChecked = light.optBoolean("legacyXy"); minHeight = dp(48) }; c.addView(legacy)
                c.addView(button(tr(R.string.ui_315)) {
                    val t = transition.text.toString().replace(',', '.').toDoubleOrNull()
                    if (t == null || !t.isFinite() || t !in 0.0..10.0) toast(tr(R.string.ui_316))
                    else mutate("device", json("id" to id, "transition" to (t*10).roundToInt(), "legacyXy" to legacy.isChecked))
                })
                c.addView(button(tr(R.string.ui_317)) { startupEditor(id, light) })
                c.addView(button(tr(R.string.ui_318)) { confirm(tr(R.string.ui_319, light.optString("name"))) { mutate("remove", json("id" to id, "force" to false)) { dialog.dismiss() } } })
                c.addView(button(tr(R.string.ui_320)) { confirm(tr(R.string.ui_321, light.optString("name"))) { mutate("remove", json("id" to id, "force" to true)) { dialog.dismiss() } } })
            } else c.addView(label(tr(R.string.ui_322), 14f, muted))
            dialog = form(tr(R.string.ui_323), c)
        }
    }
    private fun startupEditor(id: String, light: JSONObject) {
        val c = column(); val config = light.optJSONObject("startup") ?: JSONObject(); val wanted = light.optJSONObject("wanted") ?: defaults()
        c.addView(label(tr(R.string.ui_324), 15f)); val wake = spinner(listOf(tr(R.string.ui_325), tr(R.string.ui_326))); wake.setSelection(config.optInt("wakeMode")); c.addView(wake)
        val wakePreset = JSONObject((config.optJSONObject("wake") ?: wanted).toString()).put("on", true)
        val powerPreset = JSONObject((config.optJSONObject("power") ?: wanted).toString()).put("on", true)
        c.addView(button(tr(R.string.ui_327)) { wanted.keys().forEach { wakePreset.put(it, wanted.get(it)) }; wakePreset.put("on", true); wake.setSelection(1); toast(tr(R.string.ui_328)) })
        c.addView(label(tr(R.string.ui_329), 15f))
        val power = spinner(listOf(tr(R.string.ui_330), tr(R.string.ui_331), tr(R.string.ui_332), tr(R.string.ui_333), tr(R.string.ui_541))); power.setSelection(config.optInt("powerMode")); c.addView(power)
        c.addView(button(tr(R.string.ui_334)) { wanted.keys().forEach { powerPreset.put(it, wanted.get(it)) }; powerPreset.put("on", true); power.setSelection(4); toast(tr(R.string.ui_328)) })
        c.addView(label(tr(R.string.ui_335), 13f, muted))
        var dialog: AlertDialog? = null
        dialog = form(tr(R.string.ui_336), c) { mutate("startup", json("id" to id, "wakeMode" to wake.selectedItemPosition, "powerMode" to power.selectedItemPosition, "wake" to wakePreset, "power" to powerPreset)) { dialog?.dismiss() } }
    }
    private fun readNetwork() { call("get_network_status") {
        network = it
        val address = if (it.optBoolean("apActive")) "192.168.4.1" else if (it.optBoolean("staConnected")) it.optString("staIp") else ""
        if (demo == null && address.isNotBlank()) runCatching { prefs.edit().putString("webAddress", pairingUri(address).buildUpon().fragment(null).build().toString()).apply() }
        if (tab == "settings") { val y = scroll.scrollY; show("settings"); scroll.post { scroll.scrollTo(0, y) } }
    } }
    private fun remoteEditor() {
        call("get_remote") { config ->
            val c = column()
            c.addView(label(if (config.optBoolean("irEnabled")) tr(R.string.ui_338) else tr(R.string.ui_339), 14f, muted))
            c.addView(label(tr(R.string.ui_340), 20f))
            val members = config.optJSONArray("irMembers") ?: JSONArray()
            val checks = checkedLights(c, (0 until members.length()).map { members.getString(it) }.toSet())
            c.addView(label(tr(R.string.ui_341, config.optString("irTarget", "all")), 13f, muted))
            val kelvin = edit(c, tr(R.string.ui_342), config.optInt("whiteKelvin", 2700).toString(), true)
            val white = edit(c, tr(R.string.ui_343), percent(config.optInt("whiteLevel", 127)).toString(), true)
            c.addView(label(tr(R.string.ui_344), 20f))
            val custom = CheckBox(this).apply { text = tr(R.string.ui_345); isChecked = config.optBoolean("customBrightness"); minHeight = dp(48) }; c.addView(custom)
            val count = edit(c, tr(R.string.ui_346), config.optInt("brightnessSteps", 10).toString(), true)
            val saved = config.optJSONArray("brightnessLevels") ?: JSONArray(listOf(1,2,4,8,15,25,40,60,80,100))
            val levels = edit(c, tr(R.string.ui_347), (0 until saved.length()).joinToString(", ") { saved.getInt(it).toString() })
            fun toggle() { count.isEnabled = !custom.isChecked; levels.isEnabled = custom.isChecked }
            custom.setOnCheckedChangeListener { _, _ -> toggle() }; toggle()
            c.addView(label(tr(R.string.ui_348), 13f, muted))
            c.addView(label(tr(R.string.ui_349), 20f))
            val choices = listOf("" to tr(R.string.ui_350)) + scenes.map { it.key to it.value.optString("name") }
            val buttons = config.optJSONArray("buttons") ?: JSONArray()
            val selects = listOf("FLASH", "STROBE", "FADE / MODE", "SMOOTH").mapIndexed { i, title ->
                c.addView(label(title, 14f, muted)); spinner(choices.map { it.second }).also { s ->
                    s.setSelection(choices.indexOfFirst { it.first == buttons.optString(i, "") }.coerceAtLeast(0)); c.addView(s)
                }
            }
            c.addView(label(tr(R.string.ui_351), 13f, muted))
            lateinit var dialog: AlertDialog
            dialog = form(tr(R.string.ui_352), c) {
                val k = kelvin.text.toString().toIntOrNull(); require(k != null && k in 2000..6500) { tr(R.string.ui_353) }
                val w = white.text.toString().toIntOrNull(); require(w != null && w in 1..100) { tr(R.string.ui_354) }
                val args = json("whiteKelvin" to k, "whiteLevel" to (w*254f/100).roundToInt(), "customBrightness" to custom.isChecked,
                    "irMembers" to JSONArray(checks.filter { it.second.isChecked }.map { it.first }),
                    "buttons" to JSONArray(selects.map { choices[it.selectedItemPosition].first.ifEmpty { null } }))
                if (custom.isChecked) {
                    val parsed = levels.text.toString().split(',').map { it.trim().toIntOrNull() }
                    require(parsed.size in 2..32 && parsed.all { it != null && it in 1..100 } && parsed.zipWithNext().all { (a,b) -> a!! < b!! }) { tr(R.string.ui_355) }
                    args.put("brightnessSteps", parsed.size).put("brightnessLevels", JSONArray(parsed))
                } else {
                    val n = count.text.toString().toIntOrNull(); require(n != null && n in 2..32) { tr(R.string.ui_356) }; args.put("brightnessSteps", n)
                }
                mutate("remote", args) { dialog.dismiss() }
            }
        }
    }
    private fun timerSettings() {
        val c = column(); c.addView(label(tr(R.string.ui_357), 18f))
        val items = targetItems().filter { it.first != "display" }
        val target = spinner(items.map { it.second }); target.setSelection(items.indexOfFirst { it.first == selected }.coerceAtLeast(0)); c.addView(target)
        val minutes = edit(c, tr(R.string.ui_533), "60", true)
        c.addView(label(tr(R.string.ui_358), 14f, muted))
        val running = label(tr(R.string.ui_359), 15f, mint); c.addView(running)
        fun loadTimers() {
            call("get_timers") { result ->
                val rows = result.optJSONArray("items") ?: JSONArray()
                running.text = if (rows.length() == 0) tr(R.string.ui_360) else (0 until rows.length()).joinToString("\n") { i ->
                    val t = rows.getJSONObject(i); val seconds = t.optInt("seconds")
                    "${lights[t.optString("id")]?.optString("name") ?: t.optString("id")}: ${if (seconds > 0) "${seconds / 60} min ${seconds % 60} s" else tr(R.string.ui_361)}"
                }
            }
        }
        c.addView(button(tr(R.string.ui_362), "bulb", true) {
            val value = minutes.text.toString().toIntOrNull()
            if (value == null || value !in 1..1440) { minutes.error = tr(R.string.ui_536); return@button }
            call("timer", json("target" to items[target.selectedItemPosition].first, "seconds" to value * 60)) { toast(tr(R.string.ui_363)); loadTimers() }
        })
        c.addView(button(tr(R.string.ui_364)) { call("timer", json("target" to items[target.selectedItemPosition].first, "seconds" to 0)) { loadTimers() } })
        c.addView(button(tr(R.string.ui_365)) { loadTimers() })
        form(tr(R.string.ui_225), c); loadTimers()
    }
    private fun alarmAccess(): Boolean {
        val component = ComponentName(this, AlarmLightService::class.java)
        return if (Build.VERSION.SDK_INT >= 27) getSystemService(NotificationManager::class.java).isNotificationListenerAccessGranted(component)
        else Settings.Secure.getString(contentResolver, "enabled_notification_listeners").orEmpty().split(':').any { ComponentName.unflattenFromString(it) == component }
    }
    private fun alarmSettings() {
        val p = app.alarmPrefs; val c = column(); MorningAlarm.observe(this)
        eyebrow(c, tr(R.string.ui_366))
        c.addView(label(tr(R.string.ui_367), 23f))
        val enabled = Switch(this).apply { text = tr(R.string.ui_368); minHeight = dp(56); isChecked = p.getBoolean("enabled", false); setTextColor(ink) }; c.addView(enabled)
        c.addView(label(tr(R.string.ui_369), 14f, muted))
        val start = edit(c, tr(R.string.ui_370), ArrivalSchedule.format(p.getInt("start", 300)))
        val end = edit(c, tr(R.string.ui_371), ArrivalSchedule.format(p.getInt("end", 600)))
        val brightness = edit(c, tr(R.string.ui_372), p.getInt("brightness", 10).toString(), true)
        val minutes = edit(c, tr(R.string.ui_373), p.getInt("minutes", 60).toString(), true)
        val stored = p.getString("target", "all") ?: "all"
        val items = targetItems().filter { it.first != "display" }.toMutableList()
        if (items.none { it.first == stored }) items.add(stored to p.getString("targetName", stored).orEmpty())
        c.addView(label(tr(R.string.ui_374), 14f, muted)); val target = spinner(items.map { it.second }); target.setSelection(items.indexOfFirst { it.first == stored }); c.addView(target)
        c.addView(label(tr(R.string.ui_375), 14f, muted))
        c.addView(button(tr(R.string.ui_376), "settings") {
            startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
        })
        val status = label("", 14f, mint); c.addView(status)
        c.addView(label(tr(R.string.ui_377), 14f, muted))
        c.addView(button(tr(R.string.ui_378), "settings") { startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName"))) })
        val dialog = form(tr(R.string.ui_368), c) {
            val from = ArrivalSchedule.parse(start.text.toString()); val to = ArrivalSchedule.parse(end.text.toString())
            val percent = brightness.text.toString().toIntOrNull(); val duration = minutes.text.toString().toIntOrNull()
            require(from != to) { tr(R.string.ui_379) }
            require(percent != null && percent in 1..100 && duration != null && duration in 1..1440) { tr(R.string.ui_380) }
            if (enabled.isChecked) {
                require(demo == null && client.savedAddress.isNotBlank() && ArrivalService.permitted(this) && client.isBonded(client.savedAddress)) { tr(R.string.ui_381) }
                require(alarmAccess()) { tr(R.string.ui_382) }
                require(!client.ready || client.info.optInt("timers") >= 1) { tr(R.string.ui_512) }
            }
            val choice = items[target.selectedItemPosition]
            p.edit().putBoolean("enabled", enabled.isChecked).putString("clockPackage", MorningAlarm.SAMSUNG)
                .putInt("start", from).putInt("end", to).putInt("brightness", percent).putInt("minutes", duration)
                .putString("target", choice.first).putString("targetName", choice.second).putString("address", client.savedAddress).apply()
            android.service.notification.NotificationListenerService.requestRebind(ComponentName(this, AlarmLightService::class.java))
            toast(tr(R.string.ui_383))
        }
        val update = object : Runnable {
            override fun run() {
                if (!dialog.isShowing) return
                val time = p.getLong("nextAt", 0)
                val next = if (time > System.currentTimeMillis() && p.getString("nextPackage", "") == MorningAlarm.SAMSUNG) java.text.DateFormat.getDateTimeInstance(java.text.DateFormat.SHORT, java.text.DateFormat.SHORT).format(java.util.Date(time)) else tr(R.string.ui_384)
                status.text = tr(R.string.ui_385, if (alarmAccess()) tr(R.string.permission_allowed) else tr(R.string.ui_386), next, p.getString("lastResult", tr(R.string.ui_387)), p.getString("diagnostic", ""))
                handler.postDelayed(this, 1000)
            }
        }
        handler.post(update); dialog.setOnDismissListener { handler.removeCallbacks(update) }
    }
    private fun nightSummary(): String {
        val p = app.arrivalPrefs
        return if (!p.getBoolean("nightEnabled", true)) tr(R.string.ui_388)
        else tr(R.string.ui_545, ArrivalSchedule.format(p.getInt("evening", 1260)), ArrivalSchedule.format(p.getInt("night", 1380)), p.getInt("nightPercent", 1), p.getInt("nightMinutes", 5))
    }
    private fun nightSettings(saved: () -> Unit) {
        val p = app.arrivalPrefs; val c = column()
        eyebrow(c, tr(R.string.ui_389))
        c.addView(label(tr(R.string.ui_390), 22f))
        val enabled = Switch(this).apply { text = tr(R.string.ui_391); isChecked = p.getBoolean("nightEnabled", true); minHeight = dp(56); setTextColor(ink) }; c.addView(enabled)
        val evening = edit(c, tr(R.string.ui_392), ArrivalSchedule.format(p.getInt("evening", 1260)))
        val night = edit(c, tr(R.string.ui_393), ArrivalSchedule.format(p.getInt("night", 1380)))
        val morning = edit(c, tr(R.string.ui_394), ArrivalSchedule.format(p.getInt("morning", 420)))
        val dayLevel = edit(c, tr(R.string.ui_395), p.getInt("dayPercent", 100).toString(), true)
        val nightLevel = edit(c, tr(R.string.ui_396), p.getInt("nightPercent", 1).toString(), true)
        c.addView(label(tr(R.string.ui_397), 14f, muted))
        val id = p.getString("nightTarget", "").orEmpty()
        val choices = mutableListOf("" to tr(R.string.ui_398))
        if (demo == null) choices.addAll(lights.filterKeys { it != "display" }.map { it.key to it.value.optString("name") })
        if (id.isNotEmpty() && choices.none { it.first == id }) choices.add(id to (p.getString("nightName", id) ?: id))
        c.addView(label(tr(R.string.ui_399), 14f, muted)); val bulb = spinner(choices.map { it.second }); bulb.setSelection(choices.indexOfFirst { it.first == id }.coerceAtLeast(0)); c.addView(bulb)
        val minutes = edit(c, tr(R.string.ui_532), p.getInt("nightMinutes", 5).toString(), true)
        val kelvin = edit(c, tr(R.string.ui_400), p.getInt("nightKelvin", 2700).toString(), true)
        c.addView(label(tr(R.string.ui_401), 14f, muted))
        c.addView(label(tr(R.string.ui_402, client.info.optString("version", tr(R.string.ui_403))), 13f, muted))
        lateinit var dialog: AlertDialog
        dialog = form(tr(R.string.ui_404), c) {
            val day = dayLevel.text.toString().toIntOrNull(); val low = nightLevel.text.toString().toIntOrNull()
            require(day != null && low != null) { tr(R.string.ui_405) }
            val schedule = ArrivalSchedule(ArrivalSchedule.parse(evening.text.toString()), ArrivalSchedule.parse(night.text.toString()), ArrivalSchedule.parse(morning.text.toString()), day, low)
            val length = minutes.text.toString().toIntOrNull(); val temperature = kelvin.text.toString().toIntOrNull()
            require(length != null && length in 1..60 && temperature != null && temperature in 2000..6500) { tr(R.string.ui_537) }
            val choice = choices[bulb.selectedItemPosition]
            require(!enabled.isChecked || Regex("[0-9a-fA-F]{16}").matches(choice.first)) { tr(R.string.ui_406) }
            require(demo == null) { tr(R.string.ui_407) }
            p.edit().putBoolean("nightEnabled", enabled.isChecked).putInt("evening", schedule.evening).putInt("night", schedule.night)
                .putInt("morning", schedule.morning).putInt("dayPercent", day).putInt("nightPercent", low)
                .putInt("nightMinutes", length).putInt("nightKelvin", temperature).putString("nightTarget", choice.first).putString("nightName", choice.second).apply()
            app.arrival.resetSignal(); dialog.dismiss(); saved()
        }
    }
    private fun arrivalSettings() {
        if (arrivalDialog?.isShowing == true) return
        val p = app.arrivalPrefs
        val c = column()
        eyebrow(c, tr(R.string.ui_408))
        c.addView(label(tr(R.string.ui_409), 20f))
        c.addView(label(tr(R.string.ui_410), 14f, muted))
        val live = label(tr(R.string.ui_411), 25f, mint).apply { typeface = Typeface.MONOSPACE }
        val state = label("", 14f, muted)
        c.addView(live); c.addView(state)
        val enabled = Switch(this).apply { text = tr(R.string.ui_024); minHeight = dp(56); isChecked = p.getBoolean("enabled", false); setTextColor(ink) }
        c.addView(enabled)
        val thresholdText = label("", 19f); c.addView(thresholdText)
        val threshold = LightSlider(this, "level").apply {
            max = 65; progress = (p.getInt("threshold", -60) + 95).coerceIn(0, 65); contentDescription = tr(R.string.ui_412)
        }
        fun thresholdLabel() { thresholdText.text = tr(R.string.ui_413, threshold.progress - 95) }
        threshold.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onStartTrackingTouch(s: SeekBar) {}
            override fun onStopTrackingTouch(s: SeekBar) {}
            override fun onProgressChanged(s: SeekBar, n: Int, user: Boolean) { thresholdLabel() }
        }); c.addView(threshold); thresholdLabel()
        c.addView(button(tr(R.string.ui_414)) {
            val rssi = client.lastRssi
            if (demo == null && client.ready && rssi != null && SystemClock.elapsedRealtime() - client.rssiAt < 3500) {
                threshold.progress = (rssi + 95).coerceIn(0, 65)
            } else toast(tr(R.string.ui_415))
        })
        c.addView(label(tr(R.string.ui_416), 13f, muted))
        val dwell = edit(c, tr(R.string.ui_417), p.getInt("dwell", 0).toString(), true)
        c.addView(label(tr(R.string.ui_418), 13f, muted))
        val grace = edit(c, tr(R.string.ui_419), p.getInt("grace", 0).toString(), true)
        c.addView(label(tr(R.string.ui_420), 13f, muted))
        val storedTarget = p.getString("target", "all") ?: "all"
        val items = if (demo == null) targetItems().toMutableList() else mutableListOf("all" to tr(R.string.ui_207))
        if (items.none { it.first == storedTarget }) items.add(storedTarget to (p.getString("targetName", storedTarget) ?: storedTarget))
        c.addView(label(tr(R.string.ui_374), 14f, muted))
        val target = spinner(items.map { it.second }); target.setSelection(items.indexOfFirst { it.first == storedTarget }); c.addView(target)
        c.addView(label(tr(R.string.ui_421), 13f, muted))
        val summary = label(nightSummary(), 16f, mint); c.addView(summary)
        c.addView(button(tr(R.string.ui_422), "settings") { nightSettings { summary.text = nightSummary() } })
        val last = p.getString("lastResult", "").orEmpty()
        if (last.isNotEmpty()) c.addView(label(tr(R.string.ui_423, last), 13f, muted))
        c.addView(label(tr(R.string.ui_424), 13f, muted))
        c.addView(button(tr(R.string.ui_378), "settings") {
            startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName")))
        })
        c.addView(label(tr(R.string.ui_425, client.savedName), 13f, muted))
        app.calibrating = true; app.arrival.resetSignal()
        val dialog = form(tr(R.string.ui_024), c) {
            val seconds = dwell.text.toString().toIntOrNull(); val away = grace.text.toString().toIntOrNull()
            require(seconds != null && seconds >= 0) { tr(R.string.ui_426) }
            require(away != null && away in 0..120) { tr(R.string.ui_427) }
            if (enabled.isChecked) {
                require(demo == null && client.savedAddress.isNotBlank()) { tr(R.string.ui_428) }
                require(ArrivalService.permitted(this) && client.isBonded(client.savedAddress)) { tr(R.string.ui_429) }
                if (p.getBoolean("nightEnabled", true)) {
                    require(p.getString("nightTarget", "").orEmpty().isNotBlank()) { tr(R.string.ui_430) }
                    require(!client.ready || client.info.optInt("arrival") >= 1) { tr(R.string.ui_431) }
                }
            }
            val choice = items[target.selectedItemPosition]
            p.edit().putInt("threshold", threshold.progress - 95).putInt("dwell", seconds).putInt("grace", away)
                .putString("target", choice.first).putString("targetName", choice.second).putString("address", client.savedAddress)
                .putBoolean("enabled", enabled.isChecked).apply()
            if (enabled.isChecked) {
                try { ArrivalService.start(this) } catch (e: RuntimeException) {
                    p.edit().putBoolean("enabled", false).apply(); throw IllegalStateException(tr(R.string.ui_432, e.message))
                }
                if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED)
                    requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 9)
            } else ArrivalService.stop(this)
            arrivalDialog?.dismiss(); if (tab == "settings") show("settings")
            toast(if (enabled.isChecked) tr(R.string.ui_433) else tr(R.string.ui_434))
        }
        arrivalDialog = dialog
        val sample = object : Runnable {
            override fun run() {
                if (!alive || !dialog.isShowing) return
                if (active && demo == null) {
                    client.readSignal()
                    val fresh = client.ready && SystemClock.elapsedRealtime() - client.rssiAt < 3500
                    live.text = if (fresh && client.lastRssi != null) "${client.lastRssi} dBm" else "— dBm"
                    state.text = when {
                        !client.ready -> tr(R.string.ui_435, client.status)
                        app.arrival.consumed -> tr(R.string.ui_436)
                        else -> tr(R.string.ui_039)
                    }
                } else if (demo != null) { live.text = "— dBm"; state.text = tr(R.string.ui_437) }
                handler.postDelayed(this, 1000)
            }
        }
        dialog.setOnDismissListener { handler.removeCallbacks(sample); app.calibrating = false; app.arrival.resetSignal(); arrivalDialog = null }
        handler.post(sample)
    }
    private fun tileSettings() {
        val p = app.tilePrefs; val c = column()
        eyebrow(c, tr(R.string.ui_438))
        c.addView(label(tr(R.string.ui_439), 24f))
        c.addView(label(tr(R.string.ui_440), 15f, muted))
        val selected = p.getString("target", "all") ?: "all"
        val choices = mutableListOf("all" to tr(R.string.ui_207))
        if (demo == null) { choices.addAll(groups.map { it.key to it.value.optString("name") }); choices.addAll(lights.map { it.key to it.value.optString("name") }) }
        if (choices.none { it.first == selected }) choices.add(selected to (p.getString("name", selected) ?: selected))
        c.addView(label(tr(R.string.ui_441), 14f, muted))
        val target = spinner(choices.map { it.second }); target.setSelection(choices.indexOfFirst { it.first == selected }); c.addView(target)
        fun save() {
            require(demo == null) { tr(R.string.ui_442) }
            require(!app.tileBusy) { tr(R.string.ui_443) }
            val choice = choices[target.selectedItemPosition]
            p.edit().putString("target", choice.first).putString("name", choice.second).apply(); app.tileOn = null
        }
        c.addView(button(tr(R.string.ui_444), "plus", true) {
            try {
                save()
                if (Build.VERSION.SDK_INT >= 33) getSystemService(StatusBarManager::class.java).requestAddTileService(
                    ComponentName(this, LightTileService::class.java), tr(R.string.ui_121), android.graphics.drawable.Icon.createWithResource(this, R.drawable.ic_tile_light), mainExecutor
                ) { result -> toast(when (result) {
                    StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ADDED -> tr(R.string.ui_445)
                    StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ALREADY_ADDED -> tr(R.string.ui_446)
                    else -> tr(R.string.ui_447)
                }) }
                else toast(tr(R.string.ui_448))
            } catch (e: RuntimeException) { error(e) }
        })
        c.addView(label(tr(R.string.ui_449), 14f, muted))
        c.addView(label(tr(R.string.ui_450), 14f, muted))
        lateinit var dialog: AlertDialog
        dialog = form(tr(R.string.ui_451), c) { save(); dialog.dismiss() }
    }
    private fun companionSettings() {
        val content = column()
        content.addView(label(tr(R.string.ui_452), 15f, muted))
        content.addView(label(if (CompanionLink.enabled(this)) tr(R.string.ui_453) else tr(R.string.ui_454), 16f))
        if (!CompanionLink.supported(this)) {
            content.addView(label(tr(R.string.ui_455), 14f, muted))
        } else {
            content.addView(label(tr(R.string.ui_456), 14f, muted))
            content.addView(button(tr(R.string.ui_457), "bluetooth", true) { withBluetooth { enableCompanion() } })
            content.addView(button(tr(R.string.ui_458)) { CompanionLink.disable(this); toast(tr(R.string.ui_459)) })
        }
        content.addView(label(tr(R.string.ui_460, client.savedAddress.ifBlank { tr(R.string.ui_461) }, if (client.isBonded(client.savedAddress)) tr(R.string.ui_462) else tr(R.string.ui_463)), 13f, muted))
        form(tr(R.string.ui_175), content)
    }
    private fun enableCompanion() {
        if (Build.VERSION.SDK_INT < 31 || !CompanionLink.supported(this)) return
        val address = client.savedAddress
        if (demo != null || address.isBlank() || !client.isBonded(address)) { toast(tr(R.string.ui_464)); return }
        val manager = getSystemService(CompanionDeviceManager::class.java)
        val settings = getSharedPreferences("companion", MODE_PRIVATE)
        try {
            if (address in manager.associations) {
                CompanionLink.enable(this, address); toast(tr(R.string.ui_465)); return
            }
            settings.edit().putString("pending", address).apply()
            // A fixed-address Bluetooth filter also finds an already bonded/connected lamp.
            val request = AssociationRequest.Builder().setSingleDevice(true)
                .addDeviceFilter(BluetoothDeviceFilter.Builder().setAddress(address).build()).build()
            manager.associate(request, object : CompanionDeviceManager.Callback() {
                override fun onDeviceFound(chooser: IntentSender) {
                    if (!alive || settings.getString("pending", "") != address) return
                    try { startIntentSenderForResult(chooser, 9, null, 0, 0, 0) }
                    catch (e: Exception) { settings.edit().remove("pending").apply(); error(e) }
                }
                override fun onFailure(message: CharSequence?) {
                    settings.edit().remove("pending").apply()
                    toast(message?.toString() ?: tr(R.string.ui_466))
                }
            }, handler)
        } catch (e: Exception) { settings.edit().remove("pending").apply(); error(e) }
    }
    private fun showSettings() {
        val c = card(); eyebrow(c, tr(R.string.ui_467)); heading(c, tr(R.string.ui_468))
        c.addView(label(if (demo != null) tr(R.string.ui_469) else "${client.savedName} · ${if (client.ready) tr(R.string.ui_470) else tr(R.string.ui_524)}", 15f, muted))
        c.addView(row(button(tr(R.string.ui_471), "bluetooth") { showConnection() }, button(tr(R.string.ui_472)) { ArrivalService.stop(this); CompanionLink.disable(this); demo = null; client.disconnect(); showConnection() }))
        c.addView(button(tr(R.string.ui_175), "bluetooth") { companionSettings() })
        val arrivalCard = card(); eyebrow(arrivalCard, tr(R.string.ui_473)); heading(arrivalCard, tr(R.string.ui_474))
        arrivalCard.background = artwork(mint, Color.rgb(101,226,224))
        arrivalCard.addView(label(if (app.arrivalPrefs.getBoolean("enabled", false)) app.arrivalStatus else tr(R.string.ui_475), 15f, muted))
        arrivalCard.addView(button(tr(R.string.ui_024), "bluetooth") { arrivalSettings() })
        val quick = card(); eyebrow(quick, tr(R.string.ui_476)); heading(quick, tr(R.string.ui_477))
        quick.addView(label(tr(R.string.ui_478), 15f, muted))
        quick.addView(button(tr(R.string.ui_451), "bulb") { tileSettings() })
        val lamps = card(); heading(lamps, tr(R.string.ui_479))
        lamps.addView(button(tr(R.string.ui_480), "plus", true) {
            val content = column()
            content.addView(label(tr(R.string.ui_481), 16f, muted))
            lateinit var dialog: AlertDialog
            content.addView(button(tr(R.string.ui_482), "plus", true) { call("pair", json("seconds" to 180)) { toast(tr(R.string.ui_483)); dialog.dismiss(); scheduleRefresh() } })
            content.addView(button(tr(R.string.ui_484)) { call("pair", json("seconds" to 0)) { toast(tr(R.string.ui_485)); dialog.dismiss() } })
            dialog = form(tr(R.string.ui_486), content)
        })
        lamps.addView(button(tr(R.string.ui_487), "bulb") { groupList() })
        lamps.addView(button(tr(R.string.ui_488), "settings") { remoteEditor() })
        lamps.addView(label(tr(R.string.ui_489), 13f, muted))
        val web = card(); heading(web, tr(R.string.ui_490))
        val address = if (network.optBoolean("apActive")) "192.168.4.1" else if (network.optBoolean("staConnected")) network.optString("staIp") else ""
        web.addView(label(if (address.isEmpty()) tr(R.string.ui_491) else "http://$address", 15f, muted))
        web.addView(button(tr(R.string.ui_492), "web") {
            if (demo != null) toast(tr(R.string.ui_493))
            else if (address.isBlank()) openPairingWeb()
            else try { startActivity(Intent(Intent.ACTION_VIEW, pairingUri(address).buildUpon().fragment(null).build())) }
                catch (e: Exception) { error(e) }
        })
        web.addView(button(tr(R.string.ui_494)) { readNetwork() })
        val automation = card(); heading(automation, tr(R.string.ui_495))
        automation.addView(button(tr(R.string.ui_368), "bulb") { alarmSettings() })
        automation.addView(button(tr(R.string.ui_225), "settings") { timerSettings() })
        val more = card(); heading(more, tr(R.string.ui_496))
        more.addView(button(tr(R.string.language)) { chooseLanguage() })
        more.addView(button(tr(R.string.ui_497), "bluetooth") { pairingHelp() })
        more.addView(button(tr(R.string.ui_498)) { confirm(tr(R.string.ui_499)) { ArrivalService.stop(this); CompanionLink.disable(this, forget = true); app.arrivalPrefs.edit().clear().apply(); demo = null; client.forgetSaved(); showConnection() } })
        more.addView(button(tr(R.string.ui_500), "bulb") { startDemo() })
        val version = packageManager.getPackageInfo(packageName, 0).versionName
        more.addView(label(tr(R.string.ui_501, version), 13f, muted))
        more.addView(label(tr(R.string.ui_502), 13f, muted))
        more.addView(button(tr(R.string.ui_503)) { form(tr(R.string.ui_504), column().apply {
            addView(label(tr(R.string.ui_505, client.info.optString("version", tr(R.string.ui_506))), 15f, muted))
        }) })
    }
}
