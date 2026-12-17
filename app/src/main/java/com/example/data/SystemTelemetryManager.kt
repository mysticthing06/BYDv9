package com.example.data

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.media.AudioManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Looper
import android.os.SystemClock
import android.provider.Settings
import android.speech.RecognizerIntent
import android.view.KeyEvent
import androidx.core.content.ContextCompat
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlin.math.roundToInt

data class GpsReading(
    val latitude: Double,
    val longitude: Double,
    val speedKmh: Int,
    val provider: String
)

class SystemTelemetryManager(private val context: Context) {

    private val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
    private val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    private val bluetoothManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager

    fun hasLocationPermission(): Boolean {
        val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    fun hasBluetoothConnectPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_CONNECT) ==
                PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun getNetworkStatus(): Pair<Boolean, String> {
        val cm = connectivityManager ?: return false to "ÇEVRİMDIŞI"
        val network = cm.activeNetwork ?: return false to "ÇEVRİMDIŞI"
        val caps = cm.getNetworkCapabilities(network) ?: return false to "ÇEVRİMDIŞI"
        return when {
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> true to "WI-FI"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> true to "4G/5G"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> true to "ETH"
            else -> true to "AĞ"
        }
    }

    fun getBluetoothStatusLabel(): String {
        val adapter = bluetoothManager?.adapter ?: return "BT YOK"
        return try {
            if (adapter.isEnabled) "BT AÇIK" else "BT KAPALI"
        } catch (_: SecurityException) {
            "BT İZİN"
        }
    }

    fun getCurrentMediaVolumePercent(): Int {
        val am = audioManager ?: return 50
        val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        val cur = am.getStreamVolume(AudioManager.STREAM_MUSIC)
        return ((cur.toFloat() / max.toFloat()) * 100f).roundToInt().coerceIn(0, 100)
    }

    fun setMediaVolumePercent(percent: Int): Int {
        val am = audioManager ?: return percent
        val clamped = percent.coerceIn(0, 100)
        val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        val target = ((clamped / 100f) * max).roundToInt().coerceIn(0, max)
        runCatching {
            am.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0)
        }
        return getCurrentMediaVolumePercent()
    }

    fun dispatchMediaKey(keyCode: Int) {
        val am = audioManager ?: return
        val now = SystemClock.uptimeMillis()
        runCatching {
            am.dispatchMediaKeyEvent(KeyEvent(now, now, KeyEvent.ACTION_DOWN, keyCode, 0))
            am.dispatchMediaKeyEvent(KeyEvent(now, now, KeyEvent.ACTION_UP, keyCode, 0))
        }
    }

    @SuppressLint("MissingPermission")
    fun gpsUpdatesFlow(): Flow<GpsReading> = callbackFlow {
        if (!hasLocationPermission() || locationManager == null) {
            close()
            return@callbackFlow
        }

        val emitLocation: (Location) -> Unit = { loc ->
            val kmh = if (loc.hasSpeed()) (loc.speed * 3.6f).roundToInt().coerceAtLeast(0) else 0
            trySend(
                GpsReading(
                    latitude = loc.latitude,
                    longitude = loc.longitude,
                    speedKmh = kmh,
                    provider = loc.provider ?: "gps"
                )
            )
        }

        // Emit last known location immediately if available
        val bestLast = listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)
            .mapNotNull { provider -> runCatching { locationManager.getLastKnownLocation(provider) }.getOrNull() }
            .maxByOrNull { it.time }
        if (bestLast != null) emitLocation(bestLast)

        val listener = object : LocationListener {
            override fun onLocationChanged(location: Location) {
                emitLocation(location)
            }

            @Deprecated("Deprecated in Java")
            override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
            override fun onProviderEnabled(provider: String) {}
            override fun onProviderDisabled(provider: String) {}
        }

        val providers = listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)
            .filter { runCatching { locationManager.isProviderEnabled(it) }.getOrDefault(false) }

        providers.forEach { provider ->
            runCatching {
                locationManager.requestLocationUpdates(
                    provider,
                    1500L,
                    2f,
                    listener,
                    Looper.getMainLooper()
                )
            }
        }

        awaitClose {
            runCatching { locationManager.removeUpdates(listener) }
        }
    }

    // Real Android Intents to launch tablet navigation, Spotify, Bluetooth, Voice, and BYD 360 Camera
    fun openExternalNavigation(lat: Double, lon: Double, label: String): Boolean {
        val encodedLabel = Uri.encode(label)
        val navIntent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("google.navigation:q=$lat,$lon")
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

        val geoIntent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("geo:$lat,$lon?q=$lat,$lon($encodedLabel)")
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

        val webMapsIntent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("https://www.openstreetmap.org/?mlat=$lat&mlon=$lon#map=16/$lat/$lon")
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

        return tryStartActivity(navIntent) || tryStartActivity(geoIntent) || tryStartActivity(webMapsIntent)
    }

    fun openSpotifyApp(): Boolean {
        val launch = context.packageManager.getLaunchIntentForPackage("com.spotify.music")
            ?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        if (launch != null && tryStartActivity(launch)) return true

        val web = Intent(Intent.ACTION_VIEW, Uri.parse("https://open.spotify.com"))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return tryStartActivity(web)
    }

    fun openBluetoothSettings(): Boolean {
        val intent = Intent(Settings.ACTION_BLUETOOTH_SETTINGS)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return tryStartActivity(intent)
    }

    fun openVoiceAssistant(): Boolean {
        val handsFree = Intent(RecognizerIntent.ACTION_VOICE_SEARCH_HANDS_FREE)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        val voiceCmd = Intent(Intent.ACTION_VOICE_COMMAND)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return tryStartActivity(handsFree) || tryStartActivity(voiceCmd)
    }

    fun tryOpenByd360Camera(): Boolean {
        val pkg = context.packageManager.getLaunchIntentForPackage("com.byd.avc")
            ?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return pkg != null && tryStartActivity(pkg)
    }

    private fun tryStartActivity(intent: Intent): Boolean {
        return runCatching {
            if (intent.resolveActivity(context.packageManager) != null) {
                context.startActivity(intent)
                true
            } else {
                false
            }
        }.getOrDefault(false)
    }
}
