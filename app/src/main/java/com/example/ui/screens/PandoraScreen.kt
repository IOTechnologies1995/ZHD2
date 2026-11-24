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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.Search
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.RadioStream
import com.example.ui.components.MetroActionTile
import com.example.ui.components.MetroPivotHeader
import com.example.ui.components.ZuneWallpaperBackdrop
import com.example.ui.theme.LocalZuneAccent
import com.example.ui.theme.LocalZuneThemeTokens
import com.example.ui.theme.PandoraBlue
import com.example.ui.theme.ZuneBlack
import com.example.ui.theme.ZuneBorder
import com.example.ui.theme.ZuneSurface
import com.example.ui.theme.ZuneTextMuted
import com.example.ui.theme.ZuneTextSecondary
import com.example.ui.theme.ZuneTile
import com.example.ui.theme.ZuneWhite
import com.example.viewmodel.PandoraUiState

@Composable
fun PandoraScreen(
    state: PandoraUiState,
    onBack: () -> Unit,
    onLaunchStation: (String) -> Unit,
    onSearchPandora: (String) -> Unit,
    onAddCustomStation: (name: String, genre: String, url: String) -> Unit,
    onRemoveCustomStation: (String) -> Unit,
    onAddAndPlayStream: (name: String, description: String, url: String) -> Unit,
    onPlayStream: (RadioStream) -> Unit,
    onRemoveStream: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = LocalZuneAccent.current
    val tokens = LocalZuneThemeTokens.current
    val tabs = listOf("stations", "pin station", "tune stream")
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

    var searchQuery by rememberSaveable { mutableStateOf("") }
    var stationName by rememberSaveable { mutableStateOf("") }
    var stationGenre by rememberSaveable { mutableStateOf("") }
    var stationUrl by rememberSaveable { mutableStateOf("") }

    var streamName by rememberSaveable { mutableStateOf("") }
    var streamUrl by rememberSaveable { mutableStateOf("") }

    Box(modifier = modifier.fillMaxSize()) {
        ZuneWallpaperBackdrop(dimOverlayAlpha = 0.74f)
        Column(modifier = Modifier.fillMaxSize()) {
        MetroPivotHeader(
            title = "pandora",
            tabs = tabs,
            selectedTabIndex = selectedTab,
            onTabSelected = { selectedTab = it },
            onBack = onBack,
            subtitleBadge = if (state.isPandoraAppInstalled) "PANDORA APP DETECTED" else "PANDORA WEB + LIVE STREAMS"
        )

        when (selectedTab) {
            0 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 10.dp, bottom = 110.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                placeholder = { Text("search artist or station on pandora...", color = ZuneTextMuted) },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = ZuneWhite,
                                    unfocusedTextColor = ZuneWhite,
                                    focusedBorderColor = PandoraBlue,
                                    unfocusedBorderColor = ZuneBorder
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("pandora_search_input")
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            IconButton(
                                onClick = {
                                    onSearchPandora(searchQuery)
                                },
                                modifier = Modifier
                                    .size(52.dp)
                                    .background(PandoraBlue)
                                    .testTag("pandora_search_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Search,
                                    contentDescription = "Search Pandora",
                                    tint = ZuneWhite
                                )
                            }
                        }
                    }

                    item {
                        MetroActionTile(
                            label = if (state.isPandoraAppInstalled) "launch pandora app" else "open pandora.com",
                            accentHighlight = true,
                            onClick = { onLaunchStation("https://www.pandora.com") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("pandora_launch_main")
                        )
                    }

                    items(state.stations, key = { it.id }) { station ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(ZuneTile)
                                .border(1.dp, ZuneBorder)
                                .clickable { onLaunchStation(station.stationUrl) }
                                .padding(14.dp)
                                .testTag("pandora_station_${station.id}"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .background(PandoraBlue.copy(alpha = 0.22f))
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
                                    style = MaterialTheme.typography.titleLarge,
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
                            if (station.isCustom) {
                                IconButton(
                                    onClick = { onRemoveCustomStation(station.id) },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.DeleteOutline,
                                        contentDescription = "Remove station",
                                        tint = ZuneTextMuted
                                    )
                                }
                            } else {
                                Icon(
                                    imageVector = Icons.Filled.OpenInNew,
                                    contentDescription = "Open station",
                                    tint = PandoraBlue
                                )
                            }
                        }
                    }
                }
            }
            1 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 110.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Text(
                            text = "pin your personal pandora station link for instant one-tap launching from ZHD2.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = ZuneTextSecondary
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = stationName,
                            onValueChange = { stationName = it },
                            label = { Text("station name", color = ZuneTextSecondary) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = ZuneWhite,
                                unfocusedTextColor = ZuneWhite,
                                focusedBorderColor = PandoraBlue,
                                unfocusedBorderColor = ZuneBorder
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("pandora_pin_name_input")
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = stationGenre,
                            onValueChange = { stationGenre = it },
                            label = { Text("genre (optional)", color = ZuneTextSecondary) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = ZuneWhite,
                                unfocusedTextColor = ZuneWhite,
                                focusedBorderColor = PandoraBlue,
                                unfocusedBorderColor = ZuneBorder
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = stationUrl,
                            onValueChange = { stationUrl = it },
                            label = { Text("pandora station url (https://www.pandora.com/...)", color = ZuneTextSecondary) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = ZuneWhite,
                                unfocusedTextColor = ZuneWhite,
                                focusedBorderColor = PandoraBlue,
                                unfocusedBorderColor = ZuneBorder
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("pandora_pin_url_input")
                        )
                    }
                    item {
                        MetroActionTile(
                            label = "pin pandora station",
                            accentHighlight = true,
                            onClick = {
                                onAddCustomStation(stationName, stationGenre, stationUrl)
                                stationName = ""
                                stationGenre = ""
                                stationUrl = ""
                                selectedTab = 0
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("pandora_pin_submit")
                        )
                    }
                }
            }
            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 110.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Text(
                            text = "play any direct MP3, AAC, OGG, FLAC, or HLS (.m3u8) internet radio stream natively in ZHD2's Media3 engine.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = ZuneTextSecondary
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = streamName,
                            onValueChange = { streamName = it },
                            label = { Text("station name", color = ZuneTextSecondary) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = ZuneWhite,
                                unfocusedTextColor = ZuneWhite,
                                focusedBorderColor = accent.primary,
                                unfocusedBorderColor = ZuneBorder
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("stream_name_input")
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = streamUrl,
                            onValueChange = { streamUrl = it },
                            label = { Text("stream url (https://...)", color = ZuneTextSecondary) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = ZuneWhite,
                                unfocusedTextColor = ZuneWhite,
                                focusedBorderColor = accent.primary,
                                unfocusedBorderColor = ZuneBorder
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("stream_url_input")
                        )
                    }
                    item {
                        MetroActionTile(
                            label = "tune & play stream",
                            accentHighlight = true,
                            onClick = {
                                onAddAndPlayStream(streamName, "direct stream", streamUrl)
                                streamName = ""
                                streamUrl = ""
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("stream_play_button")
                        )
                    }
                    if (state.customStreams.isNotEmpty()) {
                        item {
                            Text(
                                text = "SAVED RADIO STREAMS",
                                style = MaterialTheme.typography.labelSmall,
                                color = accent.primary,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        }
                        items(state.customStreams, key = { it.id }) { stream ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(ZuneSurface)
                                    .border(1.dp, ZuneBorder)
                                    .clickable { onPlayStream(stream) }
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.PlayArrow,
                                    contentDescription = "Play stream",
                                    tint = accent.primary
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = stream.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = ZuneWhite
                                    )
                                    Text(
                                        text = stream.streamUrl,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ZuneTextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                IconButton(
                                    onClick = { onRemoveStream(stream.id) },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.DeleteOutline,
                                        contentDescription = "Delete stream",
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
    }
}
