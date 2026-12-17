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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AcUnit
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AirlineSeatReclineNormal
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.EvStation
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.DiLinkUiState
import com.example.model.StitchImages
import com.example.ui.components.SectionHeaderStrip
import com.example.ui.components.SharpActionButton
import com.example.ui.components.SharpToggleSwitch
import com.example.ui.components.StitchImage
import com.example.ui.theme.LocalDiLinkColors
import com.example.viewmodel.DiLinkViewModel
import java.util.Locale

@Composable
fun ClimateVehicleScreen(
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
            ClimateLeftPane(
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
            VehicleHardwareRightPane(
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
            ClimateLeftPane(
                uiState = uiState,
                viewModel = viewModel,
                modifier = Modifier.fillMaxWidth()
            )
            HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)
            VehicleHardwareRightPane(
                uiState = uiState,
                viewModel = viewModel,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun ClimateLeftPane(
    uiState: DiLinkUiState,
    viewModel: DiLinkViewModel,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val semantic = LocalDiLinkColors.current

    Column(modifier = modifier.background(colors.surface)) {
        SectionHeaderStrip(
            leftTitle = "FIG. 04 · KLİMA VE KABİN KONTROLÜ",
            rightText = uiState.outsideTempC?.let { "DIŞ: $it °C · ${uiState.weatherConditionLabel.uppercase()}" }
                ?: "KABİN ÖNİZLEME",
            rightColor = semantic.success
        )
        HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Dual-Zone Temperature & Seat Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ClimateZoneCard(
                    title = "SÜRÜCÜ BÖLGESİ",
                    tempC = uiState.driverTempC,
                    heatLevel = uiState.driverSeatHeatLevel,
                    coolLevel = uiState.driverSeatCoolLevel,
                    onDecreaseTemp = { viewModel.adjustDriverTemp(-0.5) },
                    onIncreaseTemp = { viewModel.adjustDriverTemp(0.5) },
                    onCycleHeat = viewModel::cycleDriverSeatHeat,
                    onCycleCool = viewModel::cycleDriverSeatCool,
                    tagPrefix = "climate_driver",
                    modifier = Modifier.weight(1f)
                )

                ClimateZoneCard(
                    title = "YOLCU BÖLGESİ",
                    tempC = uiState.passengerTempC,
                    heatLevel = uiState.passengerSeatHeatLevel,
                    coolLevel = uiState.passengerSeatCoolLevel,
                    onDecreaseTemp = { viewModel.adjustPassengerTemp(-0.5) },
                    onIncreaseTemp = { viewModel.adjustPassengerTemp(0.5) },
                    onCycleHeat = viewModel::cyclePassengerSeatHeat,
                    onCycleCool = viewModel::cyclePassengerSeatCool,
                    tagPrefix = "climate_passenger",
                    modifier = Modifier.weight(1f)
                )
            }

            // Fan Speed & Airflow Distribution
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.surfaceContainerLow)
                    .border(1.dp, colors.outlineVariant)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "FAN HIZI VE HAVA AKIŞI",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.onSurfaceVariant
                    )
                    Text(
                        text = "SEVİYE ${uiState.fanLevel} / 7",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.onSurface
                    )
                }

                // 7 Fan Speed Bars
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    for (level in 1..7) {
                        val active = level <= uiState.fanLevel
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .background(if (active) colors.primaryContainer else colors.surface)
                                .border(
                                    1.dp,
                                    if (active) colors.primaryContainer else colors.outlineVariant
                                )
                                .clickable { viewModel.setFanLevel(level) }
                                .testTag("fan_level_$level"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "$level",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (active) colors.onPrimary else colors.onSurfaceVariant
                            )
                        }
                    }
                }

                HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)

                // AUTO / A/C / SENK / BUZ ÇÖZME
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ClimateModeChip(
                        label = "AUTO",
                        selected = uiState.isAutoClimate,
                        onClick = viewModel::toggleAutoClimate,
                        testTag = "climate_auto_btn",
                        modifier = Modifier.weight(1f)
                    )
                    ClimateModeChip(
                        label = "A/C",
                        selected = uiState.isAcOn,
                        onClick = viewModel::toggleAc,
                        testTag = "climate_ac_btn",
                        modifier = Modifier.weight(1f)
                    )
                    ClimateModeChip(
                        label = "SENK",
                        selected = uiState.isSyncOn,
                        onClick = viewModel::toggleSync,
                        testTag = "climate_sync_btn",
                        modifier = Modifier.weight(1f)
                    )
                    ClimateModeChip(
                        label = "BUZ ÇÖZME",
                        selected = uiState.isDefrostOn,
                        useCrimson = true,
                        onClick = viewModel::toggleDefrost,
                        testTag = "climate_defrost_btn",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun ClimateZoneCard(
    title: String,
    tempC: Double,
    heatLevel: Int,
    coolLevel: Int,
    onDecreaseTemp: () -> Unit,
    onIncreaseTemp: () -> Unit,
    onCycleHeat: () -> Unit,
    onCycleCool: () -> Unit,
    tagPrefix: String,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val semantic = LocalDiLinkColors.current

    val seatStatusText = when {
        heatLevel > 0 -> "ISITMA: SEVİYE $heatLevel"
        coolLevel > 0 -> "SOĞUTMA: SEVİYE $coolLevel"
        else -> "KOLTUK: KAPALI"
    }
    val seatStatusColor = when {
        heatLevel > 0 -> semantic.crimsonAccent
        coolLevel > 0 -> colors.primaryContainer
        else -> colors.onSurfaceVariant
    }

    Column(
        modifier = modifier
            .background(colors.surfaceContainerLow)
            .border(1.dp, colors.outlineVariant)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = colors.onSurfaceVariant
            )
            Text(
                text = seatStatusText,
                style = MaterialTheme.typography.labelSmall,
                color = seatStatusColor
            )
        }
        HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)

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
                    .clickable(onClick = onDecreaseTemp)
                    .testTag("${tagPrefix}_down"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Remove,
                    contentDescription = "$title sıcaklığını düşür",
                    tint = colors.onSurface
                )
            }
            Text(
                text = String.format(Locale.US, "%.1f°", tempC),
                style = MaterialTheme.typography.displayMedium,
                color = colors.onSurface
            )
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(colors.surface)
                    .border(1.dp, colors.outlineVariant)
                    .clickable(onClick = onIncreaseTemp)
                    .testTag("${tagPrefix}_up"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Add,
                    contentDescription = "$title sıcaklığını artır",
                    tint = colors.onSurface
                )
            }
        }

        HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(
                onClick = onCycleHeat,
                color = if (heatLevel > 0) semantic.crimsonAccent else colors.surface,
                border = BorderStroke(
                    1.dp,
                    if (heatLevel > 0) semantic.crimsonAccent else colors.outlineVariant
                ),
                shape = MaterialTheme.shapes.small,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("${tagPrefix}_heat")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(horizontal = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AirlineSeatReclineNormal,
                        contentDescription = null,
                        tint = if (heatLevel > 0) colors.onSecondary else colors.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (heatLevel > 0) "ISITMA ($heatLevel)" else "ISITMA",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (heatLevel > 0) colors.onSecondary else colors.onSurfaceVariant
                    )
                }
            }

            Surface(
                onClick = onCycleCool,
                color = if (coolLevel > 0) colors.primaryContainer else colors.surface,
                border = BorderStroke(
                    1.dp,
                    if (coolLevel > 0) colors.primaryContainer else colors.outlineVariant
                ),
                shape = MaterialTheme.shapes.small,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("${tagPrefix}_cool")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(horizontal = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AcUnit,
                        contentDescription = null,
                        tint = if (coolLevel > 0) colors.onPrimary else colors.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (coolLevel > 0) "SOĞUT ($coolLevel)" else "SOĞUTMA",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (coolLevel > 0) colors.onPrimary else colors.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun ClimateModeChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
    useCrimson: Boolean = false
) {
    val colors = MaterialTheme.colorScheme
    val semantic = LocalDiLinkColors.current
    val bg = when {
        selected && useCrimson -> semantic.crimsonAccent
        selected -> colors.primaryContainer
        else -> colors.surface
    }
    val fg = when {
        selected && useCrimson -> colors.onSecondary
        selected -> colors.onPrimary
        else -> colors.onSurfaceVariant
    }
    val border = when {
        selected && useCrimson -> semantic.crimsonAccent
        selected -> colors.primaryContainer
        else -> colors.outlineVariant
    }

    Box(
        modifier = modifier
            .height(48.dp)
            .background(bg)
            .border(1.dp, border)
            .clickable(onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            maxLines = 1
        )
    }
}

@Composable
private fun VehicleHardwareRightPane(
    uiState: DiLinkUiState,
    viewModel: DiLinkViewModel,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme

    Column(modifier = modifier.background(colors.surface)) {
        SectionHeaderStrip(
            leftTitle = "ARAÇ DONANIM KONTROLLERİ",
            rightText = if (uiState.bydSystemApiAvailable) "BYD BAĞLI" else "BYD İZİN KISITLI",
            rightColor = if (uiState.bydSystemApiAvailable) colors.onSurface else colors.onSurfaceVariant
        )
        HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Vehicle Studio Render
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.surfaceContainerHigh)
                    .border(1.dp, colors.outlineVariant)
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StitchImage(
                    url = StitchImages.BYD_SEAL_U_STUDIO,
                    fallbackRes = R.drawable.img_seal_u_studio_1797371850182,
                    contentDescription = stringResource(R.string.cd_vehicle_studio),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(148.dp)
                )
                HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "LASTİKLER: 2.5 BAR",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant
                    )
                    Text(
                        text = if (uiState.isDoorsLocked) "KAPILAR: KİLİTLİ" else "KAPILAR: AÇIK",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant
                    )
                }
            }

            // Hardware Action Rows
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, colors.outlineVariant)
                    .background(colors.surfaceContainerLow)
            ) {
                HardwareActionRow(
                    icon = Icons.Outlined.DirectionsCar,
                    label = "Elektrikli Bagaj Kapağı",
                    actionText = if (uiState.isTrunkOpen) "Kapat" else "Aç",
                    isActive = uiState.isTrunkOpen,
                    onClick = viewModel::toggleTrunk,
                    testTag = "hw_trunk_btn"
                )
                HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)
                HardwareActionRow(
                    icon = Icons.Outlined.EvStation,
                    label = "Şarj Portu Kapağı",
                    actionText = if (uiState.isChargeFlapOpen) "Kapat" else "Aç",
                    isActive = uiState.isChargeFlapOpen,
                    onClick = viewModel::toggleChargeFlap,
                    testTag = "hw_charge_flap_btn"
                )
                HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)
                HardwareActionRow(
                    icon = Icons.Outlined.WbSunny,
                    label = "Panoramik Cam Tavan",
                    actionText = if (uiState.isSunroofVenting) "Kapat" else "Havalandır",
                    isActive = uiState.isSunroofVenting,
                    onClick = viewModel::toggleSunroofVent,
                    testTag = "hw_sunroof_btn"
                )
                HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)
                HardwareSwitchRow(
                    label = "Otomatik Katlanır Yan Aynalar",
                    checked = uiState.autoFoldMirrors,
                    useCrimson = false,
                    onToggle = viewModel::toggleAutoFoldMirrors,
                    testTag = "hw_mirrors_switch"
                )
                HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)
                HardwareSwitchRow(
                    label = "Yüksek Rejeneratif Frenleme",
                    checked = uiState.highRegenBraking,
                    useCrimson = true,
                    onToggle = viewModel::toggleHighRegenBraking,
                    testTag = "hw_regen_switch"
                )
            }
        }
    }
}

@Composable
private fun HardwareActionRow(
    icon: ImageVector,
    label: String,
    actionText: String,
    isActive: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = colors.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurface
            )
        }
        SharpActionButton(
            text = actionText,
            isPrimary = isActive,
            onClick = onClick,
            testTag = testTag
        )
    }
}

@Composable
private fun HardwareSwitchRow(
    label: String,
    checked: Boolean,
    useCrimson: Boolean,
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
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onSurface,
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(8.dp))
        SharpToggleSwitch(
            checked = checked,
            onCheckedChange = onToggle,
            useCrimsonWhenChecked = useCrimson,
            contentDescription = label,
            testTag = testTag
        )
    }
}
