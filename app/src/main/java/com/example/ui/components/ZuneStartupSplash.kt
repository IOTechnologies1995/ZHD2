package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalZuneAccent
import com.example.ui.theme.LocalZuneThemeTokens
import com.example.ui.theme.LocalZuneUiStyle
import com.example.ui.theme.ZuneTextMuted
import com.example.ui.theme.ZuneTextSecondary
import com.example.ui.theme.ZuneWhite
import kotlinx.coroutines.delay

@Composable
fun ZuneStartupSplash(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = LocalZuneAccent.current
    val tokens = LocalZuneThemeTokens.current
    val uiStyle = LocalZuneUiStyle.current

    val strokeProgress = remember { Animatable(0f) }
    val labelAlpha = remember { Animatable(0f) }

    val infiniteTransition = rememberInfiniteTransition(label = "boot_dots")
    val wavePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "dot_wave"
    )

    LaunchedEffect(Unit) {
        strokeProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 820, easing = FastOutSlowInEasing)
        )
        labelAlpha.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 360)
        )
        delay(650L)
        onFinished()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(tokens.canvas)
            .statusBarsPadding()
            .navigationBarsPadding()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onFinished
            )
            .testTag("startup_splash"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Canvas(
                modifier = Modifier.size(116.dp)
            ) {
                val w = size.width
                val h = size.height
                val zPath = Path().apply {
                    moveTo(w * 0.16f, h * 0.22f)
                    lineTo(w * 0.84f, h * 0.22f)
                    lineTo(w * 0.18f, h * 0.78f)
                    lineTo(w * 0.84f, h * 0.78f)
                }

                // Subtle ghost track
                drawPath(
                    path = zPath,
                    color = accent.primary.copy(alpha = 0.15f),
                    style = Stroke(width = 11.dp.toPx(), cap = StrokeCap.Square, join = StrokeJoin.Miter)
                )

                // Animated drawing Zune ribbon stroke
                val pathMeasure = PathMeasure()
                pathMeasure.setPath(zPath, false)
                val drawn = Path()
                pathMeasure.getSegment(
                    startDistance = 0f,
                    stopDistance = pathMeasure.length * strokeProgress.value,
                    destination = drawn,
                    startWithMoveTo = true
                )
                drawPath(
                    path = drawn,
                    brush = Brush.linearGradient(
                        colors = listOf(accent.primary, accent.secondary),
                        start = Offset.Zero,
                        end = Offset(w, h)
                    ),
                    style = Stroke(width = 11.dp.toPx(), cap = StrokeCap.Square, join = StrokeJoin.Miter)
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.alpha(labelAlpha.value)
            ) {
                Text(
                    text = "zhd2",
                    style = MaterialTheme.typography.displayLarge,
                    color = ZuneWhite
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = uiStyle.displayName.uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 2.4.sp),
                    color = accent.primary
                )
            }
        }

        // Classic Metro 5-dot chasing progress wave near bottom
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 42.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (i in 0 until 5) {
                    val dotPhase = (wavePhase - i * 0.12f + 1f) % 1f
                    val active = dotPhase < 0.45f
                    val alpha = if (active) 1f else 0.25f
                    Box(
                        modifier = Modifier
                            .size(if (active) 7.dp else 5.dp)
                            .background(
                                color = Color.White.copy(alpha = alpha).let {
                                    if (active) accent.primary else ZuneTextMuted.copy(alpha = 0.45f)
                                },
                                shape = CircleShape
                            )
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "LOADING COLLECTION",
                style = MaterialTheme.typography.labelSmall,
                color = ZuneTextSecondary
            )
        }
    }
}
