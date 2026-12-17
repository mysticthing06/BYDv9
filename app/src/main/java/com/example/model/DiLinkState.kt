package com.example.model

import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

enum class DiLinkDestination(
    val title: String,
    val shortTitle: String
) {
    HOME("Ana Ekran", "Ana"),
    NAVIGATION("Navigasyon", "Harita"),
    CLIMATE("Klima", "Klima"),
    CHARGING("Şarj", "Şarj"),
    MEDIA("Medya", "Medya"),
    VEHICLE("Araç", "Araç")
}

enum class VehicleSubView(val label: String) {
    CLUSTER("Sürücü Gösterge"),
    MOBILE("Mobil Uygulama")
}

enum class DrivingMode(val label: String) {
    ECO("ECO"),
    NORMAL("NORMAL"),
    SPORT("SPORT")
}

enum class GearPosition(val symbol: String) {
    PARK("P"),
    REVERSE("R"),
    NEUTRAL("N"),
    DRIVE("D")
}

enum class NavFilter(val label: String) {
    ALL("Tümü"),
    FAST_DC("Hızlı Şarj"),
    SAVED("Kayıtlı")
}

enum class MediaSource(val label: String) {
    FM_RADIO("Canlı Radyo"),
    USB("USB / Dosya"),
    SPOTIFY("Spotify"),
    BLUETOOTH("Bluetooth")
}

enum class SoundProfile(val label: String) {
    STANDARD("Standart"),
    DRIVER_FOCUS("Sürücü Odak"),
    BASS_BOOST("Bas Vurgulu")
}

enum class TelemetrySource(val label: String) {
    GPS_LIVE("GPS CANLI"),
    OBD_CONNECTED("OBD-II CANLI"),
    BYD_SYSTEM("BYD DiLink"),
    MANUAL_CALIBRATED("MANUEL KALİBRE")
}

data class ChargingStop(
    val id: String,
    val name: String,
    val operator: String,
    val powerKw: Int,
    val distanceKm: Double,
    val availableSockets: Int,
    val totalSockets: Int,
    val latitude: Double,
    val longitude: Double,
    val isAddedToRoute: Boolean = false,
    val isLiveOsm: Boolean = false
)

data class PlaceSearchResult(
    val id: String,
    val name: String,
    val subtitle: String,
    val latitude: Double,
    val longitude: Double,
    val distanceKm: Double,
    val etaMinutes: Int
)

data class SavedDestination(
    val id: String,
    val name: String,
    val etaMinutes: Int,
    val distanceKm: Double,
    val arrivalSocPercent: Int,
    val nextInstruction: String,
    val nextDistanceMeters: Int,
    val latitude: Double,
    val longitude: Double
)

data class MediaTrack(
    val id: String,
    val indexLabel: String,
    val title: String,
    val artist: String,
    val album: String,
    val durationLabel: String,
    val durationSeconds: Int,
    val source: MediaSource = MediaSource.FM_RADIO,
    val streamUrl: String? = null,
    val contentUri: String? = null,
    val isLiveStream: Boolean = false,
    val isFavorite: Boolean = false
)

data class ObdDeviceInfo(
    val name: String,
    val address: String
)

data class DiLinkUiState(
    val activeDestination: DiLinkDestination = DiLinkDestination.HOME,
    val vehicleSubView: VehicleSubView = VehicleSubView.CLUSTER,
    val isDarkMode: Boolean = false,
    // Real System & Environment Telemetry
    val currentTime: String = "--:--",
    val networkLabel: String = "BAĞLANIYOR",
    val isOnline: Boolean = true,
    val bluetoothStatusLabel: String = "BT",
    val hasLocationPermission: Boolean = false,
    val hasBluetoothPermission: Boolean = false,
    val isGpsActive: Boolean = false,
    val currentLat: Double = 41.0082,
    val currentLon: Double = 28.9784,
    val currentAddressLabel: String = "Konum bekleniyor (GPS izni verin)",
    val outsideTempC: Int? = null,
    val weatherConditionLabel: String = "Canlı hava bekleniyor",
    // Vehicle & Telemetry Bridge
    val telemetrySource: TelemetrySource = TelemetrySource.MANUAL_CALIBRATED,
    val bydSystemApiAvailable: Boolean = false,
    val bydBridgeDiagnostic: String = "BYD sistem servisi kontrol ediliyor...",
    val adbEnabled: Boolean = false,
    val adbPortOpen: Boolean = false,
    val adbStatusMessage: String = "ADB durumu kontrol edilmedi",
    val pairedObdDevices: List<ObdDeviceInfo> = emptyList(),
    val connectedObdDeviceName: String? = null,
    val isObdConnecting: Boolean = false,
    val showDiagnosticsSheet: Boolean = false,
    val gearPosition: GearPosition = GearPosition.PARK,
    val drivingMode: DrivingMode = DrivingMode.NORMAL,
    val batteryPercent: Int = 78,
    val rangeKm: Int = 385,
    val avgConsumptionKwh: Double = 14.8,
    val batteryTempC: Int = 26,
    val chargeLimitPercent: Int = 90,
    val isChargingActive: Boolean = false,
    val isChargePortLocked: Boolean = true,
    val instantChargeKw: Int = 0,
    val chargeVoltageV: Int = 408,
    val chargeCurrentA: Int = 0,
    val addedEnergyKwh: Double = 0.0,
    val acCurrentLimitAmps: Int = 32,
    val batteryPreheating: Boolean = false,
    val scheduledNightCharge: Boolean = false,
    val v2lOutputEnabled: Boolean = false,
    // Navigation state (live OSM + GPS)
    val activeRouteName: String = "Hedef Seçin",
    val activeRouteLat: Double = 41.0782,
    val activeRouteLon: Double = 29.0112,
    val activeRouteDistanceKm: Double = 0.0,
    val activeRouteEtaMin: Int = 0,
    val activeRouteArrivalTime: String = "--:--",
    val activeRouteArrivalSoc: Int = 78,
    val nextTurnDistance: String = "--",
    val nextTurnDirection: String = "Harita veya arama üzerinden hedef seçin",
    val followingStep: String = "Gerçek rota için Navigasyonu Başlat'a dokunun",
    val isRouteActive: Boolean = false,
    val isVoiceGuidanceOn: Boolean = true,
    val mapZoomLevel: Int = 15,
    val navSearchQuery: String = "",
    val isSearchingPlaces: Boolean = false,
    val isLoadingStations: Boolean = false,
    val stationsSourceLabel: String = "Örnek İstasyonlar",
    val placeSearchResults: List<PlaceSearchResult> = emptyList(),
    val navFilter: NavFilter = NavFilter.ALL,
    val chargingStops: List<ChargingStop> = defaultChargingStops(),
    val savedDestinations: List<SavedDestination> = defaultSavedDestinations(),
    // Climate & Vehicle Hardware state
    val driverTempC: Double = 22.0,
    val passengerTempC: Double = 21.5,
    val driverSeatHeatLevel: Int = 0,
    val driverSeatCoolLevel: Int = 0,
    val passengerSeatHeatLevel: Int = 0,
    val passengerSeatCoolLevel: Int = 0,
    val fanLevel: Int = 3,
    val isAutoClimate: Boolean = true,
    val isAcOn: Boolean = true,
    val isSyncOn: Boolean = false,
    val isDefrostOn: Boolean = false,
    val isTrunkOpen: Boolean = false,
    val isChargeFlapOpen: Boolean = false,
    val isSunroofVenting: Boolean = false,
    val isDoorsLocked: Boolean = true,
    val autoFoldMirrors: Boolean = true,
    val highRegenBraking: Boolean = true,
    val autoLightsOn: Boolean = true,
    val isRemoteAcRunning: Boolean = false,
    // Media state (real MediaPlayer + AudioManager)
    val mediaSource: MediaSource = MediaSource.FM_RADIO,
    val soundProfile: SoundProfile = SoundProfile.DRIVER_FOCUS,
    val tracks: List<MediaTrack> = defaultRadioTracks(),
    val currentTrackIndex: Int = 0,
    val isPlaying: Boolean = false,
    val isMediaBuffering: Boolean = false,
    val isShuffle: Boolean = false,
    val isRepeat: Boolean = false,
    val playbackSeconds: Int = 0,
    val currentDurationSeconds: Int = 0,
    val cabinVolume: Int = 50,
    // Cluster telemetry
    val speedKmh: Int = 0,
    val speedLimitKmh: Int = 80,
    val accSpeedKmh: Int = 70,
    val instantPowerKw: Int = 0,
    val odometerKm: String = "12.480",
    // Feedback banner
    val statusBannerMessage: String? = null
) {
    val currentTrack: MediaTrack?
        get() = tracks.getOrNull(currentTrackIndex) ?: tracks.firstOrNull()
}

object StitchImages {
    const val ISTANBUL_ROUTE_MAP =
        "https://lh3.googleusercontent.com/aida/ALJJyrAiXEJ5xxXjydkwHRh6yyTXRzMOGup3W-0Uz4GC9sCdzFFyjFlRhBIdjuo8YjpSOkpE1ZbHAZkfpoqejBqhKh_qOGxLHwmaK9nikyRvWoywfV9lzJ9eb7mOju0VIV9ISVEDPAI2nyrWOLLOMCO31wJ02lWzLUKfBthT3qTvE9odbQ8JMn0LeB79OM9mmCvBeEnUsiGAF9rQ1l4J-VVA10wl8NzRwlvBIQtS28nkzqGAkdrmmAE7wio94NBtomg"
    const val ISTANBUL_NAV_WIDE =
        "https://lh3.googleusercontent.com/aida/ALJJyrA3pOcPISkA3pgPDyTjx_8-OAA3PiCOsl4wUFyA4VkvGou0IvGrKv8DfjY_CF2MfoMgJP0OHUuNxW03LSLWxOmdZrJybe5CJE4B85XMevXqpx61WvOt4jWyMZktKhxv7x6yD8vK6lRi4Ctb3DwPviR_Yy7Ljjt3rVmCA8uFVKY8g2DclbgqQzfK4XRM-KNi2IMJ5l8KJvBq5QOfcfvKktWin-E7O66N9SK94NRtRTKPLoeVQBzhuE-DFSEaZA"
    const val BYD_SEAL_U_STUDIO =
        "https://lh3.googleusercontent.com/aida/ALJJyrCdp9fuA3hya8x_6Hq84oXi-cpLIN_KgNqV3wTpUca5IszW6YIgG0qymcwGe7mR16gF28eyMDxZ4A2iZbwr2CEk6ArtfFgWksLGvLbeoaONEZLbng-cpBrbARiiP4mbw7WxvUTe2ldszoo6HQYt2_Kk49AckG2Ne566yErWkMOIdbRndepeazF5Tr5mhIpqqphCdq_oM2LSKWxVa4mXLE7GH1DjWQRpByh1SCKIb6m27M3wQVFSxeIMD1vgIw"
    const val ALBUM_COVER_STUDIO =
        "https://lh3.googleusercontent.com/aida/ALJJyrCmmYBqwcRSYiPZ11gBgHHzyAWn77kF9zDqNNMFepvrLAfgAmrPu2_DVrhAQl3N8069xrJKCmv3U-BOlatw3jGAiHAAhbm9FC9oax46QeERKrWpFgdCA9nKrzIZDr9Jd4o5qsqvp3gxxTrUHW3XYezV8Impu7ASUzGVW7IhM8hlembfZ4Pw9_1-q1iahDrlccnWifyAx-UNb7fy2BrGtEpeMxkgp0dOxzK76Cj2fsMhlna0RLXWlfzfJVvOQbk"
}

fun haversineKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
    val r = 6371.0
    val dLat = Math.toRadians(lat2 - lat1)
    val dLon = Math.toRadians(lon2 - lon1)
    val a = sin(dLat / 2) * sin(dLat / 2) +
        cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
        sin(dLon / 2) * sin(dLon / 2)
    val c = 2 * atan2(sqrt(a), sqrt(1 - a))
    return ((r * c) * 10.0).roundToInt() / 10.0
}

fun estimateDriveMinutes(distanceKm: Double): Int {
    if (distanceKm <= 0.1) return 1
    return ((distanceKm / 42.0) * 60.0).roundToInt().coerceAtLeast(2)
}

fun estimateRangeKm(batteryPercent: Int, mode: DrivingMode): Int {
    val baseWltp = 500.0
    val factor = when (mode) {
        DrivingMode.ECO -> 1.04
        DrivingMode.NORMAL -> 0.96
        DrivingMode.SPORT -> 0.86
    }
    return ((batteryPercent / 100.0) * baseWltp * factor).roundToInt().coerceAtLeast(0)
}

private fun defaultChargingStops() = listOf(
    ChargingStop("zes", "ZES Zorlu Center DC", "ZES", 150, 2.1, 4, 6, 41.0667, 29.0176, false),
    ChargingStop("esarj", "Eşarj Akasya AVM", "Eşarj", 120, 4.8, 2, 4, 41.0021, 29.0548, false),
    ChargingStop("trugo", "Trugo Kanyon AVM", "Trugo", 180, 13.5, 6, 6, 41.0785, 29.0112, false)
)

private fun defaultSavedDestinations() = listOf(
    SavedDestination(
        id = "home",
        name = "Ev (Kadıköy)",
        etaMinutes = 22,
        distanceKm = 16.4,
        arrivalSocPercent = 72,
        nextInstruction = "Kadıköy yönü",
        nextDistanceMeters = 350,
        latitude = 40.9906,
        longitude = 29.0292
    ),
    SavedDestination(
        id = "work",
        name = "Levent Ofis",
        etaMinutes = 18,
        distanceKm = 14.2,
        arrivalSocPercent = 74,
        nextInstruction = "Levent / Büyükdere Cd. yönü",
        nextDistanceMeters = 240,
        latitude = 41.0782,
        longitude = 29.0112
    )
)

fun defaultRadioTracks() = listOf(
    MediaTrack(
        id = "trt_fm",
        indexLabel = "01",
        title = "TRT FM · Canlı Yayın",
        artist = "TRT Ulusal Radyo",
        album = "Canlı İnternet Akışı",
        durationLabel = "CANLI",
        durationSeconds = 0,
        source = MediaSource.FM_RADIO,
        streamUrl = "https://trt.radyotvonline.net/trtfm",
        isLiveStream = true,
        isFavorite = true
    ),
    MediaTrack(
        id = "trt_radyo3",
        indexLabel = "02",
        title = "TRT Radyo 3 · Caz & Klasik",
        artist = "TRT Radyo",
        album = "Canlı İnternet Akışı",
        durationLabel = "CANLI",
        durationSeconds = 0,
        source = MediaSource.FM_RADIO,
        streamUrl = "https://trt.radyotvonline.net/trtradyo3",
        isLiveStream = true,
        isFavorite = false
    ),
    MediaTrack(
        id = "trt_nagme",
        indexLabel = "03",
        title = "TRT Nağme · Türk Sanat",
        artist = "TRT Radyo",
        album = "Canlı İnternet Akışı",
        durationLabel = "CANLI",
        durationSeconds = 0,
        source = MediaSource.FM_RADIO,
        streamUrl = "https://trt.radyotvonline.net/trtnagme",
        isLiveStream = true,
        isFavorite = false
    ),
    MediaTrack(
        id = "trt_turku",
        indexLabel = "04",
        title = "TRT Türkü · Halk Müziği",
        artist = "TRT Radyo",
        album = "Canlı İnternet Akışı",
        durationLabel = "CANLI",
        durationSeconds = 0,
        source = MediaSource.FM_RADIO,
        streamUrl = "https://trt.radyotvonline.net/trtturku",
        isLiveStream = true,
        isFavorite = false
    )
)
