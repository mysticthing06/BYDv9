package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AcUnit
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.BatteryChargingFull
import androidx.compose.material.icons.outlined.Bluetooth
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.GpsFixed
import androidx.compose.material.icons.outlined.GpsOff
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.SignalCellularAlt
import androidx.compose.material.icons.outlined.Thermostat
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.model.DiLinkDestination
import com.example.model.DiLinkUiState
import com.example.ui.theme.LocalDiLinkColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.tan

@Composable
fun DiLinkTopHeader(
    uiState: DiLinkUiState,
    compact: Boolean,
    onToggleTheme: () -> Unit,
    onGearClick: () -> Unit,
    onOpenDiagnostics: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val semantic = LocalDiLinkColors.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.surfaceContainerLow)
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = if (compact) 12.dp else 20.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(if (compact) 6.dp else 10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(if (uiState.isGpsActive) semantic.success else semantic.crimsonAccent)
                )
                Text(
                    text = "BYD SEAL U EV",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.onSurface,
                    maxLines = 1
                )
                if (!compact) {
                    Text(
                        text = "|",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.outlineVariant
                    )
                    Surface(
                        onClick = onOpenDiagnostics,
                        color = colors.surface,
                        border = BorderStroke(1.dp, colors.outlineVariant),
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("header_diagnostics_badge")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = if (uiState.isGpsActive) Icons.Outlined.GpsFixed else Icons.Outlined.GpsOff,
                                contentDescription = "Sensör ve bağlantı durumu",
                                tint = if (uiState.isGpsActive) semantic.success else semantic.crimsonAccent,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = uiState.telemetrySource.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.onSurface,
                                maxLines = 1
                            )
                        }
                    }
                }
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .background(colors.primaryContainer)
                        .clickable(onClick = onGearClick)
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .testTag("header_gear_badge"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = uiState.gearPosition.symbol,
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.onPrimary
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(if (compact) 6.dp else 12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable(onClick = onOpenDiagnostics)
                        .padding(horizontal = 4.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Thermostat,
                        contentDescription = "Dış sıcaklık ve sensörler",
                        tint = colors.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = uiState.outsideTempC?.let { "$it °C" } ?: "-- °C",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.onSurfaceVariant
                    )
                }

                if (!compact) {
                    Row(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clickable(onClick = onOpenDiagnostics)
                            .padding(horizontal = 4.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.SignalCellularAlt,
                            contentDescription = "Ağ durumu",
                            tint = if (uiState.isOnline) colors.onSurfaceVariant else semantic.crimsonAccent,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = uiState.networkLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.onSurfaceVariant
                        )
                    }
                    Row(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clickable(onClick = onOpenDiagnostics)
                            .padding(horizontal = 4.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Bluetooth,
                            contentDescription = "Bluetooth ve OBD-II durumu",
                            tint = if (uiState.connectedObdDeviceName != null) semantic.success else colors.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (uiState.connectedObdDeviceName != null) "OBD" else uiState.bluetoothStatusLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.onSurfaceVariant
                        )
                    }
                } else {
                    Text(
                        text = uiState.networkLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clickable(onClick = onOpenDiagnostics)
                            .padding(horizontal = 4.dp, vertical = 8.dp)
                    )
                }

                Text(
                    text = uiState.currentTime,
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.onSurface
                )

                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .border(1.dp, colors.outlineVariant)
                        .background(colors.surface)
                        .clickable(onClick = onToggleTheme)
                        .testTag("theme_toggle_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (uiState.isDarkMode) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                        contentDescription = if (uiState.isDarkMode) "Gündüz moduna geç" else "Gece moduna geç",
                        tint = colors.onSurface,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
        HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)
    }
}

@Composable
fun OsmTileMap(
    centerLat: Double,
    centerLon: Double,
    zoomLevel: Int,
    targetLat: Double?,
    targetLon: Double?,
    isRouteActive: Boolean,
    isDarkMode: Boolean,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val colors = MaterialTheme.colorScheme
    val semantic = LocalDiLinkColors.current
    val zoom = zoomLevel.coerceIn(10, 18)
    val tileSizeDp = 256.dp
    val density = LocalDensity.current
    val tileSizePx = with(density) { tileSizeDp.toPx() }

    val n = 2.0.pow(zoom.toDouble())
    val exactX = ((centerLon + 180.0) / 360.0) * n
    val latRad = Math.toRadians(centerLat.coerceIn(-85.0, 85.0))
    val exactY = (1.0 - ln(tan(latRad) + 1.0 / cos(latRad)) / PI) / 2.0 * n

    val centerTileX = floor(exactX).toInt()
    val centerTileY = floor(exactY).toInt()
    val fracX = (exactX - centerTileX).toFloat()
    val fracY = (exactY - centerTileY).toFloat()

    val maxTile = n.toInt() - 1
    val fallbackPainter = painterResource(id = R.drawable.img_istanbul_map_1797371850990)

    BoxWithConstraints(
        modifier = modifier
            .background(colors.surfaceContainerHigh)
            .clipToBounds()
    ) {
        val widthPx = with(density) { maxWidth.toPx() }
        val heightPx = with(density) { maxHeight.toPx() }

        // Offset so exactX/exactY sits directly in the center of the Box
        val offsetX = (widthPx / 2f) - ((1f + fracX) * tileSizePx)
        val offsetY = (heightPx / 2f) - ((1f + fracY) * tileSizePx)

        // 3x3 OpenStreetMap / Carto tile grid
        Box(
            modifier = Modifier
                .offset { IntOffset(offsetX.roundToInt(), offsetY.roundToInt()) }
        ) {
            for (dy in -1..1) {
                for (dx in -1..1) {
                    val tx = ((centerTileX + dx) % (maxTile + 1) + (maxTile + 1)) % (maxTile + 1)
                    val ty = (centerTileY + dy).coerceIn(0, maxTile)
                    val tileUrl = if (isDarkMode) {
                        "https://basemaps.cartocdn.com/dark_all/$zoom/$tx/$ty.png"
                    } else {
                        "https://tile.openstreetmap.org/$zoom/$tx/$ty.png"
                    }
                    AsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(tileUrl)
                            .addHeader("User-Agent", "SealUDiLinkCockpit/1.0")
                            .crossfade(false)
                            .build(),
                        placeholder = fallbackPainter,
                        error = fallbackPainter,
                        contentDescription = null,
                        contentScale = ContentScale.FillBounds,
                        modifier = Modifier
                            .offset(
                                x = tileSizeDp * (dx + 1),
                                y = tileSizeDp * (dy + 1)
                            )
                            .size(tileSizeDp)
                    )
                }
            }
        }

        // Vehicle & Route Target Overlay
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height / 2f

            if (isRouteActive && targetLat != null && targetLon != null) {
                val tExactX = ((targetLon + 180.0) / 360.0) * n
                val tLatRad = Math.toRadians(targetLat.coerceIn(-85.0, 85.0))
                val tExactY = (1.0 - ln(tan(tLatRad) + 1.0 / cos(tLatRad)) / PI) / 2.0 * n
                val txPx = cx + ((tExactX - exactX).toFloat() * tileSizePx)
                val tyPx = cy + ((tExactY - exactY).toFloat() * tileSizePx)

                drawLine(
                    color = semantic.crimsonAccent,
                    start = Offset(cx, cy),
                    end = Offset(txPx, tyPx),
                    strokeWidth = 6f
                )
                drawCircle(
                    color = semantic.crimsonAccent,
                    radius = 16f,
                    center = Offset(txPx, tyPx)
                )
                drawCircle(
                    color = Color.White,
                    radius = 6f,
                    center = Offset(txPx, tyPx)
                )
            }

            // Car GPS marker in center
            drawCircle(
                color = colors.primaryContainer.copy(alpha = 0.20f),
                radius = 34f,
                center = Offset(cx, cy)
            )
            drawCircle(
                color = colors.onPrimary,
                radius = 16f,
                center = Offset(cx, cy)
            )
            drawCircle(
                color = semantic.crimsonAccent,
                radius = 11f,
                center = Offset(cx, cy)
            )
            drawCircle(
                color = colors.primaryContainer,
                radius = 16f,
                center = Offset(cx, cy),
                style = Stroke(width = 3f)
            )
        }
    }
}

@Composable
fun DiagnosticsAndPermissionsDialog(
    uiState: DiLinkUiState,
    onDismiss: () -> Unit,
    onRequestLocationPermission: () -> Unit,
    onRequestBluetoothPermission: () -> Unit,
    onProbeBydBridge: () -> Unit,
    onConnectObd: (String) -> Unit,
    onDisconnectObd: () -> Unit,
    onCalibrateBattery: (Int) -> Unit,
    onOpenAdbSettings: () -> Unit = {},
    onOpenBydAccount: () -> Unit = {}
) {
    val colors = MaterialTheme.colorScheme
    val semantic = LocalDiLinkColors.current

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = colors.surface,
            border = BorderStroke(1.dp, colors.outlineVariant),
            shape = MaterialTheme.shapes.small,
            modifier = Modifier
                .padding(16.dp)
                .widthIn(max = 620.dp)
                .fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(colors.surfaceContainerLow)
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "BAĞLANTI VE SENSÖR TANI MERKEZİ",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.onSurface
                    )
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .border(1.dp, colors.outlineVariant)
                            .background(colors.surface)
                            .clickable(onClick = onDismiss)
                            .testTag("diag_close_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = "Kapat",
                            tint = colors.onSurface
                        )
                    }
                }
                HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)

                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // 1. GPS & Network
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(colors.surfaceContainerLow)
                            .border(1.dp, colors.outlineVariant)
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("GPS & CANLI KONUM / HAVA", style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant)
                            Text(
                                text = if (uiState.isGpsActive) "BAĞLI" else if (uiState.hasLocationPermission) "SİNYAL BEKLENİYOR" else "İZİN GEREKLİ",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (uiState.isGpsActive) semantic.success else semantic.crimsonAccent
                            )
                        }
                        Text(
                            text = "Konum: ${uiState.currentAddressLabel}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onSurface
                        )
                        Text(
                            text = "Hava: ${uiState.outsideTempC?.let { "$it °C" } ?: "--"} (${uiState.weatherConditionLabel}) · Ağ: ${uiState.networkLabel}",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onSurfaceVariant
                        )
                        if (!uiState.hasLocationPermission) {
                            SharpActionButton(
                                text = "Konum & GPS İznini Aç",
                                isCrimson = true,
                                onClick = onRequestLocationPermission,
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "diag_grant_gps_btn"
                            )
                        }
                    }

                    // 2. BYD System Bridge & Honest Limitation
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(colors.surfaceContainerLow)
                            .border(1.dp, colors.outlineVariant)
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("BYD DiLink ARAÇ KÖPRÜSÜ", style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant)
                            Text(
                                text = if (uiState.bydSystemApiAvailable) "ERİŞİM AÇIK" else "KISITLI",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (uiState.bydSystemApiAvailable) semantic.success else semantic.warning
                            )
                        }
                        Text(
                            text = uiState.bydBridgeDiagnostic,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onSurface
                        )
                        SharpActionButton(
                            text = "BYD Araç Servisini Yeniden Tara",
                            onClick = onProbeBydBridge,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "diag_probe_byd_btn"
                        )
                    }

                    // 2b. ADB / Yerel Shell Yetkisi
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(colors.surfaceContainerLow)
                            .border(1.dp, colors.outlineVariant)
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("ADB / YEREL SHELL YETKİSİ", style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant)
                            Text(
                                text = when {
                                    uiState.adbEnabled && uiState.adbPortOpen -> "HAZIR (5555)"
                                    uiState.adbEnabled -> "ADB AÇIK"
                                    else -> "KAPALI"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (uiState.adbEnabled) semantic.success else semantic.warning
                            )
                        }
                        Text(
                            text = uiState.adbStatusMessage,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onSurface
                        )
                        SharpActionButton(
                            text = "Geliştirici / ADB Ayarlarını Aç",
                            onClick = onOpenAdbSettings,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "diag_open_adb_btn"
                        )
                    }

                    // 2c. Resmi BYD Hesabı (Bulut Bağlantısı)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(colors.surfaceContainerLow)
                            .border(1.dp, colors.outlineVariant)
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("BYD HESABI (BULUT / UZAKTAN)", style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant)
                            Text(
                                text = "RESMİ UYGULAMA",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.onSurfaceVariant
                            )
                        }
                        Text(
                            text = "Araç kapalıyken uzaktan GPS ve klima kontrolü yalnızca resmi BYD AUTO hesabıyla güvenle çalışır.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onSurface
                        )
                        SharpActionButton(
                            text = "BYD Hesabı / Resmi Uygulamayı Aç",
                            isPrimary = true,
                            onClick = onOpenBydAccount,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "diag_open_byd_account_btn"
                        )
                    }

                    // 3. Bluetooth OBD-II ELM327 Connection
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(colors.surfaceContainerLow)
                            .border(1.dp, colors.outlineVariant)
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("BLUETOOTH OBD-II (ELM327)", style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant)
                            Text(
                                text = uiState.connectedObdDeviceName ?: "BAĞLI DEĞİL",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (uiState.connectedObdDeviceName != null) semantic.success else colors.onSurfaceVariant
                            )
                        }

                        if (!uiState.hasBluetoothPermission) {
                            SharpActionButton(
                                text = "Bluetooth Cihaz İznini Ver",
                                isPrimary = true,
                                onClick = onRequestBluetoothPermission,
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "diag_grant_bt_btn"
                            )
                        } else if (uiState.connectedObdDeviceName != null) {
                            SharpActionButton(
                                text = "OBD-II Bağlantısını Kes",
                                isCrimson = true,
                                onClick = onDisconnectObd,
                                modifier = Modifier.fillMaxWidth()
                            )
                        } else if (uiState.pairedObdDevices.isEmpty()) {
                            Text(
                                text = "Eşleştirilmiş Bluetooth cihazı bulunamadı. Tablet Bluetooth ayarlarından ELM327 adaptörünüzü eşleştirin.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.onSurfaceVariant
                            )
                        } else {
                            uiState.pairedObdDevices.take(4).forEach { dev ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(colors.surface)
                                        .border(1.dp, colors.outlineVariant)
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(dev.name, style = MaterialTheme.typography.titleMedium, color = colors.onSurface)
                                        Text(dev.address, style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                                    }
                                    SharpActionButton(
                                        text = if (uiState.isObdConnecting) "Bağlanıyor" else "Bağlan",
                                        isPrimary = true,
                                        onClick = { onConnectObd(dev.address) }
                                    )
                                }
                            }
                        }
                    }

                    // 4. Manual Battery SoC Calibration
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(colors.surfaceContainerLow)
                            .border(1.dp, colors.outlineVariant)
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "MANUEL BATARYA KALİBRASYONU (OBD/BYD YOKSA)",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .background(colors.surface)
                                    .border(1.dp, colors.outlineVariant)
                                    .clickable { onCalibrateBattery(uiState.batteryPercent - 5) },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Outlined.Remove, contentDescription = "Batarya yüzdesini azalt", tint = colors.onSurface)
                            }
                            Text(
                                text = "%${uiState.batteryPercent} · ${uiState.rangeKm} km",
                                style = MaterialTheme.typography.headlineMedium,
                                color = colors.onSurface
                            )
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .background(colors.surface)
                                    .border(1.dp, colors.outlineVariant)
                                    .clickable { onCalibrateBattery(uiState.batteryPercent + 5) },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Outlined.Add, contentDescription = "Batarya yüzdesini artır", tint = colors.onSurface)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DiLinkBottomDock(
    activeDestination: DiLinkDestination,
    compact: Boolean,
    onSelectDestination: (DiLinkDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val items = DiLinkDestination.entries

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.surfaceContainerLow)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
        ) {
            items.forEachIndexed { index, dest ->
                val selected = dest == activeDestination
                val bgColor = if (selected) colors.primaryContainer else colors.surfaceContainerLow
                val fgColor = if (selected) colors.onPrimary else colors.onSurfaceVariant
                val icon = destinationIcon(dest)

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .height(58.dp)
                        .background(bgColor)
                        .clickable(
                            role = Role.Tab,
                            onClick = { onSelectDestination(dest) }
                        )
                        .testTag("dock_tab_${dest.name.lowercase()}"),
                    contentAlignment = Alignment.Center
                ) {
                    if (compact) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                            modifier = Modifier.padding(horizontal = 2.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = dest.title,
                                tint = fgColor,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = dest.shortTitle.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = fgColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp)
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = fgColor,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = dest.title.uppercase(),
                                style = MaterialTheme.typography.labelMedium,
                                color = fgColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                if (index < items.lastIndex) {
                    VerticalDivider(
                        thickness = 1.dp,
                        color = colors.outlineVariant,
                        modifier = Modifier.fillMaxHeight()
                    )
                }
            }
        }
    }
}

private fun destinationIcon(dest: DiLinkDestination): ImageVector = when (dest) {
    DiLinkDestination.HOME -> Icons.Outlined.Dashboard
    DiLinkDestination.NAVIGATION -> Icons.Outlined.Map
    DiLinkDestination.CLIMATE -> Icons.Outlined.AcUnit
    DiLinkDestination.CHARGING -> Icons.Outlined.BatteryChargingFull
    DiLinkDestination.MEDIA -> Icons.Outlined.MusicNote
    DiLinkDestination.VEHICLE -> Icons.Outlined.Tune
}

@Composable
fun StitchImage(
    url: String,
    @DrawableRes fallbackRes: Int,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val context = LocalContext.current
    val fallbackPainter = painterResource(id = fallbackRes)
    AsyncImage(
        model = ImageRequest.Builder(context)
            .data(url)
            .crossfade(true)
            .build(),
        placeholder = fallbackPainter,
        error = fallbackPainter,
        contentDescription = contentDescription,
        contentScale = contentScale,
        modifier = modifier
    )
}

@Composable
fun SectionHeaderStrip(
    leftTitle: String,
    rightText: String,
    rightColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    rightBadgeColor: Color? = null,
    rightBadgeTextColor: Color = MaterialTheme.colorScheme.onSecondary,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.surfaceContainerLow)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = leftTitle.uppercase(),
            style = MaterialTheme.typography.labelMedium,
            color = colors.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false)
        )
        Spacer(modifier = Modifier.width(8.dp))
        if (rightBadgeColor != null) {
            Box(
                modifier = Modifier
                    .background(rightBadgeColor)
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(
                    text = rightText.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = rightBadgeTextColor,
                    maxLines = 1
                )
            }
        } else {
            Text(
                text = rightText.uppercase(),
                style = MaterialTheme.typography.labelMedium,
                color = rightColor,
                maxLines = 1
            )
        }
    }
}

@Composable
fun SharpProgressBar(
    progress: Float,
    fillColor: Color,
    trackColor: Color = MaterialTheme.colorScheme.surfaceContainerHighest,
    heightDp: Int = 6,
    modifier: Modifier = Modifier
) {
    val clamped = progress.coerceIn(0f, 1f)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(heightDp.dp)
            .background(trackColor)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(clamped)
                .fillMaxHeight()
                .background(fillColor)
        )
    }
}

@Composable
fun SharpToggleSwitch(
    checked: Boolean,
    onCheckedChange: () -> Unit,
    useCrimsonWhenChecked: Boolean = false,
    contentDescription: String,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val semantic = LocalDiLinkColors.current
    val trackColor = when {
        checked && useCrimsonWhenChecked -> semantic.crimsonAccent
        checked -> colors.primaryContainer
        else -> colors.surfaceContainerHighest
    }
    val borderColor = when {
        checked && useCrimsonWhenChecked -> semantic.crimsonAccent
        checked -> colors.primaryContainer
        else -> colors.outline
    }
    val thumbColor = when {
        checked && useCrimsonWhenChecked -> colors.onSecondary
        checked -> colors.onPrimary
        else -> colors.onSurfaceVariant
    }

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .width(56.dp)
            .height(32.dp)
            .background(trackColor)
            .border(1.dp, borderColor)
            .clickable(role = Role.Switch, onClick = onCheckedChange)
            .semantics { this.contentDescription = contentDescription }
            .padding(4.dp)
            .testTag(testTag),
        contentAlignment = if (checked) Alignment.CenterEnd else Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .background(thumbColor)
        )
    }
}

@Composable
fun SharpActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    isPrimary: Boolean = false,
    isCrimson: Boolean = false,
    testTag: String = "action_button"
) {
    val colors = MaterialTheme.colorScheme
    val semantic = LocalDiLinkColors.current

    val bg = when {
        isCrimson -> semantic.crimsonAccent
        isPrimary -> colors.primaryContainer
        else -> colors.surface
    }
    val fg = when {
        isCrimson -> colors.onSecondary
        isPrimary -> colors.onPrimary
        else -> colors.onSurface
    }
    val borderColor = when {
        isCrimson -> semantic.crimsonAccent
        isPrimary -> colors.primaryContainer
        else -> colors.outlineVariant
    }

    Surface(
        onClick = onClick,
        color = bg,
        contentColor = fg,
        border = BorderStroke(1.dp, borderColor),
        shape = MaterialTheme.shapes.small,
        modifier = modifier
            .height(48.dp)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = fg,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = text.uppercase(),
                style = MaterialTheme.typography.labelMedium,
                color = fg,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun StatusToastStrip(
    message: String?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (message == null) return
    val colors = MaterialTheme.colorScheme
    val semantic = LocalDiLinkColors.current

    Row(
        modifier = modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .background(colors.primaryContainer)
            .clickable(onClick = onDismiss)
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .testTag("status_banner"),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .background(semantic.crimsonAccent)
            )
            Text(
                text = message,
                style = MaterialTheme.typography.labelMedium,
                color = colors.onPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "KAPAT",
            style = MaterialTheme.typography.labelSmall,
            color = colors.inversePrimary
        )
    }
}
