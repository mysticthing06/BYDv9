package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AirlineSeatReclineNormal
import androidx.compose.material.icons.outlined.Cameraswitch
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.ElectricBolt
import androidx.compose.material.icons.outlined.EvStation
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Navigation
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.SkipNext
import androidx.compose.material.icons.outlined.SkipPrevious
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.TurnRight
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.DiLinkDestination
import com.example.model.DiLinkUiState
import com.example.model.DrivingMode
import com.example.model.StitchImages
import com.example.ui.components.OsmTileMap
import com.example.ui.components.SectionHeaderStrip
import com.example.ui.components.SharpActionButton
import com.example.ui.components.SharpProgressBar
import com.example.ui.components.StitchImage
import com.example.ui.theme.LocalDiLinkColors
import com.example.viewmodel.DiLinkViewModel
import java.util.Locale

@Composable
fun HomeCockpitScreen(
    uiState: DiLinkUiState,
    isExpandedWidth: Boolean,
    viewModel: DiLinkViewModel,
    modifier: Modifier = Modifier
) {
    if (isExpandedWidth) {
        LandscapeCockpitLayout(uiState = uiState, viewModel = viewModel, modifier = modifier)
    } else {
        PortraitCockpitLayout(uiState = uiState, viewModel = viewModel, modifier = modifier)
    }
}

@Composable
private fun LandscapeCockpitLayout(
    uiState: DiLinkUiState,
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
            .background(colors.surface)
    ) {
        // UPPER 1:1 SPLIT STAGE
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
        ) {
            // LEFT 50%: LIVE NAVIGATION STAGE
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .background(colors.surfaceContainerHigh)
            ) {
                SectionHeaderStrip(
                    leftTitle = "FIG. 01 · CANLI HARİTA (${uiState.speedKmh} KM/S)",
                    rightText = if (uiState.isRouteActive) "AKTİF ROTA" else if (uiState.isGpsActive) "GPS CANLI" else "BEKLEMEDE",
                    rightBadgeColor = if (uiState.isRouteActive) semantic.crimsonAccent else colors.primaryContainer
                )
                HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(270.dp)
                        .clickable { viewModel.selectDestination(DiLinkDestination.NAVIGATION) }
                ) {
                    OsmTileMap(
                        centerLat = uiState.currentLat,
                        centerLon = uiState.currentLon,
                        zoomLevel = uiState.mapZoomLevel,
                        targetLat = uiState.activeRouteLat,
                        targetLon = uiState.activeRouteLon,
                        isRouteActive = uiState.isRouteActive,
                        isDarkMode = uiState.isDarkMode,
                        modifier = Modifier.fillMaxSize()
                    )

                    Row(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(16.dp)
                            .background(colors.primaryContainer)
                            .border(1.dp, colors.primaryContainer)
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.TurnRight,
                            contentDescription = null,
                            tint = colors.onPrimary,
                            modifier = Modifier.size(28.dp)
                        )
                        Column {
                            Text(
                                text = if (uiState.isRouteActive) uiState.nextTurnDistance else uiState.currentAddressLabel,
                                style = MaterialTheme.typography.headlineMedium,
                                color = colors.onPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = uiState.nextTurnDirection,
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.inversePrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(colors.surfaceContainerLow)
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "HEDEF: ${uiState.activeRouteName.uppercase()}",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = if (uiState.isRouteActive) "${uiState.activeRouteEtaMin} dk" else "-- dk",
                                style = MaterialTheme.typography.headlineLarge,
                                color = colors.onSurface
                            )
                            Text(
                                text = if (uiState.isRouteActive) {
                                    "${uiState.activeRouteDistanceKm} km · Varış ${uiState.activeRouteArrivalTime}"
                                } else {
                                    "Haritaya dokunarak hedef seçin"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        SharpActionButton(
                            text = "Ara / Seç",
                            onClick = { viewModel.selectDestination(DiLinkDestination.NAVIGATION) },
                            testTag = "home_edit_route_button"
                        )
                        SharpActionButton(
                            text = "Başlat",
                            icon = Icons.Outlined.Navigation,
                            isPrimary = true,
                            onClick = viewModel::launchNavigationToActiveRoute,
                            testTag = "home_launch_nav_button"
                        )
                    }
                }
            }

            VerticalDivider(
                thickness = 1.dp,
                color = colors.outlineVariant,
                modifier = Modifier.fillMaxHeight()
            )

            // RIGHT 50%: VEHICLE STATUS + MEDIA STACK
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .background(colors.surface)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(colors.surfaceContainerLow)
                        .clickable { viewModel.selectDestination(DiLinkDestination.CHARGING) }
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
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

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "BLADE BATARYA · ${uiState.telemetrySource.label}",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(
                                verticalAlignment = Alignment.Bottom,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = "%${uiState.batteryPercent}",
                                    style = MaterialTheme.typography.displayLarge,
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
                                heightDp = 6
                            )
                            Text(
                                text = "Ortalama Tüketim: ${uiState.avgConsumptionKwh} kWh/100km",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.onSurfaceVariant
                            )
                        }
                    }

                    DrivingModeSelector(
                        selectedMode = uiState.drivingMode,
                        onSelectMode = viewModel::selectDrivingMode
                    )
                }

                HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)

                HomeMediaModule(
                    uiState = uiState,
                    onPrevious = viewModel::previousTrack,
                    onTogglePlay = viewModel::togglePlayPause,
                    onNext = viewModel::nextTrack,
                    onOpenMedia = { viewModel.selectDestination(DiLinkDestination.MEDIA) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)

        QuickControlRail(
            uiState = uiState,
            viewModel = viewModel
        )

        HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
        ) {
            HomeClimateColumn(
                uiState = uiState,
                viewModel = viewModel,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
            VerticalDivider(thickness = 1.dp, color = colors.outlineVariant, modifier = Modifier.fillMaxHeight())
            HomeEnergyColumn(
                uiState = uiState,
                onFindCharger = { viewModel.selectDestination(DiLinkDestination.CHARGING) },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
            VerticalDivider(thickness = 1.dp, color = colors.outlineVariant, modifier = Modifier.fillMaxHeight())
            HomeRoutesColumn(
                uiState = uiState,
                viewModel = viewModel,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
        }
    }
}

@Composable
private fun PortraitCockpitLayout(
    uiState: DiLinkUiState,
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
            .background(colors.surface)
    ) {
        SectionHeaderStrip(
            leftTitle = "FIG. 06 · CANLI HARİTA (${uiState.speedKmh} KM/S)",
            rightText = if (uiState.isRouteActive) "AKTİF ROTA" else if (uiState.isGpsActive) "GPS CANLI" else "BEKLEMEDE",
            rightBadgeColor = if (uiState.isRouteActive) semantic.crimsonAccent else colors.primaryContainer
        )
        HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp)
                .clickable { viewModel.selectDestination(DiLinkDestination.NAVIGATION) }
        ) {
            OsmTileMap(
                centerLat = uiState.currentLat,
                centerLon = uiState.currentLon,
                zoomLevel = uiState.mapZoomLevel,
                targetLat = uiState.activeRouteLat,
                targetLon = uiState.activeRouteLon,
                isRouteActive = uiState.isRouteActive,
                isDarkMode = uiState.isDarkMode,
                modifier = Modifier.fillMaxSize()
            )

            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(14.dp)
                    .background(colors.primaryContainer)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.TurnRight,
                    contentDescription = null,
                    tint = colors.onPrimary,
                    modifier = Modifier.size(24.dp)
                )
                Column {
                    Text(
                        text = if (uiState.isRouteActive) uiState.nextTurnDistance else uiState.currentAddressLabel,
                        style = MaterialTheme.typography.headlineMedium,
                        color = colors.onPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = uiState.nextTurnDirection,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.inversePrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.surfaceContainerLow)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "HEDEF: ${uiState.activeRouteName.uppercase()}",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (uiState.isRouteActive) "${uiState.activeRouteEtaMin} dk · ${uiState.activeRouteDistanceKm} km" else "Hedef seçin",
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.onSurface
                )
            }
            SharpActionButton(
                text = "Navigasyon",
                isPrimary = true,
                onClick = { viewModel.selectDestination(DiLinkDestination.NAVIGATION) },
                testTag = "portrait_edit_route_button"
            )
        }

        HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.surfaceContainerLow)
                .clickable { viewModel.selectDestination(DiLinkDestination.CHARGING) }
                .padding(16.dp),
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
                        .height(112.dp)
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
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "BLADE BATARYA · ${uiState.telemetrySource.label}",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "%${uiState.batteryPercent}",
                            style = MaterialTheme.typography.displayMedium,
                            color = colors.onSurface
                        )
                        Text(
                            text = "${uiState.rangeKm} km",
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.onSurfaceVariant
                        )
                    }
                    SharpProgressBar(
                        progress = uiState.batteryPercent / 100f,
                        fillColor = colors.primaryContainer,
                        heightDp = 8
                    )
                }
            }

            DrivingModeSelector(
                selectedMode = uiState.drivingMode,
                onSelectMode = viewModel::selectDrivingMode
            )
        }

        HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)
        QuickControlRail(uiState = uiState, viewModel = viewModel)
        HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)

        HomeMediaModule(
            uiState = uiState,
            onPrevious = viewModel::previousTrack,
            onTogglePlay = viewModel::togglePlayPause,
            onNext = viewModel::nextTrack,
            onOpenMedia = { viewModel.selectDestination(DiLinkDestination.MEDIA) },
            modifier = Modifier.fillMaxWidth()
        )

        HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.surfaceContainerLow)
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TempQuickCard(
                label = "SÜRÜCÜ",
                tempC = uiState.driverTempC,
                onDecrease = { viewModel.adjustDriverTemp(-0.5) },
                onIncrease = { viewModel.adjustDriverTemp(0.5) },
                tagPrefix = "driver",
                modifier = Modifier.weight(1f)
            )
            TempQuickCard(
                label = "YOLCU",
                tempC = uiState.passengerTempC,
                onDecrease = { viewModel.adjustPassengerTemp(-0.5) },
                onIncrease = { viewModel.adjustPassengerTemp(0.5) },
                tagPrefix = "passenger",
                modifier = Modifier.weight(1f)
            )
        }

        HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)
        HomeEnergyColumn(
            uiState = uiState,
            onFindCharger = { viewModel.selectDestination(DiLinkDestination.CHARGING) },
            modifier = Modifier.fillMaxWidth()
        )
        HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)
        HomeRoutesColumn(
            uiState = uiState,
            viewModel = viewModel,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun DrivingModeSelector(
    selectedMode: DrivingMode,
    onSelectMode: (DrivingMode) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, colors.outlineVariant)
            .background(colors.surface)
            .height(IntrinsicSize.Min)
    ) {
        DrivingMode.entries.forEachIndexed { index, mode ->
            val selected = mode == selectedMode
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .background(if (selected) colors.primaryContainer else colors.surface)
                    .clickable { onSelectMode(mode) }
                    .testTag("drive_mode_${mode.name.lowercase()}"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = mode.label,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (selected) colors.onPrimary else colors.onSurfaceVariant
                )
            }
            if (index < DrivingMode.entries.lastIndex) {
                VerticalDivider(
                    thickness = 1.dp,
                    color = colors.outlineVariant,
                    modifier = Modifier.fillMaxHeight()
                )
            }
        }
    }
}

@Composable
private fun HomeMediaModule(
    uiState: DiLinkUiState,
    onPrevious: () -> Unit,
    onTogglePlay: () -> Unit,
    onNext: () -> Unit,
    onOpenMedia: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val semantic = LocalDiLinkColors.current
    val track = uiState.currentTrack
    val totalSec = if (uiState.currentDurationSeconds > 0) uiState.currentDurationSeconds else (track?.durationSeconds ?: 0)
    val progress = when {
        track?.isLiveStream == true -> if (uiState.isPlaying) 1f else 0f
        totalSec > 0 -> uiState.playbackSeconds.toFloat() / totalSec.toFloat()
        else -> 0f
    }

    Column(
        modifier = modifier
            .background(colors.surface)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .clickable(onClick = onOpenMedia),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "MEDYA · ${uiState.mediaSource.label.uppercase()}",
                style = MaterialTheme.typography.labelMedium,
                color = colors.onSurfaceVariant
            )
            Text(
                text = when {
                    uiState.isMediaBuffering -> "BAĞLANIYOR..."
                    track?.isLiveStream == true -> if (uiState.isPlaying) "CANLI YAYIN" else "HAZIR"
                    totalSec > 0 -> "${formatMmSs(uiState.playbackSeconds)} / ${formatMmSs(totalSec)}"
                    else -> "MEDYAYI AÇ →"
                },
                style = MaterialTheme.typography.labelMedium,
                color = if (uiState.isPlaying) semantic.crimsonAccent else colors.onSurfaceVariant
            )
        }
        HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .clickable(onClick = onOpenMedia),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StitchImage(
                    url = StitchImages.ALBUM_COVER_STUDIO,
                    fallbackRes = R.drawable.img_album_cover_1797371858908,
                    contentDescription = stringResource(R.string.cd_album_cover),
                    modifier = Modifier
                        .size(56.dp)
                        .border(1.dp, colors.outlineVariant)
                )
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = track?.title ?: "${uiState.mediaSource.label} Açık",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = track?.let { "${it.artist} · ${it.album}" } ?: "USB veya harici medya çalar",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(colors.surfaceContainerLow)
                        .border(1.dp, colors.outlineVariant)
                        .clickable(onClick = onPrevious)
                        .testTag("home_media_prev"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.SkipPrevious,
                        contentDescription = "Önceki parça",
                        tint = colors.onSurface
                    )
                }
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(colors.primaryContainer)
                        .clickable(onClick = onTogglePlay)
                        .testTag("home_media_play"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (uiState.isPlaying) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                        contentDescription = if (uiState.isPlaying) "Duraklat" else "Oynat",
                        tint = colors.onPrimary
                    )
                }
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(colors.surfaceContainerLow)
                        .border(1.dp, colors.outlineVariant)
                        .clickable(onClick = onNext)
                        .testTag("home_media_next"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.SkipNext,
                        contentDescription = "Sonraki parça",
                        tint = colors.onSurface
                    )
                }
            }
        }

        SharpProgressBar(
            progress = progress,
            fillColor = semantic.crimsonAccent,
            heightDp = 4
        )
    }
}

@Composable
private fun QuickControlRail(
    uiState: DiLinkUiState,
    viewModel: DiLinkViewModel
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.surfaceContainerLow)
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "HIZLI KONTROLLER",
            style = MaterialTheme.typography.labelMedium,
            color = colors.onSurfaceVariant,
            modifier = Modifier.padding(end = 6.dp)
        )
        SharpActionButton(
            text = "360° Kamera",
            icon = Icons.Outlined.Cameraswitch,
            onClick = viewModel::openByd360OrCluster,
            testTag = "quick_360"
        )
        SharpActionButton(
            text = "Sesli Komut",
            icon = Icons.Outlined.Mic,
            isPrimary = true,
            onClick = viewModel::triggerHiByd,
            testTag = "quick_hi_byd"
        )
        SharpActionButton(
            text = "Bağlantılar",
            icon = Icons.Outlined.Tune,
            onClick = { viewModel.setDiagnosticsSheetVisible(true) },
            testTag = "quick_diagnostics"
        )
        SharpActionButton(
            text = if (uiState.autoLightsOn) "Otomatik Far" else "Far: Kapalı",
            icon = Icons.Outlined.LightMode,
            isPrimary = uiState.autoLightsOn,
            onClick = viewModel::toggleAutoLights,
            testTag = "quick_auto_lights"
        )
        SharpActionButton(
            text = if (uiState.highRegenBraking) "Rejen: Yüksek" else "Rejen: Standart",
            icon = Icons.Outlined.ElectricBolt,
            isPrimary = uiState.highRegenBraking,
            onClick = viewModel::toggleHighRegenBraking,
            testTag = "quick_regen"
        )
        SharpActionButton(
            text = if (uiState.isTrunkOpen) "Bagaj Kapat" else "Bagaj Aç",
            icon = Icons.Outlined.DirectionsCar,
            isPrimary = uiState.isTrunkOpen,
            onClick = viewModel::toggleTrunk,
            testTag = "quick_trunk"
        )
    }
}

@Composable
private fun HomeClimateColumn(
    uiState: DiLinkUiState,
    viewModel: DiLinkViewModel,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val semantic = LocalDiLinkColors.current
    Column(
        modifier = modifier
            .background(colors.surface)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .clickable { viewModel.selectDestination(DiLinkDestination.CLIMATE) },
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "01 · KLİMA VE KABİN",
                style = MaterialTheme.typography.labelMedium,
                color = colors.onSurfaceVariant
            )
            Text(
                text = "${if (uiState.isAutoClimate) "AUTO" else "MANUEL"} · ${if (uiState.isAcOn) "A/C" else "FAN"}",
                style = MaterialTheme.typography.labelMedium,
                color = colors.onSurface
            )
        }
        HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            TempQuickCard(
                label = "SÜRÜCÜ",
                tempC = uiState.driverTempC,
                onDecrease = { viewModel.adjustDriverTemp(-0.5) },
                onIncrease = { viewModel.adjustDriverTemp(0.5) },
                tagPrefix = "matrix_driver",
                modifier = Modifier.weight(1f)
            )
            TempQuickCard(
                label = "YOLCU",
                tempC = uiState.passengerTempC,
                onDecrease = { viewModel.adjustPassengerTemp(-0.5) },
                onIncrease = { viewModel.adjustPassengerTemp(0.5) },
                tagPrefix = "matrix_passenger",
                modifier = Modifier.weight(1f)
            )
        }

        HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .clickable(onClick = viewModel::cycleDriverSeatHeat)
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.AirlineSeatReclineNormal,
                    contentDescription = null,
                    tint = semantic.crimsonAccent,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "Sürücü Koltuk Isıtma",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurface
                )
            }
            Box(
                modifier = Modifier
                    .background(if (uiState.driverSeatHeatLevel > 0) semantic.crimsonAccent else colors.surfaceContainerHigh)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = if (uiState.driverSeatHeatLevel > 0) "SEVİYE ${uiState.driverSeatHeatLevel}" else "KAPALI",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (uiState.driverSeatHeatLevel > 0) colors.onSecondary else colors.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun TempQuickCard(
    label: String,
    tempC: Double,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
    tagPrefix: String,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = modifier
            .background(colors.surfaceContainerLow)
            .border(1.dp, colors.outlineVariant)
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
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
                    .clickable(onClick = onDecrease)
                    .testTag("${tagPrefix}_temp_down"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Remove,
                    contentDescription = "$label sıcaklığını düşür",
                    tint = colors.onSurface,
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = String.format(Locale.US, "%.1f°", tempC),
                style = MaterialTheme.typography.headlineMedium,
                color = colors.onSurface
            )
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(colors.surface)
                    .border(1.dp, colors.outlineVariant)
                    .clickable(onClick = onIncrease)
                    .testTag("${tagPrefix}_temp_up"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Add,
                    contentDescription = "$label sıcaklığını artır",
                    tint = colors.onSurface,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun HomeEnergyColumn(
    uiState: DiLinkUiState,
    onFindCharger: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val semantic = LocalDiLinkColors.current
    val nearestStop = uiState.chargingStops.firstOrNull()

    Column(
        modifier = modifier
            .background(colors.surface)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .clickable(onClick = onFindCharger),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "02 · ENERJİ VE ŞARJ",
                style = MaterialTheme.typography.labelMedium,
                color = colors.onSurfaceVariant
            )
            Text(
                text = "${uiState.batteryTempC} °C",
                style = MaterialTheme.typography.labelMedium,
                color = semantic.success
            )
        }
        HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)

        Column {
            EnergyStatRow(
                label = "Veri Kaynağı",
                value = uiState.telemetrySource.label,
                valueColor = if (uiState.isGpsActive) semantic.success else colors.onSurface
            )
            HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)
            EnergyStatRow(
                label = "Tahmini Varış Şarjı",
                value = "%${uiState.activeRouteArrivalSoc} · ${uiState.rangeKm} km",
                valueColor = colors.onSurface
            )
            HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)
            EnergyStatRow(
                label = "En Yakın Şarj",
                value = nearestStop?.let { "${it.operator} ${it.distanceKm} km · ${it.powerKw} kW" } ?: "Aranıyor...",
                valueColor = semantic.crimsonAccent
            )
        }

        SharpActionButton(
            text = "Şarj İstasyonu Bul",
            icon = Icons.Outlined.EvStation,
            onClick = onFindCharger,
            modifier = Modifier.fillMaxWidth(),
            testTag = "home_find_charger_btn"
        )
    }
}

@Composable
private fun EnergyStatRow(
    label: String,
    value: String,
    valueColor: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge,
            color = valueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun HomeRoutesColumn(
    uiState: DiLinkUiState,
    viewModel: DiLinkViewModel,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val semantic = LocalDiLinkColors.current
    val homeDest = uiState.savedDestinations.first()
    val nearestStop = uiState.chargingStops.firstOrNull()

    Column(
        modifier = modifier
            .background(colors.surface)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .clickable { viewModel.selectDestination(DiLinkDestination.VEHICLE) },
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "03 · ARAÇ VE ROTALAR",
                style = MaterialTheme.typography.labelMedium,
                color = colors.onSurfaceVariant
            )
            Text(
                text = "${uiState.speedKmh} KM/S",
                style = MaterialTheme.typography.labelMedium,
                color = colors.onSurface
            )
        }
        HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)

        Surface(
            onClick = {
                viewModel.selectSavedDestination(homeDest)
                viewModel.selectDestination(DiLinkDestination.NAVIGATION)
            },
            color = colors.surfaceContainerLow,
            border = BorderStroke(1.dp, colors.outlineVariant),
            shape = MaterialTheme.shapes.small,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("home_saved_dest_home")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Home,
                        contentDescription = null,
                        tint = colors.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = homeDest.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = "${homeDest.etaMinutes} dk · ${homeDest.distanceKm} km",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.onSurfaceVariant
                )
            }
        }

        if (nearestStop != null) {
            Surface(
                onClick = { viewModel.selectChargingStopAsRoute(nearestStop) },
                color = colors.surfaceContainerLow,
                border = BorderStroke(1.dp, colors.outlineVariant),
                shape = MaterialTheme.shapes.small,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_saved_charger_zes")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.EvStation,
                            contentDescription = null,
                            tint = colors.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = nearestStop.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = "${nearestStop.distanceKm} km",
                        style = MaterialTheme.typography.labelMedium,
                        color = semantic.crimsonAccent
                    )
                }
            }
        }

        HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .clickable(onClick = viewModel::toggleDoorsLocked)
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Kapılar ve Bagaj",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant
            )
            Text(
                text = if (uiState.isDoorsLocked) "KİLİTLİ" else "AÇIK",
                style = MaterialTheme.typography.labelMedium,
                color = if (uiState.isDoorsLocked) colors.onSurface else semantic.crimsonAccent
            )
        }
    }
}

fun formatMmSs(totalSeconds: Int): String {
    val safe = totalSeconds.coerceAtLeast(0)
    val min = safe / 60
    val sec = safe % 60
    return String.format(Locale.US, "%02d:%02d", min, sec)
}
