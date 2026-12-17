package com.example.data

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaMetadataRetriever
import android.media.MediaPlayer
import android.net.Uri
import android.provider.OpenableColumns
import com.example.model.MediaSource
import com.example.model.MediaTrack
import java.util.Locale

class MediaAudioController(private val context: Context) {

    private var player: MediaPlayer? = null
    private var prepared = false
    private var activeId: String? = null

    fun playTrack(
        track: MediaTrack,
        onPrepared: (durationSec: Int) -> Unit,
        onCompleted: () -> Unit,
        onError: (String) -> Unit
    ) {
        val dataSource = track.contentUri ?: track.streamUrl
        if (dataSource == null) {
            onError("Bu parça için çalınabilir ses kaynağı yok.")
            return
        }

        // Resume if same track is already prepared
        val current = player
        if (current != null && prepared && activeId == track.id) {
            runCatching {
                if (!current.isPlaying) current.start()
            }
            return
        }

        release()
        activeId = track.id
        prepared = false

        val mp = MediaPlayer().apply {
            setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            setOnPreparedListener { readyPlayer ->
                prepared = true
                val durSec = if (track.isLiveStream) 0 else (readyPlayer.duration / 1000).coerceAtLeast(0)
                runCatching { readyPlayer.start() }
                onPrepared(durSec)
            }
            setOnCompletionListener {
                if (!track.isLiveStream) {
                    onCompleted()
                }
            }
            setOnErrorListener { _, what, extra ->
                prepared = false
                onError("Ses akışı başlatılamadı (kod $what/$extra). İnternet veya dosyayı kontrol edin.")
                true
            }
        }
        player = mp

        runCatching {
            if (track.contentUri != null) {
                mp.setDataSource(context, Uri.parse(track.contentUri))
            } else {
                mp.setDataSource(dataSource)
            }
            mp.prepareAsync()
        }.onFailure { err ->
            prepared = false
            onError("Ses kaynağı açılamadı: ${err.localizedMessage ?: "Hata"}")
        }
    }

    fun pause() {
        runCatching {
            if (prepared && player?.isPlaying == true) {
                player?.pause()
            }
        }
    }

    fun resume(onNoTrack: () -> Unit) {
        val mp = player
        if (mp != null && prepared) {
            runCatching {
                if (!mp.isPlaying) mp.start()
            }
        } else {
            onNoTrack()
        }
    }

    fun seekToSeconds(seconds: Int) {
        val mp = player ?: return
        if (!prepared) return
        runCatching {
            mp.seekTo((seconds * 1000).coerceAtLeast(0))
        }
    }

    fun currentPositionSeconds(): Int {
        val mp = player ?: return 0
        if (!prepared) return 0
        return runCatching { (mp.currentPosition / 1000).coerceAtLeast(0) }.getOrDefault(0)
    }

    fun isActivelyPlaying(): Boolean {
        return prepared && (runCatching { player?.isPlaying == true }.getOrDefault(false))
    }

    fun release() {
        prepared = false
        activeId = null
        runCatching { player?.stop() }
        runCatching { player?.release() }
        player = null
    }

    fun buildTrackFromUri(uri: Uri, index: Int): MediaTrack {
        val retriever = MediaMetadataRetriever()
        var title: String? = null
        var artist: String? = null
        var album: String? = null
        var durationSec = 0

        runCatching {
            retriever.setDataSource(context, uri)
            title = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE)
            artist = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST)
            album = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ALBUM)
            val durMs = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
            durationSec = (durMs / 1000L).toInt().coerceAtLeast(0)
        }
        runCatching { retriever.release() }

        val displayName = queryFileName(uri)?.substringBeforeLast(".") ?: "Ses Dosyası ${index + 1}"
        val cleanTitle = title?.takeIf { it.isNotBlank() } ?: displayName
        val cleanArtist = artist?.takeIf { it.isNotBlank() } ?: "USB / Cihaz"
        val cleanAlbum = album?.takeIf { it.isNotBlank() } ?: "Yerel Medya"
        val durLabel = if (durationSec > 0) {
            String.format(Locale.US, "%02d:%02d", durationSec / 60, durationSec % 60)
        } else {
            "--:--"
        }

        return MediaTrack(
            id = "usb_${uri.toString().hashCode()}_$index",
            indexLabel = String.format(Locale.US, "%02d", index + 1),
            title = cleanTitle,
            artist = cleanArtist,
            album = cleanAlbum,
            durationLabel = durLabel,
            durationSeconds = durationSec,
            source = MediaSource.USB,
            contentUri = uri.toString(),
            isLiveStream = false,
            isFavorite = false
        )
    }

    private fun queryFileName(uri: Uri): String? {
        return runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
                if (c.moveToFirst()) c.getString(0) else null
            }
        }.getOrNull()
    }
}
