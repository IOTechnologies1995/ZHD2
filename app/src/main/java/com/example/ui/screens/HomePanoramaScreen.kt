package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.PandoraStation
import com.example.model.PlaybackUiState
import com.example.model.ZuneMediaItem
import com.example.model.ZuneUiStyle
import com.example.ui.components.ZuneArtworkBox
import com.example.ui.components.ZuneEqualizerBars
import com.example.ui.components.ZuneWallpaperBackdrop
import com.example.ui.components.zuneHdKineticEntrance
import com.example.ui.theme.LocalZuneAccent
import com.example.ui.theme.LocalZuneThemeTokens
import com.example.ui.theme.LocalZuneUiStyle
import com.example.ui.theme.PandoraBlue
import com.example.ui.theme.SpotifyEmerald
import com.example.ui.theme.Win8TileAmber
import com.example.ui.theme.Win8TileBlue
import com.example.ui.theme.Win8TileCrimson
import com.example.ui.theme.Win8TilePurple
import com.example.ui.theme.Win8TileTeal
import com.example.ui.theme.ZuneBlack
import com.example.ui.theme.ZuneTextMuted
import com.example.ui.theme.ZuneTextSecondary
import com.example.ui.theme.ZuneWhite
import com.example.viewmodel.PandoraUiState
import com.example.viewmodel.SpotifyUiState
import kotlinx.coroutines.launch

@Composable
fun HomePanoramaScreen(
    playbackState: PlaybackUiState,
    audioCount: Int,
    videoCount: Int,
    pinnedItems: List<ZuneMediaItem>,
    recentItems: List<ZuneMediaItem>,
    spotifyState: SpotifyUiState,
    pandoraState: PandoraUiState,
    onOpenMusic: () -> Unit,
    onOpenVideos: () -> Unit,
    onOpenSpotify: () -> Unit,
    onOpenPandora: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenNowPlaying: () -> Unit,
    onPlayTile: (ZuneMediaItem) -> Unit,
    onLaunchPandoraStation: (PandoraStation) -> Unit,
    onImportFiles: () -> Unit,
    onImportFolder: () -> Unit,
    modifier: Modifier = Modifier
) {
    when (LocalZuneUiStyle.current) {
        ZuneUiStyle.ZUNE_CLASSIC -> ClassicZuneHomeScreen(
            playbackState = playbackState,
            audioCount = audioCount,
            videoCount = videoCount,
            pinnedItems = pinnedItems,
            spotifyState = spotifyState,
            pandoraState = pandoraState,
            onOpenMusic = onOpenMusic,
            onOpenVideos = onOpenVideos,
            onOpenSpotify = onOpenSpotify,
            onOpenPandora = onOpenPandora,
            onOpenSettings = onOpenSettings,
            onOpenNowPlaying = onOpenNowPlaying,
            onPlayTile = onPlayTile,
            onImportFiles = onImportFiles,
            onImportFolder = onImportFolder,
            modifier = modifier
        )
        ZuneUiStyle.WINDOWS_8_METRO -> Windows8StartScreen(
            playbackState = playbackState,
            audioCount = audioCount,
            videoCount = videoCount,
            pinnedItems = pinnedItems,
            spotifyState = spotifyState,
            pandoraState = pandoraState,
            onOpenMusic = onOpenMusic,
            onOpenVideos = onOpenVideos,
            onOpenSpotify = onOpenSpotify,
            onOpenPandora = onOpenPandora,
            onOpenSettings = onOpenSettings,
            onOpenNowPlaying = onOpenNowPlaying,
            onPlayTile = onPlayTile,
            onImportFiles = onImportFiles,
            onImportFolder = onImportFolder,
            modifier = modifier
        )
        ZuneUiStyle.ZUNE_HD -> ZuneHdPanoramaHome(
            playbackState = playbackState,
            audioCount = audioCount,
            videoCount = videoCount,
            pinnedItems = pinnedItems,
            recentItems = recentItems,
            spotifyState = spotifyState,
            pandoraState = pandoraState,
            onOpenMusic = onOpenMusic,
            onOpenVideos = onOpenVideos,
            onOpenSpotify = onOpenSpotify,
            onOpenPandora = onOpenPandora,
            onOpenSettings = onOpenSettings,
            onOpenNowPlaying = onOpenNowPlaying,
            onPlayTile = onPlayTile,
            onLaunchPandoraStation = onLaunchPandoraStation,
            onImportFiles = onImportFiles,
            onImportFolder = onImportFolder,
            modifier = modifier
        )
    }
}

@Composable
private fun ZuneHdPanoramaHome(
    playbackState: PlaybackUiState,
    audioCount: Int,
    videoCount: Int,
    pinnedItems: List<ZuneMediaItem>,
    recentItems: List<ZuneMediaItem>,
    spotifyState: SpotifyUiState,
    pandoraState: PandoraUiState,
    onOpenMusic: () -> Unit,
    onOpenVideos: () -> Unit,
    onOpenSpotify: () -> Unit,
    onOpenPandora: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenNowPlaying: () -> Unit,
    onPlayTile: (ZuneMediaItem) -> Unit,
    onLaunchPandoraStation: (PandoraStation) -> Unit,
    onImportFiles: () -> Unit,
    onImportFolder: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = LocalZuneAccent.current
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { 4 })
    val scope = rememberCoroutineScope()

    BoxWithConstraints(
        modifier = modifier.fillMaxSize()
    ) {
        val totalProgress = pagerState.currentPage + pagerState.currentPageOffsetFraction

        // Authentic Zune HD Parallax Custom Wallpaper Canvas
        ZuneWallpaperBackdrop(
            parallaxOffsetPx = -totalProgress * 84f,
            dimOverlayAlpha = 0.42f
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            // Minimal Zune HD Top Panorama Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf("zhd2", "pins", "history", "services").forEachIndexed { idx, label ->
                        val active = pagerState.currentPage == idx
                        Text(
                            text = label.uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(
                                letterSpacing = 1.8.sp,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Normal
                            ),
                            color = if (active) accent.primary else ZuneWhite.copy(alpha = 0.36f),
                            modifier = Modifier
                                .clickable { scope.launch { pagerState.animateScrollToPage(idx) } }
                                .padding(vertical = 4.dp)
                                .testTag("panorama_tab_$label")
                        )
                    }
                }

                if (playbackState.currentItem != null) {
                    Row(
                        modifier = Modifier
                            .clickable(onClick = onOpenNowPlaying)
                            .padding(vertical = 4.dp)
                            .testTag("panorama_now_playing_pill"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ZuneEqualizerBars(isPlaying = playbackState.isPlaying)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "PLAYING",
                            style = MaterialTheme.typography.labelSmall,
                            color = ZuneWhite
                        )
                    }
                }
            }

            // Authentic Zune HD Peek-a-Boo Panorama (next pane peeks in from the right edge)
            HorizontalPager(
                state = pagerState,
                contentPadding = PaddingValues(end = 48.dp),
                pageSpacing = 8.dp,
                beyondViewportPageCount = 1,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                when (page) {
                    0 -> ZuneHdKineticMainMenuPane(
                        playbackState = playbackState,
                        audioCount = audioCount,
                        videoCount = videoCount,
                        spotifyConnected = spotifyState.isConnected,
                        pandoraInstalled = pandoraState.isPandoraAppInstalled,
                        onOpenMusic = onOpenMusic,
                        onOpenVideos = onOpenVideos,
                        onOpenSpotify = onOpenSpotify,
                        onOpenPandora = onOpenPandora,
                        onOpenSettings = onOpenSettings,
                        onOpenNowPlaying = onOpenNowPlaying,
                        onImportFiles = onImportFiles,
                        onImportFolder = onImportFolder
                    )
                    1 -> ZuneHdPinsPane(
                        pinnedItems = pinnedItems,
                        currentlyPlayingId = playbackState.currentItem?.id,
                        isPlaying = playbackState.isPlaying,
                        onPlayTile = onPlayTile
                    )
                    2 -> ZuneHdHistoryPane(
                        recentItems = recentItems,
                        currentlyPlayingId = playbackState.currentItem?.id,
                        isPlaying = playbackState.isPlaying,
                        onPlayTile = onPlayTile
                    )
                    else -> PanoramaServicesPane(
                        spotifyState = spotifyState,
                        pandoraState = pandoraState,
                        onOpenSpotify = onOpenSpotify,
                        onOpenPandora = onOpenPandora,
                        onLaunchPandoraStation = onLaunchPandoraStation
                    )
                }
            }
        }
    }
}

/**
 * 2007 Original Zune OS (Zune 30 / 80 / 120) Twist Menu Layout
 */
@Composable
private fun ClassicZuneHomeScreen(
    playbackState: PlaybackUiState,
    audioCount: Int,
    videoCount: Int,
    pinnedItems: List<ZuneMediaItem>,
    spotifyState: SpotifyUiState,
    pandoraState: PandoraUiState,
    onOpenMusic: () -> Unit,
    onOpenVideos: () -> Unit,
    onOpenSpotify: () -> Unit,
    onOpenPandora: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenNowPlaying: () -> Unit,
    onPlayTile: (ZuneMediaItem) -> Unit,
    onImportFiles: () -> Unit,
    onImportFolder: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = LocalZuneAccent.current
    val tokens = LocalZuneThemeTokens.current
    var focusedMenuIndex by rememberSaveable { mutableIntStateOf(0) }

    val classicItems = listOf(
        Triple("music", "$audioCount tracks • mp3/flac/wav", onOpenMusic),
        Triple("videos", "$videoCount videos • mp4/mkv/webm", onOpenVideos),
        Triple("spotify", if (spotifyState.isConnected) "connected" else "connect account", onOpenSpotify),
        Triple("pandora", if (pandoraState.isPandoraAppInstalled) "app linked" else "stations & radio", onOpenPandora),
        Triple("now playing", playbackState.currentItem?.title?.lowercase() ?: "open player", onOpenNowPlaying),
        Triple("settings", "ui style • fonts • eq", onOpenSettings)
    )

    Box(modifier = modifier.fillMaxSize()) {
        ZuneWallpaperBackdrop(dimOverlayAlpha = 0.72f)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
        // Classic Zune Top Header & Horizontal Twist Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "ZUNE // ZHD2",
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 2.2.sp),
                color = accent.secondary
            )
            Text(
                text = "ORIGINAL OS",
                style = MaterialTheme.typography.labelSmall,
                color = ZuneTextMuted
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            classicItems.forEachIndexed { idx, (label, _, _) ->
                val selected = idx == focusedMenuIndex
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Light
                    ),
                    color = if (selected) ZuneWhite else ZuneTextMuted,
                    modifier = Modifier
                        .clickable { focusedMenuIndex = idx }
                        .padding(vertical = 4.dp)
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(tokens.border)
        )

        // Two-Column Zune Twist Body: Left Twist Stack + Right Artwork Preview Pane
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 96.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            LazyColumn(
                modifier = Modifier
                    .weight(1.15f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(classicItems.size) { index ->
                    val (label, _, action) = classicItems[index]
                    val selected = index == focusedMenuIndex
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(tokens.cornerRadius))
                            .background(if (selected) accent.primary.copy(alpha = 0.22f) else Color.Transparent)
                            .clickable {
                                focusedMenuIndex = index
                                action()
                            }
                            .padding(horizontal = 10.dp, vertical = 10.dp)
                            .testTag("classic_menu_${label.replace(" ", "_")}"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .width(4.dp)
                                .height(26.dp)
                                .background(if (selected) accent.primary else Color.Transparent)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = label,
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Light
                            ),
                            color = if (selected) ZuneWhite else ZuneTextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        HomeActionTile(
                            icon = Icons.Filled.Add,
                            label = "files",
                            tag = "classic_add_files",
                            onClick = onImportFiles,
                            modifier = Modifier.weight(1f)
                        )
                        HomeActionTile(
                            icon = Icons.Filled.CreateNewFolder,
                            label = "folder",
                            tag = "classic_add_folder",
                            onClick = onImportFolder,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Right Twist Context Preview Rail
            Column(
                modifier = Modifier
                    .weight(0.85f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val previewItem = playbackState.currentItem ?: pinnedItems.firstOrNull()
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(tokens.cornerRadius))
                        .border(1.dp, tokens.border, RoundedCornerShape(tokens.cornerRadius))
                        .clickable {
                            if (previewItem != null) onPlayTile(previewItem)
                            else classicItems[focusedMenuIndex].third()
                        }
                ) {
                    ZuneArtworkBox(item = previewItem, modifier = Modifier.fillMaxSize())
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .background(ZuneBlack.copy(alpha = 0.72f))
                            .padding(8.dp)
                    ) {
                        Text(
                            text = previewItem?.title?.lowercase() ?: "tap to open",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ZuneWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(tokens.cornerRadius))
                        .background(tokens.tile)
                        .border(1.dp, tokens.border, RoundedCornerShape(tokens.cornerRadius))
                        .padding(12.dp)
                ) {
                    Text(
                        text = classicItems[focusedMenuIndex].first.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = accent.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = classicItems[focusedMenuIndex].second,
                        style = MaterialTheme.typography.bodyMedium,
                        color = ZuneTextSecondary
                    )
                }

                Text(
                    text = "SWIPE RIGHT: NEXT MENU",
                    style = MaterialTheme.typography.labelSmall,
                    color = ZuneTextMuted
                )
            }
        }
        }
    }
}

/**
 * 2012 Windows 8 Metro Start Screen Live Tile Grid
 */
@Composable
private fun Windows8StartScreen(
    playbackState: PlaybackUiState,
    audioCount: Int,
    videoCount: Int,
    pinnedItems: List<ZuneMediaItem>,
    spotifyState: SpotifyUiState,
    pandoraState: PandoraUiState,
    onOpenMusic: () -> Unit,
    onOpenVideos: () -> Unit,
    onOpenSpotify: () -> Unit,
    onOpenPandora: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenNowPlaying: () -> Unit,
    onPlayTile: (ZuneMediaItem) -> Unit,
    onImportFiles: () -> Unit,
    onImportFolder: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = LocalZuneAccent.current
    val tokens = LocalZuneThemeTokens.current

    Box(modifier = modifier.fillMaxSize()) {
        ZuneWallpaperBackdrop(dimOverlayAlpha = 0.72f)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Text(
                text = "start",
                style = MaterialTheme.typography.displayLarge,
                color = ZuneWhite
            )
            Text(
                text = "ZHD2 • METRO 8",
                style = MaterialTheme.typography.labelSmall,
                color = accent.primary
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 110.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Wide 2x1 Live Tile: Music Collection
            item {
                Win8WideLiveTile(
                    title = "music",
                    subtitle = "$audioCount TRACKS • MP3 / FLAC / WAV / OGG",
                    bgColor = accent.primary,
                    icon = Icons.Filled.LibraryMusic,
                    tag = "win8_tile_music",
                    onClick = onOpenMusic
                )
            }

            // Two 1x1 Square Live Tiles: Videos + Now Playing
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Win8SquareLiveTile(
                        title = "videos",
                        badge = "$videoCount",
                        bgColor = Win8TilePurple,
                        icon = Icons.Filled.VideoLibrary,
                        tag = "win8_tile_videos",
                        onClick = onOpenVideos,
                        modifier = Modifier.weight(1f)
                    )
                    Win8SquareLiveTile(
                        title = "now playing",
                        badge = if (playbackState.isPlaying) "LIVE" else "READY",
                        bgColor = Win8TileTeal,
                        icon = Icons.Filled.PlayArrow,
                        tag = "win8_tile_now_playing",
                        onClick = onOpenNowPlaying,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Two 1x1 Square Live Tiles: Spotify + Pandora
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Win8SquareLiveTile(
                        title = "spotify",
                        badge = if (spotifyState.isConnected) "ON" else "CONNECT",
                        bgColor = SpotifyEmerald.copy(alpha = 0.85f),
                        icon = Icons.Filled.GraphicEq,
                        tag = "win8_tile_spotify",
                        onClick = onOpenSpotify,
                        modifier = Modifier.weight(1f)
                    )
                    Win8SquareLiveTile(
                        title = "pandora",
                        badge = "${pandoraState.stations.size}",
                        bgColor = PandoraBlue,
                        icon = Icons.Filled.Radio,
                        tag = "win8_tile_pandora",
                        onClick = onOpenPandora,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Pinned Artwork Live Tile (Wide 2x1 if pinned item exists)
            val featured = playbackState.currentItem ?: pinnedItems.firstOrNull()
            if (featured != null) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(126.dp)
                            .clickable { onPlayTile(featured) }
                            .testTag("win8_tile_featured")
                    ) {
                        ZuneArtworkBox(item = featured, modifier = Modifier.fillMaxSize())
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(ZuneBlack.copy(alpha = 0.82f), Color.Transparent)
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(14.dp)
                        ) {
                            Text(
                                text = "QUICKPLAY TILE",
                                style = MaterialTheme.typography.labelSmall,
                                color = accent.secondary
                            )
                            Text(
                                text = featured.title.lowercase(),
                                style = MaterialTheme.typography.headlineMedium,
                                color = ZuneWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = featured.artist.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = ZuneTextSecondary
                            )
                        }
                    }
                }
            }

            // Import & Settings Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Win8SquareLiveTile(
                        title = "add files",
                        badge = "SAF",
                        bgColor = Win8TileBlue,
                        icon = Icons.Filled.Add,
                        tag = "win8_tile_add_files",
                        onClick = onImportFiles,
                        modifier = Modifier.weight(1f)
                    )
                    Win8SquareLiveTile(
                        title = "add folder",
                        badge = "TREE",
                        bgColor = Win8TileAmber,
                        icon = Icons.Filled.CreateNewFolder,
                        tag = "win8_tile_add_folder",
                        onClick = onImportFolder,
                        modifier = Modifier.weight(1f)
                    )
                    Win8SquareLiveTile(
                        title = "settings",
                        badge = "OS",
                        bgColor = Win8TileCrimson,
                        icon = Icons.Filled.Settings,
                        tag = "win8_tile_settings",
                        onClick = onOpenSettings,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
        }
    }
}

@Composable
private fun Win8WideLiveTile(
    title: String,
    subtitle: String,
    bgColor: Color,
    icon: ImageVector,
    tag: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(118.dp)
            .background(bgColor)
            .clickable(onClick = onClick)
            .padding(16.dp)
            .testTag(tag)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = ZuneWhite.copy(alpha = 0.9f),
            modifier = Modifier
                .size(38.dp)
                .align(Alignment.TopEnd)
        )
        Column(modifier = Modifier.align(Alignment.BottomStart)) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineLarge,
                color = ZuneWhite
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = ZuneWhite.copy(alpha = 0.88f)
            )
        }
    }
}

@Composable
private fun Win8SquareLiveTile(
    title: String,
    badge: String,
    bgColor: Color,
    icon: ImageVector,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .aspectRatio(1.15f)
            .background(bgColor)
            .clickable(onClick = onClick)
            .padding(12.dp)
            .testTag(tag)
    ) {
        Text(
            text = badge,
            style = MaterialTheme.typography.labelSmall,
            color = ZuneWhite.copy(alpha = 0.9f),
            modifier = Modifier.align(Alignment.TopEnd)
        )
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = ZuneWhite,
            modifier = Modifier
                .size(34.dp)
                .align(Alignment.Center)
        )
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = ZuneWhite,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.align(Alignment.BottomStart)
        )
    }
}

/**
 * Authentic 2009 Zune HD Home Main Menu Pane:
 * Pure giant ultra-light lowercase kinetic typography stack with tactile press-tilt
 * and staggered turnstile entrance.
 */
@Composable
private fun ZuneHdKineticMainMenuPane(
    playbackState: PlaybackUiState,
    audioCount: Int,
    videoCount: Int,
    spotifyConnected: Boolean,
    pandoraInstalled: Boolean,
    onOpenMusic: () -> Unit,
    onOpenVideos: () -> Unit,
    onOpenSpotify: () -> Unit,
    onOpenPandora: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenNowPlaying: () -> Unit,
    onImportFiles: () -> Unit,
    onImportFolder: () -> Unit
) {
    val accent = LocalZuneAccent.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 24.dp, end = 12.dp, top = 8.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        item {
            ZuneHdPureMenuRow(
                title = "music",
                meta = "$audioCount tracks",
                index = 0,
                tag = "menu_music",
                onClick = onOpenMusic
            )
        }
        item {
            ZuneHdPureMenuRow(
                title = "videos",
                meta = "$videoCount videos",
                index = 1,
                tag = "menu_videos",
                onClick = onOpenVideos
            )
        }
        item {
            ZuneHdPureMenuRow(
                title = "spotify",
                meta = if (spotifyConnected) "connected" else "connect account",
                index = 2,
                highlightColor = SpotifyEmerald,
                tag = "menu_spotify",
                onClick = onOpenSpotify
            )
        }
        item {
            ZuneHdPureMenuRow(
                title = "pandora",
                meta = if (pandoraInstalled) "app linked • radio" else "stations & streams",
                index = 3,
                highlightColor = PandoraBlue,
                tag = "menu_pandora",
                onClick = onOpenPandora
            )
        }
        item {
            ZuneHdPureMenuRow(
                title = "now playing",
                meta = playbackState.currentItem?.title?.lowercase() ?: "queue ready",
                index = 4,
                highlightColor = accent.primary,
                tag = "menu_now_playing",
                onClick = onOpenNowPlaying
            )
        }
        item {
            ZuneHdPureMenuRow(
                title = "settings",
                meta = "backgrounds • screensaver • style",
                index = 5,
                tag = "menu_settings",
                onClick = onOpenSettings
            )
        }

        if (playbackState.currentItem != null) {
            item {
                Spacer(modifier = Modifier.height(18.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .zuneHdKineticEntrance(index = 6)
                        .background(ZuneBlack.copy(alpha = 0.55f))
                        .border(1.dp, accent.primary.copy(alpha = 0.75f))
                        .clickable(onClick = onOpenNowPlaying)
                        .padding(12.dp)
                        .testTag("home_now_playing_card"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ZuneArtworkBox(item = playbackState.currentItem, size = 50.dp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "NOW PLAYING",
                            style = MaterialTheme.typography.labelSmall,
                            color = accent.primary
                        )
                        Text(
                            text = playbackState.currentItem.title.lowercase(),
                            style = MaterialTheme.typography.titleLarge,
                            color = ZuneWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = playbackState.currentItem.artist.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = ZuneTextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    ZuneEqualizerBars(isPlaying = playbackState.isPlaying)
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(22.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .zuneHdKineticEntrance(index = 7),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HomeActionTile(
                    icon = Icons.Filled.Add,
                    label = "add files",
                    tag = "home_add_files",
                    onClick = onImportFiles,
                    modifier = Modifier.weight(1f)
                )
                HomeActionTile(
                    icon = Icons.Filled.CreateNewFolder,
                    label = "add folder",
                    tag = "home_add_folder",
                    onClick = onImportFolder,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "FLICK LEFT FOR PINS & HISTORY  •  SWIPE UP FOR NOW PLAYING",
                style = MaterialTheme.typography.labelSmall,
                color = ZuneTextMuted
            )
        }
    }
}

@Composable
private fun ZuneHdPureMenuRow(
    title: String,
    meta: String,
    index: Int,
    tag: String,
    highlightColor: Color = LocalZuneAccent.current.primary,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.965f else 1f,
        animationSpec = tween(durationMillis = 100),
        label = "zune_press_scale"
    )
    val pressShift by animateFloatAsState(
        targetValue = if (isPressed) 14f else 0f,
        animationSpec = tween(durationMillis = 100),
        label = "zune_press_shift"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .zuneHdKineticEntrance(index = index)
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
                translationX = pressShift
            }
            .minimumInteractiveComponentSize()
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(vertical = 4.dp)
            .testTag(tag)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.displayLarge.copy(
                fontSize = 44.sp,
                lineHeight = 48.sp,
                fontWeight = FontWeight.ExtraLight,
                letterSpacing = (-1.5).sp
            ),
            color = if (isPressed) highlightColor else ZuneWhite,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = meta.uppercase(),
            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.4.sp),
            color = if (isPressed) ZuneWhite else ZuneWhite.copy(alpha = 0.42f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun HomeActionTile(
    icon: ImageVector,
    label: String,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = LocalZuneAccent.current
    val tokens = LocalZuneThemeTokens.current
    Row(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(tokens.cornerRadius))
            .background(tokens.tile.copy(alpha = 0.72f))
            .border(1.dp, tokens.border, RoundedCornerShape(tokens.cornerRadius))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .testTag(tag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = accent.primary,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            color = ZuneWhite
        )
    }
}

@Composable
private fun ZuneHdPinsPane(
    pinnedItems: List<ZuneMediaItem>,
    currentlyPlayingId: String?,
    isPlaying: Boolean,
    onPlayTile: (ZuneMediaItem) -> Unit
) {
    val accent = LocalZuneAccent.current
    val tokens = LocalZuneThemeTokens.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 12.dp, top = 4.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "pins",
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = 48.sp,
                    fontWeight = FontWeight.ExtraLight,
                    letterSpacing = (-1.6).sp
                ),
                color = ZuneWhite
            )
            Text(
                text = "QUICKPLAY ARTWORK TILES",
                style = MaterialTheme.typography.labelSmall,
                color = accent.primary
            )
        }

        if (pinnedItems.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(tokens.tile.copy(alpha = 0.65f))
                        .border(1.dp, tokens.border)
                        .padding(18.dp)
                ) {
                    Text(
                        text = "pin favorite songs or albums from your music collection to keep them here on your Zune HD panorama.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = ZuneTextSecondary
                    )
                }
            }
        } else {
            item {
                val rows = pinnedItems.chunked(2)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    rows.forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            pair.forEach { item ->
                                QuickplayMosaicTile(
                                    item = item,
                                    isActive = item.id == currentlyPlayingId,
                                    isPlaying = isPlaying,
                                    onClick = { onPlayTile(item) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (pair.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ZuneHdHistoryPane(
    recentItems: List<ZuneMediaItem>,
    currentlyPlayingId: String?,
    isPlaying: Boolean,
    onPlayTile: (ZuneMediaItem) -> Unit
) {
    val accent = LocalZuneAccent.current
    val tokens = LocalZuneThemeTokens.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 12.dp, top = 4.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text(
                text = "history",
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = 48.sp,
                    fontWeight = FontWeight.ExtraLight,
                    letterSpacing = (-1.6).sp
                ),
                color = ZuneWhite
            )
            Text(
                text = "RECENTLY PLAYED",
                style = MaterialTheme.typography.labelSmall,
                color = accent.primary
            )
        }

        if (recentItems.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(tokens.tile.copy(alpha = 0.65f))
                        .border(1.dp, tokens.border)
                        .padding(18.dp)
                ) {
                    Text(
                        text = "play any track, video, or stream to populate your Zune HD listening history.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = ZuneTextSecondary
                    )
                }
            }
        } else {
            items(recentItems.take(12).size) { idx ->
                val item = recentItems[idx]
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(tokens.tile.copy(alpha = 0.62f))
                        .clickable { onPlayTile(item) }
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ZuneArtworkBox(item = item, size = 48.dp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.title.lowercase(),
                            style = MaterialTheme.typography.titleMedium,
                            color = ZuneWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${item.artist.uppercase()} • ${item.formatLabel}",
                            style = MaterialTheme.typography.labelSmall,
                            color = ZuneTextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (item.id == currentlyPlayingId) {
                        ZuneEqualizerBars(isPlaying = isPlaying)
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickplayMosaicTile(
    item: ZuneMediaItem,
    isActive: Boolean,
    isPlaying: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = LocalZuneAccent.current
    val tokens = LocalZuneThemeTokens.current
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(tokens.cornerRadius))
            .border(
                width = if (isActive) 2.dp else 1.dp,
                color = if (isActive) accent.primary else tokens.border
            )
            .clickable(onClick = onClick)
            .testTag("quickplay_tile_${item.id}")
    ) {
        ZuneArtworkBox(item = item, modifier = Modifier.fillMaxSize())
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, ZuneBlack.copy(alpha = 0.88f))
                    )
                )
        )
        if (isActive) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .background(accent.primary)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                ZuneEqualizerBars(isPlaying = isPlaying, color = ZuneWhite)
            }
        }
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(10.dp)
        ) {
            Text(
                text = item.title.lowercase(),
                style = MaterialTheme.typography.titleMedium,
                color = ZuneWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = item.artist.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = ZuneTextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun PanoramaServicesPane(
    spotifyState: SpotifyUiState,
    pandoraState: PandoraUiState,
    onOpenSpotify: () -> Unit,
    onOpenPandora: () -> Unit,
    onLaunchPandoraStation: (PandoraStation) -> Unit
) {
    val tokens = LocalZuneThemeTokens.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 24.dp, end = 24.dp, top = 8.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "services",
                style = MaterialTheme.typography.displayLarge,
                color = ZuneWhite
            )
            Text(
                text = "SPOTIFY & PANDORA BRIDGE",
                style = MaterialTheme.typography.labelSmall,
                color = LocalZuneAccent.current.primary
            )
        }

        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(tokens.tile.copy(alpha = 0.9f))
                    .border(1.dp, SpotifyEmerald.copy(alpha = 0.65f))
                    .clickable(onClick = onOpenSpotify)
                    .padding(18.dp)
                    .testTag("services_spotify_card")
            ) {
                Column {
                    Text(
                        text = "SPOTIFY",
                        style = MaterialTheme.typography.labelSmall,
                        color = SpotifyEmerald
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (spotifyState.isConnected) {
                            spotifyState.profile?.displayName?.lowercase() ?: "spotify connected"
                        } else {
                            "connect spotify"
                        },
                        style = MaterialTheme.typography.headlineLarge,
                        color = ZuneWhite
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (spotifyState.isConnected) {
                            "${spotifyState.playlists.size} playlists • ${spotifyState.savedTracks.size} saved tracks"
                        } else {
                            "sign in with OAuth PKCE to browse playlists, search tracks, and launch playback"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = ZuneTextSecondary
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = "pandora stations",
                    style = MaterialTheme.typography.headlineMedium,
                    color = ZuneWhite
                )
                Text(
                    text = "OPEN HUB",
                    style = MaterialTheme.typography.labelSmall,
                    color = PandoraBlue,
                    modifier = Modifier
                        .clickable(onClick = onOpenPandora)
                        .padding(4.dp)
                        .testTag("services_open_pandora")
                )
            }
        }

        pandoraState.stations.take(4).forEach { station ->
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(tokens.tile.copy(alpha = 0.85f))
                        .border(1.dp, tokens.border)
                        .clickable { onLaunchPandoraStation(station) }
                        .padding(14.dp)
                        .testTag("services_pandora_${station.id}"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(PandoraBlue.copy(alpha = 0.25f))
                            .border(1.dp, PandoraBlue),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Radio,
                            contentDescription = station.name,
                            tint = PandoraBlue
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = station.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = ZuneWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = station.subtitle.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = ZuneTextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
