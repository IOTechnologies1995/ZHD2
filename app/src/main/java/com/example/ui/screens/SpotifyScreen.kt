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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.model.SpotifyPlaylistSummary
import com.example.model.ZuneMediaItem
import com.example.ui.components.MetroActionTile
import com.example.ui.components.MetroPivotHeader
import com.example.ui.components.ZuneArtworkBox
import com.example.ui.components.ZuneWallpaperBackdrop
import com.example.ui.theme.LocalZuneAccent
import com.example.ui.theme.LocalZuneThemeTokens
import com.example.ui.theme.SpotifyEmerald
import com.example.ui.theme.ZuneBlack
import com.example.ui.theme.ZuneBorder
import com.example.ui.theme.ZuneSurface
import com.example.ui.theme.ZuneTextMuted
import com.example.ui.theme.ZuneTextSecondary
import com.example.ui.theme.ZuneTile
import com.example.ui.theme.ZuneWhite
import com.example.viewmodel.SpotifyUiState

@Composable
fun SpotifyScreen(
    state: SpotifyUiState,
    currentlyPlayingId: String?,
    onBack: () -> Unit,
    onConnectSpotify: () -> Unit,
    onRefresh: () -> Unit,
    onDisconnect: () -> Unit,
    onSelectPlaylist: (SpotifyPlaylistSummary) -> Unit,
    onClearPlaylist: () -> Unit,
    onSearch: (String) -> Unit,
    onPlayOrOpenTrack: (ZuneMediaItem, List<ZuneMediaItem>) -> Unit,
    onOpenSpotifyExternal: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = LocalZuneAccent.current
    val tokens = LocalZuneThemeTokens.current
    val tabs = listOf("playlists", "saved", "search")
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var searchInput by rememberSaveable { mutableStateOf(state.searchQuery) }

    Box(modifier = modifier.fillMaxSize()) {
        ZuneWallpaperBackdrop(dimOverlayAlpha = 0.74f)
        Column(modifier = Modifier.fillMaxSize()) {
        MetroPivotHeader(
            title = "spotify",
            tabs = if (state.isConnected) tabs else emptyList(),
            selectedTabIndex = selectedTab,
            onTabSelected = { selectedTab = it },
            onBack = {
                if (state.selectedPlaylist != null) onClearPlaylist() else onBack()
            },
            subtitleBadge = if (state.isConnected) {
                "CONNECTED • ${state.profile?.displayName?.uppercase() ?: "SPOTIFY"}"
            } else {
                "OAUTH 2.0 PKCE BRIDGE"
            }
        )

        if (!state.isConnected) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 110.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(ZuneTile)
                            .border(1.dp, SpotifyEmerald)
                            .padding(20.dp)
                    ) {
                        Column {
                            Icon(
                                imageVector = Icons.Filled.GraphicEq,
                                contentDescription = "Spotify",
                                tint = SpotifyEmerald,
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "connect your spotify account",
                                style = MaterialTheme.typography.headlineLarge,
                                color = ZuneWhite
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "sign in securely via Spotify OAuth 2.0 PKCE to browse your playlists, saved tracks, and stream audio previews inside ZHD2 — or jump straight into the Spotify app.",
                                style = MaterialTheme.typography.bodyLarge,
                                color = ZuneTextSecondary
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            MetroActionTile(
                                label = "sign in with spotify",
                                accentHighlight = true,
                                onClick = onConnectSpotify,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("spotify_connect_button")
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            MetroActionTile(
                                label = if (state.isSpotifyAppInstalled) "open spotify app" else "open spotify web player",
                                onClick = { onOpenSpotifyExternal("https://open.spotify.com") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("spotify_open_external_button")
                            )
                        }
                    }
                }

                if (!state.isClientIdConfigured) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(ZuneSurface)
                                .border(1.dp, ZuneBorder)
                                .padding(16.dp)
                        ) {
                            Text(
                                text = "DEVELOPER SETUP NOTE",
                                style = MaterialTheme.typography.labelSmall,
                                color = accent.primary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "To enable OAuth login, set SPOTIFY_CLIENT_ID in the AI Studio Secrets panel and register redirect URI zhd2://spotify-callback in your Spotify Developer Dashboard.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = ZuneTextSecondary
                            )
                        }
                    }
                }

                if (!state.errorMessage.isNullOrBlank()) {
                    item {
                        Text(
                            text = state.errorMessage,
                            style = MaterialTheme.typography.bodyMedium,
                            color = accent.secondary
                        )
                    }
                }
            }
        } else {
            // Connected Spotify Account Controls
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MetroActionTile(
                    label = "open spotify",
                    onClick = { onOpenSpotifyExternal("https://open.spotify.com") },
                    modifier = Modifier.weight(1f)
                )
                MetroActionTile(
                    label = "disconnect",
                    onClick = onDisconnect,
                    modifier = Modifier.testTag("spotify_disconnect_button")
                )
                IconButton(
                    onClick = onRefresh,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = "Refresh Spotify library",
                        tint = ZuneWhite
                    )
                }
            }

            if (state.isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = SpotifyEmerald)
                }
            }

            if (!state.errorMessage.isNullOrBlank()) {
                Text(
                    text = state.errorMessage,
                    style = MaterialTheme.typography.bodyMedium,
                    color = accent.secondary,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
                )
            }

            if (state.selectedPlaylist != null) {
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = state.selectedPlaylist.name.lowercase(),
                            style = MaterialTheme.typography.headlineMedium,
                            color = SpotifyEmerald,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        MetroActionTile(label = "all playlists", onClick = onClearPlaylist)
                    }

                    SpotifyTrackList(
                        tracks = state.playlistTracks,
                        currentlyPlayingId = currentlyPlayingId,
                        onPlayOrOpen = onPlayOrOpenTrack,
                        onOpenExternal = onOpenSpotifyExternal
                    )
                }
            } else {
                when (selectedTab) {
                    0 -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 110.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(state.playlists, key = { it.id }) { pl ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(ZuneTile)
                                        .border(1.dp, ZuneBorder)
                                        .clickable { onSelectPlaylist(pl) }
                                        .padding(12.dp)
                                        .testTag("spotify_playlist_${pl.id}"),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(56.dp)
                                            .clip(RoundedCornerShape(2.dp))
                                            .background(ZuneSurface),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (!pl.imageUrl.isNullOrBlank()) {
                                            AsyncImage(
                                                model = pl.imageUrl,
                                                contentDescription = pl.name,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        } else {
                                            Icon(
                                                imageVector = Icons.Filled.GraphicEq,
                                                contentDescription = null,
                                                tint = SpotifyEmerald
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = pl.name.lowercase(),
                                            style = MaterialTheme.typography.titleLarge,
                                            color = ZuneWhite,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${pl.ownerName.uppercase()} • ${pl.trackCount} TRACKS",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ZuneTextSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }
                    1 -> {
                        SpotifyTrackList(
                            tracks = state.savedTracks,
                            currentlyPlayingId = currentlyPlayingId,
                            onPlayOrOpen = onPlayOrOpenTrack,
                            onOpenExternal = onOpenSpotifyExternal
                        )
                    }
                    else -> {
                        Column(modifier = Modifier.fillMaxSize()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = searchInput,
                                    onValueChange = { searchInput = it },
                                    placeholder = { Text("search spotify tracks...", color = ZuneTextMuted) },
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = ZuneWhite,
                                        unfocusedTextColor = ZuneWhite,
                                        focusedBorderColor = SpotifyEmerald,
                                        unfocusedBorderColor = ZuneBorder
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("spotify_search_input")
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                IconButton(
                                    onClick = { onSearch(searchInput) },
                                    modifier = Modifier
                                        .size(52.dp)
                                        .background(SpotifyEmerald)
                                        .testTag("spotify_search_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Search,
                                        contentDescription = "Search Spotify",
                                        tint = ZuneBlack
                                    )
                                }
                            }
                            SpotifyTrackList(
                                tracks = state.searchResults,
                                currentlyPlayingId = currentlyPlayingId,
                                onPlayOrOpen = onPlayOrOpenTrack,
                                onOpenExternal = onOpenSpotifyExternal
                            )
                        }
                    }
                }
            }
        }
        }
    }
}

@Composable
private fun SpotifyTrackList(
    tracks: List<ZuneMediaItem>,
    currentlyPlayingId: String?,
    onPlayOrOpen: (ZuneMediaItem, List<ZuneMediaItem>) -> Unit,
    onOpenExternal: (String) -> Unit
) {
    if (tracks.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "no spotify tracks loaded yet.",
                style = MaterialTheme.typography.bodyLarge,
                color = ZuneTextSecondary
            )
        }
        return
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(tracks, key = { it.id }) { track ->
            val hasPreview = track.uriString.isNotBlank()
            val active = track.id == currentlyPlayingId
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ZuneTile)
                    .border(1.dp, if (active) SpotifyEmerald else ZuneBorder)
                    .clickable {
                        if (hasPreview) {
                            onPlayOrOpen(track, tracks)
                        } else {
                            track.externalDeepLink?.let(onOpenExternal)
                        }
                    }
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ZuneArtworkBox(item = track, size = 48.dp)
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = track.title.lowercase(),
                        style = MaterialTheme.typography.titleMedium,
                        color = if (active) SpotifyEmerald else ZuneWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${track.artist.uppercase()} • ${track.formatLabel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = ZuneTextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = {
                        if (hasPreview) onPlayOrOpen(track, tracks)
                        else track.externalDeepLink?.let(onOpenExternal)
                    },
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(
                        imageVector = if (hasPreview) Icons.Filled.PlayArrow else Icons.Filled.OpenInNew,
                        contentDescription = if (hasPreview) "Play preview" else "Open in Spotify",
                        tint = SpotifyEmerald
                    )
                }
            }
        }
    }
}
