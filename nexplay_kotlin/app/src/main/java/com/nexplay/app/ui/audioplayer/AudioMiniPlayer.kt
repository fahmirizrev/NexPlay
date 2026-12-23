package com.nexplay.app.ui.audioplayer

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.systemGestureExclusion
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nexplay.app.domain.model.AudioItem
import com.nexplay.app.domain.model.VideoItem
import com.nexplay.app.domain.queue.QueueState
import com.nexplay.app.playback.PlaybackState
import com.nexplay.app.playback.PlaybackStatus
import com.nexplay.app.ui.components.MediaVisualBox
import kotlin.math.abs
import kotlinx.coroutines.launch

@Composable
internal fun AudioMiniPlayer(
    queueState: QueueState,
    playbackState: PlaybackState,
    onExpand: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onStop: () -> Unit,
    modifier: Modifier = Modifier,
    bare: Boolean = false,
) {
    val item =
        queueState.currentItem
            ?: return

    val isBusy =
        playbackState.status ==
                PlaybackStatus.PREPARING ||
                playbackState.status ==
                PlaybackStatus.BUFFERING

    val errorMessage =
        playbackState.error
            ?.message
            ?.takeIf {
                playbackState.status ==
                        PlaybackStatus.ERROR
            }

    val density =
        LocalDensity.current

    val dismissThresholdPx =
        with(density) {
            72.dp.toPx()
        }

    val dragOffsetX =
        remember {
            Animatable(0f)
        }

    val coroutineScope =
        rememberCoroutineScope()

    Surface(
        modifier =
            modifier
                .graphicsLayer {
                    translationX =
                        dragOffsetX.value
                    alpha =
                        1f -
                            (dragOffsetX.value /
                                (dismissThresholdPx * 3f))
                                .coerceIn(0f, 0.6f)
                }
                .fillMaxWidth()
                .height(
                    64.dp,
                )
                .systemGestureExclusion()
                .pointerInput(
                    onStop,
                    onExpand,
                    dismissThresholdPx,
                ) {
                    var dragDistanceX = 0f
                    var dragDistanceY = 0f

                    detectDragGestures(
                        onDragStart = {
                            dragDistanceX = 0f
                            dragDistanceY = 0f
                        },
                        onDragCancel = {
                            dragDistanceX = 0f
                            dragDistanceY = 0f
                            coroutineScope.launch {
                                dragOffsetX.animateTo(
                                    0f,
                                    spring(
                                        dampingRatio =
                                            Spring.DampingRatioMediumBouncy,
                                        stiffness =
                                            Spring.StiffnessMedium,
                                    ),
                                )
                            }
                        },
                        onDragEnd = {
                            when {
                                dragDistanceY <=
                                    -dismissThresholdPx &&
                                    abs(dragDistanceY) >
                                    abs(dragDistanceX) -> {
                                    onExpand()
                                }

                                dragDistanceX >=
                                    dismissThresholdPx &&
                                    abs(dragDistanceX) >
                                    abs(dragDistanceY) -> {
                                    onStop()
                                }
                            }

                            if (
                                dragDistanceX <
                                dismissThresholdPx
                            ) {
                                coroutineScope.launch {
                                    dragOffsetX.animateTo(
                                        0f,
                                        spring(
                                            dampingRatio =
                                                Spring.DampingRatioMediumBouncy,
                                            stiffness =
                                                Spring.StiffnessMedium,
                                        ),
                                    )
                                }
                            }

                            dragDistanceX = 0f
                            dragDistanceY = 0f
                        },
                        onDrag = {
                                _,
                                dragAmount ->
                            dragDistanceX +=
                                dragAmount.x
                            dragDistanceY +=
                                dragAmount.y

                            if (dragDistanceX > 0f) {
                                coroutineScope.launch {
                                    dragOffsetX.snapTo(
                                        dragDistanceX,
                                    )
                                }
                            }
                        },
                    )
                }
                .clickable(
                    onClick = onExpand,
                ),
        shape = MaterialTheme.shapes.large,
        color =
            if (bare) {
                androidx.compose.ui.graphics.Color.Transparent
            } else {
                MaterialTheme
                    .colorScheme
                    .background
            },
        border =
            if (bare) {
                null
            } else {
                BorderStroke(
                    width = 2.dp,
                    color =
                        MaterialTheme
                            .colorScheme
                            .outlineVariant
                            .copy(
                                alpha = 0.70f,
                            ),
                )
            },
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
    ) {
        Row(
            modifier =
                Modifier.padding(
                    8.dp,
                ),
            verticalAlignment =
                Alignment.CenterVertically,
        ) {
            MediaVisualBox(
                item = item,
                size = 48.dp,
                cornerRadius =
                    16.dp,
                fallback = {
                    AudioMiniArtworkFallback()
                },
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
                        playerDisplayTitle(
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
                            .titleMedium,
                    color =
                        MaterialTheme
                            .colorScheme
                            .onSurface,
                )

                Spacer(
                    modifier =
                        Modifier.height(
                            2.dp,
                        ),
                )

                Text(
                    text =
                        errorMessage
                            ?: when (item) {
                                is AudioItem ->
                                    item.artist
                                        .cleanOrNull()
                                        ?: "Unknown Artist"

                                is VideoItem ->
                                    "Audio only"
                            },
                    maxLines = 1,
                    overflow =
                        TextOverflow.Ellipsis,
                    style =
                        MaterialTheme
                            .typography
                            .bodySmall,
                    color =
                        if (
                            errorMessage == null
                        ) {
                            MaterialTheme
                                .colorScheme
                                .onSurfaceVariant
                        } else {
                            MaterialTheme
                                .colorScheme
                                .error
                        },
                )
            }

            IconButton(
                onClick =
                    onTogglePlayPause,
                enabled = !isBusy,
                modifier =
                    Modifier.size(
                        48.dp,
                    ),
            ) {
                Icon(
                    imageVector =
                        if (
                            playbackState
                                .isPlaying
                        ) {
                            Icons.Rounded.Pause
                        } else {
                            Icons.Rounded
                                .PlayArrow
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
                        Modifier.size(28.dp),
                    tint =
                        if (isBusy) {
                            MaterialTheme
                                .colorScheme
                                .onSurfaceVariant
                                .copy(
                                    alpha = 0.38f,
                                )
                        } else {
                            MaterialTheme
                                .colorScheme
                                .primary
                        },
                )
            }
        }
    }
}

@Composable
internal fun AudioMiniArtworkFallback() {
    Surface(
        modifier =
            Modifier.size(
                40.dp,
            ),
        shape =
            RoundedCornerShape(
                12.dp,
            ),
        color =
            MaterialTheme
                .colorScheme
                .primary
                .copy(
                    alpha = 0.14f,
                ),
        border =
            BorderStroke(
                width = 1.dp,
                color =
                    MaterialTheme
                        .colorScheme
                        .primary
                        .copy(
                            alpha = 0.28f,
                        ),
            ),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
    ) {
        Box(
            contentAlignment =
                Alignment.Center,
        ) {
            Text(
                text = "N",
                style =
                    MaterialTheme
                        .typography
                        .titleLarge
                        .copy(
                            fontWeight =
                                FontWeight.ExtraBold,
                        ),
                color =
                    MaterialTheme
                        .colorScheme
                        .primary,
            )
        }
    }
}
