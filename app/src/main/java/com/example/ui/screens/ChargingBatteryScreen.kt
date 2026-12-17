package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.DiLinkUiState
import com.example.model.StitchImages
import com.example.ui.components.SectionHeaderStrip
import com.example.ui.components.SharpActionButton
import com.example.ui.components.SharpProgressBar
import com.example.ui.components.SharpToggleSwitch
import com.example.ui.components.StitchImage
import com.example.ui.theme.LocalDiLinkColors
import com.example.viewmodel.DiLinkViewModel

@Composable
fun ChargingBatteryScreen(
    uiState: DiLinkUiState,
    isExpandedWidth: Boolean,
    viewModel: DiLinkViewModel,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val scrollState = rememberScrollState()

    if (isExpandedWidth) {
        Row(
            modifier = modifier
                .fillMaxSize()
                .background(colors.surface)
        ) {
            ChargingLeftPane(
                uiState = uiState,
                viewModel = viewModel,
                modifier = Modifier
                    .weight(7f)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState())
            )
            VerticalDivider(
                thickness = 1.dp,
                color = colors.outlineVariant,
                modifier = Modifier.fillMaxHeight()
            )
            ChargingRightPane(
                uiState = uiState,
                viewModel = viewModel,
                modifier = Modifier
                    .weight(5f)
                    .fillMaxHeight()
                    .verticalScroll(scrollState)
            )
        }
    } else {
        Column(
            modifier = modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .background(colors.surface)
        ) {
            ChargingLeftPane(
                uiState = uiState,
                viewModel = viewModel,
                modifier = Modifier.fillMaxWidth()
            )
            HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)
            ChargingRightPane(
                uiState = uiState,
                viewModel = viewModel,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun ChargingLeftPane(
    uiState: DiLinkUiState,
    viewModel: DiLinkViewModel,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val semantic = LocalDiLinkColors.current

    Column(modifier = modifier.background(colors.surface)) {
        SectionHeaderStrip(
            leftTitle = "FIG. 05 · BLADE BATARYA · ${uiState.telemetrySource.label}",
            rightText = "87.0 KWH LFP · ${uiState.batteryTempC} °C",
            rightColor = semantic.success
        )
        HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Hero Battery + Studio Render
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.surfaceContainerLow)
                    .border(1.dp, colors.outlineVariant)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(140.dp)
                            .background(colors.surfaceContainerHigh)
                            .border(1.dp, colors.outlineVariant)
                    ) {
                        StitchImage(
                            url = StitchImages.BYD_SEAL_U_STUDIO,
                            fallbackRes = R.drawable.img_seal_u_studio_1797371850182,
                            contentDescription = stringResource(R.string.cd_vehicle_studio),
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = if (uiState.isChargingActive) "ŞARJ TAKİBİ AKTİF" else "SÜRÜŞ / HAZIR · ${uiState.telemetrySource.label}",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (uiState.isChargingActive) semantic.crimsonAccent else colors.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "%${uiState.batteryPercent}",
                                style = MaterialTheme.typography.displayMedium,
                                color = colors.onSurface
                            )
                            Text(
                                text = "${uiState.rangeKm} km",
                                style = MaterialTheme.typography.headlineMedium,
                                color = colors.onSurfaceVariant
                            )
                        }
                        SharpProgressBar(
                            progress = uiState.batteryPercent / 100f,
                            fillColor = if (uiState.isChargingActive) semantic.crimsonAccent else colors.primaryContainer,
                            heightDp = 8
                        )
                        Text(
                            text = "Hedef Limit: %${uiState.chargeLimitPercent} · Kalan Menzil: ${uiState.rangeKm} km",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onSurfaceVariant
                        )
                    }
                }

                HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)

                // Manual Battery SoC Calibration when BYD OEM API is locked
                if (!uiState.bydSystemApiAvailable && uiState.connectedObdDeviceName == null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(colors.surface)
                            .border(1.dp, colors.outlineVariant)
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "BATARYA % KALİBRASYONU",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.onSurfaceVariant
                            )
                            Text(
                                text = "Gerçek menzil hesabı için araç yüzdesini ayarlayın veya OBD-II bağlayın",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.onSurface
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .background(colors.surfaceContainerLow)
                                    .border(1.dp, colors.outlineVariant)
                                    .clickable { viewModel.setCalibratedBatteryPercent(uiState.batteryPercent - 5) }
                                    .testTag("charge_soc_down"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Outlined.Remove, contentDescription = "Batarya yüzdesini azalt", tint = colors.onSurface)
                            }
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .background(colors.surfaceContainerLow)
                                    .border(1.dp, colors.outlineVariant)
                                    .clickable { viewModel.setCalibratedBatteryPercent(uiState.batteryPercent + 5) }
                                    .testTag("charge_soc_up"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Outlined.Add, contentDescription = "Batarya yüzdesini artır", tint = colors.onSurface)
                            }
                        }
                    }
                }

                // Target Charge Limit Selector
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Column {
                        Text(
                            text = "ŞARJ LİMİTİ",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.onSurface
                        )
                        Text(
                            text = "Haftalık %100 LFP kalibrasyonu önerilir",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onSurfaceVariant
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, colors.outlineVariant)
                            .background(colors.surface)
                            .height(IntrinsicSize.Min)
                    ) {
                        listOf(80, 90, 100).forEachIndexed { idx, limit ->
                            val selected = uiState.chargeLimitPercent == limit
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .background(if (selected) colors.primaryContainer else colors.surface)
                                    .clickable { viewModel.setChargeLimit(limit) }
                                    .testTag("charge_limit_$limit"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "%$limit",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) colors.onPrimary else colors.onSurfaceVariant
                                )
                            }
                            if (idx < 2) {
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

            // 3-Column Live Telemetry
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, colors.outlineVariant)
                    .background(colors.surfaceContainerLow)
                    .height(IntrinsicSize.Min)
            ) {
                TelemetryMetricCell(
                    label = "ANLIK ŞARJ GÜCÜ",
                    value = "${uiState.instantChargeKw} kW",
                    subValue = "${uiState.chargeVoltageV} V · ${uiState.chargeCurrentA} A",
                    valueColor = semantic.crimsonAccent,
                    modifier = Modifier.weight(1f)
                )
                VerticalDivider(thickness = 1.dp, color = colors.outlineVariant, modifier = Modifier.fillMaxHeight())
                TelemetryMetricCell(
                    label = "EKLENEN ENERJİ",
                    value = "+${uiState.addedEnergyKwh} kWh",
                    subValue = uiState.telemetrySource.label,
                    valueColor = colors.onSurface,
                    modifier = Modifier.weight(1f)
                )
                VerticalDivider(thickness = 1.dp, color = colors.outlineVariant, modifier = Modifier.fillMaxHeight())
                TelemetryMetricCell(
                    label = "ORT. TÜKETİM",
                    value = "${uiState.avgConsumptionKwh} kWh",
                    subValue = "/ 100 km",
                    valueColor = colors.onSurface,
                    modifier = Modifier.weight(1f)
                )
            }

            // Architectural DC Charging Power Curve
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.surfaceContainerLow)
                    .border(1.dp, colors.outlineVariant)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "DC ŞARJ GÜCÜ EĞRİSİ (KW / SOC)",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.onSurfaceVariant
                    )
                    Text(
                        text = "MAKS: 140 KW",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.onSurface
                    )
                }

                val curveLineColor = colors.onSurface
                val gridLineColor = colors.outlineVariant
                val dotColor = semantic.crimsonAccent
                val markerFrac = (uiState.batteryPercent / 100f).coerceIn(0.05f, 0.98f)

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                ) {
                    val w = size.width
                    val h = size.height
                    val dashEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)

                    drawLine(
                        color = gridLineColor,
                        start = Offset(0f, h * 0.18f),
                        end = Offset(w, h * 0.18f),
                        strokeWidth = 2f,
                        pathEffect = dashEffect
                    )
                    drawLine(
                        color = gridLineColor,
                        start = Offset(0f, h * 0.55f),
                        end = Offset(w, h * 0.55f),
                        strokeWidth = 2f,
                        pathEffect = dashEffect
                    )
                    drawLine(
                        color = gridLineColor,
                        start = Offset(0f, h * 0.86f),
                        end = Offset(w, h * 0.86f),
                        strokeWidth = 2f
                    )

                    val pts = listOf(
                        Offset(w * 0.02f, h * 0.68f),
                        Offset(w * 0.12f, h * 0.20f),
                        Offset(w * 0.40f, h * 0.20f),
                        Offset(w * 0.60f, h * 0.31f),
                        Offset(w * 0.78f, h * 0.42f),
                        Offset(w * 0.90f, h * 0.71f),
                        Offset(w * 0.98f, h * 0.82f)
                    )
                    val path = Path().apply {
                        moveTo(pts.first().x, pts.first().y)
                        pts.drop(1).forEach { lineTo(it.x, it.y) }
                    }
                    drawPath(
                        path = path,
                        color = curveLineColor,
                        style = Stroke(width = 5f)
                    )

                    val markerY = when {
                        markerFrac < 0.40f -> h * 0.20f
                        markerFrac < 0.80f -> h * (0.20f + (markerFrac - 0.40f) * 0.55f)
                        else -> h * 0.72f
                    }
                    drawCircle(
                        color = dotColor,
                        radius = 12f,
                        center = Offset(w * markerFrac, markerY)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("%10", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                    Text("%30", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                    Text("%50", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                    Text("%${uiState.batteryPercent} (ŞU AN)", style = MaterialTheme.typography.labelSmall, color = semantic.crimsonAccent)
                    Text("%100", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun TelemetryMetricCell(
    label: String,
    value: String,
    subValue: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = modifier.padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = colors.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium,
            color = valueColor
        )
        Text(
            text = subValue,
            style = MaterialTheme.typography.labelSmall,
            color = colors.onSurfaceVariant
        )
    }
}

@Composable
private fun ChargingRightPane(
    uiState: DiLinkUiState,
    viewModel: DiLinkViewModel,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val semantic = LocalDiLinkColors.current

    Column(modifier = modifier.background(colors.surface)) {
        SectionHeaderStrip(
            leftTitle = "ŞARJ AYARLARI VE YAKIN İSTASYONLAR",
            rightText = if (uiState.isChargePortLocked) "PORT KİLİTLİ" else "PORT AÇIK",
            rightColor = if (uiState.isChargePortLocked) semantic.crimsonAccent else semantic.success
        )
        HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SharpActionButton(
                    text = if (uiState.isChargingActive) "Şarjı Durdur" else "Şarjı Başlat",
                    icon = Icons.Outlined.Bolt,
                    isCrimson = uiState.isChargingActive,
                    isPrimary = !uiState.isChargingActive,
                    onClick = viewModel::toggleChargingSession,
                    modifier = Modifier.weight(1f),
                    testTag = "charge_toggle_session_btn"
                )
                SharpActionButton(
                    text = if (uiState.isChargePortLocked) "Kilidi Aç" else "Portu Kilitle",
                    icon = if (uiState.isChargePortLocked) Icons.Outlined.Lock else Icons.Outlined.LockOpen,
                    onClick = viewModel::toggleChargePortLock,
                    modifier = Modifier.weight(1f),
                    testTag = "charge_port_lock_btn"
                )
            }

            SharpActionButton(
                text = "OBD-II / BYD Veri Köprüsü Ayarları",
                icon = Icons.Outlined.Tune,
                onClick = { viewModel.setDiagnosticsSheetVisible(true) },
                modifier = Modifier.fillMaxWidth(),
                testTag = "charge_open_diagnostics_btn"
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, colors.outlineVariant)
                    .background(colors.surfaceContainerLow)
            ) {
                ChargingToggleRow(
                    title = "Batarya Ön Isıtma",
                    subtitle = "DC hızlı şarj için otomatik ısıtma",
                    checked = uiState.batteryPreheating,
                    onToggle = viewModel::toggleBatteryPreheating,
                    testTag = "charge_preheat_switch"
                )
                HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)
                ChargingToggleRow(
                    title = "Zamanlı Şarj (Gece Tarifesi)",
                    subtitle = "00:00 – 06:00 arası aktif",
                    checked = uiState.scheduledNightCharge,
                    onToggle = viewModel::toggleScheduledNightCharge,
                    testTag = "charge_schedule_switch"
                )
                HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)
                ChargingToggleRow(
                    title = "V2L Dışa Güç Çıkışı",
                    subtitle = "220V · Maksimum 3.3 kW",
                    checked = uiState.v2lOutputEnabled,
                    onToggle = viewModel::toggleV2lOutput,
                    testTag = "charge_v2l_switch"
                )
            }

            // AC Current Limit
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.surfaceContainerLow)
                    .border(1.dp, colors.outlineVariant)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "AC AKIM SINIRI",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.onSurfaceVariant
                    )
                    Text(
                        text = "11 KW TRİFAZE",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.onSurface
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, colors.outlineVariant)
                        .background(colors.surface)
                        .height(IntrinsicSize.Min)
                ) {
                    listOf(16, 24, 32).forEachIndexed { idx, amps ->
                        val selected = uiState.acCurrentLimitAmps == amps
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .background(if (selected) colors.primaryContainer else colors.surface)
                                .clickable { viewModel.setAcCurrentLimit(amps) }
                                .testTag("charge_amp_$amps"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "$amps A",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) colors.onPrimary else colors.onSurfaceVariant
                            )
                        }
                        if (idx < 2) {
                            VerticalDivider(
                                thickness = 1.dp,
                                color = colors.outlineVariant,
                                modifier = Modifier.fillMaxHeight()
                            )
                        }
                    }
                }
            }

            // Clickable Nearby Live Stations
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "YAKIN ŞARJ İSTASYONLARI",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.onSurfaceVariant
                    )
                    Text(
                        text = uiState.stationsSourceLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = semantic.crimsonAccent
                    )
                }
                uiState.chargingStops.take(3).forEach { stop ->
                    NearbyStationRow(
                        name = stop.name,
                        detail = "${stop.powerKw} kW · ${stop.distanceKm} km",
                        detailColor = semantic.crimsonAccent,
                        onClick = { viewModel.selectChargingStopAsRoute(stop) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ChargingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onToggle: () -> Unit,
    testTag: String
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = colors.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        SharpToggleSwitch(
            checked = checked,
            onCheckedChange = onToggle,
            contentDescription = title,
            testTag = testTag
        )
    }
}

@Composable
private fun NearbyStationRow(
    name: String,
    detail: String,
    detailColor: Color,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .background(colors.surfaceContainerLow)
            .border(1.dp, colors.outlineVariant)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = name,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = detail,
            style = MaterialTheme.typography.labelMedium,
            color = detailColor
        )
    }
}
