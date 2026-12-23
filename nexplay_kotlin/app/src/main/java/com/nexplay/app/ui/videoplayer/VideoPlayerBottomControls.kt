package com.nexplay.app.ui.videoplayer

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FastRewind
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
internal fun BoxScope.VideoPlayerBottomControls(
    areControlsVisible: Boolean,
    displayedPositionMs: Long,
    durationMs: Long,
    safeRuntimePositionMs: Long,
    isError: Boolean,
    isPlaying: Boolean,
    hasCurrentVideo: Boolean,
    canPrevious: Boolean,
    canNext: Boolean,
    onPendingSeekChange: (Long?) -> Unit,
    onSeekFinished: () -> Unit,
    onSeek: (Long) -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onTogglePlayPause: () -> Unit,
) {
    if (areControlsVisible) {
        Column(
            modifier =
                Modifier
                    .align(
                        Alignment.BottomCenter,
                    )
                    .fillMaxWidth()
                    .background(
                        Color.Black.copy(
                            alpha = 0.58f,
                        ),
                    )
                    .padding(
                        start = 16.dp,
                        end = 16.dp,
                        top = 8.dp,
                        bottom = 10.dp,
                    ),
        ) {
            Slider(
                value =
                    displayedPositionMs
                        .toFloat(),
                onValueChange = { value ->
                    if (durationMs > 0L) {
                        onPendingSeekChange(
                                    value
                                        .toLong()
                                        .coerceIn(
                                            0L,
                                            durationMs,
                                        ),
                                )
                    }
                },
                onValueChangeFinished =
                            onSeekFinished,
                valueRange =
                    0f..
                            durationMs
                                .coerceAtLeast(
                                    1L,
                                )
                                .toFloat(),
                enabled =
                    durationMs > 0L && !isError,
            )

            Row(
                modifier =
                    Modifier.fillMaxWidth(),
                verticalAlignment =
                    Alignment.CenterVertically,
            ) {
                Text(
                    text =
                        formatVideoPlayerTime(
                            displayedPositionMs,
                        ),
                    style =
                        MaterialTheme
                            .typography
                            .labelMedium,
                    color =
                        Color.White.copy(
                            alpha = 0.82f,
                        ),
                )

                Spacer(
                    modifier =
                        Modifier.weight(1f),
                )

                Text(
                    text =
                        formatVideoPlayerTime(
                            durationMs,
                        ),
                    style =
                        MaterialTheme
                            .typography
                            .labelMedium,
                    color =
                        Color.White.copy(
                            alpha = 0.82f,
                        ),
                )
            }

            if (!isError) {
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(
                                top = 2.dp,
                            ),
                    horizontalArrangement =
                        Arrangement.SpaceBetween,
                    verticalAlignment =
                        Alignment.CenterVertically,
                ) {
                    VideoPlayerControlButton(
                        enabled = canPrevious,
                        icon =
                            Icons.Filled
                                .SkipPrevious,
                        contentDescription =
                            "Previous video",
                        onClick = onPrevious,
                    )

                    VideoPlayerControlButton(
                        enabled =
                            hasCurrentVideo,
                        icon =
                            Icons.Filled
                                .FastRewind,
                        contentDescription =
                            "Seek backward 10 seconds",
                        onClick = {
                            onSeek(
                                (
                                        safeRuntimePositionMs -
                                                10_000L
                                        )
                                    .coerceAtLeast(
                                        0L,
                                    ),
                            )
                        },
                    )

                    VideoPlayerControlButton(
                        enabled =
                            hasCurrentVideo,
                        icon =
                            if (
                                isPlaying
                            ) {
                                Icons.Rounded.Pause
                            } else {
                                Icons.Rounded
                                    .PlayArrow
                            },
                        contentDescription =
                            if (
                                isPlaying
                            ) {
                                "Pause"
                            } else {
                                "Play"
                            },
                        onClick =
                            onTogglePlayPause,
                        prominent = true,
                    )

                    VideoPlayerControlButton(
                        enabled =
                            hasCurrentVideo,
                        icon =
                            Icons.Filled
                                .FastForward,
                        contentDescription =
                            "Seek forward 10 seconds",
                        onClick = {
                            val requestedPosition =
                                safeRuntimePositionMs +
                                        10_000L

                            onSeek(
                                if (durationMs > 0L) {
                                    requestedPosition
                                        .coerceAtMost(
                                            durationMs,
                                        )
                                } else {
                                    requestedPosition
                                },
                            )
                        },
                    )

                    VideoPlayerControlButton(
                        enabled = canNext,
                        icon =
                            Icons.Filled
                                .SkipNext,
                        contentDescription =
                            "Next video",
                        onClick = onNext,
                    )
                }
            }
        }
    }
}
