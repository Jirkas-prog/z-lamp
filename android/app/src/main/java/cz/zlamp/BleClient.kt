@file:Suppress("DEPRECATION")
package cz.zlamp

import android.annotation.SuppressLint
import android.bluetooth.*
import android.bluetooth.le.*
import android.content.*
import android.os.*
import org.json.JSONObject
import java.util.UUID

/** All GATT operations and callbacks are serialized on the main looper. */
@SuppressLint("MissingPermission") // MainActivity gates scan/connect on runtime permissions.
class BleClient(private val context: Context) {
    companion object {
        val SERVICE: UUID = UUID.fromString("bcf83ad0-e398-4d7b-9d6c-31dbe2a2a001")
        val RX: UUID = UUID.fromString("bcf83ad0-e398-4d7b-9d6c-31dbe2a2a003")
        val TX: UUID = UUID.fromString("bcf83ad0-e398-4d7b-9d6c-31dbe2a2a004")
        val CCCD: UUID = UUID.fromString("00002902-0000-1000-8000-00805f9b34fb")
    }
    private val handler = Handler(Looper.getMainLooper())
    private val adapter = context.getSystemService(BluetoothManager::class.java)?.adapter
    private val prefs = context.getSharedPreferences("lamp", Context.MODE_PRIVATE)
    private var gatt: BluetoothGatt? = null
    private var bondingDevice: BluetoothDevice? = null
    private var rx: BluetoothGattCharacteristic? = null
    private var mtu = 23
    private var phase = "idle"
    private var sequence = 0
    private var scan: ScanCallback? = null
    private val queue = Requests()
    private val receiver = Wire.Receiver()
    private var current: Requests.Job? = null
    private var frames = emptyList<ByteArray>()
    private var writeIndex = 0
    private var earlyReply: JSONObject? = null
    private var timer: Runnable? = null
    private var scanTimer: Runnable? = null
    private var lastSend = 0L
    private var pumping = false
    private var connectionGeneration = 0
    private var closed = false
    var ready = false; private set
    var status = tr(R.string.ui_047); private set
    var info = JSONObject(); private set
    var onStatus: ((String) -> Unit)? = null
    var onReady: (() -> Unit)? = null
    var onChanged: (() -> Unit)? = null
    var onLink: ((Boolean) -> Unit)? = null
    var onSignal: ((Int?) -> Unit)? = null
    var lastRssi: Int? = null; private set
    var rssiAt = 0L; private set
    var connectionAddress = ""; private set
    private var automatic = false
    private var rssiPending = false
    private val rssiTimeout = Runnable { if (rssiPending) fail(tr(R.string.ui_048)) }
    val savedAddress: String get() = prefs.getString("address", "") ?: ""
    val savedName: String get() = prefs.getString("name", tr(R.string.ui_121)) ?: tr(R.string.ui_121)
    val available get() = adapter != null
    val bluetoothEnabled get() = adapter?.isEnabled == true
    val scanning get() = scan != null
    val connecting get() = phase != "idle" && phase != "ready"
    val pairing get() = phase == "bond"
    val autoConnecting get() = automatic && connecting

    private fun message(text: String) { status = text; onStatus?.invoke(text) }
    private fun arm(milliseconds: Long, text: String) {
        timer?.let(handler::removeCallbacks)
        timer = Runnable { fail(text) }.also { handler.postDelayed(it, milliseconds) }
    }
    private fun disarm() { timer?.let(handler::removeCallbacks); timer = null }
    private fun run(g: BluetoothGatt, body: () -> Unit) {
        handler.post { if (!closed && gatt === g) try { body() } catch (e: Exception) { fail(e.message ?: tr(R.string.ui_514)) } }
    }
    private val bondReceiver = object : BroadcastReceiver() {
        override fun onReceive(c: Context, intent: Intent) {
            val device = if (Build.VERSION.SDK_INT >= 33) intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE, BluetoothDevice::class.java)
                else intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)
            val pending = bondingDevice ?: return
            try {
                if (device?.address != pending.address || phase != "bond") return
                // The event carries its own state; the BluetoothDevice cache can lag it.
                when (intent.getIntExtra(BluetoothDevice.EXTRA_BOND_STATE, BluetoothDevice.ERROR)) {
                    BluetoothDevice.BOND_BONDED -> bonded(device)
                    BluetoothDevice.BOND_NONE -> fail(tr(R.string.ui_049))
                }
            } catch (_: SecurityException) { fail(tr(R.string.ui_023)) }
        }
    }
    private val bondCheck = object : Runnable {
        override fun run() {
            val device = bondingDevice ?: return
            if (phase != "bond") return
            try {
                if (device.bondState == BluetoothDevice.BOND_BONDED) bonded(device)
                else handler.postDelayed(this, 1000)
            } catch (_: SecurityException) { fail(tr(R.string.ui_023)) }
        }
    }
    init {
        val filter = IntentFilter(BluetoothDevice.ACTION_BOND_STATE_CHANGED)
        if (Build.VERSION.SDK_INT >= 33) context.registerReceiver(bondReceiver, filter, Context.RECEIVER_EXPORTED)
        else context.registerReceiver(bondReceiver, filter)
    }
    fun scan(found: (BluetoothDevice, String, Int) -> Unit) {
        stopScan()
        if (!bluetoothEnabled) { message(tr(R.string.ui_539)); return }
        val scanner = adapter?.bluetoothLeScanner ?: return
        val callback = object : ScanCallback() {
            override fun onScanResult(type: Int, result: ScanResult) {
                handler.post { if (scan === this) try {
                    found(result.device, result.scanRecord?.deviceName ?: result.device.name ?: tr(R.string.ui_121), result.rssi)
                } catch (_: SecurityException) { stopScan(); message(tr(R.string.ui_023)) } }
            }
            override fun onScanFailed(code: Int) { handler.post { if (scan === this) { stopScan(); message(tr(R.string.ui_050, code)) } } }
        }
        scan = callback
        scanner.startScan(listOf(ScanFilter.Builder().setServiceUuid(ParcelUuid(SERVICE)).build()),
            ScanSettings.Builder().setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY).build(), callback)
        scanTimer = Runnable { stopScan(); if (!ready) message(tr(R.string.ui_051)) }.also { handler.postDelayed(it, 12000) }
        message(tr(R.string.ui_052))
    }
    fun stopScan() {
        scanTimer?.let(handler::removeCallbacks); scanTimer = null
        val old = scan; scan = null
        try { if (old != null) adapter?.bluetoothLeScanner?.stopScan(old) } catch (_: SecurityException) { }
    }
    fun isBonded(address: String): Boolean = try {
        adapter?.getRemoteDevice(address)?.bondState == BluetoothDevice.BOND_BONDED
    } catch (_: Exception) { false }
    fun connect(address: String, autoConnect: Boolean = false) {
        if (address == connectionAddress && (ready || connecting)) return
        disconnect(tr(R.string.ui_053))
        automatic = autoConnect; connectionAddress = address
        if (!bluetoothEnabled) { message(tr(R.string.ui_539)); return }
        try {
            val device = adapter!!.getRemoteDevice(address)
            // Explicit selection always connects; the gateway starts Just Works bonding.
            if (automatic && device.bondState != BluetoothDevice.BOND_BONDED) fail(tr(R.string.ui_054))
            else openGatt(device)
        } catch (e: Exception) { fail(e.message ?: tr(R.string.ui_055)) }
    }
    private fun bonded(device: BluetoothDevice) {
        bondingDevice = null; handler.removeCallbacks(bondCheck); disarm()
        val active = gatt
        if (active == null) openGatt(device) else negotiate(active)
    }
    private fun openGatt(device: BluetoothDevice) {
        phase = "connect"; message(if (automatic) tr(R.string.ui_056) else tr(R.string.ui_057))
        gatt = device.connectGatt(context, automatic, callback, BluetoothDevice.TRANSPORT_LE, BluetoothDevice.PHY_LE_1M_MASK, handler)
        if (gatt == null) fail(tr(R.string.ui_058))
        else if (!automatic) arm(20000, tr(R.string.ui_059))
    }
    private fun negotiate(g: BluetoothGatt) {
        if (phase != "connect" && phase != "bond") return
        phase = "mtu"; message(tr(R.string.ui_060))
        arm(12000, tr(R.string.ui_061))
        if (!g.requestMtu(247)) discover(g)
    }
    private fun discover(g: BluetoothGatt) {
        phase = "services"; arm(12000, tr(R.string.ui_062))
        if (!g.discoverServices()) fail(tr(R.string.ui_063))
    }
    private val callback = object : BluetoothGattCallback() {
        override fun onConnectionStateChange(g: BluetoothGatt, code: Int, state: Int) = run(g) {
            if (code != BluetoothGatt.GATT_SUCCESS || state == BluetoothProfile.STATE_DISCONNECTED) {
                // Keep Android's native autoConnect registration when the peer leaves range.
                if (automatic && phase != "bond" && code in listOf(0, 8, 19, 22, 62) && isBonded(g.device.address)) {
                    resetLink(tr(R.string.ui_064, code), keepGatt = true)
                    return@run
                }
                val stage = when (phase) { "connect" -> tr(R.string.ui_065); "bond" -> tr(R.string.ui_066); "ready" -> tr(R.string.ui_067); else -> tr(R.string.ui_068) }
                fail(tr(R.string.ui_069, stage, if (code != 0) " ($code)" else ""))
            } else if (state == BluetoothProfile.STATE_CONNECTED) {
                if (phase != "connect") return@run
                if (g.device.bondState == BluetoothDevice.BOND_BONDED) negotiate(g)
                else if (automatic) fail(tr(R.string.ui_038))
                else {
                    bondingDevice = g.device; phase = "bond"
                    message(tr(R.string.ui_070))
                    arm(30000, tr(R.string.ui_071))
                    handler.postDelayed(bondCheck, 1000)
                }
            }
        }
        override fun onReadRemoteRssi(g: BluetoothGatt, rssi: Int, status: Int) = run(g) {
            if (!rssiPending || !ready) return@run
            rssiPending = false; handler.removeCallbacks(rssiTimeout)
            lastRssi = rssi.takeIf { status == BluetoothGatt.GATT_SUCCESS && it in -120..-1 }
            rssiAt = SystemClock.elapsedRealtime(); onSignal?.invoke(lastRssi); pump()
        }
        override fun onMtuChanged(g: BluetoothGatt, value: Int, status: Int) = run(g) {
            if (phase == "mtu") { mtu = if (status == BluetoothGatt.GATT_SUCCESS) value.coerceIn(23, 247) else 23; discover(g) }
        }
        override fun onServicesDiscovered(g: BluetoothGatt, status: Int) = run(g) {
            if (phase != "services") return@run
            require(status == BluetoothGatt.GATT_SUCCESS) { tr(R.string.ui_072, status) }
            val service = g.getService(SERVICE) ?: error(tr(R.string.ui_073))
            rx = service.getCharacteristic(RX) ?: error(tr(R.string.ui_074))
            val tx = service.getCharacteristic(TX) ?: error(tr(R.string.ui_075))
            require(rx!!.properties and BluetoothGattCharacteristic.PROPERTY_WRITE != 0 && tx.properties and BluetoothGattCharacteristic.PROPERTY_INDICATE != 0)
            val descriptor = tx.getDescriptor(CCCD) ?: error(tr(R.string.ui_076))
            require(g.setCharacteristicNotification(tx, true)) { tr(R.string.ui_077) }
            phase = "subscribe"; arm(12000, tr(R.string.ui_078))
            val ok = if (Build.VERSION.SDK_INT >= 33) g.writeDescriptor(descriptor, BluetoothGattDescriptor.ENABLE_INDICATION_VALUE) == BluetoothStatusCodes.SUCCESS
                else { descriptor.value = BluetoothGattDescriptor.ENABLE_INDICATION_VALUE; g.writeDescriptor(descriptor) }
            require(ok) { tr(R.string.ui_079) }
        }
        override fun onDescriptorWrite(g: BluetoothGatt, descriptor: BluetoothGattDescriptor, status: Int) = run(g) {
            if (phase != "subscribe" || descriptor.uuid != CCCD) return@run
            require(status == BluetoothGatt.GATT_SUCCESS) { tr(R.string.ui_080, status) }
            disarm(); phase = "info"
            enqueue("get_info", JSONObject()) { result ->
                result.onSuccess { data ->
                    if (gatt !== g) return@onSuccess
                    if (data.optInt("v") != 1 || data.optInt("maxMessage") != Wire.MAX) { fail(tr(R.string.ui_081)); return@onSuccess }
                    info = data; phase = "ready"; ready = true
                    prefs.edit().putString("address", g.device.address).putString("name", data.optString("alias", tr(R.string.ui_121))).apply()
                    message(tr(R.string.ui_082, data.optString("alias"))); onLink?.invoke(true); onReady?.invoke()
                }.onFailure { if (gatt === g && phase == "info") fail(it.message ?: tr(R.string.ui_515)) }
            }
        }
        override fun onCharacteristicWrite(g: BluetoothGatt, characteristic: BluetoothGattCharacteristic, status: Int) = run(g) {
            if (characteristic.uuid != RX || current == null) return@run
            require(status == BluetoothGatt.GATT_SUCCESS) { tr(R.string.ui_083, status) }
            writeIndex++
            if (writeIndex < frames.size) writeFrame(g)
            else earlyReply?.let(::complete)
        }
        override fun onCharacteristicChanged(g: BluetoothGatt, characteristic: BluetoothGattCharacteristic, value: ByteArray) {
            if (characteristic.uuid == TX) received(g, value.copyOf())
        }
        override fun onCharacteristicChanged(g: BluetoothGatt, characteristic: BluetoothGattCharacteristic) {
            if (Build.VERSION.SDK_INT < 33 && characteristic.uuid == TX) received(g, characteristic.value.copyOf())
        }
    }
    private fun received(g: BluetoothGatt, bytes: ByteArray) = run(g) {
        if (phase != "info" && phase != "ready") return@run
        val text = receiver.feed(bytes, SystemClock.elapsedRealtime()) ?: return@run
        val response = JSONObject(text)
        require(response.optInt("v") == 1) { tr(R.string.ui_084) }
        if (response.optString("event") == "changed") { if (ready) onChanged?.invoke(); return@run }
        require(current != null && response.optInt("id") == sequence && response.has("ok")) { tr(R.string.ui_085) }
        if (writeIndex < frames.size) earlyReply = response else complete(response)
    }
    fun request(op: String, args: JSONObject = JSONObject(), reply: (Result<JSONObject>) -> Unit) {
        if (!ready) { reply(Result.failure(IllegalStateException(tr(R.string.ui_086)))); return }
        // Starting/stopping a scene supersedes slider changes still waiting to be sent.
        if (op == "scene/run" || op == "scene/stop") queue.discardControls()
        enqueue(op, args, reply)
    }
    private fun enqueue(op: String, args: JSONObject, reply: (Result<JSONObject>) -> Unit) {
        if (!queue.add(op, args, reply)) reply(Result.failure(IllegalStateException(tr(R.string.ui_087))))
        pump()
    }
    fun control(target: String, patch: JSONObject, reply: (Result<JSONObject>) -> Unit) {
        if (!ready) { reply(Result.failure(IllegalStateException(tr(R.string.ui_086)))); return }
        if (!queue.control(target, patch, reply)) reply(Result.failure(IllegalStateException(tr(R.string.ui_088))))
        pump()
    }
    /** RSSI shares the same GATT lane as commands; stale callbacks die with the connection. */
    fun readSignal() {
        if (!ready || current != null || pumping || queue.size > 0 || rssiPending) return
        try {
            rssiPending = gatt?.readRemoteRssi() == true
            if (rssiPending) handler.postDelayed(rssiTimeout, 6000)
            else { lastRssi = null; onSignal?.invoke(null) }
        } catch (_: SecurityException) { fail(tr(R.string.ui_023)) }
    }
    private fun pump() {
        if (current != null || rssiPending || pumping || gatt == null || (phase != "ready" && phase != "info")) return
        pumping = true
        val generation = connectionGeneration
        handler.postDelayed({
            if (generation != connectionGeneration) return@postDelayed
            pumping = false
            if (current != null || rssiPending || gatt == null || (phase != "ready" && phase != "info")) return@postDelayed
            val job = queue.take() ?: return@postDelayed
            sequence = if (sequence == Int.MAX_VALUE) 1 else sequence+1
            try {
                frames = Wire.frames(JSONObject().put("v", 1).put("id", sequence).put("op", job.op).put("args", job.args).toString(), mtu)
            } catch (e: Exception) { job.reply(Result.failure(e)); pump(); return@postDelayed }
            current = job; earlyReply = null; writeIndex = 0; lastSend = SystemClock.elapsedRealtime()
            arm(15000, tr(R.string.ui_089))
            try { writeFrame(gatt!!) } catch (e: Exception) { fail(e.message ?: tr(R.string.ui_090)) }
        }, maxOf(0, 110-(SystemClock.elapsedRealtime()-lastSend)))
    }
    private fun writeFrame(g: BluetoothGatt) {
        val characteristic = rx ?: error(tr(R.string.ui_074))
        val bytes = frames[writeIndex]
        val ok = if (Build.VERSION.SDK_INT >= 33) g.writeCharacteristic(characteristic, bytes, BluetoothGattCharacteristic.WRITE_TYPE_DEFAULT) == BluetoothStatusCodes.SUCCESS
            else { characteristic.writeType = BluetoothGattCharacteristic.WRITE_TYPE_DEFAULT; characteristic.value = bytes; g.writeCharacteristic(characteristic) }
        require(ok) { tr(R.string.ui_091) }
    }
    private fun complete(response: JSONObject) {
        val job = current ?: return
        current = null; earlyReply = null; frames = emptyList(); disarm()
        if (response.getBoolean("ok")) job.reply(Result.success(response.optJSONObject("data") ?: JSONObject()))
        else job.reply(Result.failure(IllegalStateException(friendly(response.optString("error", "unknown")))))
        pump()
    }
    private fun fail(reason: String) = disconnect(reason)
    fun disconnect(reason: String = tr(R.string.ui_524)) = resetLink(reason, keepGatt = false)
    private fun resetLink(reason: String, keepGatt: Boolean) {
        val wasReady = ready
        rssiPending = false; handler.removeCallbacks(rssiTimeout); lastRssi = null; rssiAt = 0L
        stopScan(); disarm(); handler.removeCallbacks(bondCheck); ready = false; phase = if (keepGatt) "connect" else "idle"; bondingDevice = null; receiver.reset(); rx = null; mtu = 23
        connectionGeneration++; pumping = false
        if (!keepGatt) {
            val previous = gatt; gatt = null
            try { previous?.disconnect(); previous?.close() } catch (_: SecurityException) { }
        }
        val job = current; current = null; frames = emptyList(); earlyReply = null
        queue.clear(reason); job?.reply?.invoke(Result.failure(IllegalStateException(reason)))
        if (wasReady) onLink?.invoke(false)
        message(reason)
    }
    fun forgetSaved() { disconnect(); prefs.edit().clear().apply() }
    fun close() { closed = true; onStatus = null; onReady = null; onChanged = null; onSignal = null; disconnect(); onLink = null; context.unregisterReceiver(bondReceiver) }
    private fun friendly(error: String): String = when (error) {
        "invalid_timer" -> tr(R.string.ui_092)
        "timer_requires_bulb" -> tr(R.string.ui_093)
        "coordinator_update_required" -> tr(R.string.ui_094)
        "arrival_requires_bulb" -> tr(R.string.ui_095)
        "arrival_storage_failed" -> tr(R.string.ui_096)
        "coordinator_offline" -> tr(R.string.ui_097)
        "coordinator_rejected_or_timeout" -> tr(R.string.ui_098)
        "update_busy" -> tr(R.string.ui_099)
        "unknown_light", "unknown_group", "unknown_scene" -> tr(R.string.ui_100)
        "invalid_name" -> tr(R.string.ui_101)
        "empty_group", "empty_scene" -> tr(R.string.ui_102)
        "invalid_scene" -> tr(R.string.ui_103)
        "group_limit", "scene_limit" -> tr(R.string.ui_104)
        else -> tr(R.string.ui_105, error)
    }
}
