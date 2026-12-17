package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.VolumeOff
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.Navigation
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Straight
import androidx.compose.material.icons.outlined.TurnRight
import androidx.compose.material.icons.outlined.Work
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.DiLinkUiState
import com.example.model.NavFilter
import com.example.ui.components.OsmTileMap
import com.example.ui.components.SectionHeaderStrip
import com.example.ui.components.SharpActionButton
import com.example.ui.theme.LocalDiLinkColors
import com.example.viewmodel.DiLinkViewModel

@Composable
fun NavigationScreen(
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
            NavigationMapPane(
                uiState = uiState,
                viewModel = viewModel,
                mapHeightDp = 420,
                modifier = Modifier
                    .weight(8f)
                    .fillMaxHeight()
            )
            VerticalDivider(
                thickness = 1.dp,
                color = colors.outlineVariant,
                modifier = Modifier.fillMaxHeight()
            )
            NavigationSidebarPane(
                uiState = uiState,
                viewModel = viewModel,
                modifier = Modifier
                    .weight(4f)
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
            NavigationMapPane(
                uiState = uiState,
                viewModel = viewModel,
                mapHeightDp = 320,
                modifier = Modifier.fillMaxWidth()
            )
            HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)
            NavigationSidebarPane(
                uiState = uiState,
                viewModel = viewModel,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun NavigationMapPane(
    uiState: DiLinkUiState,
    viewModel: DiLinkViewModel,
    mapHeightDp: Int,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val semantic = LocalDiLinkColors.current

    Column(
        modifier = modifier.background(colors.surfaceContainerHigh),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        SectionHeaderStrip(
            leftTitle = "FIG. 02 · CANLI OPENSTREETMAP (${uiState.mapZoomLevel}X)",
            rightText = if (uiState.isRouteActive) "AKTİF ROTA" else if (uiState.isGpsActive) "GPS CANLI" else "BEKLEMEDE",
            rightBadgeColor = if (uiState.isRouteActive) semantic.crimsonAccent else colors.primaryContainer
        )
        HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(mapHeightDp.dp)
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

            // Turn-by-Turn / Live Location Instruction
            Column(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(16.dp)
                    .background(colors.primaryContainer)
                    .border(1.dp, colors.primaryContainer)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.TurnRight,
                        contentDescription = null,
                        tint = colors.onPrimary,
                        modifier = Modifier.size(30.dp)
                    )
                    Column {
                        Text(
                            text = if (uiState.isRouteActive) uiState.nextTurnDistance else uiState.currentAddressLabel,
                            style = MaterialTheme.typography.headlineLarge,
                            color = colors.onPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = uiState.nextTurnDirection,
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.inversePrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Row(
                    modifier = Modifier
                        .background(colors.inverseSurface)
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Straight,
                        contentDescription = null,
                        tint = colors.inverseOnSurface,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = uiState.followingStep,
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.inverseOnSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Live GPS Speed Plate (Bottom Left)
            Row(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp)
                    .background(colors.surfaceContainerLow)
                    .border(1.dp, colors.outlineVariant)
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column {
                    Text(
                        text = if (uiState.isGpsActive) "GPS HIZ" else "HIZ",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant
                    )
                    Text(
                        text = "${uiState.speedKmh}",
                        style = MaterialTheme.typography.headlineLarge,
                        color = colors.onSurface
                    )
                }
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(32.dp)
                        .background(colors.outlineVariant)
                )
                Column {
                    Text(
                        text = "LİMİT",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant
                    )
                    Text(
                        text = "${uiState.speedLimitKmh}",
                        style = MaterialTheme.typography.headlineMedium,
                        color = semantic.crimsonAccent
                    )
                }
            }

            // Map Controls (Bottom Right)
            Column(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                MapControlSquareButton(
                    icon = Icons.Outlined.Add,
                    contentDescription = "Haritayı yakınlaştır",
                    isPrimary = false,
                    onClick = { viewModel.adjustZoom(1) },
                    testTag = "nav_zoom_in"
                )
                MapControlSquareButton(
                    icon = Icons.Outlined.Remove,
                    contentDescription = "Haritayı uzaklaştır",
                    isPrimary = false,
                    onClick = { viewModel.adjustZoom(-1) },
                    testTag = "nav_zoom_out"
                )
                MapControlSquareButton(
                    icon = Icons.Outlined.MyLocation,
                    contentDescription = "Aracı ortala ve istasyonları yenile",
                    isPrimary = true,
                    onClick = viewModel::recenterMap,
                    testTag = "nav_recenter"
                )
            }
        }

        HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)

        // Bottom Route Action Bar
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.surfaceContainerLow)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "HEDEF",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant
                    )
                    Text(
                        text = if (uiState.isRouteActive) {
                            "${uiState.activeRouteName} · ${uiState.activeRouteDistanceKm} km"
                        } else {
                            uiState.activeRouteName
                        },
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "VARIŞ & ŞARJ",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant
                    )
                    Text(
                        text = if (uiState.isRouteActive) {
                            "${uiState.activeRouteArrivalTime} (${uiState.activeRouteEtaMin} dk) · %${uiState.activeRouteArrivalSoc}"
                        } else {
                            "%${uiState.batteryPercent} · ${uiState.rangeKm} km"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.onSurface
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SharpActionButton(
                    text = if (uiState.isVoiceGuidanceOn) "Ses: Açık" else "Ses: Kapalı",
                    icon = if (uiState.isVoiceGuidanceOn) Icons.AutoMirrored.Outlined.VolumeUp else Icons.AutoMirrored.Outlined.VolumeOff,
                    onClick = viewModel::toggleVoiceGuidance,
                    modifier = Modifier.weight(1f),
                    testTag = "nav_voice_toggle"
                )
                SharpActionButton(
                    text = "Haritada Başlat",
                    icon = Icons.Outlined.Navigation,
                    isCrimson = true,
                    onClick = viewModel::launchNavigationToActiveRoute,
                    modifier = Modifier.weight(1f),
                    testTag = "nav_route_toggle"
                )
            }
        }
    }
}

@Composable
private fun MapControlSquareButton(
    icon: ImageVector,
    contentDescription: String,
    isPrimary: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .size(48.dp)
            .background(if (isPrimary) colors.primaryContainer else colors.surfaceContainerLow)
            .border(1.dp, if (isPrimary) colors.primaryContainer else colors.outlineVariant)
            .clickable(onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (isPrimary) colors.onPrimary else colors.onSurface,
            modifier = Modifier.size(22.dp)
        )
    }
}

@Composable
private fun NavigationSidebarPane(
    uiState: DiLinkUiState,
    viewModel: DiLinkViewModel,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val semantic = LocalDiLinkColors.current

    val filteredStops = uiState.chargingStops.filter { stop ->
        val matchesQuery = uiState.navSearchQuery.isBlank() ||
            stop.name.contains(uiState.navSearchQuery, ignoreCase = true) ||
            stop.operator.contains(uiState.navSearchQuery, ignoreCase = true)
        val matchesFilter = when (uiState.navFilter) {
            NavFilter.ALL -> true
            NavFilter.FAST_DC -> stop.powerKw >= 100
            NavFilter.SAVED -> stop.isAddedToRoute
        }
        matchesQuery && matchesFilter
    }

    Column(modifier = modifier.background(colors.surface)) {
        // Search & Filter Section
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.surfaceContainerLow)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "GERÇEK KONUM VE İSTASYON ARA",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.onSurfaceVariant
                )
                Text(
                    text = "${uiState.rangeKm} km Menzil",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.onSurface
                )
            }

            // Search Field + Ara Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .background(colors.surface)
                        .border(1.dp, colors.outlineVariant)
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = null,
                        tint = colors.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                    Box(modifier = Modifier.weight(1f)) {
                        if (uiState.navSearchQuery.isEmpty()) {
                            Text(
                                text = "Adres, AVM, şehir ara...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.onSurfaceVariant
                            )
                        }
                        BasicTextField(
                            value = uiState.navSearchQuery,
                            onValueChange = viewModel::updateNavSearchQuery,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(color = colors.onSurface),
                            cursorBrush = SolidColor(colors.primaryContainer),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(onSearch = { viewModel.executePlaceSearch() }),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("nav_search_input")
                        )
                    }
                }

                SharpActionButton(
                    text = if (uiState.isSearchingPlaces) "..." else "Ara",
                    isPrimary = true,
                    onClick = viewModel::executePlaceSearch,
                    testTag = "nav_search_submit"
                )
            }

            // Search Results from Nominatim OpenStreetMap
            if (uiState.placeSearchResults.isNotEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, semantic.crimsonAccent)
                        .background(colors.surface)
                ) {
                    uiState.placeSearchResults.take(5).forEachIndexed { idx, place ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .clickable { viewModel.selectPlaceSearchResult(place) }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Place,
                                    contentDescription = null,
                                    tint = semantic.crimsonAccent,
                                    modifier = Modifier.size(18.dp)
                                )
                                Column {
                                    Text(
                                        text = place.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = colors.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = place.subtitle,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "${place.distanceKm} km",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.onSurface
                            )
                        }
                        if (idx < uiState.placeSearchResults.take(5).lastIndex) {
                            HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)
                        }
                    }
                }
            }

            // Category Filter Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, colors.outlineVariant)
                    .background(colors.surface)
                    .height(IntrinsicSize.Min)
            ) {
                NavFilter.entries.forEachIndexed { index, filter ->
                    val selected = filter == uiState.navFilter
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .background(if (selected) colors.primaryContainer else colors.surface)
                            .clickable { viewModel.selectNavFilter(filter) }
                            .testTag("nav_filter_${filter.name.lowercase()}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = filter.label.uppercase(),
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) colors.onPrimary else colors.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                    if (index < NavFilter.entries.lastIndex) {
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

        // Charging Stops Near GPS
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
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
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .border(1.dp, colors.outlineVariant)
                        .background(colors.surfaceContainerLow)
                        .clickable { viewModel.refreshNearbyChargingStations() }
                        .testTag("nav_refresh_stations"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Refresh,
                        contentDescription = "Yakın şarj istasyonlarını yenile",
                        tint = colors.onSurface
                    )
                }
            }
            HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, colors.outlineVariant)
                    .background(colors.surfaceContainerLow)
            ) {
                if (uiState.isLoadingStations) {
                    Text(
                        text = "OpenStreetMap üzerinden yakın şarj istasyonları sorgulanıyor...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                } else if (filteredStops.isEmpty()) {
                    Text(
                        text = "Eşleşen şarj istasyonu bulunamadı.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                } else {
                    filteredStops.forEachIndexed { index, stop ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .clickable { viewModel.selectChargingStopAsRoute(stop) }
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = stop.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${stop.operator} · ${stop.powerKw} kW · ${stop.distanceKm} km",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.onSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            SharpActionButton(
                                text = if (stop.isAddedToRoute) "Eklendi" else "Git",
                                isPrimary = stop.isAddedToRoute,
                                onClick = { viewModel.selectChargingStopAsRoute(stop) },
                                testTag = "nav_stop_toggle_${stop.id}"
                            )
                        }
                        if (index < filteredStops.lastIndex) {
                            HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)
                        }
                    }
                }
            }

            // Saved Destinations
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "KAYITLI HEDEFLER",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.onSurfaceVariant
                )
                Text(
                    text = "KONUMU EV KAYDET",
                    style = MaterialTheme.typography.labelSmall,
                    color = semantic.crimsonAccent,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable(onClick = viewModel::saveCurrentLocationAsHome)
                        .padding(horizontal = 6.dp, vertical = 12.dp)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                uiState.savedDestinations.forEach { dest ->
                    val isActive = uiState.activeRouteName == dest.name
                    Surface(
                        onClick = { viewModel.selectSavedDestination(dest) },
                        color = colors.surfaceContainerLow,
                        border = BorderStroke(1.dp, if (isActive) semantic.crimsonAccent else colors.outlineVariant),
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("nav_saved_${dest.id}")
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = if (dest.id == "home") Icons.Outlined.Home else Icons.Outlined.Work,
                                    contentDescription = null,
                                    tint = colors.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = dest.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = if (isActive) "Aktif · ${dest.etaMinutes} dk" else "${dest.etaMinutes} dk · ${dest.distanceKm} km",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isActive) semantic.crimsonAccent else colors.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}
