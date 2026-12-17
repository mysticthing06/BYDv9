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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AcUnit
import androidx.compose.material.icons.outlined.AirlineSeatReclineNormal
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.ElectricBolt
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.ModeFanOff
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Toys
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.TurnRight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.DiLinkDestination
import com.example.model.DiLinkUiState
import com.example.model.GearPosition
import com.example.model.StitchImages
import com.example.model.VehicleSubView
import com.example.ui.components.OsmTileMap
import com.example.ui.components.SharpActionButton
import com.example.ui.components.SharpProgressBar
import com.example.ui.components.StitchImage
import com.example.ui.theme.LocalDiLinkColors
import com.example.viewmodel.DiLinkViewModel
import java.util.Locale

@Composable
fun VehicleClusterAndMobileScreen(
    uiState: DiLinkUiState,
    isExpandedWidth: Boolean,
    viewModel: DiLinkViewModel,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.surfaceContainerLow)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, colors.outlineVariant)
                    .background(colors.surface)
                    .height(IntrinsicSize.Min)
            ) {
                VehicleSubView.entries.forEachIndexed { idx, subView ->
                    val selected = subView == uiState.vehicleSubView
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .background(if (selected) colors.primaryContainer else colors.surface)
                            .clickable { viewModel.selectVehicleSubView(subView) }
                            .testTag("vehicle_subview_${subView.name.lowercase()}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = subView.label.uppercase(),
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) colors.onPrimary else colors.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                    if (idx < VehicleSubView.entries.lastIndex) {
                        VerticalDivider(
                            thickness = 1.dp,
                            color = colors.outlineVariant,
                            modifier = Modifier.fillMaxHeight()
                        )
                    }
                }
            }
        }
        HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)

        when (uiState.vehicleSubView) {
            VehicleSubView.CLUSTER -> DriverInstrumentClusterView(
                uiState = uiState,
                isExpandedWidth = isExpandedWidth,
                viewModel = viewModel,
                modifier = Modifier.weight(1f)
            )
            VehicleSubView.MOBILE -> MobileCompanionView(
                uiState = uiState,
                viewModel = viewModel,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun DriverInstrumentClusterView(
    uiState: DiLinkUiState,
    isExpandedWidth: Boolean,
    viewModel: DiLinkViewModel,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val semantic = LocalDiLinkColors.current
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .background(colors.surface),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.surfaceContainerLow)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "SÜRÜCÜ GÖSTERGE PANELİ · ${uiState.telemetrySource.label}",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                Spacer(modifier = Modifier.width(8.dp))

                Row(
                    modifier = Modifier
                        .border(1.dp, colors.outlineVariant)
                        .background(colors.surface)
                        .height(IntrinsicSize.Min)
                ) {
                    GearPosition.entries.forEachIndexed { idx, gear ->
                        val selected = gear == uiState.gearPosition
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .background(if (selected) colors.primaryContainer else colors.surface)
                                .clickable { viewModel.selectGear(gear) }
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                                .testTag("cluster_gear_${gear.symbol.lowercase()}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = gear.symbol,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) colors.onPrimary else colors.onSurfaceVariant
                            )
                        }
                        if (idx < GearPosition.entries.lastIndex) {
                            VerticalDivider(
                                thickness = 1.dp,
                                color = colors.outlineVariant,
                                modifier = Modifier.fillMaxHeight()
                            )
                        }
                    }
                }
            }
            HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.surfaceContainerLow)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = uiState.bydBridgeDiagnostic,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                SharpActionButton(
                    text = "OBD / Sensör",
                    icon = Icons.Outlined.Tune,
                    onClick = { viewModel.setDiagnosticsSheetVisible(true) },
                    testTag = "cluster_diagnostics_btn"
                )
            }
            HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)
        }

        if (isExpandedWidth) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
            ) {
                ClusterSpeedZone(
                    uiState = uiState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
                VerticalDivider(thickness = 1.dp, color = colors.outlineVariant, modifier = Modifier.fillMaxHeight())
                ClusterAdasZone(
                    uiState = uiState,
                    onOpenNavigation = { viewModel.selectDestination(DiLinkDestination.NAVIGATION) },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
                VerticalDivider(thickness = 1.dp, color = colors.outlineVariant, modifier = Modifier.fillMaxHeight())
                ClusterBatteryTireZone(
                    uiState = uiState,
                    onOpenMedia = { viewModel.selectDestination(DiLinkDestination.MEDIA) },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
            }
        } else {
            Column(modifier = Modifier.fillMaxWidth()) {
                ClusterSpeedZone(uiState = uiState, modifier = Modifier.fillMaxWidth())
                HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)
                ClusterAdasZone(
                    uiState = uiState,
                    onOpenNavigation = { viewModel.selectDestination(DiLinkDestination.NAVIGATION) },
                    modifier = Modifier.fillMaxWidth()
                )
                HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)
                ClusterBatteryTireZone(
                    uiState = uiState,
                    onOpenMedia = { viewModel.selectDestination(DiLinkDestination.MEDIA) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Column {
            HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.surfaceContainerLow)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.LightMode,
                            contentDescription = null,
                            tint = semantic.success,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "OTO FAR",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onSurfaceVariant
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AirlineSeatReclineNormal,
                            contentDescription = null,
                            tint = colors.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "${uiState.drivingMode.label}",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onSurfaceVariant
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ElectricBolt,
                            contentDescription = null,
                            tint = colors.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (uiState.highRegenBraking) "REJEN: YÜKSEK" else "REJEN: STD",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onSurfaceVariant
                        )
                    }
                }

                Text(
                    text = "${uiState.odometerKm} KM",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.onSurface
                )
            }
        }
    }
}

@Composable
private fun ClusterSpeedZone(
    uiState: DiLinkUiState,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val semantic = LocalDiLinkColors.current
    val regenPercent = if (uiState.instantPowerKw < 0) {
        ((-uiState.instantPowerKw).toFloat() / 40f).coerceIn(0f, 1f)
    } else 0f
    val powerPercent = if (uiState.instantPowerKw > 0) {
        (uiState.instantPowerKw.toFloat() / 150f).coerceIn(0f, 1f)
    } else 0f

    Column(
        modifier = modifier
            .background(colors.surface)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (uiState.isGpsActive) "CANLI GPS HIZI" else "HIZ VE GÜÇ",
                style = MaterialTheme.typography.labelMedium,
                color = colors.onSurfaceVariant
            )
            Box(
                modifier = Modifier
                    .border(2.dp, semantic.crimsonAccent)
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(
                    text = "LİMİT ${uiState.speedLimitKmh}",
                    style = MaterialTheme.typography.labelSmall,
                    color = semantic.crimsonAccent
                )
            }
        }
        HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "${uiState.speedKmh}",
                style = MaterialTheme.typography.displayLarge,
                color = colors.onSurface
            )
            Text(
                text = "KM / SA",
                style = MaterialTheme.typography.labelLarge,
                color = colors.onSurfaceVariant
            )
        }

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
                Text(
                    text = "ANLIK GÜÇ AKIŞI",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant
                )
                Text(
                    text = when {
                        uiState.instantPowerKw < 0 -> "${uiState.instantPowerKw} kW REJEN"
                        uiState.instantPowerKw > 0 -> "+${uiState.instantPowerKw} kW GÜÇ"
                        else -> "0 kW BEKLEME"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = if (uiState.instantPowerKw <= 0) semantic.success else semantic.crimsonAccent
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .background(colors.surfaceContainerHighest),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(regenPercent)
                            .fillMaxHeight()
                            .background(semantic.success)
                    )
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .background(colors.surfaceContainerHighest),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(powerPercent)
                            .fillMaxHeight()
                            .background(semantic.crimsonAccent)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("REJEN", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                Text("GÜÇ", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun ClusterAdasZone(
    uiState: DiLinkUiState,
    onOpenNavigation: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val semantic = LocalDiLinkColors.current

    Column(
        modifier = modifier
            .background(colors.surfaceContainerLow)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "ADAS · ŞERİT GÖRÜNÜMÜ",
                style = MaterialTheme.typography.labelMedium,
                color = colors.onSurfaceVariant
            )
            Text(
                text = "ACC ${uiState.accSpeedKmh} KM/H",
                style = MaterialTheme.typography.labelMedium,
                color = semantic.success
            )
        }
        HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.surfaceContainerHigh)
                .border(1.dp, colors.outlineVariant)
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = uiState.currentAddressLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .background(colors.primaryContainer)
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = if (uiState.isGpsActive) "GPS AKTİF" else "BEKLEMEDE",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onPrimary
                    )
                }
            }

            val laneLineColor = colors.onSurface
            val centerDashColor = colors.outlineVariant
            val radarColor = semantic.crimsonAccent
            val egoColor = colors.onSurface
            val egoWindowColor = colors.surfaceContainerHigh

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)
            ) {
                val w = size.width
                val h = size.height

                drawLine(
                    color = laneLineColor,
                    start = Offset(w * 0.25f, h * 0.05f),
                    end = Offset(w * 0.10f, h * 0.95f),
                    strokeWidth = 4f
                )
                drawLine(
                    color = laneLineColor,
                    start = Offset(w * 0.75f, h * 0.05f),
                    end = Offset(w * 0.90f, h * 0.95f),
                    strokeWidth = 4f
                )
                drawLine(
                    color = centerDashColor,
                    start = Offset(w * 0.50f, h * 0.07f),
                    end = Offset(w * 0.50f, h * 0.93f),
                    strokeWidth = 2f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 16f), 0f)
                )
                drawLine(
                    color = radarColor,
                    start = Offset(w * 0.35f, h * 0.31f),
                    end = Offset(w * 0.65f, h * 0.31f),
                    strokeWidth = 4f
                )
                val leadLeft = w * 0.415f
                val leadTop = h * 0.12f
                val leadW = w * 0.17f
                val leadH = h * 0.11f
                drawRect(
                    color = centerDashColor,
                    topLeft = Offset(leadLeft, leadTop),
                    size = Size(leadW, leadH)
                )
                drawRect(
                    color = laneLineColor,
                    topLeft = Offset(leadLeft, leadTop),
                    size = Size(leadW, leadH),
                    style = Stroke(width = 3f)
                )
                val egoW = w * 0.26f
                val egoH = h * 0.30f
                val egoLeft = (w - egoW) / 2f
                val egoTop = h * 0.58f
                drawRect(
                    color = egoColor,
                    topLeft = Offset(egoLeft, egoTop),
                    size = Size(egoW, egoH)
                )
                drawRect(
                    color = egoWindowColor,
                    topLeft = Offset(egoLeft + egoW * 0.12f, egoTop + egoH * 0.18f),
                    size = Size(egoW * 0.76f, egoH * 0.31f)
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .background(colors.primaryContainer)
                    .clickable(onClick = onOpenNavigation)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.TurnRight,
                    contentDescription = null,
                    tint = colors.onPrimary,
                    modifier = Modifier.size(22.dp)
                )
                Column {
                    Text(
                        text = if (uiState.isRouteActive) "${uiState.nextTurnDistance} · ${uiState.activeRouteName}" else "Navigasyon Aç",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.onPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (uiState.isRouteActive) "${uiState.activeRouteEtaMin} dk · ${uiState.activeRouteDistanceKm} km" else "Hedef belirlemek için dokunun",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.inversePrimary
                    )
                }
            }
        }
    }
}

@Composable
private fun ClusterBatteryTireZone(
    uiState: DiLinkUiState,
    onOpenMedia: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val semantic = LocalDiLinkColors.current
    val track = uiState.currentTrack

    Column(
        modifier = modifier
            .background(colors.surface)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "BATARYA VE TELEMETRİ",
                style = MaterialTheme.typography.labelMedium,
                color = colors.onSurfaceVariant
            )
            Text(
                text = "${uiState.batteryTempC} °C",
                style = MaterialTheme.typography.labelMedium,
                color = colors.onSurface
            )
        }
        HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = "%${uiState.batteryPercent}",
                    style = MaterialTheme.typography.displayLarge,
                    color = colors.onSurface
                )
                Text(
                    text = "${uiState.rangeKm} km",
                    style = MaterialTheme.typography.headlineLarge,
                    color = colors.onSurfaceVariant
                )
            }
            SharpProgressBar(
                progress = uiState.batteryPercent / 100f,
                fillColor = colors.primaryContainer,
                heightDp = 8
            )
            Text(
                text = "Ort. Tüketim: ${uiState.avgConsumptionKwh} kWh/100km",
                style = MaterialTheme.typography.labelMedium,
                color = colors.onSurfaceVariant
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.surfaceContainerLow)
                .border(1.dp, colors.outlineVariant)
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "LASTİK BASINCI (BAR)",
                style = MaterialTheme.typography.labelSmall,
                color = colors.onSurfaceVariant
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TireCell(label = "ÖN SOL", pressure = "2.5", modifier = Modifier.weight(1f))
                TireCell(label = "ÖN SAĞ", pressure = "2.5", modifier = Modifier.weight(1f))
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TireCell(label = "ARKA SOL", pressure = "2.5", modifier = Modifier.weight(1f))
                TireCell(label = "ARKA SAĞ", pressure = "2.5", modifier = Modifier.weight(1f))
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .background(colors.surfaceContainerLow)
                .border(1.dp, colors.outlineVariant)
                .clickable(onClick = onOpenMedia)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Outlined.MusicNote,
                    contentDescription = null,
                    tint = semantic.crimsonAccent,
                    modifier = Modifier.size(20.dp)
                )
                Column {
                    Text(
                        text = track?.title ?: uiState.mediaSource.label,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = track?.let { "${it.artist} · ${uiState.mediaSource.label}" } ?: "Medyayı aç",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant
                    )
                }
            }
            Text(
                text = if (uiState.isPlaying) "ÇALIYOR" else formatMmSs(uiState.playbackSeconds),
                style = MaterialTheme.typography.labelSmall,
                color = colors.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun TireCell(
    label: String,
    pressure: String,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = modifier
            .background(colors.surface)
            .border(1.dp, colors.outlineVariant)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = colors.onSurfaceVariant
        )
        Text(
            text = pressure,
            style = MaterialTheme.typography.labelMedium,
            color = colors.onSurface
        )
    }
}

@Composable
private fun MobileCompanionView(
    uiState: DiLinkUiState,
    viewModel: DiLinkViewModel,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val semantic = LocalDiLinkColors.current
    val scrollState = rememberScrollState()

    Box(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .background(colors.surface),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 460.dp)
                .fillMaxWidth()
                .border(1.dp, colors.outlineVariant)
                .background(colors.surface)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.surfaceContainerLow)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(semantic.crimsonAccent)
                    )
                    Text(
                        text = "BYD SEAL U EV · MOBİL",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.onSurface
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .background(if (uiState.isDoorsLocked) colors.primaryContainer else semantic.crimsonAccent)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                            .testTag("mobile_lock_badge")
                    ) {
                        Text(
                            text = if (uiState.isDoorsLocked) "KİLİTLİ" else "AÇIK",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onPrimary
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .background(colors.surface)
                            .border(1.dp, colors.outlineVariant)
                            .clickable { viewModel.triggerHornFlash() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Notifications,
                            contentDescription = "Bildirimler",
                            tint = colors.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
            HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.surfaceContainerLow)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(148.dp)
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

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "BLADE BATARYA · ${uiState.telemetrySource.label}",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onSurfaceVariant
                        )
                        Text(
                            text = "${uiState.networkLabel} · ${uiState.currentTime}",
                            style = MaterialTheme.typography.labelSmall,
                            color = semantic.success
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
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
                        fillColor = colors.primaryContainer,
                        heightDp = 8
                    )
                    Text(
                        text = "Şarj Limiti: %${uiState.chargeLimitPercent} · Lastikler: 2.5 bar",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant
                    )
                }
            }
            HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.surface)
                    .height(IntrinsicSize.Min)
            ) {
                MobileRemoteTile(
                    icon = if (uiState.isDoorsLocked) Icons.Outlined.LockOpen else Icons.Outlined.Lock,
                    label = if (uiState.isDoorsLocked) "Kilidi Aç" else "Kilitle",
                    iconTint = colors.onSurface,
                    onClick = viewModel::toggleDoorsLocked,
                    testTag = "mobile_remote_lock",
                    modifier = Modifier.weight(1f)
                )
                VerticalDivider(thickness = 1.dp, color = colors.outlineVariant, modifier = Modifier.fillMaxHeight())
                MobileRemoteTile(
                    icon = Icons.Outlined.AcUnit,
                    label = "Klima",
                    iconTint = semantic.crimsonAccent,
                    onClick = { viewModel.selectDestination(DiLinkDestination.CLIMATE) },
                    testTag = "mobile_remote_climate",
                    modifier = Modifier.weight(1f)
                )
                VerticalDivider(thickness = 1.dp, color = colors.outlineVariant, modifier = Modifier.fillMaxHeight())
                MobileRemoteTile(
                    icon = Icons.Outlined.DirectionsCar,
                    label = if (uiState.isTrunkOpen) "Kapat" else "Bagaj",
                    iconTint = colors.onSurface,
                    onClick = viewModel::toggleTrunk,
                    testTag = "mobile_remote_trunk",
                    modifier = Modifier.weight(1f)
                )
                VerticalDivider(thickness = 1.dp, color = colors.outlineVariant, modifier = Modifier.fillMaxHeight())
                MobileRemoteTile(
                    icon = Icons.Outlined.Campaign,
                    label = "Korna",
                    iconTint = colors.onSurface,
                    onClick = viewModel::triggerHornFlash,
                    testTag = "mobile_remote_horn",
                    modifier = Modifier.weight(1f)
                )
            }
            HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.surface)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "UZAKTAN KLİMA",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.onSurfaceVariant
                    )
                    Text(
                        text = String.format(
                            Locale.US,
                            "DIŞ: %s · HEDEF: %.1f °C",
                            uiState.outsideTempC?.let { "$it °C" } ?: "--",
                            uiState.driverTempC
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.onSurface
                    )
                }

                SharpActionButton(
                    text = if (uiState.isRemoteAcRunning) "Klimayı Durdur" else "Klimayı Başlat (15 dk)",
                    icon = if (uiState.isRemoteAcRunning) Icons.Outlined.ModeFanOff else Icons.Outlined.Toys,
                    isCrimson = true,
                    onClick = viewModel::toggleRemoteAc,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "mobile_remote_ac_start"
                )
            }
            HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.surfaceContainerLow)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "CANLI ARAÇ KONUMU",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.onSurfaceVariant
                    )
                    Text(
                        text = uiState.currentAddressLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(148.dp)
                        .background(colors.surfaceContainerHigh)
                        .border(1.dp, colors.outlineVariant)
                        .clickable { viewModel.selectDestination(DiLinkDestination.NAVIGATION) }
                ) {
                    OsmTileMap(
                        centerLat = uiState.currentLat,
                        centerLon = uiState.currentLon,
                        zoomLevel = 15,
                        targetLat = null,
                        targetLon = null,
                        isRouteActive = false,
                        isDarkMode = uiState.isDarkMode,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}

@Composable
private fun MobileRemoteTile(
    icon: ImageVector,
    label: String,
    iconTint: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = modifier
            .height(74.dp)
            .clickable(onClick = onClick)
            .padding(6.dp)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = iconTint,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = colors.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
