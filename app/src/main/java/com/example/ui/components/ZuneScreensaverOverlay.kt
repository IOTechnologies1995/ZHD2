package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.PlaybackUiState
import com.example.model.ScreensaverConfig
import com.example.model.ScreensaverStyle
import com.example.model.ZuneMediaItem
import com.example.ui.theme.LocalZuneAccent
import com.example.ui.theme.ZuneBlack
import com.example.ui.theme.ZuneBorder
import com.example.ui.theme.ZuneTextMuted
import com.example.ui.theme.ZuneTextSecondary
import com.example.ui.theme.ZuneWhite
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun ZuneScreensaverOverlay(
    playbackState: PlaybackUiState,
    fallbackItem: ZuneMediaItem?,
    config: ScreensaverConfig,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    library: List<ZuneMediaItem> = emptyList()
) {
    BackHandler(enabled = true) { onDismiss() }

    val accent = LocalZuneAccent.current
    val activeItem = playbackState.currentItem ?: fallbackItem

    val artistText = (activeItem?.artist ?: "zhd2 audio").lowercase()
    val titleText = (activeItem?.title ?: "ready to play").lowercase()
    val albumText = (activeItem?.album ?: "zune collection").lowercase()
    val formatText = activeItem?.formatLabel ?: "AUDIO"

    var clockMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(config.showClock) {
        if (!config.showClock) return@LaunchedEffect
        while (true) {
            clockMillis = System.currentTimeMillis()
            delay(5_000L)
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "zune_screensaver_motion")
    val kenBurnsPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(24_000, easing = LinearEasing), RepeatMode.Restart),
        label = "ken_burns"
    )
    val wavePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(4_200, easing = LinearEasing), RepeatMode.Restart),
        label = "wave_phase"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ZuneBlack)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
            .testTag("zune_screensaver_overlay")
    ) {
        // 1. Optional Slow-Panning Album / Artist Backdrop
        if (config.showAlbumArtBackdrop) {
            val scale = 1.15f + 0.08f * sin(kenBurnsPhase)
            val tx = 24f * cos(kenBurnsPhase)
            val ty = 18f * sin(kenBurnsPhase * 0.7f)

            val backdropModifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                    translationX = tx
                    translationY = ty
                }
                .alpha(0.24f)

            when {
                !activeItem?.artworkUri.isNullOrBlank() -> {
                    AsyncImage(
                        model = activeItem?.artworkUri,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = backdropModifier
                    )
                }
                activeItem?.artworkResId != null -> {
                    Image(
                        painter = painterResource(id = activeItem.artworkResId),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = backdropModifier
                    )
                }
                else -> {
                    Image(
                        painter = painterResource(id = R.drawable.img_zune_artist_backdrop),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = backdropModifier
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                ZuneBlack.copy(alpha = 0.72f),
                                ZuneBlack.copy(alpha = 0.35f),
                                ZuneBlack.copy(alpha = 0.90f)
                            )
                        )
                    )
            )
        }

        // 2. Screensaver Visual Mode
        when (config.style) {
            ScreensaverStyle.HERITAGE_DESKTOP, ScreensaverStyle.HERITAGE_HD -> {
                HeritageBody(activeItem, library, config.style == ScreensaverStyle.HERITAGE_DESKTOP, kenBurnsPhase, accent.primary)
            }
            ScreensaverStyle.ZUNE_MARQUEE -> {
                ZuneMarqueeScreensaverBody(
                    artistText = artistText,
                    titleText = titleText,
                    albumText = albumText,
                    formatText = formatText,
                    activeItem = activeItem,
                    isPlaying = playbackState.isPlaying,
                    accentPrimary = accent.primary,
                    accentSecondary = accent.secondary
                )
            }
            ScreensaverStyle.ALBUM_DRIFT -> {
                AlbumDriftScreensaverBody(
                    activeItem = activeItem,
                    titleText = titleText,
                    artistText = artistText,
                    isPlaying = playbackState.isPlaying,
                    driftPhase = kenBurnsPhase,
                    accentPrimary = accent.primary
                )
            }
            ScreensaverStyle.AURORA_SPECTRUM -> {
                AuroraWaveScreensaverBody(
                    titleText = titleText,
                    artistText = artistText,
                    albumText = albumText,
                    activeItem = activeItem,
                    isPlaying = playbackState.isPlaying,
                    wavePhase = wavePhase,
                    accentPrimary = accent.primary,
                    accentSecondary = accent.secondary
                )
            }
        }

        // 3. Top HUD: Clock + Wake Hint
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Text(
                text = "TAP ANYWHERE TO WAKE",
                style = MaterialTheme.typography.labelSmall,
                color = ZuneTextMuted
            )

            if (config.showClock) {
                val timeStr = remember(clockMillis) {
                    SimpleDateFormat("h:mm", Locale.getDefault()).format(Date(clockMillis))
                }
                val amPmStr = remember(clockMillis) {
                    SimpleDateFormat("a", Locale.getDefault()).format(Date(clockMillis))
                }
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = timeStr,
                        style = MaterialTheme.typography.displaySmall.copy(
                            fontWeight = FontWeight.ExtraLight
                        ),
                        color = ZuneWhite.copy(alpha = 0.88f)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = amPmStr,
                        style = MaterialTheme.typography.labelSmall,
                        color = accent.primary,
                        modifier = Modifier.padding(bottom = 5.dp)
                    )
                }
            }
        }

        // 4. Optional Bottom Progress Strip
        if (config.showProgressStrip && activeItem != null) {
            val duration = playbackState.durationMs.coerceAtLeast(1L)
            val progress = if (playbackState.durationMs > 0L) {
                (playbackState.positionMs.toFloat() / duration.toFloat()).coerceIn(0f, 1f)
            } else 0f

            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = formatDuration(playbackState.positionMs),
                        style = MaterialTheme.typography.labelSmall,
                        color = ZuneTextSecondary
                    )
                    Text(
                        text = if (playbackState.durationMs > 0L) formatDuration(playbackState.durationMs) else "LIVE",
                        style = MaterialTheme.typography.labelSmall,
                        color = ZuneTextSecondary
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.dp)
                        .background(ZuneBorder)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progress)
                            .height(2.dp)
                            .background(
                                Brush.horizontalGradient(listOf(accent.primary, accent.secondary))
                            )
                    )
                }
            }
        }

        // 5. Optional OLED Night Dimmer Veil
        if (config.dimMode) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ZuneBlack.copy(alpha = 0.42f))
            )
        }
    }
}

@Composable
private fun ZuneMarqueeScreensaverBody(
    artistText: String,
    titleText: String,
    albumText: String,
    formatText: String,
    activeItem: ZuneMediaItem?,
    isPlaying: Boolean,
    accentPrimary: Color,
    accentSecondary: Color
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(vertical = 76.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Kinetic Typography Lanes inspired by 2009 Zune HD Now Playing Screensaver
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "$artistText    •    $artistText    •    $artistText    •    ",
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = 80.sp,
                    lineHeight = 84.sp,
                    fontWeight = FontWeight.ExtraLight,
                    letterSpacing = (-2.5).sp
                ),
                color = ZuneWhite.copy(alpha = 0.16f),
                maxLines = 1,
                modifier = Modifier
                    .fillMaxWidth()
                    .basicMarquee(iterations = Int.MAX_VALUE, velocity = 28.dp)
            )
            Text(
                text = "$titleText    •    $titleText    •    $titleText    •    ",
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = 54.sp,
                    lineHeight = 58.sp,
                    fontWeight = FontWeight.Light,
                    letterSpacing = (-1.5).sp
                ),
                color = accentPrimary.copy(alpha = 0.78f),
                maxLines = 1,
                modifier = Modifier
                    .fillMaxWidth()
                    .basicMarquee(iterations = Int.MAX_VALUE, velocity = 42.dp)
            )
            Text(
                text = "$albumText    •    $formatText    •    $albumText    •    ",
                style = MaterialTheme.typography.displayMedium.copy(
                    fontSize = 36.sp,
                    lineHeight = 40.sp,
                    fontWeight = FontWeight.ExtraLight
                ),
                color = accentSecondary.copy(alpha = 0.36f),
                maxLines = 1,
                modifier = Modifier
                    .fillMaxWidth()
                    .basicMarquee(iterations = Int.MAX_VALUE, velocity = 22.dp)
            )
        }

        // Focal Now Playing Card anchored cleanly
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ZuneArtworkBox(
                item = activeItem,
                size = 76.dp,
                modifier = Modifier.border(1.dp, ZuneBorder)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ZuneEqualizerBars(isPlaying = isPlaying, color = accentPrimary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isPlaying) "NOW PLAYING" else "PAUSED",
                        style = MaterialTheme.typography.labelSmall,
                        color = accentPrimary
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = titleText,
                    style = MaterialTheme.typography.headlineLarge,
                    color = ZuneWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "$artistText • $albumText",
                    style = MaterialTheme.typography.bodyMedium,
                    color = ZuneTextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun AlbumDriftScreensaverBody(
    activeItem: ZuneMediaItem?,
    titleText: String,
    artistText: String,
    isPlaying: Boolean,
    driftPhase: Float,
    accentPrimary: Color
) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp)
    ) {
        val density = LocalDensity.current
        val maxOffsetX = with(density) { (maxWidth - 220.dp).coerceAtLeast(0.dp).toPx() * 0.35f }
        val maxOffsetY = with(density) { (maxHeight - 280.dp).coerceAtLeast(0.dp).toPx() * 0.30f }

        val dx = (cos(driftPhase) * maxOffsetX).roundToInt()
        val dy = (sin(driftPhase * 0.8f) * maxOffsetY).roundToInt()

        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .offset { IntOffset(dx, dy) }
                .width(220.dp),
            horizontalAlignment = Alignment.Start
        ) {
            ZuneArtworkBox(
                item = activeItem,
                size = 220.dp,
                modifier = Modifier.border(1.dp, accentPrimary.copy(alpha = 0.7f))
            )
            Spacer(modifier = Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                ZuneEqualizerBars(isPlaying = isPlaying, color = accentPrimary)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = titleText,
                    style = MaterialTheme.typography.headlineMedium,
                    color = ZuneWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = artistText.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = ZuneTextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun AuroraWaveScreensaverBody(
    titleText: String,
    artistText: String,
    albumText: String,
    activeItem: ZuneMediaItem?,
    isPlaying: Boolean,
    wavePhase: Float,
    accentPrimary: Color,
    accentSecondary: Color
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val midY = h * 0.52f
            val ribbons = listOf(
                Triple(accentPrimary.copy(alpha = 0.65f), 42.dp.toPx(), 1.0f),
                Triple(accentSecondary.copy(alpha = 0.50f), 58.dp.toPx(), 1.35f),
                Triple(accentPrimary.copy(alpha = 0.28f), 74.dp.toPx(), 0.75f),
                Triple(ZuneWhite.copy(alpha = 0.16f), 26.dp.toPx(), 1.7f)
            )
            val ampMultiplier = if (isPlaying) 1.0f else 0.25f

            ribbons.forEachIndexed { idx, (color, amp, freq) ->
                val path = Path()
                val steps = 72
                for (s in 0..steps) {
                    val x = (s.toFloat() / steps) * w
                    val norm = s.toFloat() / steps
                    val y = midY + sin(norm * 2f * PI.toFloat() * freq + wavePhase + idx * 0.9f) *
                        amp * ampMultiplier * sin(norm * PI.toFloat())
                    if (s == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                drawPath(
                    path = path,
                    color = color,
                    style = Stroke(width = (3.5f - idx * 0.5f).dp.toPx())
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ZuneArtworkBox(
                item = activeItem,
                size = 132.dp,
                modifier = Modifier.border(1.dp, accentPrimary.copy(alpha = 0.65f))
            )
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = artistText,
                style = MaterialTheme.typography.displayMedium,
                color = ZuneWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = titleText,
                style = MaterialTheme.typography.headlineMedium,
                color = accentPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = albumText.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = ZuneTextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun HeritageBody(item: ZuneMediaItem?, library: List<ZuneMediaItem>, desktop: Boolean, drift: Float, accent: Color) {
    var phase by remember { mutableLongStateOf(0L) }
    LaunchedEffect(desktop) { while (true) { delay(8000L); phase++ } }
    val albums = remember(library) { library.filter { !it.isVideo && (!it.artworkUri.isNullOrBlank() || it.artworkResId != null) }.distinctBy { it.artist to it.album } }
    BoxWithConstraints(Modifier.fillMaxSize().padding(16.dp)) {
        val landscape = maxWidth > maxHeight
        val artSize = minOf(maxWidth * 0.52f, maxHeight * 0.36f, 240.dp)
        if (desktop && albums.isNotEmpty()) {
            val cols = if (landscape) 8 else 4
            val tile = maxWidth / cols
            Column(Modifier.fillMaxSize().alpha(0.23f)) {
                repeat(if (landscape) 4 else 7) { row ->
                    Row {
                        repeat(cols) { col ->
                            val index = ((phase * 7 + row * cols + col) % albums.size).toInt()
                            ZuneArtworkBox(item = albums[index], size = tile)
                        }
                    }
                }
            }
        } else {
            Text(text = if (phase % 2L == 0L) item?.artist.orEmpty() else item?.album.orEmpty(),
                fontSize = 72.sp, color = ZuneWhite.copy(alpha = 0.12f), maxLines = 2,
                modifier = Modifier.align(Alignment.TopCenter).padding(top = 72.dp))
        }
        Column(Modifier.align(Alignment.Center).graphicsLayer {
            translationX = 8f * cos(drift)
            translationY = 8f * sin(drift)
        }, horizontalAlignment = Alignment.CenterHorizontally) {
            ZuneArtworkBox(item = item, size = artSize)
            Spacer(Modifier.height(12.dp))
            Text("now playing", color = ZuneTextSecondary, style = MaterialTheme.typography.labelSmall)
            Text(item?.artist.orEmpty(), color = accent, style = MaterialTheme.typography.headlineMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(item?.title.orEmpty(), color = ZuneWhite, style = MaterialTheme.typography.headlineLarge, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(item?.album.orEmpty(), color = ZuneTextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}
