package com.example.player

import android.content.ComponentName
import android.content.Context
import android.net.Uri
import android.os.Bundle
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionCommand
import androidx.media3.session.SessionToken
import com.example.model.EqualizerPreset
import com.example.model.PlaybackUiState
import com.example.model.RepeatMode
import com.example.model.ZuneMediaItem
import com.google.common.util.concurrent.ListenableFuture
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class ZhdPlayerManager(
    private val context: Context,
    private val scope: CoroutineScope
) {
    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var controller: MediaController? = null
    private var currentPreset: EqualizerPreset = EqualizerPreset.FLAT
    private var progressJob: Job? = null

    private val _state = MutableStateFlow(PlaybackUiState())
    val state: StateFlow<PlaybackUiState> = _state.asStateFlow()

    private val _activePlayer = MutableStateFlow<Player?>(null)
    val activePlayer: StateFlow<Player?> = _activePlayer.asStateFlow()

    private var queueItems: List<ZuneMediaItem> = emptyList()

    private val playerListener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            syncStateFromPlayer()
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            syncStateFromPlayer()
        }

        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
            syncStateFromPlayer()
        }

        override fun onShuffleModeEnabledChanged(shuffleModeEnabled: Boolean) {
            syncStateFromPlayer()
        }

        override fun onRepeatModeChanged(repeatMode: Int) {
            syncStateFromPlayer()
        }

        override fun onPlayerError(error: PlaybackException) {
            _state.update {
                it.copy(
                    isPlaying = false,
                    isBuffering = false,
                    playbackError = error.localizedMessage ?: "Unable to play this media format or stream"
                )
            }
        }
    }

    fun connect() {
        if (controllerFuture != null) return
        val sessionToken = SessionToken(context, ComponentName(context, ZhdPlaybackService::class.java))
        val future = MediaController.Builder(context, sessionToken).buildAsync()
        controllerFuture = future
        future.addListener(
            {
                runCatching {
                    val mediaController = future.get()
                    controller = mediaController
                    _activePlayer.value = mediaController
                    mediaController.addListener(playerListener)
                    applyEqualizerPreset(currentPreset)
                    syncStateFromPlayer()
                    startProgressTicker()
                }
            },
            ContextCompat.getMainExecutor(context)
        )
    }

    fun disconnect() {
        progressJob?.cancel()
        progressJob = null
        controller?.removeListener(playerListener)
        controllerFuture?.let { MediaController.releaseFuture(it) }
        controllerFuture = null
        controller = null
        _activePlayer.value = null
    }

    fun playQueue(items: List<ZuneMediaItem>, startIndex: Int = 0) {
        val playable = items.filter { it.uriString.isNotBlank() }
        if (playable.isEmpty()) return
        val safeIndex = startIndex.coerceIn(0, playable.lastIndex)
        queueItems = playable

        val player = controller ?: return
        val mediaItems = playable.map { it.toMedia3Item() }
        _state.update { it.copy(playbackError = null) }
        player.setMediaItems(mediaItems, safeIndex, 0L)
        player.prepare()
        player.play()
        syncStateFromPlayer()
    }

    fun playSingle(item: ZuneMediaItem) {
        playQueue(listOf(item), 0)
    }

    fun addToQueue(item: ZuneMediaItem) {
        if (item.uriString.isBlank()) return
        val player = controller ?: return
        queueItems = queueItems + item
        player.addMediaItem(item.toMedia3Item())
        if (player.playbackState == Player.STATE_IDLE) {
            player.prepare()
        }
        syncStateFromPlayer()
    }

    fun togglePlayPause() {
        val player = controller ?: return
        if (player.isPlaying) {
            player.pause()
        } else {
            if (player.playbackState == Player.STATE_IDLE && queueItems.isNotEmpty()) {
                player.prepare()
            }
            player.play()
        }
        syncStateFromPlayer()
    }

    fun seekTo(positionMs: Long) {
        val player = controller ?: return
        player.seekTo(positionMs.coerceAtLeast(0L))
        _state.update { it.copy(positionMs = positionMs.coerceAtLeast(0L)) }
    }

    fun seekToQueueIndex(index: Int) {
        val player = controller ?: return
        if (index in queueItems.indices) {
            player.seekToDefaultPosition(index)
            player.play()
            syncStateFromPlayer()
        }
    }

    fun next() {
        val player = controller ?: return
        if (player.hasNextMediaItem()) {
            player.seekToNextMediaItem()
            player.play()
        } else if (queueItems.isNotEmpty()) {
            player.seekToDefaultPosition(0)
            player.play()
        }
        syncStateFromPlayer()
    }

    fun previous() {
        val player = controller ?: return
        if (player.currentPosition > 3000L) {
            player.seekTo(0L)
        } else if (player.hasPreviousMediaItem()) {
            player.seekToPreviousMediaItem()
            player.play()
        }
        syncStateFromPlayer()
    }

    fun toggleShuffle() {
        val player = controller ?: return
        player.shuffleModeEnabled = !player.shuffleModeEnabled
        syncStateFromPlayer()
    }

    fun cycleRepeat() {
        val player = controller ?: return
        player.repeatMode = when (player.repeatMode) {
            Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
            Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
            else -> Player.REPEAT_MODE_OFF
        }
        syncStateFromPlayer()
    }

    fun setPlaybackSpeed(speed: Float) {
        val player = controller ?: return
        val clamped = speed.coerceIn(0.5f, 2.0f)
        player.playbackParameters = PlaybackParameters(clamped)
        _state.update { it.copy(playbackSpeed = clamped) }
    }

    fun applyEqualizerPreset(preset: EqualizerPreset) {
        currentPreset = preset
        val mediaController = controller ?: return
        val args = Bundle().apply {
            putString(ZhdPlaybackService.ARG_EQ_PRESET, preset.name)
        }
        mediaController.sendCustomCommand(
            SessionCommand(ZhdPlaybackService.CMD_SET_EQ, Bundle.EMPTY),
            args
        )
    }

    fun clearError() {
        _state.update { it.copy(playbackError = null) }
    }

    private fun startProgressTicker() {
        progressJob?.cancel()
        progressJob = scope.launch(Dispatchers.Main) {
            while (isActive) {
                val player = controller
                if (player != null) {
                    val pos = player.currentPosition.coerceAtLeast(0L)
                    val dur = player.duration.takeIf { it > 0L }
                        ?: queueItems.getOrNull(player.currentMediaItemIndex)?.durationMs
                        ?: 0L
                    _state.update {
                        it.copy(
                            positionMs = pos,
                            durationMs = dur,
                            isPlaying = player.isPlaying,
                            isBuffering = player.playbackState == Player.STATE_BUFFERING
                        )
                    }
                }
                delay(300L)
            }
        }
    }

    private fun syncStateFromPlayer() {
        val player = controller ?: return
        val idx = player.currentMediaItemIndex
        val current = queueItems.getOrNull(idx)
        val dur = player.duration.takeIf { it > 0L } ?: current?.durationMs ?: 0L
        val repeat = when (player.repeatMode) {
            Player.REPEAT_MODE_ALL -> RepeatMode.ALL
            Player.REPEAT_MODE_ONE -> RepeatMode.ONE
            else -> RepeatMode.OFF
        }
        _state.update {
            it.copy(
                currentItem = current,
                queue = queueItems,
                currentIndex = idx,
                isPlaying = player.isPlaying,
                isBuffering = player.playbackState == Player.STATE_BUFFERING,
                positionMs = player.currentPosition.coerceAtLeast(0L),
                durationMs = dur,
                shuffleEnabled = player.shuffleModeEnabled,
                repeatMode = repeat,
                playbackSpeed = player.playbackParameters.speed
            )
        }
    }

    private fun ZuneMediaItem.toMedia3Item(): MediaItem {
        val metadata = MediaMetadata.Builder()
            .setTitle(title)
            .setArtist(artist)
            .setAlbumTitle(album)
            .setArtworkUri(artworkUri?.let { Uri.parse(it) })
            .build()

        return MediaItem.Builder()
            .setMediaId(id)
            .setUri(Uri.parse(uriString))
            .setMediaMetadata(metadata)
            .build()
    }
}
