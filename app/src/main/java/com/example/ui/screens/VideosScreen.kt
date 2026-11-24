package com.example.ui.screens

import android.view.ViewGroup
import androidx.annotation.OptIn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.example.model.PlaybackUiState
import com.example.model.ZuneMediaItem
import com.example.ui.components.MetroActionTile
import com.example.ui.components.MetroPivotHeader
import com.example.ui.components.ZuneArtworkBox
import com.example.ui.components.ZuneWallpaperBackdrop
import com.example.ui.components.formatDuration
import com.example.ui.theme.LocalZuneAccent
import com.example.ui.theme.LocalZuneThemeTokens
import com.example.ui.theme.ZuneBlack
import com.example.ui.theme.ZuneBorder
import com.example.ui.theme.ZuneTextMuted
import com.example.ui.theme.ZuneTextSecondary
import com.example.ui.theme.ZuneTile
import com.example.ui.theme.ZuneWhite

@Composable
fun VideosScreen(
    videos: List<ZuneMediaItem>,
    onBack: () -> Unit,
    onPlayVideo: (ZuneMediaItem) -> Unit,
    onRemoveVideo: (String) -> Unit,
    onImportVideos: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = LocalZuneAccent.current
    val tokens = LocalZuneThemeTokens.current
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

    Box(modifier = modifier.fillMaxSize()) {
        ZuneWallpaperBackdrop(dimOverlayAlpha = 0.74f)
        Column(modifier = Modifier.fillMaxSize()) {
        MetroPivotHeader(
            title = "videos",
            tabs = listOf("all videos", "formats"),
            selectedTabIndex = selectedTab,
            onTabSelected = { selectedTab = it },
            onBack = onBack,
            subtitleBadge = "MEDIA3 THEATRE • ${videos.size} VIDEOS"
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 10.dp)
        ) {
            MetroActionTile(
                label = "+ import video files (mp4, mkv, webm)",
                accentHighlight = true,
                onClick = onImportVideos,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("videos_import_button")
            )
        }

        if (selectedTab == 1) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "SUPPORTED CONTAINERS & CODECS",
                    style = MaterialTheme.typography.labelSmall,
                    color = accent.primary
                )
                listOf(
                    "MP4 / M4V" to "H.264 AVC, H.265 HEVC, AAC",
                    "MKV / WEBM" to "VP8, VP9, AV1, Opus, Vorbis",
                    "MOV / 3GP / TS" to "Hardware-accelerated Media3 ExoPlayer surface"
                ).forEach { (fmt, desc) ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(ZuneTile)
                            .border(1.dp, ZuneBorder)
                            .padding(14.dp)
                    ) {
                        Text(text = fmt, style = MaterialTheme.typography.titleLarge, color = ZuneWhite)
                        Text(text = desc, style = MaterialTheme.typography.bodyMedium, color = ZuneTextSecondary)
                    }
                }
            }
        } else if (videos.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(28.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Filled.Movie,
                        contentDescription = null,
                        tint = accent.primary,
                        modifier = Modifier.size(56.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "no videos imported yet",
                        style = MaterialTheme.typography.headlineMedium,
                        color = ZuneWhite
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "tap \"+ import video files\" above to open any mp4, mkv, webm, or mov file on your device.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = ZuneTextSecondary
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 110.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(videos, key = { it.id }) { video ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(ZuneTile)
                            .border(1.dp, ZuneBorder)
                            .clickable { onPlayVideo(video) }
                            .padding(10.dp)
                            .testTag("video_card_${video.id}"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .width(110.dp)
                                .aspectRatio(16f / 9f)
                        ) {
                            ZuneArtworkBox(item = video, modifier = Modifier.fillMaxSize())
                            Icon(
                                imageVector = Icons.Filled.PlayArrow,
                                contentDescription = "Play video",
                                tint = ZuneWhite,
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .size(32.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = video.title.lowercase(),
                                style = MaterialTheme.typography.titleMedium,
                                color = ZuneWhite,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${video.formatLabel} • ${formatDuration(video.durationMs)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = accent.primary
                            )
                        }
                        IconButton(
                            onClick = { onRemoveVideo(video.id) },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                imageVector = Icons.Filled.DeleteOutline,
                                contentDescription = "Remove video",
                                tint = ZuneTextMuted
                            )
                        }
                    }
                }
            }
        }
        }
    }
}

@OptIn(UnstableApi::class)
@Composable
fun VideoPlayerScreen(
    player: Player?,
    playbackState: PlaybackUiState,
    onSetSpeed: (Float) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = LocalZuneAccent.current
    var resizeMode by remember { mutableIntStateOf(AspectRatioFrameLayout.RESIZE_MODE_FIT) }
    val speeds = listOf(0.75f, 1.0f, 1.25f, 1.5f, 2.0f)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ZuneBlack)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("video_player_back")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back to videos",
                    tint = ZuneWhite
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = playbackState.currentItem?.title?.lowercase() ?: "video playback",
                    style = MaterialTheme.typography.titleLarge,
                    color = ZuneWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = playbackState.currentItem?.formatLabel ?: "MEDIA3",
                    style = MaterialTheme.typography.labelSmall,
                    color = accent.primary
                )
            }
            MetroActionTile(
                label = if (resizeMode == AspectRatioFrameLayout.RESIZE_MODE_FIT) "fit" else "fill",
                onClick = {
                    resizeMode = if (resizeMode == AspectRatioFrameLayout.RESIZE_MODE_FIT) {
                        AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                    } else {
                        AspectRatioFrameLayout.RESIZE_MODE_FIT
                    }
                }
            )
            Spacer(modifier = Modifier.width(8.dp))
            MetroActionTile(
                label = "${playbackState.playbackSpeed}x",
                accentHighlight = playbackState.playbackSpeed != 1.0f,
                onClick = {
                    val idx = speeds.indexOfFirst { it == playbackState.playbackSpeed }
                    val nextSpeed = speeds[(idx + 1) % speeds.size]
                    onSetSpeed(nextSpeed)
                }
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(ZuneBlack)
        ) {
            if (player != null) {
                AndroidView(
                    factory = { ctx ->
                        PlayerView(ctx).apply {
                            layoutParams = ViewGroup.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )
                            useController = true
                            setShowBuffering(PlayerView.SHOW_BUFFERING_WHEN_PLAYING)
                        }
                    },
                    update = { view ->
                        if (view.player !== player) {
                            view.player = player
                        }
                        view.resizeMode = resizeMode
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}
