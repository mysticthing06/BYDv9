package com.example

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.GpsOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.DiLinkDestination
import com.example.model.GearPosition
import com.example.ui.components.DiagnosticsAndPermissionsDialog
import com.example.ui.components.DiLinkBottomDock
import com.example.ui.components.DiLinkTopHeader
import com.example.ui.components.SharpActionButton
import com.example.ui.components.StatusToastStrip
import com.example.ui.screens.ChargingBatteryScreen
import com.example.ui.screens.ClimateVehicleScreen
import com.example.ui.screens.HomeCockpitScreen
import com.example.ui.screens.MediaPlayerScreen
import com.example.ui.screens.NavigationScreen
import com.example.ui.screens.VehicleClusterAndMobileScreen
import com.example.ui.theme.DiLinkTheme
import com.example.ui.theme.LocalDiLinkColors
import com.example.viewmodel.DiLinkViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: DiLinkViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            val lifecycleOwner = LocalLifecycleOwner.current
            DisposableEffect(lifecycleOwner) {
                val observer = LifecycleEventObserver { _, event ->
                    if (event == Lifecycle.Event.ON_RESUME) {
                        viewModel.refreshSystemStatus()
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
            }

            val locationPermissionLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestMultiplePermissions()
            ) {
                viewModel.onPermissionsUpdated()
            }

            val bluetoothPermissionLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestMultiplePermissions()
            ) {
                viewModel.refreshSystemStatus()
            }

            val audioPickerLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.OpenMultipleDocuments()
            ) { uris ->
                if (uris.isNotEmpty()) {
                    viewModel.addUsbAudioUris(uris)
                }
            }

            val requestLocation: () -> Unit = {
                locationPermissionLauncher.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                )
            }

            val requestBluetooth: () -> Unit = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    bluetoothPermissionLauncher.launch(
                        arrayOf(Manifest.permission.BLUETOOTH_CONNECT)
                    )
                } else {
                    viewModel.refreshSystemStatus()
                }
            }

            val pickAudioFiles: () -> Unit = {
                audioPickerLauncher.launch(arrayOf("audio/*"))
            }

            DiLinkTheme(darkTheme = uiState.isDarkMode) {
                DiLinkAppShell(
                    viewModel = viewModel,
                    uiState = uiState,
                    onRequestLocationPermission = requestLocation,
                    onRequestBluetoothPermission = requestBluetooth,
                    onPickAudioFiles = pickAudioFiles
                )
            }
        }
    }
}

@Composable
fun DiLinkAppShell(
    viewModel: DiLinkViewModel,
    uiState: com.example.model.DiLinkUiState,
    onRequestLocationPermission: () -> Unit,
    onRequestBluetoothPermission: () -> Unit,
    onPickAudioFiles: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(enabled = uiState.activeDestination != DiLinkDestination.HOME) {
        viewModel.selectDestination(DiLinkDestination.HOME)
    }

    if (uiState.showDiagnosticsSheet) {
        DiagnosticsAndPermissionsDialog(
            uiState = uiState,
            onDismiss = { viewModel.setDiagnosticsSheetVisible(false) },
            onRequestLocationPermission = onRequestLocationPermission,
            onRequestBluetoothPermission = onRequestBluetoothPermission,
            onProbeBydBridge = viewModel::probeBydBridge,
            onConnectObd = viewModel::connectObdDevice,
            onDisconnectObd = viewModel::disconnectObd,
            onCalibrateBattery = viewModel::setCalibratedBatteryPercent,
            onOpenAdbSettings = viewModel::openAdbDeveloperSettings,
            onOpenBydAccount = viewModel::openBydAccountApp
        )
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        val isExpandedWidth = maxWidth >= 720.dp
        val isCompactWidth = maxWidth < 600.dp

        Column(modifier = Modifier.fillMaxSize()) {
            DiLinkTopHeader(
                uiState = uiState,
                compact = isCompactWidth,
                onToggleTheme = viewModel::toggleDarkMode,
                onGearClick = {
                    val entries = GearPosition.entries
                    val nextGear = entries[(uiState.gearPosition.ordinal + 1) % entries.size]
                    viewModel.selectGear(nextGear)
                },
                onOpenDiagnostics = { viewModel.setDiagnosticsSheetVisible(true) }
            )

            if (!uiState.hasLocationPermission) {
                GpsPermissionPromptBar(
                    onRequestLocation = onRequestLocationPermission,
                    onOpenDiagnostics = { viewModel.setDiagnosticsSheetVisible(true) }
                )
            }

            StatusToastStrip(
                message = uiState.statusBannerMessage,
                onDismiss = viewModel::dismissBanner
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                Crossfade(
                    targetState = uiState.activeDestination,
                    label = "dilink_screen_crossfade"
                ) { destination ->
                    when (destination) {
                        DiLinkDestination.HOME -> HomeCockpitScreen(
                            uiState = uiState,
                            isExpandedWidth = isExpandedWidth,
                            viewModel = viewModel
                        )
                        DiLinkDestination.NAVIGATION -> NavigationScreen(
                            uiState = uiState,
                            isExpandedWidth = isExpandedWidth,
                            viewModel = viewModel
                        )
                        DiLinkDestination.CLIMATE -> ClimateVehicleScreen(
                            uiState = uiState,
                            isExpandedWidth = isExpandedWidth,
                            viewModel = viewModel
                        )
                        DiLinkDestination.CHARGING -> ChargingBatteryScreen(
                            uiState = uiState,
                            isExpandedWidth = isExpandedWidth,
                            viewModel = viewModel
                        )
                        DiLinkDestination.MEDIA -> MediaPlayerScreen(
                            uiState = uiState,
                            isExpandedWidth = isExpandedWidth,
                            viewModel = viewModel,
                            onPickAudioFiles = onPickAudioFiles
                        )
                        DiLinkDestination.VEHICLE -> VehicleClusterAndMobileScreen(
                            uiState = uiState,
                            isExpandedWidth = isExpandedWidth,
                            viewModel = viewModel
                        )
                    }
                }
            }

            DiLinkBottomDock(
                activeDestination = uiState.activeDestination,
                compact = isCompactWidth,
                onSelectDestination = viewModel::selectDestination
            )
        }
    }
}

@Composable
private fun GpsPermissionPromptBar(
    onRequestLocation: () -> Unit,
    onOpenDiagnostics: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val semantic = LocalDiLinkColors.current
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.surfaceContainerHigh)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .clickable(onClick = onOpenDiagnostics),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.GpsOff,
                    contentDescription = null,
                    tint = semantic.crimsonAccent,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Canlı hız, harita, hava durumu ve şarj istasyonları için GPS izni gerekli",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            SharpActionButton(
                text = "GPS Aç",
                isCrimson = true,
                onClick = onRequestLocation,
                testTag = "gps_permission_cta"
            )
        }
        HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)
    }
}
