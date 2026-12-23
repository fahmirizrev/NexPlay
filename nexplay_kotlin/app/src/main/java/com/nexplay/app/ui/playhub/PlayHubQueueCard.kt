package com.nexplay.app.ui.playhub

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nexplay.app.domain.queue.QueueState
import com.nexplay.app.domain.queue.RepeatMode
import com.nexplay.app.playback.PlaybackState
import com.nexplay.app.playback.PlaybackStatus
import kotlin.math.PI
import kotlin.math.sin

@Composable
internal fun PlayHubQueueCard(
    queueState: QueueState,
    playbackState: PlaybackState,
    onOpenQueue: () -> Unit,
    onOpenCurrentPlayer: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
) {
    val item = queueState.currentItem

    Surface(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(
                    246.dp,
                )
                .clickable(
                    onClick = onOpenQueue,
                ),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border =
            BorderStroke(
                width = 1.dp,
                color =
                    MaterialTheme
                        .colorScheme
                        .outlineVariant,
            ),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
    ) {
        Column(
            modifier =
                Modifier.padding(
                    start = 16.dp,
                    top = 14.dp,
                    end = 16.dp,
                    bottom =
                        if (item == null) {
                            18.dp
                        } else {
                            16.dp
                        },
                ),
        ) {
            Row(
                verticalAlignment =
                    Alignment.CenterVertically,
            ) {
                Surface(
                    modifier = Modifier.size(24.dp),
                    shape = CircleShape,
                    color =
                        MaterialTheme
                            .colorScheme
                            .primary,
                    tonalElevation = 0.dp,
                    shadowElevation = 0.dp,
                ) {
                    Box(
                        contentAlignment =
                            Alignment.Center,
                    ) {
                        Icon(
                            imageVector =
                                Icons.Filled.PlayArrow,
                            contentDescription = null,
                            modifier =
                                Modifier.size(
                                    16.dp,
                                ),
                            tint = Color.White,
                        )
                    }
                }

                Spacer(
                    modifier =
                        Modifier.width(
                            10.dp,
                        ),
                )

                Text(
                    text = "Queue",
                    style =
                        MaterialTheme
                            .typography
                            .titleMedium
                            .copy(
                                fontWeight =
                                    FontWeight.Bold,
                            ),
                    color =
                        MaterialTheme
                            .colorScheme
                            .primary,
                )
            }

            if (item == null) {
                Spacer(
                    modifier =
                        Modifier.weight(
                            1f,
                        ),
                )

                Row(
                    modifier =
                        Modifier.fillMaxWidth(),
                    verticalAlignment =
                        Alignment.CenterVertically,
                ) {
                    Surface(
                        modifier =
                            Modifier.size(
                                76.dp,
                            ),
                        shape =
                            RoundedCornerShape(
                                12.dp,
                            ),
                        color =
                            MaterialTheme
                                .colorScheme
                                .surfaceVariant,
                        tonalElevation = 0.dp,
                        shadowElevation = 0.dp,
                    ) {
                        Box(
                            contentAlignment =
                                Alignment.Center,
                        ) {
                            Surface(
                                modifier =
                                    Modifier.size(
                                        40.dp,
                                    ),
                                shape = CircleShape,
                                color =
                                    MaterialTheme
                                        .colorScheme
                                        .onSurfaceVariant,
                                tonalElevation = 0.dp,
                                shadowElevation = 0.dp,
                            ) {
                                Box(
                                    contentAlignment =
                                        Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector =
                                            Icons.Filled
                                                .PlayArrow,
                                        contentDescription =
                                            null,
                                        modifier =
                                            Modifier.size(
                                                26.dp,
                                            ),
                                        tint =
                                            MaterialTheme
                                                .colorScheme
                                                .surfaceVariant,
                                    )
                                }
                            }
                        }
                    }

                    Spacer(
                        modifier =
                            Modifier.width(
                                12.dp,
                            ),
                    )

                    Column(
                        modifier =
                            Modifier.weight(1f),
                    ) {
                        Text(
                            text =
                                "Nothing queued",
                            maxLines = 2,
                            overflow =
                                TextOverflow.Ellipsis,
                            style =
                                MaterialTheme
                                    .typography
                                    .titleMedium
                                    .copy(
                                        fontWeight =
                                            FontWeight.Bold,
                                    ),
                            color =
                                MaterialTheme
                                    .colorScheme
                                    .onSurface,
                        )

                        Spacer(
                            modifier =
                                Modifier.height(
                                    8.dp,
                                ),
                        )

                        Text(
                            text =
                                "Play something from your library to start a queue.",
                            maxLines = 2,
                            overflow =
                                TextOverflow.Ellipsis,
                            style =
                                MaterialTheme
                                    .typography
                                    .bodyMedium,
                            color =
                                MaterialTheme
                                    .colorScheme
                                    .onSurfaceVariant,
                        )
                    }
                }

                Spacer(
                    modifier =
                        Modifier.weight(
                            1f,
                        ),
                )

                return@Column
            }

            val durationMs =
                (
                    playbackState.durationMs
                        ?: item.durationMs
                        ?: 0L
                )
                    .coerceAtLeast(0L)

            val positionMs =
                clampPlayHubPosition(
                    positionMs =
                        playbackState.positionMs,
                    durationMs = durationMs,
                )

            val progress =
                playHubProgressRatio(
                    positionMs = positionMs,
                    durationMs = durationMs,
                )

            val isBusy =
                playbackState.status ==
                    PlaybackStatus.PREPARING ||
                    playbackState.status ==
                    PlaybackStatus.BUFFERING

            val canPrevious =
                queueState.hasPrevious ||
                    (
                        queueState.repeatMode ==
                            RepeatMode.ALL &&
                            queueState.items.size > 1
                    )

            val canNext =
                queueState.hasNext ||
                    (
                        queueState.repeatMode ==
                            RepeatMode.ALL &&
                            queueState.items.size > 1
                    )

            Spacer(
                modifier =
                    Modifier.height(
                        14.dp,
                    ),
            )

            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .clickable(
                            onClick =
                                onOpenCurrentPlayer,
                        ),
                verticalAlignment =
                    Alignment.CenterVertically,
            ) {
                PlayHubMediaPreview(
                    item = item,
                    size = 76.dp,
                )

                Spacer(
                    modifier =
                        Modifier.width(
                            12.dp,
                        ),
                )

                Column(
                    modifier =
                        Modifier.weight(1f),
                ) {
                    Text(
                        text =
                            playHubDisplayTitle(
                                item,
                            ),
                        modifier =
                            Modifier.basicMarquee(
                                iterations =
                                    Int.MAX_VALUE,
                            ),
                        maxLines = 1,
                        overflow =
                            TextOverflow.Clip,
                        style =
                            MaterialTheme
                                .typography
                                .titleMedium
                                .copy(
                                    fontWeight =
                                        FontWeight.Bold,
                                ),
                        color =
                            MaterialTheme
                                .colorScheme
                                .onSurface,
                    )

                    Spacer(
                        modifier =
                            Modifier.height(
                                6.dp,
                            ),
                    )

                    Text(
                        text =
                            playHubArtistLabel(
                                item,
                            ),
                        maxLines = 1,
                        overflow =
                            TextOverflow.Ellipsis,
                        style =
                            MaterialTheme
                                .typography
                                .bodyMedium,
                        color =
                            MaterialTheme
                                .colorScheme
                                .onSurfaceVariant,
                    )

                    Spacer(
                        modifier =
                            Modifier.height(
                                6.dp,
                            ),
                    )

                    Text(
                        text =
                            playHubAlbumOrSourceLabel(
                                item,
                            ),
                        maxLines = 1,
                        overflow =
                            TextOverflow.Ellipsis,
                        style =
                            MaterialTheme
                                .typography
                                .bodyMedium,
                        color =
                            MaterialTheme
                                .colorScheme
                                .onSurfaceVariant,
                    )

                    Spacer(
                        modifier =
                            Modifier.height(
                                8.dp,
                            ),
                    )

                    PlayHubQueueProgressBar(
                        positionMs = positionMs,
                        durationMs = durationMs,
                        isPlaying =
                            playbackState.isPlaying,
                        isBusy = isBusy,
                    )

                    Spacer(
                        modifier =
                            Modifier.height(
                                4.dp,
                            ),
                    )

                    Row(
                        modifier =
                            Modifier.fillMaxWidth(),
                        verticalAlignment =
                            Alignment.CenterVertically,
                    ) {
                        Text(
                            text =
                                formatPlayHubDuration(
                                    positionMs,
                                ),
                            maxLines = 1,
                            overflow =
                                TextOverflow.Clip,
                            style =
                                MaterialTheme
                                    .typography
                                    .bodySmall,
                            color =
                                MaterialTheme
                                    .colorScheme
                                    .onSurfaceVariant,
                        )

                        Spacer(
                            modifier =
                                Modifier.weight(1f),
                        )

                        Text(
                            text =
                                if (durationMs > 0L) {
                                    formatPlayHubDuration(
                                        durationMs,
                                    )
                                } else {
                                    "--"
                                },
                            maxLines = 1,
                            overflow =
                                TextOverflow.Clip,
                            style =
                                MaterialTheme
                                    .typography
                                    .bodySmall,
                            color =
                                MaterialTheme
                                    .colorScheme
                                    .onSurfaceVariant,
                        )
                    }
                }
            }

            Spacer(
                modifier =
                    Modifier.height(
                        6.dp,
                    ),
            )

            Row(
                modifier =
                    Modifier.fillMaxWidth(),
                horizontalArrangement =
                    Arrangement.Center,
                verticalAlignment =
                    Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = onPrevious,
                    enabled =
                        canPrevious &&
                            !isBusy,
                ) {
                    Icon(
                        imageVector =
                            Icons.Filled
                                .SkipPrevious,
                        contentDescription =
                            "Previous",
                        modifier =
                            Modifier.size(
                                24.dp,
                            ),
                    )
                }

                Spacer(
                    modifier =
                        Modifier.width(
                            18.dp,
                        ),
                )

                Surface(
                    onClick =
                        onTogglePlayPause,
                    enabled = !isBusy,
                    modifier =
                        Modifier.size(
                            56.dp,
                        ),
                    shape = CircleShape,
                    color =
                        if (isBusy) {
                            MaterialTheme
                                .colorScheme
                                .primary
                                .copy(
                                    alpha = 0.38f,
                                )
                        } else {
                            MaterialTheme
                                .colorScheme
                                .primary
                        },
                    contentColor =
                        Color.White,
                    tonalElevation = 0.dp,
                    shadowElevation = 0.dp,
                ) {
                    Box(
                        contentAlignment =
                            Alignment.Center,
                    ) {
                        Icon(
                            imageVector =
                                if (
                                    playbackState
                                        .isPlaying
                                ) {
                                    Icons.Filled.Pause
                                } else {
                                    Icons.Filled.PlayArrow
                                },
                            contentDescription =
                                if (
                                    playbackState
                                        .isPlaying
                                ) {
                                    "Pause"
                                } else {
                                    "Play"
                                },
                            modifier =
                                Modifier.size(
                                    28.dp,
                                ),
                        )
                    }
                }

                Spacer(
                    modifier =
                        Modifier.width(
                            18.dp,
                        ),
                )

                IconButton(
                    onClick = onNext,
                    enabled =
                        canNext &&
                            !isBusy,
                ) {
                    Icon(
                        imageVector =
                            Icons.Filled
                                .SkipNext,
                        contentDescription =
                            "Next",
                        modifier =
                            Modifier.size(
                                24.dp,
                            ),
                    )
                }
            }
        }
    }
}

@Composable
internal fun PlayHubQueueProgressBar(
    positionMs: Long,
    durationMs: Long,
    isPlaying: Boolean,
    isBusy: Boolean,
) {
    val hasDuration =
        durationMs > 0L

    val progressEnabled =
        hasDuration &&
            !isBusy

    val directProgressFraction =
        if (hasDuration) {
            (
                positionMs
                    .coerceIn(
                        0L,
                        durationMs,
                    )
                    .toFloat() /
                    durationMs.toFloat()
            )
                .coerceIn(
                    0f,
                    1f,
                )
        } else {
            0f
        }

    val smoothTargetPositionMs =
        if (
            isPlaying &&
            progressEnabled
        ) {
            (
                positionMs.toFloat() +
                    PlayHubProgressInterpolationMillis
            )
                .coerceAtMost(
                    durationMs.toFloat(),
                )
        } else {
            positionMs.toFloat()
        }

    val smoothTargetFraction =
        if (hasDuration) {
            (
                smoothTargetPositionMs /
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
                    progressEnabled
                ) {
                    tween(
                        durationMillis =
                            PlayHubProgressInterpolationMillis
                                .toInt(),
                        easing =
                            LinearEasing,
                    )
                } else {
                    snap()
                },
            label =
                "playhub-queue-progress",
        )

    val progressFraction =
        if (progressEnabled) {
            animatedProgressFraction
        } else {
            directProgressFraction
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
                    progressEnabled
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
                "playhub-queue-wave-amplitude",
        )

    LaunchedEffect(
        isPlaying,
        progressEnabled,
    ) {
        if (
            !isPlaying ||
            !progressEnabled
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
                            PlayHubWaveTravelDurationMillis,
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

    Canvas(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(
                    18.dp,
                ),
    ) {
        if (
            size.width <= 0f ||
            size.height <= 0f
        ) {
            return@Canvas
        }

        val centerY =
            size.height / 2f

        val activeWidth =
            size.width *
                progressFraction

        val resolvedActiveColor =
            if (progressEnabled) {
                activeColor
            } else {
                disabledColor
            }

        val resolvedInactiveColor =
            if (progressEnabled) {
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
                progressEnabled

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

        if (hasDuration) {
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
}

private const val PlayHubProgressInterpolationMillis =
    260f

private const val PlayHubWaveTravelDurationMillis =
    2_400
