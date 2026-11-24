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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.EqualizerPreset
import com.example.model.ScreensaverConfig
import com.example.model.ScreensaverIdleTimeout
import com.example.model.ScreensaverStyle
import com.example.model.ZuneAccent
import com.example.model.ZuneBackgroundConfig
import com.example.model.ZuneBackgroundPreset
import com.example.model.ZuneFontStyle
import com.example.model.ZuneUiStyle
import com.example.ui.components.MetroActionTile
import com.example.ui.components.MetroPivotHeader
import com.example.ui.components.ZuneWallpaperBackdrop
import com.example.ui.theme.LocalZuneAccent
import com.example.ui.theme.LocalZuneThemeTokens
import com.example.ui.theme.PandoraBlue
import com.example.ui.theme.SpotifyEmerald
import com.example.ui.theme.ZuneBlack
import com.example.ui.theme.ZuneBorder
import com.example.ui.theme.ZuneTextSecondary
import com.example.ui.theme.ZuneWhite
import com.example.ui.theme.fontFamiliesFor
import com.example.viewmodel.PandoraUiState
import com.example.viewmodel.SpotifyUiState
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    currentAccent: ZuneAccent,
    currentFontStyle: ZuneFontStyle,
    currentUiStyle: ZuneUiStyle,
    currentEqPreset: EqualizerPreset,
    screensaverConfig: ScreensaverConfig,
    backgroundConfig: ZuneBackgroundConfig,
    spotifyState: SpotifyUiState,
    pandoraState: PandoraUiState,
    autoFetchWebInfo: Boolean,
    isFetchingWebInfo: Boolean,
    onSelectAccent: (ZuneAccent) -> Unit,
    onSelectFontStyle: (ZuneFontStyle) -> Unit,
    onSelectUiStyle: (ZuneUiStyle) -> Unit,
    onSelectEqPreset: (EqualizerPreset) -> Unit,
    onUpdateScreensaver: ((ScreensaverConfig) -> ScreensaverConfig) -> Unit,
    onPreviewScreensaver: () -> Unit,
    onPickCustomBackground: () -> Unit,
    onSelectBackgroundPreset: (ZuneBackgroundPreset) -> Unit,
    onSetBackgroundOpacity: (Float) -> Unit,
    onResetCustomBackground: () -> Unit,
    onToggleAutoFetchWebInfo: (Boolean) -> Unit,
    onRefreshAllWebInfo: () -> Unit,
    onOpenSpotify: () -> Unit,
    onOpenPandora: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = LocalZuneAccent.current
    val tokens = LocalZuneThemeTokens.current
    val tabs = listOf("appearance", "screensaver", "equalizer", "services", "about")
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { tabs.size })
    val scope = rememberCoroutineScope()

    Box(modifier = modifier.fillMaxSize()) {
        val totalProgress = pagerState.currentPage + pagerState.currentPageOffsetFraction
        ZuneWallpaperBackdrop(
            parallaxOffsetPx = -totalProgress * 30f,
            dimOverlayAlpha = 0.74f
        )

        Column(modifier = Modifier.fillMaxSize()) {
            MetroPivotHeader(
                title = "settings",
                tabs = tabs,
                selectedTabIndex = pagerState.currentPage,
                onTabSelected = { idx -> scope.launch { pagerState.animateScrollToPage(idx) } },
                onBack = onBack,
                subtitleBadge = "ZHD2 SYSTEM"
            )

            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize()
            ) { page ->
            when (page) {
            0 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 110.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Text(
                            text = "CUSTOM BACKGROUND",
                            style = MaterialTheme.typography.labelSmall,
                            color = accent.primary
                        )
                    }
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(tokens.cornerRadius))
                                .background(tokens.tile.copy(alpha = 0.85f))
                                .border(1.dp, accent.primary.copy(alpha = 0.55f), RoundedCornerShape(tokens.cornerRadius))
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(112.dp)
                                    .clip(RoundedCornerShape(tokens.cornerRadius))
                                    .border(1.dp, tokens.border, RoundedCornerShape(tokens.cornerRadius))
                            ) {
                                ZuneWallpaperBackdrop(
                                    dimOverlayAlpha = 0.28f,
                                    configOverride = backgroundConfig
                                )
                                Column(
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .fillMaxWidth()
                                        .background(ZuneBlack.copy(alpha = 0.62f))
                                        .padding(horizontal = 12.dp, vertical = 8.dp)
                                ) {
                                    Text(
                                        text = backgroundConfig.preset.displayName,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = ZuneWhite
                                    )
                                    Text(
                                        text = "BRIGHTNESS ${(backgroundConfig.opacity * 100f).roundToInt()}%",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = accent.primary
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                MetroActionTile(
                                    label = "choose photo",
                                    accentHighlight = true,
                                    onClick = onPickCustomBackground,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("settings_pick_background_btn")
                                )
                                if (backgroundConfig.customImagePath != null) {
                                    MetroActionTile(
                                        label = "reset",
                                        onClick = onResetCustomBackground,
                                        modifier = Modifier.testTag("settings_reset_background_btn")
                                    )
                                }
                            }

                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                val presets = ZuneBackgroundPreset.entries.filter {
                                    it != ZuneBackgroundPreset.CUSTOM_PHOTO || !backgroundConfig.customImagePath.isNullOrBlank()
                                }
                                items(presets) { preset ->
                                    val selected = preset == backgroundConfig.preset
                                    Box(
                                        modifier = Modifier
                                            .width(120.dp)
                                            .height(66.dp)
                                            .clip(RoundedCornerShape(tokens.cornerRadius))
                                            .border(
                                                width = if (selected) 2.dp else 1.dp,
                                                color = if (selected) accent.primary else tokens.border,
                                                shape = RoundedCornerShape(tokens.cornerRadius)
                                            )
                                            .clickable { onSelectBackgroundPreset(preset) }
                                            .testTag("bg_preset_${preset.name}")
                                    ) {
                                        ZuneWallpaperBackdrop(
                                            dimOverlayAlpha = 0.25f,
                                            configOverride = backgroundConfig.copy(
                                                preset = preset,
                                                opacity = 0.72f
                                            )
                                        )
                                        Text(
                                            text = preset.displayName,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ZuneWhite,
                                            modifier = Modifier
                                                .align(Alignment.BottomStart)
                                                .fillMaxWidth()
                                                .background(ZuneBlack.copy(alpha = 0.68f))
                                                .padding(horizontal = 6.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }

                            if (backgroundConfig.preset != ZuneBackgroundPreset.PURE_BLACK) {
                                Column {
                                    Text(
                                        text = "WALLPAPER VISIBILITY (${(backgroundConfig.opacity * 100f).roundToInt()}%)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ZuneTextSecondary
                                    )
                                    Slider(
                                        value = backgroundConfig.opacity,
                                        onValueChange = onSetBackgroundOpacity,
                                        valueRange = 0.10f..0.80f,
                                        colors = SliderDefaults.colors(
                                            thumbColor = ZuneWhite,
                                            activeTrackColor = accent.primary,
                                            inactiveTrackColor = ZuneBorder
                                        ),
                                        modifier = Modifier.testTag("settings_bg_opacity_slider")
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "UI STYLE",
                            style = MaterialTheme.typography.labelSmall,
                            color = accent.primary
                        )
                    }
                    items(ZuneUiStyle.entries) { style ->
                        val selected = style == currentUiStyle
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(tokens.cornerRadius))
                                .background(if (selected) accent.primary.copy(alpha = 0.16f) else tokens.tile)
                                .border(
                                    width = if (selected) 2.dp else 1.dp,
                                    color = if (selected) accent.primary else tokens.border,
                                    shape = RoundedCornerShape(tokens.cornerRadius)
                                )
                                .clickable { onSelectUiStyle(style) }
                                .padding(14.dp)
                                .testTag("ui_style_${style.name}"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = style.displayName,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = ZuneWhite
                                )
                                Text(
                                    text = style.subtitle,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = ZuneTextSecondary
                                )
                            }
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = "Selected UI style",
                                    tint = accent.primary
                                )
                            }
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "FONT STYLE",
                            style = MaterialTheme.typography.labelSmall,
                            color = accent.primary
                        )
                    }
                    items(ZuneFontStyle.entries) { fontOption ->
                        val selected = fontOption == currentFontStyle
                        val (previewDisplayFamily, previewBodyFamily) = fontFamiliesFor(fontOption)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(tokens.cornerRadius))
                                .background(if (selected) accent.primary.copy(alpha = 0.16f) else tokens.tile)
                                .border(
                                    width = if (selected) 2.dp else 1.dp,
                                    color = if (selected) accent.primary else tokens.border,
                                    shape = RoundedCornerShape(tokens.cornerRadius)
                                )
                                .clickable { onSelectFontStyle(fontOption) }
                                .padding(14.dp)
                                .testTag("font_style_${fontOption.name}"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = fontOption.displayName,
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        fontFamily = previewDisplayFamily
                                    ),
                                    color = ZuneWhite
                                )
                                Text(
                                    text = fontOption.subtitle,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontFamily = previewBodyFamily
                                    ),
                                    color = ZuneTextSecondary
                                )
                            }
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = "Selected font style",
                                    tint = accent.primary
                                )
                            }
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "ACCENT COLOR",
                            style = MaterialTheme.typography.labelSmall,
                            color = accent.primary
                        )
                    }
                    items(ZuneAccent.entries) { item ->
                        val selected = item == currentAccent
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(tokens.cornerRadius))
                                .background(tokens.tile)
                                .border(
                                    width = if (selected) 2.dp else 1.dp,
                                    color = if (selected) item.primaryColor else tokens.border,
                                    shape = RoundedCornerShape(tokens.cornerRadius)
                                )
                                .clickable { onSelectAccent(item) }
                                .padding(14.dp)
                                .testTag("accent_option_${item.name}"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .background(item.primaryColor)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .background(item.secondaryColor)
                            )
                            Spacer(modifier = Modifier.width(14.dp))
                            Text(
                                text = item.displayName,
                                style = MaterialTheme.typography.headlineMedium,
                                color = ZuneWhite,
                                modifier = Modifier.weight(1f)
                            )
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = "Selected accent",
                                    tint = item.primaryColor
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
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(tokens.cornerRadius))
                                .background(tokens.tile)
                                .border(1.dp, accent.primary.copy(alpha = 0.6f), RoundedCornerShape(tokens.cornerRadius))
                                .padding(16.dp)
                        ) {
                            Text(
                                text = "AUDIO-ONLY IDLE SCREENSAVER",
                                style = MaterialTheme.typography.labelSmall,
                                color = accent.primary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "enable screensaver",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = ZuneWhite
                                    )
                                    Text(
                                        text = "activates automatically on idle only when exclusively audio is playing",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = ZuneTextSecondary
                                    )
                                }
                                Switch(
                                    checked = screensaverConfig.enabled,
                                    onCheckedChange = { enabled ->
                                        onUpdateScreensaver { it.copy(enabled = enabled) }
                                    },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = ZuneWhite,
                                        checkedTrackColor = accent.primary
                                    ),
                                    modifier = Modifier.testTag("screensaver_enable_switch")
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            MetroActionTile(
                                label = "preview screensaver",
                                accentHighlight = true,
                                onClick = onPreviewScreensaver,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("settings_preview_screensaver_btn")
                            )
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "VISUAL STYLE",
                            style = MaterialTheme.typography.labelSmall,
                            color = accent.primary
                        )
                    }
                    items(ScreensaverStyle.entries) { style ->
                        val selected = style == screensaverConfig.style
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(tokens.cornerRadius))
                                .background(if (selected) accent.primary.copy(alpha = 0.16f) else tokens.tile)
                                .border(
                                    width = if (selected) 2.dp else 1.dp,
                                    color = if (selected) accent.primary else tokens.border,
                                    shape = RoundedCornerShape(tokens.cornerRadius)
                                )
                                .clickable { onUpdateScreensaver { it.copy(style = style) } }
                                .padding(14.dp)
                                .testTag("screensaver_style_${style.name}"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = style.displayName,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = ZuneWhite
                                )
                                Text(
                                    text = style.subtitle,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = ZuneTextSecondary
                                )
                            }
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = "Selected screensaver style",
                                    tint = accent.primary
                                )
                            }
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "IDLE DELAY",
                            style = MaterialTheme.typography.labelSmall,
                            color = accent.primary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(ScreensaverIdleTimeout.entries) { timeout ->
                                val selected = timeout == screensaverConfig.timeout
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(tokens.cornerRadius))
                                        .background(if (selected) accent.primary else tokens.tile)
                                        .border(
                                            width = 1.dp,
                                            color = if (selected) accent.primary else tokens.border,
                                            shape = RoundedCornerShape(tokens.cornerRadius)
                                        )
                                        .clickable { onUpdateScreensaver { it.copy(timeout = timeout) } }
                                        .padding(horizontal = 16.dp, vertical = 12.dp)
                                        .testTag("screensaver_timeout_${timeout.name}"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = timeout.displayName,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = ZuneWhite
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "DISPLAY OPTIONS",
                            style = MaterialTheme.typography.labelSmall,
                            color = accent.primary
                        )
                    }

                    item {
                        ScreensaverToggleRow(
                            title = "keep screen awake",
                            subtitle = "prevents device from dimming or locking while screensaver plays",
                            checked = screensaverConfig.keepScreenAwake,
                            onCheckedChange = { checked ->
                                onUpdateScreensaver { it.copy(keepScreenAwake = checked) }
                            },
                            testTag = "screensaver_keep_awake_switch"
                        )
                    }

                    item {
                        ScreensaverToggleRow(
                            title = "show digital clock",
                            subtitle = "displays current time in top-right corner",
                            checked = screensaverConfig.showClock,
                            onCheckedChange = { checked ->
                                onUpdateScreensaver { it.copy(showClock = checked) }
                            },
                            testTag = "screensaver_clock_switch"
                        )
                    }

                    item {
                        ScreensaverToggleRow(
                            title = "panning album backdrop",
                            subtitle = "subtle slow-drift artwork behind typography",
                            checked = screensaverConfig.showAlbumArtBackdrop,
                            onCheckedChange = { checked ->
                                onUpdateScreensaver { it.copy(showAlbumArtBackdrop = checked) }
                            },
                            testTag = "screensaver_backdrop_switch"
                        )
                    }

                    item {
                        ScreensaverToggleRow(
                            title = "bottom progress strip",
                            subtitle = "razor-thin track timer along bottom edge",
                            checked = screensaverConfig.showProgressStrip,
                            onCheckedChange = { checked ->
                                onUpdateScreensaver { it.copy(showProgressStrip = checked) }
                            },
                            testTag = "screensaver_progress_switch"
                        )
                    }

                    item {
                        ScreensaverToggleRow(
                            title = "night dimmer veil",
                            subtitle = "lowers overall brightness for dark rooms",
                            checked = screensaverConfig.dimMode,
                            onCheckedChange = { checked ->
                                onUpdateScreensaver { it.copy(dimMode = checked) }
                            },
                            testTag = "screensaver_dim_switch"
                        )
                    }
                }
            }
            2 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 110.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Text(
                            text = "HARDWARE AUDIO EQUALIZER",
                            style = MaterialTheme.typography.labelSmall,
                            color = accent.primary
                        )
                    }
                    items(EqualizerPreset.entries) { preset ->
                        val selected = preset == currentEqPreset
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .background(if (selected) accent.primary.copy(alpha = 0.16f) else tokens.tile)
                                .border(1.dp, if (selected) accent.primary else tokens.border)
                                .clickable { onSelectEqPreset(preset) }
                                .padding(16.dp)
                                .testTag("eq_preset_${preset.name}"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = preset.displayName,
                                style = MaterialTheme.typography.headlineMedium,
                                color = ZuneWhite,
                                modifier = Modifier.weight(1f)
                            )
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = "Selected EQ preset",
                                    tint = accent.primary
                                )
                            }
                        }
                    }
                }
            }
            3 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 110.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(tokens.tile)
                                .border(1.dp, SpotifyEmerald.copy(alpha = 0.6f))
                                .padding(16.dp)
                        ) {
                            Text(text = "SPOTIFY", style = MaterialTheme.typography.labelSmall, color = SpotifyEmerald)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (spotifyState.isConnected) "connected (${spotifyState.profile?.displayName ?: "user"})" else "not connected",
                                style = MaterialTheme.typography.titleLarge,
                                color = ZuneWhite
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            MetroActionTile(label = "manage spotify", onClick = onOpenSpotify)
                        }
                    }

                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(tokens.tile)
                                .border(1.dp, PandoraBlue.copy(alpha = 0.6f))
                                .padding(16.dp)
                        ) {
                            Text(text = "PANDORA", style = MaterialTheme.typography.labelSmall, color = PandoraBlue)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (pandoraState.isPandoraAppInstalled) "pandora android app linked" else "web & custom station links active",
                                style = MaterialTheme.typography.titleLarge,
                                color = ZuneWhite
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            MetroActionTile(label = "open pandora hub", onClick = onOpenPandora)
                        }
                    }

                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(tokens.tile)
                                .border(1.dp, accent.primary.copy(alpha = 0.6f))
                                .padding(16.dp)
                        ) {
                            Text(
                                text = "WEB INFO & ARTWORK FETCH",
                                style = MaterialTheme.typography.labelSmall,
                                color = accent.primary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "auto-fetch on import",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = ZuneWhite
                                    )
                                    Text(
                                        text = "automatically look up album art, artist & album info via iTunes & MusicBrainz",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = ZuneTextSecondary
                                    )
                                }
                                Switch(
                                    checked = autoFetchWebInfo,
                                    onCheckedChange = onToggleAutoFetchWebInfo,
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = ZuneWhite,
                                        checkedTrackColor = accent.primary
                                    ),
                                    modifier = Modifier.testTag("settings_auto_fetch_switch")
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            MetroActionTile(
                                label = if (isFetchingWebInfo) "fetching web info..." else "refresh imported track info",
                                accentHighlight = true,
                                onClick = { if (!isFetchingWebInfo) onRefreshAllWebInfo() },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("settings_refresh_web_info_btn")
                            )
                        }
                    }
                }
            }
            else -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(text = "zhd2", style = MaterialTheme.typography.displayLarge, color = accent.primary)
                    Text(
                        text = "Zune & Metro-inspired media player powered by Jetpack Media3 ExoPlayer & MediaSession.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = ZuneWhite
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(tokens.surface)
                            .border(1.dp, tokens.border)
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(text = "COMPATIBLE STANDARD FORMATS", style = MaterialTheme.typography.labelSmall, color = accent.secondary)
                        Text(
                            text = "Audio: MP3, FLAC, WAV, AAC, M4A, OGG, OPUS, ALAC, WMA, AIFF\nVideo: MP4, M4V, MKV, WEBM, MOV, 3GP, TS\nStreams: HLS (.m3u8), Shoutcast/Icecast HTTP audio",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ZuneTextSecondary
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
private fun ScreensaverToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    val accent = LocalZuneAccent.current
    val tokens = LocalZuneThemeTokens.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(tokens.cornerRadius))
            .background(tokens.tile)
            .border(1.dp, tokens.border, RoundedCornerShape(tokens.cornerRadius))
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = ZuneWhite
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = ZuneTextSecondary
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = ZuneWhite,
                checkedTrackColor = accent.primary
            ),
            modifier = Modifier.testTag(testTag)
        )
    }
}
