package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.QueueMusic
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.MediaSourceType
import com.example.model.ZuneMediaItem
import com.example.ui.components.MetroActionTile
import com.example.ui.components.MetroAlphabetOverlay
import com.example.ui.components.MetroPivotHeader
import com.example.ui.components.ZuneArtworkBox
import com.example.ui.components.ZuneEqualizerBars
import com.example.ui.components.ZuneWallpaperBackdrop
import com.example.ui.components.formatDuration
import com.example.ui.theme.LocalZuneAccent
import com.example.ui.theme.LocalZuneThemeTokens
import com.example.ui.theme.ZuneBlack
import com.example.ui.theme.ZuneBorder
import com.example.ui.theme.ZuneSurface
import com.example.ui.theme.ZuneTextMuted
import com.example.ui.theme.ZuneTextSecondary
import com.example.ui.theme.ZuneTile
import com.example.ui.theme.ZuneWhite
import kotlinx.coroutines.launch

@Composable
fun MusicScreen(
    tracks: List<ZuneMediaItem>,
    currentlyPlayingId: String?,
    isPlaying: Boolean,
    favorites: Set<String>,
    pinnedIds: Set<String>,
    isFetchingWebInfo: Boolean,
    onBack: () -> Unit,
    onPlayTrack: (ZuneMediaItem, List<ZuneMediaItem>) -> Unit,
    onAddToQueue: (ZuneMediaItem) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onTogglePin: (String) -> Unit,
    onFetchWebInfo: (ZuneMediaItem) -> Unit,
    onRemoveImported: (String) -> Unit,
    onImportFiles: () -> Unit,
    onImportFolder: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = LocalZuneAccent.current
    val tabs = listOf("songs", "albums", "artists", "genres", "favorites")
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { tabs.size })
    var showAlphabetOverlay by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    val groupedSongs = remember(tracks) {
        tracks.groupBy { item ->
            val first = item.title.trim().firstOrNull()?.lowercaseChar()
            if (first != null && first in 'a'..'z') first.toString() else "#"
        }.toSortedMap()
    }

    val letterIndexMap = remember(groupedSongs) {
        val map = mutableMapOf<String, Int>()
        var idx = 0
        groupedSongs.forEach { (letter, list) ->
            map[letter] = idx
            idx += 1 + list.size
        }
        map
    }

    Box(modifier = modifier.fillMaxSize()) {
        val totalProgress = pagerState.currentPage + pagerState.currentPageOffsetFraction
        ZuneWallpaperBackdrop(
            parallaxOffsetPx = -totalProgress * 36f,
            dimOverlayAlpha = 0.70f
        )
        Column(modifier = Modifier.fillMaxSize()) {
            MetroPivotHeader(
                title = "music",
                tabs = tabs,
                selectedTabIndex = pagerState.currentPage,
                onTabSelected = { idx -> scope.launch { pagerState.animateScrollToPage(idx) } },
                onBack = onBack,
                subtitleBadge = "COLLECTION • ${tracks.size} TRACKS"
            )

            // SAF Import Action Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetroActionTile(
                    label = "+ add audio files",
                    accentHighlight = true,
                    onClick = onImportFiles,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("music_add_files_button")
                )
                MetroActionTile(
                    label = "+ add folder",
                    onClick = onImportFolder,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("music_add_folder_button")
                )
            }

            if (isFetchingWebInfo) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "FETCHING ALBUM ART & TRACK INFO FROM WEB...",
                        style = MaterialTheme.typography.labelSmall,
                        color = accent.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    LinearProgressIndicator(
                        color = accent.primary,
                        trackColor = ZuneBorder,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize()
            ) { page ->
            when (page) {
                0 -> {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 110.dp)
                    ) {
                        groupedSongs.forEach { (letter, sectionTracks) ->
                            item(key = "hdr_$letter") {
                                Box(
                                    modifier = Modifier
                                        .padding(top = 12.dp, bottom = 6.dp)
                                        .size(38.dp)
                                        .background(accent.primary)
                                        .clickable { showAlphabetOverlay = true }
                                        .testTag("music_letter_header_$letter"),
                                    contentAlignment = Alignment.BottomStart
                                ) {
                                    Text(
                                        text = letter,
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = ZuneWhite,
                                        modifier = Modifier.padding(start = 8.dp, bottom = 2.dp)
                                    )
                                }
                            }
                            items(sectionTracks, key = { it.id }) { item ->
                                ZuneTrackRow(
                                    item = item,
                                    isActive = item.id == currentlyPlayingId,
                                    isPlaying = isPlaying,
                                    isFavorite = item.id in favorites,
                                    isPinned = item.id in pinnedIds,
                                    onPlay = { onPlayTrack(item, tracks) },
                                    onAddToQueue = { onAddToQueue(item) },
                                    onToggleFavorite = { onToggleFavorite(item.id) },
                                    onTogglePin = { onTogglePin(item.id) },
                                    onFetchWebInfo = if (item.sourceType == MediaSourceType.LOCAL_FILE) {
                                        { onFetchWebInfo(item) }
                                    } else null,
                                    onRemove = if (item.sourceType == MediaSourceType.LOCAL_FILE) {
                                        { onRemoveImported(item.id) }
                                    } else null
                                )
                            }
                        }
                    }
                }
                1 -> {
                    val albums = remember(tracks) { tracks.groupBy { it.album } }
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 110.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(albums.entries.toList(), key = { it.key }) { (album, albumTracks) ->
                            val lead = albumTracks.first()
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(ZuneTile)
                                    .border(1.dp, ZuneBorder)
                                    .clickable { onPlayTrack(lead, albumTracks) }
                                    .padding(12.dp)
                                    .testTag("album_row_$album"),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ZuneArtworkBox(item = lead, size = 64.dp)
                                Spacer(modifier = Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = album.lowercase(),
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = ZuneWhite,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${lead.artist.uppercase()} • ${albumTracks.size} TRACKS",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ZuneTextSecondary
                                    )
                                }
                            }
                        }
                    }
                }
                2 -> {
                    val artists = remember(tracks) { tracks.groupBy { it.artist }.toSortedMap() }
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 110.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(artists.entries.toList(), key = { it.key }) { (artist, artistTracks) ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(ZuneSurface)
                                    .border(1.dp, ZuneBorder)
                                    .clickable { onPlayTrack(artistTracks.first(), artistTracks) }
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(4.dp)
                                        .height(36.dp)
                                        .background(accent.primary)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = artist.lowercase(),
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = ZuneWhite
                                    )
                                    Text(
                                        text = "${artistTracks.size} SONGS",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ZuneTextSecondary
                                    )
                                }
                            }
                        }
                    }
                }
                3 -> {
                    val genres = remember(tracks) { tracks.groupBy { it.genre }.toSortedMap() }
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 110.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(genres.entries.toList(), key = { it.key }) { (genre, genreTracks) ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(ZuneTile)
                                    .clickable { onPlayTrack(genreTracks.first(), genreTracks) }
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = genre.lowercase(),
                                    style = MaterialTheme.typography.headlineLarge,
                                    color = ZuneWhite
                                )
                                Text(
                                    text = "${genreTracks.size} TRACKS",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = accent.primary
                                )
                            }
                        }
                    }
                }
                else -> {
                    val favTracks = remember(tracks, favorites) { tracks.filter { it.id in favorites } }
                    if (favTracks.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "no favorite tracks yet. tap the heart icon on any track to save it here.",
                                style = MaterialTheme.typography.bodyLarge,
                                color = ZuneTextSecondary
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 110.dp)
                        ) {
                            items(favTracks, key = { it.id }) { item ->
                                ZuneTrackRow(
                                    item = item,
                                    isActive = item.id == currentlyPlayingId,
                                    isPlaying = isPlaying,
                                    isFavorite = true,
                                    isPinned = item.id in pinnedIds,
                                    onPlay = { onPlayTrack(item, favTracks) },
                                    onAddToQueue = { onAddToQueue(item) },
                                    onToggleFavorite = { onToggleFavorite(item.id) },
                                    onTogglePin = { onTogglePin(item.id) },
                                    onRemove = null
                                )
                            }
                        }
                    }
                }
            }
            }
        }

        MetroAlphabetOverlay(
            visible = showAlphabetOverlay,
            availableLetters = groupedSongs.keys,
            onLetterSelected = { letter ->
                val targetIndex = letterIndexMap[letter] ?: return@MetroAlphabetOverlay
                scope.launch { listState.scrollToItem(targetIndex) }
            },
            onDismiss = { showAlphabetOverlay = false }
        )
    }
}

@Composable
fun ZuneTrackRow(
    item: ZuneMediaItem,
    isActive: Boolean,
    isPlaying: Boolean,
    isFavorite: Boolean,
    isPinned: Boolean,
    onPlay: () -> Unit,
    onAddToQueue: () -> Unit,
    onToggleFavorite: () -> Unit,
    onTogglePin: () -> Unit,
    onFetchWebInfo: (() -> Unit)? = null,
    onRemove: (() -> Unit)? = null
) {
    val accent = LocalZuneAccent.current
    var menuExpanded by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clickable(onClick = onPlay)
            .padding(vertical = 8.dp)
            .testTag("track_row_${item.id}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ZuneArtworkBox(item = item, size = 48.dp)
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (isActive) {
                    ZuneEqualizerBars(isPlaying = isPlaying)
                    Spacer(modifier = Modifier.width(6.dp))
                }
                Text(
                    text = item.title.lowercase(),
                    style = MaterialTheme.typography.titleLarge,
                    color = if (isActive) accent.primary else ZuneWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = "${item.artist.uppercase()} • ${item.formatLabel} • ${formatDuration(item.durationMs)}",
                style = MaterialTheme.typography.labelSmall,
                color = ZuneTextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        IconButton(
            onClick = onToggleFavorite,
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("fav_btn_${item.id}")
        ) {
            Icon(
                imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                contentDescription = if (isFavorite) "Remove favorite" else "Add favorite",
                tint = if (isFavorite) accent.primary else ZuneTextMuted,
                modifier = Modifier.size(20.dp)
            )
        }

        Box {
            IconButton(
                onClick = { menuExpanded = true },
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Icon(
                    imageVector = Icons.Filled.MoreVert,
                    contentDescription = "Track options",
                    tint = ZuneTextSecondary
                )
            }
            DropdownMenu(
                expanded = menuExpanded,
                onDismissRequest = { menuExpanded = false },
                modifier = Modifier.background(ZuneTile)
            ) {
                DropdownMenuItem(
                    text = { Text("add to queue", color = ZuneWhite) },
                    leadingIcon = { Icon(Icons.Filled.QueueMusic, contentDescription = null, tint = ZuneWhite) },
                    onClick = {
                        menuExpanded = false
                        onAddToQueue()
                    }
                )
                DropdownMenuItem(
                    text = {
                        Text(
                            if (isPinned) "unpin from quickplay" else "pin to quickplay",
                            color = ZuneWhite
                        )
                    },
                    leadingIcon = {
                        Icon(
                            if (isPinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
                            contentDescription = null,
                            tint = accent.primary
                        )
                    },
                    onClick = {
                        menuExpanded = false
                        onTogglePin()
                    }
                )
                if (onFetchWebInfo != null) {
                    DropdownMenuItem(
                        text = { Text("fetch web info & art", color = ZuneWhite) },
                        leadingIcon = {
                            Icon(
                                Icons.Filled.CloudDownload,
                                contentDescription = null,
                                tint = accent.primary
                            )
                        },
                        onClick = {
                            menuExpanded = false
                            onFetchWebInfo()
                        }
                    )
                }
                if (onRemove != null) {
                    DropdownMenuItem(
                        text = { Text("remove from library", color = accent.secondary) },
                        onClick = {
                            menuExpanded = false
                            onRemove()
                        }
                    )
                }
            }
        }
    }
}
