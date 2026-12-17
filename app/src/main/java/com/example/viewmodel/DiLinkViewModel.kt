package com.example.viewmodel

import android.app.Application
import android.net.Uri
import android.view.KeyEvent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import android.content.Intent
import android.provider.Settings
import com.example.data.BydVehicleBridge
import com.example.data.BydWriteResult
import com.example.data.CockpitPreferences
import com.example.data.MediaAudioController
import com.example.data.NetworkGeoWeatherService
import com.example.data.SystemTelemetryManager
import com.example.model.ChargingStop
import com.example.model.DiLinkDestination
import com.example.model.DiLinkUiState
import com.example.model.DrivingMode
import com.example.model.GearPosition
import com.example.model.MediaSource
import com.example.model.MediaTrack
import com.example.model.NavFilter
import com.example.model.PlaceSearchResult
import com.example.model.SavedDestination
import com.example.model.SoundProfile
import com.example.model.TelemetrySource
import com.example.model.VehicleSubView
import com.example.model.defaultRadioTracks
import com.example.model.estimateDriveMinutes
import com.example.model.estimateRangeKm
import com.example.model.haversineKm
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

class DiLinkViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = CockpitPreferences(application)
    private val telemetry = SystemTelemetryManager(application)
    private val geoWeather = NetworkGeoWeatherService()
    private val audioController = MediaAudioController(application)
    private val bydBridge = BydVehicleBridge(application)

    private val _uiState = MutableStateFlow(DiLinkUiState())
    val uiState: StateFlow<DiLinkUiState> = _uiState.asStateFlow()

    private val usbTracks = mutableListOf<MediaTrack>()
    private val radioTracks = defaultRadioTracks()

    private var gpsJob: Job? = null
    private var obdJob: Job? = null
    private var bydPollJob: Job? = null
    private var lastGeoFetchLat: Double? = null
    private var lastGeoFetchLon: Double? = null
    private var lastGeoFetchTimeMs: Long = 0L

    init {
        loadPersistedPreferences()
        refreshSystemStatus()
        probeBydBridge()
        startClockAndPlaybackLoop()
        if (telemetry.hasLocationPermission()) {
            startGpsUpdates()
        }
    }

    private fun loadPersistedPreferences() {
        viewModelScope.launch {
            val saved = prefs.settingsFlow.first()
            val updatedSavedDestinations = listOf(
                SavedDestination(
                    id = "home",
                    name = saved.homeName,
                    etaMinutes = 20,
                    distanceKm = 12.0,
                    arrivalSocPercent = (saved.batteryPercent - 4).coerceAtLeast(1),
                    nextInstruction = "Hedef yönü",
                    nextDistanceMeters = 350,
                    latitude = saved.homeLat,
                    longitude = saved.homeLon
                ),
                SavedDestination(
                    id = "work",
                    name = saved.workName,
                    etaMinutes = 18,
                    distanceKm = 10.5,
                    arrivalSocPercent = (saved.batteryPercent - 3).coerceAtLeast(1),
                    nextInstruction = "Hedef yönü",
                    nextDistanceMeters = 240,
                    latitude = saved.workLat,
                    longitude = saved.workLon
                )
            )
            _uiState.update {
                it.copy(
                    isDarkMode = saved.isDarkMode,
                    batteryPercent = saved.batteryPercent,
                    rangeKm = estimateRangeKm(saved.batteryPercent, saved.drivingMode),
                    chargeLimitPercent = saved.chargeLimitPercent,
                    acCurrentLimitAmps = saved.acCurrentLimitAmps,
                    drivingMode = saved.drivingMode,
                    soundProfile = saved.soundProfile,
                    savedDestinations = updatedSavedDestinations
                )
            }
        }
    }

    private fun startClockAndPlaybackLoop() {
        viewModelScope.launch {
            val timeFmt = SimpleDateFormat("HH:mm", Locale.getDefault())
            while (true) {
                val nowStr = timeFmt.format(Date())
                val (online, netLabel) = telemetry.getNetworkStatus()
                val btLabel = telemetry.getBluetoothStatusLabel()
                val vol = telemetry.getCurrentMediaVolumePercent()

                val activePos = if (audioController.isActivelyPlaying()) {
                    audioController.currentPositionSeconds()
                } else {
                    _uiState.value.playbackSeconds
                }

                _uiState.update { state ->
                    state.copy(
                        currentTime = nowStr,
                        isOnline = online,
                        networkLabel = netLabel,
                        bluetoothStatusLabel = btLabel,
                        cabinVolume = vol,
                        playbackSeconds = activePos,
                        hasLocationPermission = telemetry.hasLocationPermission(),
                        hasBluetoothPermission = telemetry.hasBluetoothConnectPermission()
                    )
                }
                delay(1000L)
            }
        }
    }

    fun refreshSystemStatus() {
        val hasLoc = telemetry.hasLocationPermission()
        val hasBt = telemetry.hasBluetoothConnectPermission()
        val (online, netLabel) = telemetry.getNetworkStatus()
        val btLabel = telemetry.getBluetoothStatusLabel()
        val paired = bydBridge.listPairedBluetoothDevices(hasBt)
        val vol = telemetry.getCurrentMediaVolumePercent()

        _uiState.update {
            it.copy(
                hasLocationPermission = hasLoc,
                hasBluetoothPermission = hasBt,
                isOnline = online,
                networkLabel = netLabel,
                bluetoothStatusLabel = btLabel,
                pairedObdDevices = paired,
                cabinVolume = vol
            )
        }
    }

    fun onPermissionsUpdated() {
        refreshSystemStatus()
        if (telemetry.hasLocationPermission()) {
            startGpsUpdates()
            _uiState.update { it.copy(statusBannerMessage = "GPS ve canlı konum servisleri etkinleştirildi") }
        }
    }

    fun startGpsUpdates() {
        if (!telemetry.hasLocationPermission()) return
        gpsJob?.cancel()
        gpsJob = viewModelScope.launch {
            telemetry.gpsUpdatesFlow().collect { reading ->
                _uiState.update { state ->
                    val updatedSaved = state.savedDestinations.map { dest ->
                        val dKm = haversineKm(reading.latitude, reading.longitude, dest.latitude, dest.longitude)
                        val eta = estimateDriveMinutes(dKm)
                        val socDrop = ((dKm * state.avgConsumptionKwh) / 87.0).roundToInt()
                        dest.copy(
                            distanceKm = dKm,
                            etaMinutes = eta,
                            arrivalSocPercent = (state.batteryPercent - socDrop).coerceIn(1, 100)
                        )
                    }
                    val updatedStops = state.chargingStops.map { stop ->
                        val dKm = haversineKm(reading.latitude, reading.longitude, stop.latitude, stop.longitude)
                        stop.copy(distanceKm = dKm)
                    }.sortedBy { it.distanceKm }

                    val routeDist = if (state.isRouteActive) {
                        haversineKm(reading.latitude, reading.longitude, state.activeRouteLat, state.activeRouteLon)
                    } else state.activeRouteDistanceKm
                    val routeEta = if (state.isRouteActive) estimateDriveMinutes(routeDist) else state.activeRouteEtaMin
                    val routeArrivalSoc = if (state.isRouteActive) {
                        (state.batteryPercent - ((routeDist * state.avgConsumptionKwh) / 87.0).roundToInt()).coerceIn(1, 100)
                    } else state.activeRouteArrivalSoc

                    val nextSource = when {
                        state.connectedObdDeviceName != null -> TelemetrySource.OBD_CONNECTED
                        state.bydSystemApiAvailable -> TelemetrySource.BYD_SYSTEM
                        else -> TelemetrySource.GPS_LIVE
                    }

                    state.copy(
                        isGpsActive = true,
                        currentLat = reading.latitude,
                        currentLon = reading.longitude,
                        speedKmh = if (state.connectedObdDeviceName != null) state.speedKmh else reading.speedKmh,
                        telemetrySource = nextSource,
                        savedDestinations = updatedSaved,
                        chargingStops = updatedStops,
                        activeRouteDistanceKm = routeDist,
                        activeRouteEtaMin = routeEta,
                        activeRouteArrivalTime = computeArrivalTime(routeEta),
                        activeRouteArrivalSoc = routeArrivalSoc
                    )
                }

                maybeRefreshGeoAndStations(reading.latitude, reading.longitude, force = false)
            }
        }
    }

    private fun maybeRefreshGeoAndStations(lat: Double, lon: Double, force: Boolean) {
        val now = System.currentTimeMillis()
        val prevLat = lastGeoFetchLat
        val prevLon = lastGeoFetchLon
        val movedKm = if (prevLat != null && prevLon != null) haversineKm(prevLat, prevLon, lat, lon) else 999.0
        if (!force && movedKm < 0.8 && (now - lastGeoFetchTimeMs) < 120_000L) return

        lastGeoFetchLat = lat
        lastGeoFetchLon = lon
        lastGeoFetchTimeMs = now

        viewModelScope.launch {
            val weather = geoWeather.fetchLiveWeather(lat, lon)
            val address = geoWeather.reverseGeocode(lat, lon)
            _uiState.update { state ->
                state.copy(
                    outsideTempC = weather?.temperatureC ?: state.outsideTempC,
                    weatherConditionLabel = weather?.conditionLabel ?: state.weatherConditionLabel,
                    currentAddressLabel = address ?: String.format(Locale.US, "%.4f, %.4f", lat, lon)
                )
            }
        }
        refreshNearbyChargingStations(lat, lon)
    }

    fun refreshNearbyChargingStations(
        lat: Double = _uiState.value.currentLat,
        lon: Double = _uiState.value.currentLon
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingStations = true) }
            val liveStops = geoWeather.fetchNearbyChargingStations(lat, lon)
            _uiState.update { state ->
                if (liveStops.isNotEmpty()) {
                    val addedIds = state.chargingStops.filter { it.isAddedToRoute }.map { it.id }.toSet()
                    state.copy(
                        isLoadingStations = false,
                        chargingStops = liveStops.map { it.copy(isAddedToRoute = it.id in addedIds) },
                        stationsSourceLabel = "Canlı OpenStreetMap (${liveStops.size})"
                    )
                } else {
                    state.copy(
                        isLoadingStations = false,
                        stationsSourceLabel = "Örnek Liste (Ağ/İstasyon Bulunamadı)"
                    )
                }
            }
        }
    }

    fun probeBydBridge() {
        viewModelScope.launch {
            val result = bydBridge.probeBydAutoFramework()
            _uiState.update { state ->
                val soc = result.batteryPercent ?: state.batteryPercent
                val range = result.rangeKm ?: estimateRangeKm(soc, state.drivingMode)
                state.copy(
                    bydSystemApiAvailable = result.isAvailable,
                    bydBridgeDiagnostic = result.diagnosticMessage,
                    adbEnabled = result.adbEnabled,
                    adbPortOpen = result.adbPortOpen,
                    adbStatusMessage = result.adbStatusMessage,
                    batteryPercent = soc,
                    rangeKm = range,
                    speedKmh = result.speedKmh ?: state.speedKmh,
                    gearPosition = result.gear ?: state.gearPosition,
                    driverTempC = result.driverTempC ?: state.driverTempC,
                    passengerTempC = result.passengerTempC ?: state.passengerTempC,
                    fanLevel = result.fanLevel ?: state.fanLevel,
                    telemetrySource = if (result.isAvailable) TelemetrySource.BYD_SYSTEM else state.telemetrySource
                )
            }
            if (result.isAvailable && bydPollJob == null) {
                startBydPolling()
            }
        }
    }

    private fun startBydPolling() {
        bydPollJob?.cancel()
        bydPollJob = viewModelScope.launch {
            while (true) {
                delay(1500L)
                val result = bydBridge.probeBydAutoFramework()
                _uiState.update { state ->
                    val soc = result.batteryPercent ?: state.batteryPercent
                    val range = result.rangeKm ?: estimateRangeKm(soc, state.drivingMode)
                    state.copy(
                        bydSystemApiAvailable = result.isAvailable,
                        bydBridgeDiagnostic = result.diagnosticMessage,
                        adbEnabled = result.adbEnabled,
                        adbPortOpen = result.adbPortOpen,
                        adbStatusMessage = result.adbStatusMessage,
                        batteryPercent = soc,
                        rangeKm = range,
                        speedKmh = result.speedKmh ?: state.speedKmh,
                        gearPosition = result.gear ?: state.gearPosition,
                        driverTempC = result.driverTempC ?: state.driverTempC,
                        passengerTempC = result.passengerTempC ?: state.passengerTempC,
                        fanLevel = result.fanLevel ?: state.fanLevel
                    )
                }
            }
        }
    }

    private fun handleBydWrite(action: () -> BydWriteResult) {
        if (!_uiState.value.bydSystemApiAvailable) return
        viewModelScope.launch {
            when (val res = action()) {
                is BydWriteResult.PermissionDenied -> {
                    _uiState.update { it.copy(statusBannerMessage = res.reason) }
                }
                is BydWriteResult.Failed -> {
                    _uiState.update { it.copy(statusBannerMessage = "Araç komutu başarısız: ${res.reason}") }
                }
                else -> Unit
            }
        }
    }

    fun openAdbDeveloperSettings() {
        val ctx = getApplication<Application>()
        val devIntent = Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val fallbackIntent = Intent(Settings.ACTION_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { ctx.startActivity(devIntent) }.onFailure {
            runCatching { ctx.startActivity(fallbackIntent) }
        }
        _uiState.update {
            it.copy(statusBannerMessage = "Geliştirici Seçenekleri'nden USB Hata Ayıklama (ADB) açın ve RSA onayını verin")
        }
    }

    fun openBydAccountApp() {
        val ctx = getApplication<Application>()
        val launchIntent = ctx.packageManager.getLaunchIntentForPackage("com.byd.bydautolink")
        if (launchIntent != null) {
            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            runCatching { ctx.startActivity(launchIntent) }
        } else {
            val webIntent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse("https://play.google.com/store/apps/details?id=com.byd.bydautolink")
            ).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
            runCatching { ctx.startActivity(webIntent) }
        }
        _uiState.update {
            it.copy(statusBannerMessage = "Resmi BYD AUTO uygulaması üzerinden hesabınızla bulut erişimi sağlanır")
        }
    }

    fun connectObdDevice(address: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isObdConnecting = true, statusBannerMessage = "OBD-II adaptörüne bağlanılıyor...") }
            val res = bydBridge.connectObd(address)
            res.onSuccess { devName ->
                _uiState.update {
                    it.copy(
                        isObdConnecting = false,
                        connectedObdDeviceName = devName,
                        telemetrySource = TelemetrySource.OBD_CONNECTED,
                        statusBannerMessage = "OBD-II bağlandı: $devName"
                    )
                }
                startObdPolling()
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isObdConnecting = false,
                        connectedObdDeviceName = null,
                        statusBannerMessage = "OBD-II bağlantısı kurulamadı: ${err.localizedMessage ?: "Hata"}"
                    )
                }
            }
        }
    }

    fun disconnectObd() {
        obdJob?.cancel()
        bydBridge.disconnectObd()
        _uiState.update {
            it.copy(
                connectedObdDeviceName = null,
                telemetrySource = if (it.isGpsActive) TelemetrySource.GPS_LIVE else TelemetrySource.MANUAL_CALIBRATED,
                statusBannerMessage = "OBD-II bağlantısı kesildi"
            )
        }
    }

    private fun startObdPolling() {
        obdJob?.cancel()
        obdJob = viewModelScope.launch {
            while (bydBridge.isObdConnected()) {
                val reading = bydBridge.pollObdOnce()
                if (reading != null) {
                    _uiState.update { state ->
                        val nextSoc = reading.batteryPercent ?: state.batteryPercent
                        state.copy(
                            speedKmh = reading.speedKmh ?: state.speedKmh,
                            batteryPercent = nextSoc,
                            rangeKm = estimateRangeKm(nextSoc, state.drivingMode),
                            batteryTempC = reading.tempC ?: state.batteryTempC,
                            chargeVoltageV = reading.moduleVoltageV?.roundToInt() ?: state.chargeVoltageV
                        )
                    }
                }
                delay(2000L)
            }
        }
    }

    fun setCalibratedBatteryPercent(percent: Int) {
        val clamped = percent.coerceIn(1, 100)
        viewModelScope.launch { prefs.saveBatteryPercent(clamped) }
        _uiState.update {
            it.copy(
                batteryPercent = clamped,
                rangeKm = estimateRangeKm(clamped, it.drivingMode),
                statusBannerMessage = "Batarya seviyesi %$clamped olarak kalibre edildi"
            )
        }
    }

    fun setDiagnosticsSheetVisible(visible: Boolean) {
        if (visible) refreshSystemStatus()
        _uiState.update { it.copy(showDiagnosticsSheet = visible) }
    }

    fun selectDestination(destination: DiLinkDestination) {
        _uiState.update { it.copy(activeDestination = destination, statusBannerMessage = null) }
    }

    fun selectVehicleSubView(subView: VehicleSubView) {
        _uiState.update { it.copy(vehicleSubView = subView) }
    }

    fun toggleDarkMode() {
        val next = !_uiState.value.isDarkMode
        viewModelScope.launch { prefs.saveDarkMode(next) }
        _uiState.update { it.copy(isDarkMode = next) }
    }

    fun selectDrivingMode(mode: DrivingMode) {
        viewModelScope.launch { prefs.saveDrivingMode(mode) }
        _uiState.update {
            it.copy(
                drivingMode = mode,
                rangeKm = estimateRangeKm(it.batteryPercent, mode),
                statusBannerMessage = "Sürüş modu: ${mode.label}"
            )
        }
    }

    fun selectGear(gear: GearPosition) {
        _uiState.update {
            it.copy(gearPosition = gear, statusBannerMessage = "Gösterge vites seçimi: ${gear.symbol}")
        }
    }

    fun adjustDriverTemp(delta: Double) {
        var target = 22
        var sync = false
        _uiState.update {
            val next = (it.driverTempC + delta).coerceIn(16.0, 30.0)
            target = next.roundToInt()
            sync = it.isSyncOn
            if (sync) it.copy(driverTempC = next, passengerTempC = next) else it.copy(driverTempC = next)
        }
        handleBydWrite {
            val res = bydBridge.setAcTemperature(1, target)
            if (sync && res is BydWriteResult.Success) bydBridge.setAcTemperature(2, target) else res
        }
    }

    fun adjustPassengerTemp(delta: Double) {
        var target = 22
        _uiState.update {
            val next = (it.passengerTempC + delta).coerceIn(16.0, 30.0)
            target = next.roundToInt()
            it.copy(passengerTempC = next, isSyncOn = false)
        }
        handleBydWrite { bydBridge.setAcTemperature(2, target) }
    }

    fun cycleDriverSeatHeat() {
        _uiState.update {
            val next = (it.driverSeatHeatLevel + 1) % 4
            it.copy(driverSeatHeatLevel = next, driverSeatCoolLevel = 0)
        }
    }

    fun cycleDriverSeatCool() {
        _uiState.update {
            val next = (it.driverSeatCoolLevel + 1) % 4
            it.copy(driverSeatCoolLevel = next, driverSeatHeatLevel = 0)
        }
    }

    fun cyclePassengerSeatHeat() {
        _uiState.update {
            val next = (it.passengerSeatHeatLevel + 1) % 4
            it.copy(passengerSeatHeatLevel = next, passengerSeatCoolLevel = 0)
        }
    }

    fun cyclePassengerSeatCool() {
        _uiState.update {
            val next = (it.passengerSeatCoolLevel + 1) % 4
            it.copy(passengerSeatCoolLevel = next, passengerSeatHeatLevel = 0)
        }
    }

    fun setFanLevel(level: Int) {
        val safe = level.coerceIn(1, 7)
        _uiState.update { it.copy(fanLevel = safe, isAutoClimate = false) }
        handleBydWrite { bydBridge.setAcWindLevel(safe) }
    }

    fun toggleAutoClimate() {
        _uiState.update { it.copy(isAutoClimate = !it.isAutoClimate) }
    }

    fun toggleAc() {
        _uiState.update { it.copy(isAcOn = !it.isAcOn) }
    }

    fun toggleSync() {
        _uiState.update {
            val nextSync = !it.isSyncOn
            it.copy(
                isSyncOn = nextSync,
                passengerTempC = if (nextSync) it.driverTempC else it.passengerTempC
            )
        }
    }

    fun toggleDefrost() {
        _uiState.update { it.copy(isDefrostOn = !it.isDefrostOn) }
    }

    private fun hardwareNotice(label: String): String {
        return if (_uiState.value.bydSystemApiAvailable) {
            label
        } else {
            "$label (Not: Araç donanım kontrolü için BYD sistem izni gerekir)"
        }
    }

    fun toggleTrunk() {
        _uiState.update {
            val next = !it.isTrunkOpen
            val base = if (next) "Bagaj durumu: Açık" else "Bagaj durumu: Kapalı"
            it.copy(isTrunkOpen = next, statusBannerMessage = hardwareNotice(base))
        }
    }

    fun toggleChargeFlap() {
        _uiState.update {
            val next = !it.isChargeFlapOpen
            val base = if (next) "Şarj portu kapağı: Açık" else "Şarj portu kapağı: Kapalı"
            it.copy(isChargeFlapOpen = next, statusBannerMessage = hardwareNotice(base))
        }
    }

    fun toggleSunroofVent() {
        _uiState.update {
            val next = !it.isSunroofVenting
            val base = if (next) "Cam tavan: Havalandırma" else "Cam tavan: Kapalı"
            it.copy(isSunroofVenting = next, statusBannerMessage = hardwareNotice(base))
        }
    }

    fun toggleDoorsLocked() {
        _uiState.update {
            val next = !it.isDoorsLocked
            val base = if (next) "Kapı durumu: Kilitli" else "Kapı durumu: Açık"
            it.copy(isDoorsLocked = next, statusBannerMessage = hardwareNotice(base))
        }
    }

    fun triggerHornFlash() {
        _uiState.update {
            it.copy(statusBannerMessage = hardwareNotice("Korna ve flaşör komutu"))
        }
    }

    fun openByd360OrCluster() {
        val launched = telemetry.tryOpenByd360Camera()
        if (launched) {
            _uiState.update { it.copy(statusBannerMessage = "BYD 360° kamera açılıyor...") }
        } else {
            _uiState.update {
                it.copy(
                    activeDestination = DiLinkDestination.VEHICLE,
                    vehicleSubView = VehicleSubView.CLUSTER,
                    statusBannerMessage = "BYD 360° kamera uygulaması harici başlatmaya kapalı — Gösterge açıldı"
                )
            }
        }
    }

    fun triggerHiByd() {
        val launched = telemetry.openVoiceAssistant()
        _uiState.update {
            it.copy(
                statusBannerMessage = if (launched) {
                    "Sesli komut asistanı başlatıldı"
                } else {
                    "Tablet üzerinde uyumlu sesli asistan bulunamadı"
                }
            )
        }
    }

    fun toggleAutoFoldMirrors() {
        _uiState.update { it.copy(autoFoldMirrors = !it.autoFoldMirrors) }
    }

    fun toggleHighRegenBraking() {
        _uiState.update { it.copy(highRegenBraking = !it.highRegenBraking) }
    }

    fun toggleAutoLights() {
        _uiState.update { it.copy(autoLightsOn = !it.autoLightsOn) }
    }

    fun toggleRemoteAc() {
        _uiState.update {
            val next = !it.isRemoteAcRunning
            val base = if (next) "Uzaktan klima önizlemesi açık" else "Uzaktan klima kapalı"
            it.copy(isRemoteAcRunning = next, statusBannerMessage = hardwareNotice(base))
        }
    }

    // Charging actions
    fun setChargeLimit(limitPercent: Int) {
        viewModelScope.launch { prefs.saveChargeLimit(limitPercent) }
        _uiState.update { it.copy(chargeLimitPercent = limitPercent) }
    }

    fun toggleChargingSession() {
        _uiState.update {
            val next = !it.isChargingActive
            it.copy(
                isChargingActive = next,
                instantChargeKw = if (next) 118 else 0,
                chargeCurrentA = if (next) 286 else 0,
                statusBannerMessage = hardwareNotice(if (next) "Şarj oturumu takibi başlatıldı" else "Şarj takibi duraklatıldı")
            )
        }
    }

    fun toggleChargePortLock() {
        _uiState.update {
            val next = !it.isChargePortLocked
            it.copy(
                isChargePortLocked = next,
                statusBannerMessage = hardwareNotice(if (next) "Şarj portu kilitli" else "Şarj portu açık")
            )
        }
    }

    fun toggleBatteryPreheating() {
        _uiState.update { it.copy(batteryPreheating = !it.batteryPreheating) }
    }

    fun toggleScheduledNightCharge() {
        _uiState.update { it.copy(scheduledNightCharge = !it.scheduledNightCharge) }
    }

    fun toggleV2lOutput() {
        _uiState.update { it.copy(v2lOutputEnabled = !it.v2lOutputEnabled) }
    }

    fun setAcCurrentLimit(amps: Int) {
        viewModelScope.launch { prefs.saveAcAmps(amps) }
        _uiState.update { it.copy(acCurrentLimitAmps = amps) }
    }

    // Navigation & Live Search actions
    fun updateNavSearchQuery(query: String) {
        _uiState.update { it.copy(navSearchQuery = query) }
    }

    fun executePlaceSearch() {
        val query = _uiState.value.navSearchQuery.trim()
        if (query.length < 2) {
            _uiState.update { it.copy(placeSearchResults = emptyList()) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSearchingPlaces = true) }
            val state = _uiState.value
            val results = geoWeather.searchPlaces(query, state.currentLat, state.currentLon)
            _uiState.update {
                it.copy(
                    isSearchingPlaces = false,
                    placeSearchResults = results,
                    statusBannerMessage = if (results.isEmpty()) "Arama sonucu bulunamadı" else "${results.size} konum bulundu"
                )
            }
        }
    }

    fun selectPlaceSearchResult(place: PlaceSearchResult) {
        val state = _uiState.value
        val arrivalSoc = (state.batteryPercent - ((place.distanceKm * state.avgConsumptionKwh) / 87.0).roundToInt())
            .coerceIn(1, 100)
        _uiState.update {
            it.copy(
                activeRouteName = place.name,
                activeRouteLat = place.latitude,
                activeRouteLon = place.longitude,
                activeRouteDistanceKm = place.distanceKm,
                activeRouteEtaMin = place.etaMinutes,
                activeRouteArrivalTime = computeArrivalTime(place.etaMinutes),
                activeRouteArrivalSoc = arrivalSoc,
                nextTurnDistance = "${place.distanceKm} km",
                nextTurnDirection = place.subtitle,
                followingStep = "Navigasyonu Başlat ile harita uygulamasında yol tarifi açın",
                isRouteActive = true,
                statusBannerMessage = "Hedef seçildi: ${place.name} (${place.distanceKm} km)"
            )
        }
    }

    fun selectChargingStopAsRoute(stop: ChargingStop) {
        val state = _uiState.value
        val eta = estimateDriveMinutes(stop.distanceKm)
        val arrivalSoc = (state.batteryPercent - ((stop.distanceKm * state.avgConsumptionKwh) / 87.0).roundToInt())
            .coerceIn(1, 100)
        _uiState.update {
            it.copy(
                activeDestination = DiLinkDestination.NAVIGATION,
                activeRouteName = stop.name,
                activeRouteLat = stop.latitude,
                activeRouteLon = stop.longitude,
                activeRouteDistanceKm = stop.distanceKm,
                activeRouteEtaMin = eta,
                activeRouteArrivalTime = computeArrivalTime(eta),
                activeRouteArrivalSoc = arrivalSoc,
                nextTurnDistance = "${stop.distanceKm} km",
                nextTurnDirection = "${stop.operator} · ${stop.powerKw} kW Şarj İstasyonu",
                followingStep = "Navigasyonu Başlat ile istasyona yol tarifi açın",
                isRouteActive = true,
                statusBannerMessage = "Şarj istasyonu hedef seçildi: ${stop.name}"
            )
        }
    }

    fun saveCurrentLocationAsHome() {
        val state = _uiState.value
        val label = "Ev (${state.currentAddressLabel.substringBefore(",")})"
        viewModelScope.launch {
            prefs.saveHomeLocation(label, state.currentLat, state.currentLon)
        }
        _uiState.update { current ->
            val updated = current.savedDestinations.map {
                if (it.id == "home") {
                    it.copy(
                        name = label,
                        latitude = state.currentLat,
                        longitude = state.currentLon,
                        distanceKm = 0.0,
                        etaMinutes = 1
                    )
                } else it
            }
            current.copy(
                savedDestinations = updated,
                statusBannerMessage = "Mevcut GPS konumu Ev adresi olarak kaydedildi"
            )
        }
    }

    fun selectNavFilter(filter: NavFilter) {
        _uiState.update { it.copy(navFilter = filter) }
    }

    fun toggleChargingStopOnRoute(stopId: String) {
        _uiState.update { state ->
            val updated = state.chargingStops.map { stop ->
                if (stop.id == stopId) stop.copy(isAddedToRoute = !stop.isAddedToRoute) else stop
            }
            val toggled = updated.firstOrNull { it.id == stopId }
            val msg = if (toggled?.isAddedToRoute == true) {
                "${toggled.name} rotaya durak olarak eklendi"
            } else {
                "${toggled?.name ?: "İstasyon"} rotadan çıkarıldı"
            }
            state.copy(chargingStops = updated, statusBannerMessage = msg)
        }
    }

    fun selectSavedDestination(destination: SavedDestination) {
        val state = _uiState.value
        val dKm = haversineKm(state.currentLat, state.currentLon, destination.latitude, destination.longitude)
        val eta = estimateDriveMinutes(dKm)
        _uiState.update {
            it.copy(
                activeRouteName = destination.name,
                activeRouteLat = destination.latitude,
                activeRouteLon = destination.longitude,
                activeRouteDistanceKm = dKm,
                activeRouteEtaMin = eta,
                activeRouteArrivalTime = computeArrivalTime(eta),
                activeRouteArrivalSoc = destination.arrivalSocPercent,
                nextTurnDistance = "$dKm km",
                nextTurnDirection = destination.nextInstruction,
                isRouteActive = true,
                statusBannerMessage = "Aktif hedef: ${destination.name}"
            )
        }
    }

    fun launchNavigationToActiveRoute() {
        val state = _uiState.value
        val ok = telemetry.openExternalNavigation(
            lat = state.activeRouteLat,
            lon = state.activeRouteLon,
            label = state.activeRouteName
        )
        _uiState.update {
            it.copy(
                isRouteActive = true,
                statusBannerMessage = if (ok) {
                    "Navigasyon uygulaması açılıyor: ${state.activeRouteName}"
                } else {
                    "Tablet üzerinde harita/navigasyon uygulaması bulunamadı"
                }
            )
        }
    }

    fun toggleRouteActive() {
        val state = _uiState.value
        if (!state.isRouteActive) {
            launchNavigationToActiveRoute()
        } else {
            _uiState.update {
                it.copy(
                    isRouteActive = false,
                    statusBannerMessage = "Aktif rota sonlandırıldı"
                )
            }
        }
    }

    fun toggleVoiceGuidance() {
        _uiState.update { it.copy(isVoiceGuidanceOn = !it.isVoiceGuidanceOn) }
    }

    fun adjustZoom(delta: Int) {
        _uiState.update {
            val next = (it.mapZoomLevel + delta).coerceIn(10, 18)
            it.copy(mapZoomLevel = next)
        }
    }

    fun recenterMap() {
        val state = _uiState.value
        _uiState.update { it.copy(mapZoomLevel = 15, statusBannerMessage = "Harita araç konumuna ortalandı") }
        maybeRefreshGeoAndStations(state.currentLat, state.currentLon, force = true)
    }

    // Real Media actions (MediaPlayer + AudioManager + Intents)
    fun addUsbAudioUris(uris: List<Uri>) {
        if (uris.isEmpty()) return
        viewModelScope.launch {
            val startIdx = usbTracks.size
            val added = uris.mapIndexed { offset, uri ->
                audioController.buildTrackFromUri(uri, startIdx + offset)
            }
            usbTracks.addAll(added)
            _uiState.update {
                it.copy(
                    mediaSource = MediaSource.USB,
                    tracks = usbTracks.toList(),
                    currentTrackIndex = startIdx,
                    playbackSeconds = 0,
                    statusBannerMessage = "${added.size} ses dosyası USB/Cihaz listesine eklendi"
                )
            }
            playCurrentInternalTrack()
        }
    }

    fun selectMediaSource(source: MediaSource) {
        when (source) {
            MediaSource.FM_RADIO -> {
                _uiState.update {
                    it.copy(
                        mediaSource = source,
                        tracks = radioTracks,
                        currentTrackIndex = 0,
                        playbackSeconds = 0,
                        statusBannerMessage = "Canlı radyo istasyonları hazır — Çalmak için Oynat'a dokunun"
                    )
                }
            }
            MediaSource.USB -> {
                _uiState.update {
                    it.copy(
                        mediaSource = source,
                        tracks = usbTracks.toList(),
                        currentTrackIndex = 0,
                        playbackSeconds = 0,
                        statusBannerMessage = if (usbTracks.isEmpty()) {
                            "USB veya cihazdan müzik seçmek için 'Ses Dosyası Seç' düğmesine dokunun"
                        } else {
                            "${usbTracks.size} yerel ses dosyası yüklü"
                        }
                    )
                }
            }
            MediaSource.SPOTIFY -> {
                audioController.pause()
                val opened = telemetry.openSpotifyApp()
                _uiState.update {
                    it.copy(
                        mediaSource = source,
                        isPlaying = false,
                        statusBannerMessage = if (opened) {
                            "Spotify başlatılıyor — Oynat/Duraklat tuşları sistem medyasını kontrol eder"
                        } else {
                            "Spotify bulunamadı veya tarayıcıda açılamadı"
                        }
                    )
                }
            }
            MediaSource.BLUETOOTH -> {
                audioController.pause()
                val opened = telemetry.openBluetoothSettings()
                _uiState.update {
                    it.copy(
                        mediaSource = source,
                        isPlaying = false,
                        statusBannerMessage = if (opened) {
                            "Bluetooth ayarları açıldı — Oynat/Sonraki tuşları BT medyasını kontrol eder"
                        } else {
                            "Bluetooth ayarları açılamadı"
                        }
                    )
                }
            }
        }
    }

    fun openExternalSourceApp() {
        when (_uiState.value.mediaSource) {
            MediaSource.SPOTIFY -> {
                val ok = telemetry.openSpotifyApp()
                _uiState.update {
                    it.copy(statusBannerMessage = if (ok) "Spotify açılıyor..." else "Spotify bulunamadı")
                }
            }
            MediaSource.BLUETOOTH -> {
                telemetry.openBluetoothSettings()
            }
            else -> Unit
        }
    }

    fun togglePlayPause() {
        val state = _uiState.value
        if (state.mediaSource == MediaSource.SPOTIFY || state.mediaSource == MediaSource.BLUETOOTH) {
            telemetry.dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)
            _uiState.update {
                it.copy(
                    isPlaying = !it.isPlaying,
                    statusBannerMessage = "Sistem medya oynat/duraklat komutu gönderildi"
                )
            }
            return
        }

        if (state.tracks.isEmpty()) {
            _uiState.update {
                it.copy(statusBannerMessage = "Çalınacak parça yok — Lütfen USB / cihazdan ses dosyası seçin")
            }
            return
        }

        if (audioController.isActivelyPlaying()) {
            audioController.pause()
            _uiState.update { it.copy(isPlaying = false, isMediaBuffering = false) }
        } else {
            playCurrentInternalTrack()
        }
    }

    private fun playCurrentInternalTrack() {
        val state = _uiState.value
        val track = state.tracks.getOrNull(state.currentTrackIndex) ?: return
        _uiState.update { it.copy(isMediaBuffering = true, isPlaying = true) }

        audioController.playTrack(
            track = track,
            onPrepared = { durSec ->
                _uiState.update {
                    it.copy(
                        isMediaBuffering = false,
                        isPlaying = true,
                        currentDurationSeconds = durSec
                    )
                }
            },
            onCompleted = {
                nextTrack()
            },
            onError = { errMsg ->
                _uiState.update {
                    it.copy(
                        isMediaBuffering = false,
                        isPlaying = false,
                        statusBannerMessage = errMsg
                    )
                }
            }
        )
    }

    fun seekPlayback(seconds: Int) {
        val track = _uiState.value.currentTrack ?: return
        if (track.isLiveStream) return
        audioController.seekToSeconds(seconds)
        _uiState.update { it.copy(playbackSeconds = seconds) }
    }

    fun nextTrack() {
        val state = _uiState.value
        if (state.mediaSource == MediaSource.SPOTIFY || state.mediaSource == MediaSource.BLUETOOTH) {
            telemetry.dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_NEXT)
            _uiState.update { it.copy(statusBannerMessage = "Sonraki parça komutu gönderildi") }
            return
        }
        if (state.tracks.isEmpty()) return
        val nextIdx = if (state.isShuffle && state.tracks.size > 1) {
            (state.currentTrackIndex + 2) % state.tracks.size
        } else {
            (state.currentTrackIndex + 1) % state.tracks.size
        }
        _uiState.update { it.copy(currentTrackIndex = nextIdx, playbackSeconds = 0) }
        playCurrentInternalTrack()
    }

    fun previousTrack() {
        val state = _uiState.value
        if (state.mediaSource == MediaSource.SPOTIFY || state.mediaSource == MediaSource.BLUETOOTH) {
            telemetry.dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_PREVIOUS)
            _uiState.update { it.copy(statusBannerMessage = "Önceki parça komutu gönderildi") }
            return
        }
        if (state.tracks.isEmpty()) return
        val prevIdx = if (state.currentTrackIndex == 0) state.tracks.lastIndex else state.currentTrackIndex - 1
        _uiState.update { it.copy(currentTrackIndex = prevIdx, playbackSeconds = 0) }
        playCurrentInternalTrack()
    }

    fun selectTrack(index: Int) {
        val state = _uiState.value
        if (index !in state.tracks.indices) return
        _uiState.update { it.copy(currentTrackIndex = index, playbackSeconds = 0) }
        playCurrentInternalTrack()
    }

    fun toggleShuffle() {
        _uiState.update { it.copy(isShuffle = !it.isShuffle) }
    }

    fun toggleRepeat() {
        _uiState.update { it.copy(isRepeat = !it.isRepeat) }
    }

    fun toggleFavoriteCurrentTrack() {
        _uiState.update { state ->
            val idx = state.currentTrackIndex
            val updated = state.tracks.mapIndexed { i, track ->
                if (i == idx) track.copy(isFavorite = !track.isFavorite) else track
            }
            state.copy(tracks = updated)
        }
    }

    fun adjustVolume(delta: Int) {
        val current = telemetry.getCurrentMediaVolumePercent()
        val updated = telemetry.setMediaVolumePercent(current + delta)
        _uiState.update {
            it.copy(cabinVolume = updated)
        }
    }

    fun selectSoundProfile(profile: SoundProfile) {
        viewModelScope.launch { prefs.saveSoundProfile(profile) }
        _uiState.update { it.copy(soundProfile = profile) }
    }

    fun dismissBanner() {
        _uiState.update { it.copy(statusBannerMessage = null) }
    }

    private fun computeArrivalTime(etaMinutes: Int): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.MINUTE, etaMinutes.coerceAtLeast(1))
        return SimpleDateFormat("HH:mm", Locale.getDefault()).format(cal.time)
    }

    override fun onCleared() {
        super.onCleared()
        audioController.release()
        bydBridge.disconnectObd()
    }
}
