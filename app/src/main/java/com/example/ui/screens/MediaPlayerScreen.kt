package com.example.ui.screens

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
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Bluetooth
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material.icons.outlined.Shuffle
import androidx.compose.material.icons.outlined.SkipNext
import androidx.compose.material.icons.outlined.SkipPrevious
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.DiLinkUiState
import com.example.model.MediaSource
import com.example.model.SoundProfile
import com.example.model.StitchImages
import com.example.ui.components.SectionHeaderStrip
import com.example.ui.components.SharpActionButton
import com.example.ui.components.SharpProgressBar
import com.example.ui.components.StitchImage
import com.example.ui.theme.LocalDiLinkColors
import com.example.viewmodel.DiLinkViewModel

@Composable
fun MediaPlayerScreen(
    uiState: DiLinkUiState,
    isExpandedWidth: Boolean,
    viewModel: DiLinkViewModel,
    onPickAudioFiles: () -> Unit,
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
            MediaLeftNowPlayingPane(
                uiState = uiState,
                viewModel = viewModel,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState())
            )
            VerticalDivider(
                thickness = 1.dp,
                color = colors.outlineVariant,
                modifier = Modifier.fillMaxHeight()
            )
            MediaRightQueuePane(
                uiState = uiState,
                viewModel = viewModel,
                onPickAudioFiles = onPickAudioFiles,
                modifier = Modifier
                    .weight(1f)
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
            MediaLeftNowPlayingPane(
                uiState = uiState,
                viewModel = viewModel,
                modifier = Modifier.fillMaxWidth()
            )
            HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)
            MediaRightQueuePane(
                uiState = uiState,
                viewModel = viewModel,
                onPickAudioFiles = onPickAudioFiles,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun MediaLeftNowPlayingPane(
    uiState: DiLinkUiState,
    viewModel: DiLinkViewModel,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val semantic = LocalDiLinkColors.current
    val track = uiState.currentTrack
    val totalSec = if (uiState.currentDurationSeconds > 0) uiState.currentDurationSeconds else (track?.durationSeconds ?: 0)
    val isLive = track?.isLiveStream == true
    val isExternal = uiState.mediaSource == MediaSource.SPOTIFY || uiState.mediaSource == MediaSource.BLUETOOTH

    Column(
        modifier = modifier.background(colors.surface),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        SectionHeaderStrip(
            leftTitle = "FIG. 03 · MEDYA VE SES KONSOLU",
            rightText = when {
                uiState.isMediaBuffering -> "BAĞLANIYOR"
                uiState.isPlaying && isLive -> "${uiState.mediaSource.label.uppercase()} · CANLI"
                uiState.isPlaying -> "${uiState.mediaSource.label.uppercase()} · ÇALIYOR"
                else -> "${uiState.mediaSource.label.uppercase()} · HAZIR"
            },
            rightBadgeColor = semantic.crimsonAccent
        )
        HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Album Cover Studio Frame
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.surfaceContainerHigh)
                    .border(1.dp, colors.outlineVariant)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (track != null && uiState.tracks.isNotEmpty()) {
                            "PARÇA ${track.indexLabel} / ${uiState.tracks.size}"
                        } else {
                            uiState.mediaSource.label.uppercase()
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant
                    )
                    Text(
                        text = if (isExternal) "SİSTEM MEDYA KONTROLÜ" else if (isLive) "CANLI YAYIN AKIŞI" else "YEREL SES ÇALAR",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant
                    )
                }

                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    StitchImage(
                        url = StitchImages.ALBUM_COVER_STUDIO,
                        fallbackRes = R.drawable.img_album_cover_1797371858908,
                        contentDescription = stringResource(R.string.cd_album_cover),
                        modifier = Modifier
                            .size(200.dp)
                            .border(1.dp, colors.outlineVariant)
                    )
                }

                HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = if (isExternal) {
                                "${uiState.mediaSource.label} Kumandası"
                            } else {
                                track?.title ?: "Ses Dosyası Seçin"
                            },
                            style = MaterialTheme.typography.headlineMedium,
                            color = colors.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (isExternal) {
                                "Oynat/Sonraki tuşları tabletteki uygulamayı yönetir"
                            } else {
                                track?.let { "${it.artist} · ${it.album}" } ?: "USB veya cihaz belleğinden müzik ekleyin"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    if (track != null && !isExternal) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .background(colors.surface)
                                .border(1.dp, colors.outlineVariant)
                                .clickable(onClick = viewModel::toggleFavoriteCurrentTrack)
                                .testTag("media_fav_btn"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (track.isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = "Favorilere ekle",
                                tint = if (track.isFavorite) semantic.crimsonAccent else colors.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Progress / Seek & Transport Controls
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (!isLive && !isExternal && totalSec > 0) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Slider(
                            value = uiState.playbackSeconds.toFloat().coerceIn(0f, totalSec.toFloat()),
                            onValueChange = { viewModel.seekPlayback(it.toInt()) },
                            valueRange = 0f..totalSec.toFloat(),
                            colors = SliderDefaults.colors(
                                thumbColor = semantic.crimsonAccent,
                                activeTrackColor = semantic.crimsonAccent,
                                inactiveTrackColor = colors.surfaceContainerHighest
                            )
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = formatMmSs(uiState.playbackSeconds),
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.onSurface
                            )
                            Text(
                                text = formatMmSs(totalSec),
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    SharpProgressBar(
                        progress = if (uiState.isPlaying) 1f else 0f,
                        fillColor = semantic.crimsonAccent,
                        heightDp = 6
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .background(if (uiState.isShuffle) colors.primaryContainer else colors.surfaceContainerLow)
                            .border(1.dp, if (uiState.isShuffle) colors.primaryContainer else colors.outlineVariant)
                            .clickable(onClick = viewModel::toggleShuffle)
                            .testTag("media_shuffle_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Shuffle,
                            contentDescription = "Karıştır",
                            tint = if (uiState.isShuffle) colors.onPrimary else colors.onSurfaceVariant
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .background(colors.surfaceContainerLow)
                                .border(1.dp, colors.outlineVariant)
                                .clickable(onClick = viewModel::previousTrack)
                                .testTag("media_prev_btn"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.SkipPrevious,
                                contentDescription = "Önceki parça",
                                tint = colors.onSurface,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .width(72.dp)
                                .height(56.dp)
                                .background(colors.primaryContainer)
                                .clickable(onClick = viewModel::togglePlayPause)
                                .testTag("media_play_pause_btn"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (uiState.isPlaying) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                                contentDescription = if (uiState.isPlaying) "Duraklat" else "Oynat",
                                tint = colors.onPrimary,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .background(colors.surfaceContainerLow)
                                .border(1.dp, colors.outlineVariant)
                                .clickable(onClick = viewModel::nextTrack)
                                .testTag("media_next_btn"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.SkipNext,
                                contentDescription = "Sonraki parça",
                                tint = colors.onSurface,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .background(if (uiState.isRepeat) colors.primaryContainer else colors.surfaceContainerLow)
                            .border(1.dp, if (uiState.isRepeat) colors.primaryContainer else colors.outlineVariant)
                            .clickable(onClick = viewModel::toggleRepeat)
                            .testTag("media_repeat_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Repeat,
                            contentDescription = "Tekrarla",
                            tint = if (uiState.isRepeat) colors.onPrimary else colors.onSurfaceVariant
                        )
                    }
                }
            }
        }

        HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)

        // Real AudioManager System Volume Control Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.surfaceContainerLow)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.VolumeUp,
                    contentDescription = null,
                    tint = colors.onSurface,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "SİSTEM SESİ",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.onSurfaceVariant
                )
                Text(
                    text = "%${uiState.cabinVolume}",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.onSurface
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(colors.surface)
                        .border(1.dp, colors.outlineVariant)
                        .clickable { viewModel.adjustVolume(-8) }
                        .testTag("media_vol_down"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Remove,
                        contentDescription = "Sesi azalt",
                        tint = colors.onSurface
                    )
                }
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(colors.surface)
                        .border(1.dp, colors.outlineVariant)
                        .clickable { viewModel.adjustVolume(8) }
                        .testTag("media_vol_up"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Add,
                        contentDescription = "Sesi artır",
                        tint = colors.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun MediaRightQueuePane(
    uiState: DiLinkUiState,
    viewModel: DiLinkViewModel,
    onPickAudioFiles: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme

    Column(
        modifier = modifier.background(colors.surface),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Media Source Switcher + Direct Action Launchers
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.surfaceContainerLow)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "MEDYA KAYNAĞI",
                style = MaterialTheme.typography.labelMedium,
                color = colors.onSurfaceVariant
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, colors.outlineVariant)
                    .background(colors.surface)
                    .height(IntrinsicSize.Min)
            ) {
                MediaSource.entries.forEachIndexed { idx, source ->
                    val selected = source == uiState.mediaSource
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .background(if (selected) colors.primaryContainer else colors.surface)
                            .clickable { viewModel.selectMediaSource(source) }
                            .testTag("media_source_${source.name.lowercase()}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = source.label.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected) colors.onPrimary else colors.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (idx < MediaSource.entries.lastIndex) {
                        VerticalDivider(
                            thickness = 1.dp,
                            color = colors.outlineVariant,
                            modifier = Modifier.fillMaxHeight()
                        )
                    }
                }
            }

            // Contextual real action button for USB / Spotify / Bluetooth
            when (uiState.mediaSource) {
                MediaSource.USB -> {
                    SharpActionButton(
                        text = "USB / Cihazdan Ses Dosyası Seç",
                        icon = Icons.Outlined.FolderOpen,
                        isCrimson = true,
                        onClick = onPickAudioFiles,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "media_pick_usb_btn"
                    )
                }
                MediaSource.SPOTIFY -> {
                    SharpActionButton(
                        text = "Spotify Uygulamasını Aç",
                        icon = Icons.Outlined.OpenInNew,
                        isCrimson = true,
                        onClick = viewModel::openExternalSourceApp,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "media_open_spotify_btn"
                    )
                }
                MediaSource.BLUETOOTH -> {
                    SharpActionButton(
                        text = "Bluetooth Ses Ayarlarını Aç",
                        icon = Icons.Outlined.Bluetooth,
                        isPrimary = true,
                        onClick = viewModel::openExternalSourceApp,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "media_open_bt_btn"
                    )
                }
                MediaSource.FM_RADIO -> Unit
            }
        }

        HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)

        // Playlist / Radio Stations Queue
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (uiState.mediaSource == MediaSource.FM_RADIO) {
                        "CANLI TÜRKÇE RADYO İSTASYONLARI"
                    } else {
                        "PARÇA LİSTESİ"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${uiState.tracks.size} ÖĞE",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.onSurfaceVariant
                )
            }
            HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, colors.outlineVariant)
                    .background(colors.surfaceContainerLow)
            ) {
                if (uiState.tracks.isEmpty()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = if (uiState.mediaSource == MediaSource.USB) {
                                "Henüz USB veya cihazdan ses dosyası seçilmedi. Yukarıdaki 'Ses Dosyası Seç' düğmesiyle MP3/FLAC/M4A dosyalarınızı çalabilirsiniz."
                            } else {
                                "Harici uygulama aktif. Tablet üzerinde Spotify veya Bluetooth ses kaynağını başlatıp buradan oynatma/ses kontrolü yapabilirsiniz."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onSurfaceVariant
                        )
                    }
                } else {
                    uiState.tracks.forEachIndexed { idx, track ->
                        val active = idx == uiState.currentTrackIndex
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(if (active) colors.primaryContainer else colors.surfaceContainerLow)
                                .clickable { viewModel.selectTrack(idx) }
                                .padding(horizontal = 14.dp, vertical = 14.dp)
                                .testTag("media_track_${track.id}"),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = track.indexLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (active) colors.onPrimary else colors.onSurfaceVariant
                                )
                                Column {
                                    Text(
                                        text = track.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (active) colors.onPrimary else colors.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = if (active && uiState.isPlaying) "${track.artist} · Çalıyor" else track.artist,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (active) colors.inversePrimary else colors.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Text(
                                text = track.durationLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (active) colors.onPrimary else colors.onSurfaceVariant
                            )
                        }
                        if (idx < uiState.tracks.lastIndex) {
                            HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)
                        }
                    }
                }
            }
        }

        HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)

        // Infinity Sound Stage / EQ Profiles
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.surfaceContainerLow)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "SES PROFİLİ",
                style = MaterialTheme.typography.labelMedium,
                color = colors.onSurfaceVariant
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SoundProfile.entries.forEach { profile ->
                    val selected = profile == uiState.soundProfile
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .background(if (selected) colors.primaryContainer else colors.surface)
                            .border(
                                1.dp,
                                if (selected) colors.primaryContainer else colors.outlineVariant
                            )
                            .clickable { viewModel.selectSoundProfile(profile) }
                            .testTag("media_eq_${profile.name.lowercase()}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = profile.label.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected) colors.onPrimary else colors.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
