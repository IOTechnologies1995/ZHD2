package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.PlaybackUiState
import com.example.model.ZuneBackgroundConfig
import com.example.model.ZuneBackgroundPreset
import com.example.model.ZuneMediaItem
import com.example.model.ZuneUiStyle
import com.example.ui.theme.LocalZuneAccent
import com.example.ui.theme.LocalZuneBackground
import com.example.ui.theme.LocalZuneThemeTokens
import com.example.ui.theme.LocalZuneUiStyle
import com.example.ui.theme.ZuneBlack
import com.example.ui.theme.ZuneBorder
import com.example.ui.theme.ZuneObsidian
import com.example.ui.theme.ZuneSurface
import com.example.ui.theme.ZuneTextMuted
import com.example.ui.theme.ZuneTextSecondary
import com.example.ui.theme.ZuneTile
import com.example.ui.theme.ZuneWhite
import kotlinx.coroutines.delay
import java.io.File
import java.util.Locale
import java.util.concurrent.TimeUnit

fun formatDuration(ms: Long): String {
    if (ms <= 0L) return "0:00"
    val totalSeconds = TimeUnit.MILLISECONDS.toSeconds(ms)
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60
    return if (hours > 0) {
        String.format(Locale.US, "%d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format(Locale.US, "%d:%02d", minutes, seconds)
    }
}

/**
 * Zune OS-wide customizable wallpaper backdrop with smooth horizontal panorama parallax
 * and dark readability vignette.
 */
@Composable
fun ZuneWallpaperBackdrop(
    modifier: Modifier = Modifier,
    parallaxOffsetPx: Float = 0f,
    dimOverlayAlpha: Float = 0.56f,
    configOverride: ZuneBackgroundConfig? = null
) {
    val bgConfig = configOverride ?: LocalZuneBackground.current
    val tokens = LocalZuneThemeTokens.current

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(tokens.canvas)
    ) {
        val imageAlpha = bgConfig.opacity.coerceIn(0.10f, 0.85f)
        val layerMod = Modifier
            .fillMaxSize()
            .graphicsLayer {
                scaleX = 1.18f
                scaleY = 1.18f
                translationX = parallaxOffsetPx
            }
            .alpha(imageAlpha)

        when (bgConfig.preset) {
            ZuneBackgroundPreset.PURE_BLACK -> Unit
            ZuneBackgroundPreset.ALBUM_ART -> {
                val artwork = com.example.ui.theme.LocalZuneAlbumArt.current
                AsyncImage(
                    model = coil.request.ImageRequest.Builder(androidx.compose.ui.platform.LocalContext.current)
                        .data(artwork).crossfade(true).build(),
                    fallback = painterResource(R.drawable.img_zune_artist_backdrop),
                    error = painterResource(R.drawable.img_zune_artist_backdrop),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = layerMod
                )
            }
            ZuneBackgroundPreset.CUSTOM_PHOTO -> {
                val path = bgConfig.customImagePath
                if (!path.isNullOrBlank()) {
                    AsyncImage(
                        model = File(path),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = layerMod
                    )
                } else {
                    Image(
                        painter = painterResource(id = R.drawable.img_zune_artist_backdrop),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = layerMod
                    )
                }
            }
            ZuneBackgroundPreset.DEFAULT_ZUNE -> {
                Image(
                    painter = painterResource(id = R.drawable.img_zune_artist_backdrop),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = layerMod
                )
            }
            ZuneBackgroundPreset.NEON_SYNTH -> {
                Image(
                    painter = painterResource(id = R.drawable.img_album_neon),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = layerMod
                )
            }
            ZuneBackgroundPreset.INDIE_WASH -> {
                Image(
                    painter = painterResource(id = R.drawable.img_album_indie),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = layerMod
                )
            }
            ZuneBackgroundPreset.RADIO_GRID -> {
                Image(
                    painter = painterResource(id = R.drawable.img_album_radio),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = layerMod
                )
            }
        }

        if (bgConfig.preset != ZuneBackgroundPreset.PURE_BLACK) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                tokens.canvas.copy(alpha = (dimOverlayAlpha + 0.14f).coerceAtMost(0.92f)),
                                tokens.canvas.copy(alpha = (dimOverlayAlpha - 0.12f).coerceAtLeast(0.18f)),
                                tokens.canvas.copy(alpha = (dimOverlayAlpha + 0.28f).coerceAtMost(0.96f))
                            )
                        )
                    )
            )
        }
    }
}

/**
 * Authentic 2009 Zune HD staggered kinetic turnstile/slide entrance animation for menu items.
 * Active only in Zune HD OS mode.
 */
fun Modifier.zuneHdKineticEntrance(
    index: Int,
    triggerKey: Any = Unit
): Modifier = composed {
    if (LocalZuneUiStyle.current != ZuneUiStyle.ZUNE_HD) return@composed this

    val progress = remember(triggerKey) { Animatable(0f) }
    LaunchedEffect(triggerKey) {
        val staggerMs = (index.coerceAtMost(8) * 32L)
        if (staggerMs > 0L) delay(staggerMs)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 270, easing = FastOutSlowInEasing)
        )
    }

    val p = progress.value
    this.graphicsLayer {
        alpha = p
        translationX = (1f - p) * 72f
        rotationY = (1f - p) * -14f
        transformOrigin = TransformOrigin(0f, 0.5f)
        cameraDistance = 16f * density
    }
}

@Composable
fun ZuneArtworkBox(
    item: ZuneMediaItem?,
    modifier: Modifier = Modifier,
    size: Dp? = null
) {
    val accent = LocalZuneAccent.current
    val tokens = LocalZuneThemeTokens.current
    val boxModifier = if (size != null) modifier.size(size) else modifier
    Box(
        modifier = boxModifier
            .clip(RoundedCornerShape(tokens.cornerRadius))
            .background(
                Brush.linearGradient(
                    listOf(tokens.tile, accent.primary.copy(alpha = 0.25f))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        when {
            !item?.artworkUri.isNullOrBlank() -> {
                AsyncImage(
                    model = item?.artworkUri,
                    contentDescription = "${item?.title ?: "Media"} artwork",
                    error = painterResource(R.drawable.zhd2_icon_art),
                    fallback = painterResource(R.drawable.zhd2_icon_art),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            item?.artworkResId != null -> {
                Image(
                    painter = painterResource(id = item.artworkResId),
                    contentDescription = "${item.title} artwork",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            else -> {
                Image(painter = painterResource(R.drawable.zhd2_icon_art), contentDescription = "ZHD2 logo", contentScale = ContentScale.Fit, modifier = Modifier.fillMaxSize())
            }
        }
    }
}

@Composable
fun ZuneEqualizerBars(
    isPlaying: Boolean,
    modifier: Modifier = Modifier,
    color: Color = LocalZuneAccent.current.primary
) {
    val transition = rememberInfiniteTransition(label = "zune_eq_bars")
    val bar1 by transition.animateFloat(
        initialValue = 0.25f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(420, easing = LinearEasing), RepeatMode.Reverse),
        label = "eq1"
    )
    val bar2 by transition.animateFloat(
        initialValue = 0.85f,
        targetValue = 0.2f,
        animationSpec = infiniteRepeatable(tween(340, easing = LinearEasing), RepeatMode.Reverse),
        label = "eq2"
    )
    val bar3 by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(tween(510, easing = LinearEasing), RepeatMode.Reverse),
        label = "eq3"
    )

    Row(
        modifier = modifier.height(14.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        listOf(
            if (isPlaying) bar1 else 0.3f,
            if (isPlaying) bar2 else 0.55f,
            if (isPlaying) bar3 else 0.35f
        ).forEach { fraction ->
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height((14f * fraction).dp)
                    .background(color)
            )
        }
    }
}

@Composable
fun MetroPivotHeader(
    title: String,
    tabs: List<String>,
    selectedTabIndex: Int,
    onTabSelected: (Int) -> Unit,
    onBack: (() -> Unit)? = null,
    subtitleBadge: String? = null
) {
    val accent = LocalZuneAccent.current
    val uiStyle = LocalZuneUiStyle.current
    val isZuneHd = uiStyle == ZuneUiStyle.ZUNE_HD
    val tabScrollState = rememberScrollState()

    LaunchedEffect(selectedTabIndex, tabs.size) {
        if (tabs.isNotEmpty() && tabScrollState.maxValue > 0) {
            val target = (selectedTabIndex.toFloat() / (tabs.size - 1).coerceAtLeast(1) * tabScrollState.maxValue).toInt()
            tabScrollState.animateScrollTo(target)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(top = 8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (onBack != null) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("metro_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Navigate back",
                        tint = ZuneWhite
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
            }
            Text(
                text = if (isZuneHd) "${title.uppercase()}  //  ${subtitleBadge ?: "ZHD2"}" else (subtitleBadge ?: "ZHD2"),
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.8.sp),
                color = accent.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        if (!isZuneHd || tabs.isEmpty()) {
            Text(
                text = if (uiStyle == ZuneUiStyle.ZUNE_CLASSIC) title.uppercase() else title.lowercase(),
                style = MaterialTheme.typography.displayLarge,
                color = ZuneWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 20.dp)
            )
        }

        if (tabs.isNotEmpty()) {
            Spacer(modifier = Modifier.height(if (isZuneHd) 2.dp else 6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(tabScrollState)
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(if (isZuneHd) 28.dp else 24.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                tabs.forEachIndexed { index, tab ->
                    val selected = index == selectedTabIndex
                    Column(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clickable { onTabSelected(index) }
                            .padding(vertical = if (isZuneHd) 2.dp else 6.dp)
                            .testTag("pivot_tab_${tab.lowercase().replace(" ", "_")}")
                    ) {
                        Text(
                            text = tab.lowercase(),
                            style = if (isZuneHd) {
                                MaterialTheme.typography.displayMedium.copy(
                                    fontSize = 38.sp,
                                    lineHeight = 42.sp,
                                    fontWeight = if (selected) FontWeight.ExtraLight else FontWeight.Thin,
                                    letterSpacing = (-1.1).sp
                                )
                            } else {
                                MaterialTheme.typography.headlineLarge.copy(
                                    fontWeight = if (selected) FontWeight.Normal else FontWeight.Light
                                )
                            },
                            color = if (selected) ZuneWhite else ZuneWhite.copy(alpha = 0.28f)
                        )
                        if (selected && !isZuneHd) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .width(36.dp)
                                    .height(2.5.dp)
                                    .background(accent.primary)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MetroActionTile(
    label: String,
    modifier: Modifier = Modifier,
    accentHighlight: Boolean = false,
    onClick: () -> Unit
) {
    val accent = LocalZuneAccent.current
    val tokens = LocalZuneThemeTokens.current
    val uiStyle = LocalZuneUiStyle.current
    val bgColor = when {
        uiStyle == ZuneUiStyle.WINDOWS_8_METRO && accentHighlight -> accent.primary
        uiStyle == ZuneUiStyle.WINDOWS_8_METRO -> tokens.tile
        accentHighlight -> accent.primary.copy(alpha = 0.16f)
        else -> tokens.tile
    }
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(tokens.cornerRadius))
            .border(
                width = 1.dp,
                color = if (accentHighlight) accent.primary else tokens.border,
                shape = RoundedCornerShape(tokens.cornerRadius)
            )
            .background(bgColor)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Text(
            text = label.lowercase(),
            style = MaterialTheme.typography.titleMedium,
            color = ZuneWhite,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun ZuneMiniPlayerBar(
    playbackState: PlaybackUiState,
    onBarClick: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier
) {
    val item = playbackState.currentItem ?: return
    val accent = LocalZuneAccent.current
    val tokens = LocalZuneThemeTokens.current
    val progress = if (playbackState.durationMs > 0L) {
        (playbackState.positionMs.toFloat() / playbackState.durationMs.toFloat()).coerceIn(0f, 1f)
    } else 0f

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(tokens.surface)
            .navigationBarsPadding()
            .zuneSwipeUpTrigger(onSwipeUp = onBarClick)
            .clickable(onClick = onBarClick)
            .testTag("mini_player_bar")
    ) {
        // Razor-thin Zune progress line across the top of the mini-player
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.5.dp)
                .background(ZuneBorder)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress)
                    .height(2.5.dp)
                    .background(
                        Brush.horizontalGradient(listOf(accent.primary, accent.secondary))
                    )
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ZuneArtworkBox(item = item, size = 44.dp)

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ZuneEqualizerBars(isPlaying = playbackState.isPlaying)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = item.title.lowercase(),
                        style = MaterialTheme.typography.titleMedium,
                        color = ZuneWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = "${item.artist.uppercase()} • ${item.formatLabel}",
                    style = MaterialTheme.typography.labelSmall,
                    color = ZuneTextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            IconButton(
                onClick = onTogglePlayPause,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("mini_play_pause_button")
            ) {
                Icon(
                    imageVector = if (playbackState.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    contentDescription = if (playbackState.isPlaying) "Pause" else "Play",
                    tint = ZuneWhite,
                    modifier = Modifier.size(28.dp)
                )
            }

            IconButton(
                onClick = onNext,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("mini_next_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.SkipNext,
                    contentDescription = "Next track",
                    tint = ZuneWhite,
                    modifier = Modifier.size(26.dp)
                )
            }
        }
    }
}

@Composable
fun MetroAlphabetOverlay(
    visible: Boolean,
    availableLetters: Set<String>,
    onLetterSelected: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val accent = LocalZuneAccent.current
    val letters = listOf("#") + ('a'..'z').map { it.toString() }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(180)) + scaleIn(initialScale = 0.94f, animationSpec = tween(180)),
        exit = fadeOut(tween(150)) + scaleOut(targetScale = 0.94f, animationSpec = tween(150))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ZuneBlack.copy(alpha = 0.94f))
                .statusBarsPadding()
                .navigationBarsPadding()
                .clickable(onClick = onDismiss)
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "jump to letter",
                    style = MaterialTheme.typography.displaySmall,
                    color = ZuneWhite,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    items(letters) { letter ->
                        val isEnabled = letter in availableLetters
                        Box(
                            modifier = Modifier
                                .height(60.dp)
                                .background(
                                    if (isEnabled) accent.primary else ZuneSurface
                                )
                                .border(
                                    1.dp,
                                    if (isEnabled) accent.primary else ZuneBorder
                                )
                                .clickable(enabled = isEnabled) {
                                    onLetterSelected(letter)
                                    onDismiss()
                                }
                                .padding(10.dp)
                                .testTag("alpha_tile_$letter"),
                            contentAlignment = Alignment.BottomStart
                        ) {
                            Text(
                                text = letter,
                                style = MaterialTheme.typography.headlineLarge,
                                color = if (isEnabled) ZuneWhite else ZuneTextMuted
                            )
                        }
                    }
                }
            }
        }
    }
}
