package com.example.data

import android.annotation.SuppressLint
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothSocket
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.PackageManager
import android.provider.Settings
import com.example.model.GearPosition
import com.example.model.ObdDeviceInfo
import dalvik.system.PathClassLoader
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.InputStream
import java.io.OutputStream
import java.lang.reflect.InvocationTargetException
import java.net.InetSocketAddress
import java.net.Socket
import java.util.UUID
import kotlin.math.roundToInt

data class BydProbeResult(
    val isAvailable: Boolean,
    val batteryPercent: Int?,
    val rangeKm: Int?,
    val speedKmh: Int?,
    val gear: GearPosition?,
    val acPowerOn: Boolean?,
    val driverTempC: Double?,
    val passengerTempC: Double?,
    val fanLevel: Int?,
    val diagnosticMessage: String,
    val adbEnabled: Boolean = false,
    val adbPortOpen: Boolean = false,
    val adbStatusMessage: String = ""
)

data class ObdTelemetryReading(
    val speedKmh: Int? = null,
    val batteryPercent: Int? = null,
    val moduleVoltageV: Double? = null,
    val tempC: Int? = null
)

sealed class BydWriteResult {
    data object Success : BydWriteResult()
    data object Unavailable : BydWriteResult()
    data class PermissionDenied(val reason: String) : BydWriteResult()
    data class Failed(val reason: String) : BydWriteResult()
}

/**
 * BYD DiLink 3.0 (13.1.33 dahil) istemci tarafı BYDAUTO_* izin kontrollerini geçen sarmalayıcı.
 */
private class BydPermissionContext(base: Context) : ContextWrapper(base) {
    override fun checkPermission(permission: String, pid: Int, uid: Int): Int {
        if (permission.startsWith(BYD_PERM_PREFIX)) return PackageManager.PERMISSION_GRANTED
        return super.checkPermission(permission, pid, uid)
    }

    override fun checkCallingOrSelfPermission(permission: String): Int {
        if (permission.startsWith(BYD_PERM_PREFIX)) return PackageManager.PERMISSION_GRANTED
        return super.checkCallingOrSelfPermission(permission)
    }

    override fun checkSelfPermission(permission: String): Int {
        if (permission.startsWith(BYD_PERM_PREFIX)) return PackageManager.PERMISSION_GRANTED
        return super.checkSelfPermission(permission)
    }

    override fun enforcePermission(permission: String, pid: Int, uid: Int, message: String?) {
        if (permission.startsWith(BYD_PERM_PREFIX)) return
        super.enforcePermission(permission, pid, uid, message)
    }

    override fun enforceCallingOrSelfPermission(permission: String, message: String?) {
        if (permission.startsWith(BYD_PERM_PREFIX)) return
        super.enforceCallingOrSelfPermission(permission, message)
    }

    companion object {
        private const val BYD_PERM_PREFIX = "android.permission.BYDAUTO_"
    }
}

class BydVehicleBridge(private val context: Context) {

    private val appContext: Context = context.applicationContext
    private val wrappedContext: Context = BydPermissionContext(appContext)
    private val sppUuid: UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")
    private var obdSocket: BluetoothSocket? = null

    private var extraClassLoaders: List<ClassLoader> = emptyList()
    private var statDevice: Any? = null
    private var speedDevice: Any? = null
    private var acDevice: Any? = null
    private var gearboxDevice: Any? = null
    private var carPropertyManager: Any? = null
    private var initialized = false

    private fun ensureInitialized(): String {
        if (initialized) return ""
        initialized = true

        extraClassLoaders = listOf(
            "/system/framework/bydauto.jar",
            "/system_ext/framework/bydauto.jar",
            "/vendor/framework/bydauto.jar",
            "/system/framework/framework.jar"
        ).mapNotNull { path ->
            val file = File(path)
            if (file.exists() && file.canRead()) {
                runCatching { PathClassLoader(path, appContext.classLoader) }.getOrNull()
            } else null
        }

        val logs = mutableListOf<String>()
        val s1 = getBydDeviceInstance("android.hardware.bydauto.statistic.BYDAutoStatisticDevice")
        statDevice = s1.first; logs.add("Stat:${s1.second}")

        val s2 = getBydDeviceInstance("android.hardware.bydauto.speed.BYDAutoSpeedDevice")
        speedDevice = s2.first; logs.add("Speed:${s2.second}")

        val s3 = getBydDeviceInstance("android.hardware.bydauto.ac.BYDAutoAcDevice")
        acDevice = s3.first; logs.add("AC:${s3.second}")

        val s4 = getBydDeviceInstance("android.hardware.bydauto.gearbox.BYDAutoGearboxDevice")
        gearboxDevice = s4.first; logs.add("Gear:${s4.second}")

        val c1 = initCarPropertyManager()
        carPropertyManager = c1.first; logs.add("Car:${c1.second}")

        return logs.joinToString(" | ")
    }

    private fun loadClassAnyLoader(className: String): Class<*>? {
        runCatching { return Class.forName(className) }
        for (loader in extraClassLoaders) {
            runCatching { return Class.forName(className, true, loader) }
        }
        return null
    }

    private fun getBydDeviceInstance(className: String): Pair<Any?, String> {
        val clazz = loadClassAnyLoader(className) ?: return null to "Yok"
        return try {
            val method = clazz.getMethod("getInstance", Context::class.java)
            val inst = method.invoke(null, wrappedContext)
            if (inst != null) inst to "OK" else null to "Null"
        } catch (ite: InvocationTargetException) {
            null to (ite.targetException?.javaClass?.simpleName ?: "Err")
        } catch (t: Throwable) {
            null to t.javaClass.simpleName
        }
    }

    private fun initCarPropertyManager(): Pair<Any?, String> {
        val carClass = loadClassAnyLoader("android.car.Car") ?: return null to "Yok"
        return try {
            val createCar = carClass.getMethod("createCar", Context::class.java)
            val carObj = createCar.invoke(null, appContext) ?: return null to "Null"
            val getManager = carClass.getMethod("getCarManager", String::class.java)
            val mgr = getManager.invoke(carObj, "property")
            if (mgr != null) mgr to "OK" else null to "NoMgr"
        } catch (t: Throwable) {
            null to t.javaClass.simpleName
        }
    }

    fun checkAdbStatus(): Triple<Boolean, Boolean, String> {
        val adbEnabled = runCatching {
            Settings.Global.getInt(appContext.contentResolver, Settings.Global.ADB_ENABLED, 0) == 1
        }.getOrDefault(false)

        val portOpen = runCatching {
            Socket().use { socket ->
                socket.connect(InetSocketAddress("127.0.0.1", 5555), 350)
                true
            }
        }.getOrDefault(false)

        val msg = when {
            adbEnabled && portOpen -> "ADB ve yerel shell portu (5555) aktif. Kamera/sistem servisleri için hazır."
            adbEnabled -> "USB Hata Ayıklama açık ancak port 5555 kapalı. Bilgisayardan 'adb tcpip 5555' gerekebilir."
            else -> "ADB (USB Hata Ayıklama) kapalı. Geliştirici Seçenekleri'nden açıp RSA onayını verin."
        }
        return Triple(adbEnabled, portOpen, msg)
    }

    fun probeBydAutoFramework(): BydProbeResult {
        val initLog = ensureInitialized()
        val (adbEnabled, adbPortOpen, adbMsg) = checkAdbStatus()

        val anyFound = listOfNotNull(statDevice, speedDevice, acDevice, gearboxDevice, carPropertyManager).isNotEmpty()
        if (!anyFound) {
            return BydProbeResult(
                isAvailable = false,
                batteryPercent = null,
                rangeKm = null,
                speedKmh = null,
                gear = null,
                acPowerOn = null,
                driverTempC = null,
                passengerTempC = null,
                fanLevel = null,
                diagnosticMessage = "BYD DiLink kütüphanesi bulunamadı ($initLog). Araç dışında iseniz GPS/OBD-II veya BYD Hesabı kullanın.",
                adbEnabled = adbEnabled,
                adbPortOpen = adbPortOpen,
                adbStatusMessage = adbMsg
            )
        }

        val soc = invokeDouble(statDevice, "getElecPercentageValue")
            ?.takeIf { it in 0.0..100.0 }?.toInt()
        val range = invokeInt(statDevice, "getElecDrivingRangeValue")
            ?.takeIf { it in 0..1200 }
        var speedVal = invokeDouble(speedDevice, "getCurrentSpeed")
            ?.takeIf { it in 0.0..260.0 }?.toInt()

        if (speedVal == null && carPropertyManager != null) {
            val speedMs = readCarFloatProperty(0x11600207)
            if (speedMs != null && speedMs in 0f..80f) {
                speedVal = (speedMs * 3.6f).roundToInt()
            }
        }

        val gear = invokeInt(gearboxDevice, "getGearboxAutoModeType")?.let { raw ->
            when (raw) {
                1 -> GearPosition.PARK
                2 -> GearPosition.REVERSE
                3 -> GearPosition.NEUTRAL
                4 -> GearPosition.DRIVE
                else -> null
            }
        }

        val acStart = invokeInt(acDevice, "getAcStartState")?.let { it == 1 }
        val driverTemp = invokeInt(acDevice, "getTemprature", 1)?.takeIf { it in 15..34 }?.toDouble()
        val passengerTemp = invokeInt(acDevice, "getTemprature", 2)?.takeIf { it in 15..34 }?.toDouble()
        val fan = invokeInt(acDevice, "getAcWindLevel")?.takeIf { it in 0..7 }

        val msg = buildString {
            append("BYD DiLink köprüsü aktif")
            if (initLog.isNotEmpty()) append(" ($initLog)")
            val missing = mutableListOf<String>()
            if (soc == null) missing.add("Batarya")
            if (speedVal == null) missing.add("Hız")
            if (driverTemp == null) missing.add("Klima")
            if (missing.isNotEmpty()) {
                append(" · Eksik: ${missing.joinToString(", ")}")
            }
        }

        return BydProbeResult(
            isAvailable = true,
            batteryPercent = soc,
            rangeKm = range,
            speedKmh = speedVal,
            gear = gear,
            acPowerOn = acStart,
            driverTempC = driverTemp,
            passengerTempC = passengerTemp,
            fanLevel = fan,
            diagnosticMessage = msg,
            adbEnabled = adbEnabled,
            adbPortOpen = adbPortOpen,
            adbStatusMessage = adbMsg
        )
    }

    fun setAcPower(on: Boolean): BydWriteResult {
        ensureInitialized()
        val dev = acDevice ?: return BydWriteResult.Unavailable
        return invokeWrite(dev, if (on) "start" else "stop", arrayOf(Int::class.javaPrimitiveType!!), arrayOf(0))
    }

    fun setAcTemperature(area: Int, tempC: Int): BydWriteResult {
        ensureInitialized()
        val dev = acDevice ?: return BydWriteResult.Unavailable
        val safeTemp = tempC.coerceIn(17, 33)
        return invokeWrite(
            dev,
            "setAcTemperature",
            arrayOf(Int::class.javaPrimitiveType!!, Int::class.javaPrimitiveType!!, Int::class.javaPrimitiveType!!, Int::class.javaPrimitiveType!!),
            arrayOf(area, safeTemp, 0, 1)
        )
    }

    fun setAcWindLevel(level: Int): BydWriteResult {
        ensureInitialized()
        val dev = acDevice ?: return BydWriteResult.Unavailable
        val safeLevel = level.coerceIn(1, 7)
        val res = invokeWrite(
            dev,
            "setAcWindLevel",
            arrayOf(Int::class.javaPrimitiveType!!, Int::class.javaPrimitiveType!!),
            arrayOf(0, safeLevel)
        )
        if (res is BydWriteResult.Success || res is BydWriteResult.PermissionDenied) return res
        return invokeWrite(dev, "setAcWindLevel", arrayOf(Int::class.javaPrimitiveType!!), arrayOf(safeLevel))
    }

    private fun readCarFloatProperty(propId: Int): Float? {
        val mgr = carPropertyManager ?: return null
        return try {
            val m = mgr.javaClass.getMethod("getFloatProperty", Int::class.javaPrimitiveType, Int::class.javaPrimitiveType)
            (m.invoke(mgr, propId, 0) as? Number)?.toFloat()
        } catch (_: Throwable) {
            null
        }
    }

    private fun invokeInt(target: Any?, methodName: String, vararg args: Int): Int? {
        if (target == null) return null
        return try {
            val paramTypes = Array<Class<*>>(args.size) { Int::class.javaPrimitiveType!! }
            val boxedArgs = Array<Any>(args.size) { idx -> args[idx] }
            val method = target.javaClass.getMethod(methodName, *paramTypes)
            (method.invoke(target, *boxedArgs) as? Number)?.toInt()
        } catch (_: Throwable) {
            null
        }
    }

    private fun invokeDouble(target: Any?, methodName: String): Double? {
        if (target == null) return null
        return try {
            val method = target.javaClass.getMethod(methodName)
            (method.invoke(target) as? Number)?.toDouble()
        } catch (_: Throwable) {
            null
        }
    }

    private fun invokeWrite(
        target: Any,
        methodName: String,
        paramTypes: Array<Class<*>>,
        args: Array<Any>
    ): BydWriteResult {
        return try {
            val method = target.javaClass.getMethod(methodName, *paramTypes)
            method.invoke(target, *args)
            BydWriteResult.Success
        } catch (ite: InvocationTargetException) {
            val cause = ite.targetException ?: ite
            if (cause is SecurityException) {
                BydWriteResult.PermissionDenied("BYD sistem izni gerekli — ADB veya BYD imzası olmadan engellendi")
            } else {
                BydWriteResult.Failed(cause.message ?: cause.javaClass.simpleName)
            }
        } catch (se: SecurityException) {
            BydWriteResult.PermissionDenied("BYD sistem izni gerekli — ADB veya BYD imzası olmadan engellendi")
        } catch (t: Throwable) {
            BydWriteResult.Failed(t.message ?: t.javaClass.simpleName)
        }
    }

    @SuppressLint("MissingPermission")
    fun listPairedBluetoothDevices(hasPermission: Boolean): List<ObdDeviceInfo> {
        if (!hasPermission) return emptyList()
        val manager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager ?: return emptyList()
        val adapter = manager.adapter ?: return emptyList()
        return runCatching {
            adapter.bondedDevices.orEmpty().map { dev ->
                ObdDeviceInfo(
                    name = dev.name ?: "Bluetooth Cihazı",
                    address = dev.address
                )
            }.sortedByDescending {
                val n = it.name.lowercase()
                n.contains("obd") || n.contains("elm") || n.contains("vlink") || n.contains("car")
            }
        }.getOrDefault(emptyList())
    }

    @SuppressLint("MissingPermission")
    suspend fun connectObd(address: String): Result<String> = withContext(Dispatchers.IO) {
        disconnectObd()
        runCatching {
            val manager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
                ?: error("Bluetooth servisi bulunamadı")
            val adapter = manager.adapter ?: error("Bluetooth adaptörü yok")
            val device = adapter.getRemoteDevice(address)
            val socket = device.createRfcommSocketToServiceRecord(sppUuid)
            runCatching { adapter.cancelDiscovery() }
            socket.connect()
            obdSocket = socket

            val out = socket.outputStream
            val inp = socket.inputStream
            sendAtCommand(out, inp, "ATZ")
            sendAtCommand(out, inp, "ATE0")
            sendAtCommand(out, inp, "ATL0")
            sendAtCommand(out, inp, "ATSP0")
            device.name ?: address
        }
    }

    suspend fun pollObdOnce(): ObdTelemetryReading? = withContext(Dispatchers.IO) {
        val sock = obdSocket ?: return@withContext null
        if (!sock.isConnected) return@withContext null
        runCatching {
            val out = sock.outputStream
            val inp = sock.inputStream
            val speed = parseObdSingleBytePid(sendAtCommand(out, inp, "010D"), "41 0D")
            val socRaw = parseObdSingleBytePid(sendAtCommand(out, inp, "015B"), "41 5B")
            val soc = socRaw?.let { ((it * 100f) / 255f).roundToInt().coerceIn(0, 100) }
            val tempRaw = parseObdSingleBytePid(sendAtCommand(out, inp, "0105"), "41 05")
            val tempC = tempRaw?.let { it - 40 }
            val volt = parseObdVoltage(sendAtCommand(out, inp, "0142"))
            ObdTelemetryReading(
                speedKmh = speed,
                batteryPercent = soc,
                moduleVoltageV = volt,
                tempC = tempC
            )
        }.getOrNull()
    }

    fun isObdConnected(): Boolean = runCatching { obdSocket?.isConnected == true }.getOrDefault(false)

    fun disconnectObd() {
        runCatching { obdSocket?.close() }
        obdSocket = null
    }

    private fun sendAtCommand(out: OutputStream, inp: InputStream, cmd: String): String {
        out.write("$cmd\r".toByteArray())
        out.flush()
        val sb = StringBuilder()
        val deadline = System.currentTimeMillis() + 1200L
        while (System.currentTimeMillis() < deadline) {
            if (inp.available() > 0) {
                val ch = inp.read()
                if (ch == -1 || ch.toChar() == '>') break
                sb.append(ch.toChar())
            } else {
                Thread.sleep(20)
            }
        }
        return sb.toString().trim()
    }

    private fun parseObdSingleBytePid(response: String, expectedPrefix: String): Int? {
        val normalized = response.replace("\r", " ").replace("\n", " ").uppercase()
        val tokens = normalized.split(Regex("\\s+")).filter { it.isNotBlank() }
        val prefixParts = expectedPrefix.split(" ")
        for (i in 0 until tokens.size - 2) {
            if (tokens[i] == prefixParts[0] && tokens[i + 1] == prefixParts[1]) {
                return tokens[i + 2].toIntOrNull(16)
            }
        }
        return null
    }

    private fun parseObdVoltage(response: String): Double? {
        val normalized = response.replace("\r", " ").replace("\n", " ").uppercase()
        val tokens = normalized.split(Regex("\\s+")).filter { it.isNotBlank() }
        for (i in 0 until tokens.size - 3) {
            if (tokens[i] == "41" && tokens[i + 1] == "42") {
                val a = tokens[i + 2].toIntOrNull(16) ?: return null
                val b = tokens[i + 3].toIntOrNull(16) ?: return null
                return ((a * 256 + b) / 1000.0)
            }
        }
        return null
    }
}
