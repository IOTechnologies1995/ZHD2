package com.example.ui.components

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.changedToUpIgnoreConsumed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import kotlin.math.abs

/**
 * Zune Metro screen-level gesture handler:
 * - Swipe right (dx > threshold) -> [onSwipeRight] (next menu)
 * - Swipe left (dx < -threshold) -> [onSwipeLeft] (back)
 * - Swipe up (dy < -threshold, via unconsumed drag or overscroll at bottom of lists) -> [onSwipeUp] (Now Playing)
 */
fun Modifier.zuneNavigationGestures(
    enabled: Boolean = true,
    handleHorizontal: Boolean = true,
    handleSwipeUp: Boolean = true,
    onSwipeRight: (() -> Unit)? = null,
    onSwipeLeft: (() -> Unit)? = null,
    onSwipeUp: (() -> Unit)? = null
): Modifier = composed {
    if (!enabled) return@composed this

    val thresholdPx = with(LocalDensity.current) { 76.dp.toPx() }
    val slopPx = with(LocalDensity.current) { 18.dp.toPx() }

    val latestRight by rememberUpdatedState(onSwipeRight)
    val latestLeft by rememberUpdatedState(onSwipeLeft)
    val latestUp by rememberUpdatedState(onSwipeUp)

    var overscrollRight by remember { mutableFloatStateOf(0f) }
    var overscrollUp by remember { mutableFloatStateOf(0f) }

    val nestedConnection = remember(thresholdPx, handleHorizontal, handleSwipeUp) {
        object : NestedScrollConnection {
            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource
            ): Offset {
                if (source != NestedScrollSource.UserInput) return Offset.Zero

                if (handleHorizontal && available.x > 0f && abs(available.x) > abs(available.y)) {
                    overscrollRight += available.x
                    if (overscrollRight >= thresholdPx) {
                        overscrollRight = 0f
                        latestRight?.invoke()
                    }
                } else if (available.x < 0f) {
                    overscrollRight = 0f
                }

                if (handleSwipeUp && available.y < 0f && abs(available.y) > abs(available.x)) {
                    overscrollUp += -available.y
                    if (overscrollUp >= thresholdPx) {
                        overscrollUp = 0f
                        latestUp?.invoke()
                    }
                } else if (available.y > 0f) {
                    overscrollUp = 0f
                }

                return Offset.Zero
            }

            override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                overscrollRight = 0f
                overscrollUp = 0f
                return Velocity.Zero
            }
        }
    }

    this
        .nestedScroll(nestedConnection)
        .pointerInput(handleHorizontal, handleSwipeUp, thresholdPx) {
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false)
                var totalDx = 0f
                var totalDy = 0f
                var lastPos = down.position
                var fired = false

                while (true) {
                    val event = awaitPointerEvent(PointerEventPass.Final)
                    val change = event.changes.firstOrNull { it.id == down.id } ?: break
                    if (change.changedToUpIgnoreConsumed()) {
                        overscrollRight = 0f
                        overscrollUp = 0f
                        break
                    }

                    val delta = change.position - lastPos
                    lastPos = change.position

                    if (!change.isConsumed && !fired) {
                        totalDx += delta.x
                        totalDy += delta.y

                        val isDominantHorizontal = abs(totalDx) > slopPx && abs(totalDx) > abs(totalDy) * 1.35f
                        val isDominantVertical = abs(totalDy) > slopPx && abs(totalDy) > abs(totalDx) * 1.35f

                        if (handleHorizontal && isDominantHorizontal) {
                            if (totalDx >= thresholdPx && latestRight != null) {
                                fired = true
                                latestRight?.invoke()
                            } else if (totalDx <= -thresholdPx && latestLeft != null) {
                                fired = true
                                latestLeft?.invoke()
                            }
                        } else if (handleSwipeUp && isDominantVertical && totalDy <= -thresholdPx && latestUp != null) {
                            fired = true
                            latestUp?.invoke()
                        }
                    }
                }
            }
        }
}

/**
 * Dedicated swipe-up detector for the bottom Mini Player Bar.
 */
fun Modifier.zuneSwipeUpTrigger(
    onSwipeUp: () -> Unit
): Modifier = composed {
    val thresholdPx = with(LocalDensity.current) { 36.dp.toPx() }
    val latestOnSwipeUp by rememberUpdatedState(onSwipeUp)

    pointerInput(thresholdPx) {
        var accumulatedUp = 0f
        var triggered = false
        detectVerticalDragGestures(
            onDragStart = {
                accumulatedUp = 0f
                triggered = false
            },
            onDragEnd = {
                accumulatedUp = 0f
                triggered = false
            },
            onDragCancel = {
                accumulatedUp = 0f
                triggered = false
            },
            onVerticalDrag = { _, dragAmount ->
                if (!triggered && dragAmount < 0f) {
                    accumulatedUp += -dragAmount
                    if (accumulatedUp >= thresholdPx) {
                        triggered = true
                        latestOnSwipeUp()
                    }
                }
            }
        )
    }
}
