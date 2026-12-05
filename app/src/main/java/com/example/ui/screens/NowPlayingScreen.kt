package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.PlaybackUiState
import com.example.model.RepeatMode
import com.example.ui.components.MetroActionTile
import com.example.ui.components.ZuneArtworkBox
import com.example.ui.components.ZuneEqualizerBars
import com.example.ui.components.formatDuration
import com.example.ui.components.zuneNavigationGestures
import com.example.ui.theme.LocalZuneAccent
import com.example.ui.theme.LocalZuneThemeTokens
import com.example.ui.theme.ZuneBlack
import com.example.ui.theme.ZuneBorder
import com.example.ui.theme.ZuneObsidian
import com.example.ui.theme.ZuneTextMuted
import com.example.ui.theme.ZuneTextSecondary
import com.example.ui.theme.ZuneTile
import com.example.ui.theme.ZuneWhite

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NowPlayingScreen(
    playbackState: PlaybackUiState,
    favorites: Set<String>,
    pinnedIds: Set<String>,
    onBack: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onToggleFavorite: (String) -> Unit,
    onTogglePin: (String) -> Unit,
    onSelectQueueIndex: (Int) -> Unit,
    onOpenExternalLink: (String) -> Unit,
    onLaunchScreensaver: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val accent = LocalZuneAccent.current
    val tokens = LocalZuneThemeTokens.current
    val context = LocalContext.current
    val item = playbackState.currentItem
    var showQueueSheet by remember { mutableStateOf(false) }
    var dragAccumulated by remember { mutableFloatStateOf(0f) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(tokens.canvas)
            .zuneNavigationGestures(
                handleHorizontal = true,
                handleSwipeUp = true,
                onSwipeLeft = onBack,
                onSwipeUp = { showQueueSheet = true }
            )
    ) {
        com.example.ui.components.ZuneWallpaperBackdrop(dimOverlayAlpha = 0.68f)

        BoxWithConstraints(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(horizontal = 16.dp, vertical = 8.dp)) {
            val wide = maxWidth > maxHeight && maxWidth >= 480.dp
            val artwork: @Composable (Modifier) -> Unit = { artworkModifier ->
            // Swipeable Square Album Art (swipe left/right to skip like Zune HD!)
            Box(
                modifier = artworkModifier
                    .border(1.dp, ZuneBorder)
                    .pointerInput(item?.id) {
                        detectHorizontalDragGestures(
                            onDragEnd = {
                                if (dragAccumulated < -120f) onNext()
                                else if (dragAccumulated > 120f) onPrevious()
                                dragAccumulated = 0f
                            },
                            onDragCancel = { dragAccumulated = 0f },
                            onHorizontalDrag = { _, dragAmount ->
                                dragAccumulated += dragAmount
                            }
                        )
                    }
                    .testTag("now_playing_artwork")
            ) {
                ZuneArtworkBox(item = item, modifier = Modifier.fillMaxSize())
                if (item != null) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .background(ZuneBlack.copy(alpha = 0.78f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = item.formatLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = accent.primary
                        )
                    }
                }
            }

            }
            val details: @Composable () -> Unit = {
            Spacer(modifier = Modifier.height(22.dp))

            // Track Metadata + Pin & Favorite Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item?.title?.lowercase() ?: "select a track",
                        style = MaterialTheme.typography.headlineLarge,
                        color = ZuneWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = item?.album?.lowercase() ?: "zhd2 collection",
                        style = MaterialTheme.typography.bodyLarge,
                        color = ZuneTextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (item != null) {
                    val isFav = item.id in favorites
                    val isPin = item.id in pinnedIds
                    IconButton(
                        onClick = { onToggleFavorite(item.id) },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("now_playing_fav_btn")
                    ) {
                        Icon(
                            imageVector = if (isFav) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            contentDescription = "Favorite track",
                            tint = if (isFav) accent.primary else ZuneTextSecondary
                        )
                    }
                    IconButton(
                        onClick = { onTogglePin(item.id) },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("now_playing_pin_btn")
                    ) {
                        Icon(
                            imageVector = if (isPin) Icons.Filled.PushPin else Icons.Outlined.PushPin,
                            contentDescription = "Pin to Quickplay",
                            tint = if (isPin) accent.secondary else ZuneTextSecondary
                        )
                    }
                }
            }

            if (item != null && !item.isVideo) {
                var showSpotifyMenu by remember { mutableStateOf(false) }
                Box {
                    MetroActionTile(
                        label = "find on spotify",
                        accentHighlight = true,
                        onClick = { showSpotifyMenu = true },
                        modifier = Modifier.fillMaxWidth()
                    )
                    androidx.compose.material3.DropdownMenu(
                        expanded = showSpotifyMenu,
                        onDismissRequest = { showSpotifyMenu = false }
                    ) {
                        listOf(
                            "song" to "${item.title} ${item.artist}",
                            "album" to "${item.album} ${item.artist}",
                            "artist" to item.artist
                        ).forEach { (label, query) ->
                            androidx.compose.material3.DropdownMenuItem(
                                text = { Text("find $label") },
                                onClick = {
                                    showSpotifyMenu = false
                                    onOpenExternalLink("https://open.spotify.com/search/" + android.net.Uri.encode(query))
                                }
                            )
                        }
                    }
                }
            }

            }
            val transport: @Composable () -> Unit = {
            // Zune Seekbar & Timestamps
            val duration = playbackState.durationMs.coerceAtLeast(1L)
            var scrubbingValue by remember(item?.id) { mutableStateOf<Float?>(null) }
            val currentFraction = (playbackState.positionMs.toFloat() / duration.toFloat()).coerceIn(0f, 1f)

            Slider(
                value = scrubbingValue ?: currentFraction,
                onValueChange = { scrubbingValue = it },
                onValueChangeFinished = {
                    scrubbingValue?.let { frac -> onSeekTo((frac * duration).toLong()) }
                    scrubbingValue = null
                },
                colors = SliderDefaults.colors(
                    thumbColor = ZuneWhite,
                    activeTrackColor = accent.primary,
                    inactiveTrackColor = ZuneBorder
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("now_playing_slider")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = formatDuration(
                        scrubbingValue?.let { (it * duration).toLong() } ?: playbackState.positionMs
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = ZuneTextSecondary
                )
                Text(
                    text = if (playbackState.durationMs > 0L) formatDuration(playbackState.durationMs) else "LIVE",
                    style = MaterialTheme.typography.labelSmall,
                    color = ZuneTextSecondary
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Transport Controls Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onToggleShuffle,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("now_playing_shuffle")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Shuffle,
                        contentDescription = "Toggle shuffle",
                        tint = if (playbackState.shuffleEnabled) accent.primary else ZuneTextMuted
                    )
                }

                IconButton(
                    onClick = onPrevious,
                    modifier = Modifier
                        .size(56.dp)
                        .testTag("now_playing_prev")
                ) {
                    Icon(
                        imageVector = Icons.Filled.SkipPrevious,
                        contentDescription = "Previous track",
                        tint = ZuneWhite,
                        modifier = Modifier.size(36.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .size(70.dp)
                        .border(2.dp, ZuneWhite, CircleShape)
                        .background(accent.primary.copy(alpha = 0.2f), CircleShape)
                        .clickable(onClick = onTogglePlayPause)
                        .testTag("now_playing_play_pause"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (playbackState.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = if (playbackState.isPlaying) "Pause" else "Play",
                        tint = ZuneWhite,
                        modifier = Modifier.size(38.dp)
                    )
                }

                IconButton(
                    onClick = onNext,
                    modifier = Modifier
                        .size(56.dp)
                        .testTag("now_playing_next")
                ) {
                    Icon(
                        imageVector = Icons.Filled.SkipNext,
                        contentDescription = "Next track",
                        tint = ZuneWhite,
                        modifier = Modifier.size(36.dp)
                    )
                }

                IconButton(
                    onClick = onCycleRepeat,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("now_playing_repeat")
                ) {
                    val icon = if (playbackState.repeatMode == RepeatMode.ONE) {
                        Icons.Filled.RepeatOne
                    } else {
                        Icons.Filled.Repeat
                    }
                    Icon(
                        imageVector = icon,
                        contentDescription = "Cycle repeat mode",
                        tint = if (playbackState.repeatMode != RepeatMode.OFF) accent.primary else ZuneTextMuted
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "SWIPE ARTWORK TO SKIP • ${playbackState.queue.size} IN QUEUE",
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.3.sp),
                color = ZuneTextMuted
            )
            Spacer(modifier = Modifier.height(8.dp))
            }
            Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
            // Top Bar: Back + Zune Artist Mega Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("now_playing_back")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = ZuneWhite
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "NOW PLAYING",
                        style = MaterialTheme.typography.labelSmall,
                        color = accent.primary
                    )
                    Text(
                        text = item?.artist?.lowercase() ?: "nothing queued",
                        style = MaterialTheme.typography.displaySmall,
                        color = ZuneWhite.copy(alpha = 0.85f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (item != null && !item.isVideo) {
                    IconButton(
                        onClick = onLaunchScreensaver,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("now_playing_screensaver_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = "Launch screensaver",
                            tint = accent.primary
                        )
                    }
                }
                IconButton(
                    onClick = { showQueueSheet = true },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("now_playing_queue_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.QueueMusic,
                        contentDescription = "Up next queue",
                        tint = ZuneWhite
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

                if (wide) {
                    Row(Modifier.weight(1f).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        BoxWithConstraints(Modifier.weight(1f).fillMaxSize(), contentAlignment = Alignment.Center) {
                            artwork(Modifier.size(minOf(maxWidth, maxHeight)))
                        }
                        Spacer(Modifier.width(16.dp))
                        Column(Modifier.weight(1.4f).fillMaxSize().verticalScroll(rememberScrollState())) {
                            transport()
                            details()
                        }
                    }
                } else {
                    Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally) {
                        artwork(Modifier.fillMaxWidth(0.78f).widthIn(max = 420.dp).aspectRatio(1f))
                        details()
                    }
                    transport()
                }
            }
        }
    }

    if (showQueueSheet) {
        ModalBottomSheet(
            onDismissRequest = { showQueueSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = ZuneObsidian,
            contentColor = ZuneWhite
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp)
            ) {
                Text(
                    text = "up next",
                    style = MaterialTheme.typography.displaySmall,
                    color = ZuneWhite,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                LazyColumn(
                    modifier = Modifier.height(340.dp),
                    contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(playbackState.queue) { idx, qItem ->
                        val active = idx == playbackState.currentIndex
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(if (active) accent.primary.copy(alpha = 0.2f) else ZuneTile)
                                .border(1.dp, if (active) accent.primary else ZuneBorder)
                                .clickable {
                                    onSelectQueueIndex(idx)
                                    showQueueSheet = false
                                }
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ZuneArtworkBox(item = qItem, size = 40.dp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = qItem.title.lowercase(),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = ZuneWhite,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = qItem.artist.uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ZuneTextSecondary,
                                    maxLines = 1
                                )
                            }
                            if (active) {
                                ZuneEqualizerBars(isPlaying = playbackState.isPlaying)
                            }
                        }
                    }
                }
            }
        }
    }
}
