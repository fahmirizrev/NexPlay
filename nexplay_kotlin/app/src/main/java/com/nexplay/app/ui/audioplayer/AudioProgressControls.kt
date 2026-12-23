package com.nexplay.app.ui.audioplayer

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.sin

@Composable
internal fun AudioProgressControls(
    positionMs: Long,
    durationMs: Long,
    isPlaying: Boolean,
    isBusy: Boolean,
    onSeek: (Long) -> Unit,
    onDragPositionChanged:
        (Float?) -> Unit,
    onDragFinished: () -> Unit,
) {
    var localDragValue by
        remember {
            mutableStateOf<Float?>(
                null,
            )
        }

    val hasDuration =
        durationMs > 0L

    val sliderValue =
        if (hasDuration) {
            positionMs
                .coerceIn(
                    0L,
                    durationMs,
                )
                .toFloat()
        } else {
            0f
        }

    val displayedSliderValue =
        localDragValue
            ?: sliderValue

    val isProgressEnabled =
        hasDuration &&
                !isBusy

    val directProgressFraction =
        if (hasDuration) {
            (
                displayedSliderValue /
                    durationMs.toFloat()
            )
                .coerceIn(
                    0f,
                    1f,
                )
        } else {
            0f
        }

    val smoothTargetSliderValue =
        if (
            isPlaying &&
            isProgressEnabled &&
            localDragValue == null
        ) {
            (
                sliderValue +
                    ProgressInterpolationMillis
            )
                .coerceAtMost(
                    durationMs.toFloat(),
                )
        } else {
            displayedSliderValue
        }

    val smoothTargetFraction =
        if (hasDuration) {
            (
                smoothTargetSliderValue /
                    durationMs.toFloat()
            )
                .coerceIn(
                    0f,
                    1f,
                )
        } else {
            0f
        }

    val animatedProgressFraction by
        animateFloatAsState(
            targetValue =
                smoothTargetFraction,
            animationSpec =
                if (
                    isPlaying &&
                    isProgressEnabled &&
                    localDragValue == null
                ) {
                    tween(
                        durationMillis =
                            ProgressInterpolationMillis
                                .toInt(),
                        easing =
                            LinearEasing,
                    )
                } else {
                    snap()
                },
            label =
                "audio-progress-fraction",
        )

    val progressFraction =
        if (localDragValue != null) {
            directProgressFraction
        } else {
            animatedProgressFraction
        }

    val wavePhase =
        remember {
            Animatable(0f)
        }

    val waveAmplitudeScale by
        animateFloatAsState(
            targetValue =
                if (
                    isPlaying &&
                    isProgressEnabled
                ) {
                    1f
                } else {
                    0f
                },
            animationSpec =
                tween(
                    durationMillis = 220,
                    easing =
                        FastOutSlowInEasing,
                ),
            label =
                "audio-wave-amplitude",
        )

    LaunchedEffect(
        isPlaying,
        isProgressEnabled,
    ) {
        if (
            !isPlaying ||
            !isProgressEnabled
        ) {
            return@LaunchedEffect
        }

        while (true) {
            val fullTurn =
                (
                    2.0 *
                        PI
                    )
                    .toFloat()

            val normalizedPhase =
                (
                    (
                        wavePhase.value %
                            fullTurn
                        ) +
                        fullTurn
                    ) %
                    fullTurn

            wavePhase.snapTo(
                normalizedPhase,
            )

            wavePhase.animateTo(
                targetValue =
                    normalizedPhase +
                            fullTurn,
                animationSpec =
                    tween(
                        durationMillis =
                            WaveTravelDurationMillis,
                        easing =
                            LinearEasing,
                    ),
            )
        }
    }

    val activeColor =
        MaterialTheme
            .colorScheme
            .primary

    val inactiveColor =
        MaterialTheme
            .colorScheme
            .surfaceVariant

    val disabledColor =
        MaterialTheme
            .colorScheme
            .onSurfaceVariant
            .copy(
                alpha = 0.38f,
            )

    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = 24.dp,
                ),
    ) {
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(
                        32.dp,
                    ),
        ) {
            Canvas(
                modifier =
                    Modifier.fillMaxSize(),
            ) {
                val centerY =
                    size.height / 2f

                val activeWidth =
                    size.width *
                            progressFraction

                val resolvedActiveColor =
                    if (isProgressEnabled) {
                        activeColor
                    } else {
                        disabledColor
                    }

                val resolvedInactiveColor =
                    if (isProgressEnabled) {
                        inactiveColor
                    } else {
                        disabledColor
                    }

                val progressStrokeWidth =
                    5.dp.toPx()

                val waveAmplitude =
                    3.5.dp.toPx() *
                            waveAmplitudeScale

                val waveLength =
                    36.dp.toPx()
                        .coerceAtLeast(
                            1f,
                        )

                val waveFrequency =
                    (
                        (
                            2.0 *
                                PI
                            ) /
                            waveLength
                        )
                        .toFloat()

                val phase =
                    wavePhase.value

                val isWavePlaying =
                    isPlaying &&
                            isProgressEnabled

                if (!isWavePlaying) {
                    drawLine(
                        color =
                            resolvedInactiveColor,
                        start =
                            Offset(
                                0f,
                                centerY,
                            ),
                        end =
                            Offset(
                                size.width,
                                centerY,
                            ),
                        strokeWidth =
                            progressStrokeWidth,
                        cap =
                            StrokeCap.Round,
                    )
                } else if (
                    activeWidth <
                    size.width
                ) {
                    drawLine(
                        color =
                            resolvedInactiveColor,
                        start =
                            Offset(
                                activeWidth,
                                centerY,
                            ),
                        end =
                            Offset(
                                size.width,
                                centerY,
                            ),
                        strokeWidth =
                            progressStrokeWidth,
                        cap =
                            StrokeCap.Round,
                    )
                }

                if (activeWidth > 0f) {
                    if (isWavePlaying) {
                        val path =
                            Path()

                        fun waveY(
                            x: Float,
                        ): Float {
                            return centerY +
                                    (
                                        waveAmplitude *
                                            sin(
                                                (
                                                    waveFrequency *
                                                        x +
                                                        phase
                                                    )
                                                    .toDouble(),
                                            )
                                                .toFloat()
                                        )
                        }

                        var x = 0f

                        path.moveTo(
                            0f,
                            waveY(0f),
                        )

                        val step =
                            2.dp.toPx()
                                .coerceAtLeast(
                                    1f,
                                )

                        while (
                            x + step <
                            activeWidth
                        ) {
                            x += step

                            path.lineTo(
                                x,
                                waveY(x),
                            )
                        }

                        path.lineTo(
                            activeWidth,
                            waveY(
                                activeWidth,
                            ),
                        )

                        drawPath(
                            path = path,
                            color =
                                resolvedActiveColor,
                            style =
                                Stroke(
                                    width =
                                        progressStrokeWidth,
                                    cap =
                                        StrokeCap.Round,
                                ),
                        )
                    } else {
                        drawLine(
                            color =
                                resolvedActiveColor,
                            start =
                                Offset(
                                    0f,
                                    centerY,
                                ),
                            end =
                                Offset(
                                    activeWidth,
                                    centerY,
                                ),
                            strokeWidth =
                                progressStrokeWidth,
                            cap =
                                StrokeCap.Round,
                        )
                    }
                }

                if (
                    hasDuration &&
                    size.width > 0f
                ) {
                    val thumbRadius =
                        6.dp.toPx()

                    val thumbX =
                        activeWidth
                            .coerceIn(
                                thumbRadius,
                                (
                                    size.width -
                                        thumbRadius
                                    )
                                    .coerceAtLeast(
                                        thumbRadius,
                                    ),
                            )

                    val thumbY =
                        if (isWavePlaying) {
                            centerY +
                                    (
                                        waveAmplitude *
                                            sin(
                                                (
                                                    waveFrequency *
                                                        thumbX +
                                                        phase
                                                    )
                                                    .toDouble(),
                                            )
                                                .toFloat()
                                        )
                        } else {
                            centerY
                        }

                    drawCircle(
                        color =
                            resolvedActiveColor,
                        radius =
                            thumbRadius,
                        center =
                            Offset(
                                thumbX,
                                thumbY,
                            ),
                    )
                }
            }

            Slider(
                value =
                    displayedSliderValue,
                onValueChange = { value ->
                    localDragValue = value
                    onDragPositionChanged(
                        value,
                    )
                },
                onValueChangeFinished = {
                    val target =
                        localDragValue

                    if (
                        hasDuration &&
                        target != null
                    ) {
                        onSeek(
                            target
                                .toLong()
                                .coerceIn(
                                    0L,
                                    durationMs,
                                ),
                        )
                    }

                    localDragValue = null
                    onDragFinished()
                },
                valueRange =
                    0f..
                            if (hasDuration) {
                                durationMs
                                    .toFloat()
                            } else {
                                1f
                            },
                enabled =
                    isProgressEnabled,
                modifier =
                    Modifier
                        .fillMaxSize()
                        .alpha(
                            0f,
                        ),
            )
        }

        Spacer(
            modifier =
                Modifier.height(
                    12.dp,
                ),
        )

        Row(
            modifier =
                Modifier.fillMaxWidth(),
            horizontalArrangement =
                Arrangement
                    .SpaceBetween,
        ) {
            Text(
                text =
                    formatPlaybackTime(
                        positionMs,
                    ),
                style =
                    MaterialTheme
                        .typography
                        .labelSmall,
                color =
                    MaterialTheme
                        .colorScheme
                        .onSurfaceVariant,
            )

            Text(
                text =
                    formatPlaybackTime(
                        durationMs,
                    ),
                style =
                    MaterialTheme
                        .typography
                        .labelSmall,
                color =
                    MaterialTheme
                        .colorScheme
                        .onSurfaceVariant,
            )
        }
    }
}

private const val ProgressInterpolationMillis =
    260f

private const val WaveTravelDurationMillis =
    2_400
