package com.nexplay.app.ui.audioplayer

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Forward10
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.filled.PlaylistAdd
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nexplay.app.domain.queue.RepeatMode

@Composable
internal fun AudioTransportControls(
    isPlaying: Boolean,
    isBusy: Boolean,
    canPrevious: Boolean,
    canNext: Boolean,
    shuffleEnabled: Boolean,
    repeatMode: RepeatMode,
    abRepeatStartMs: Long?,
    abRepeatEndMs: Long?,
    positionMs: Long,
    durationMs: Long,
    onTogglePlayPause: () -> Unit,
    onSeek: (Long) -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onToggleAbRepeat: () -> Unit,
    onAddToPlaylist: () -> Unit,
) {
    val repeatIcon =
        if (
            repeatMode ==
            RepeatMode.ONE
        ) {
            Icons.Filled.RepeatOne
        } else {
            Icons.Filled.Repeat
        }

    val repeatDescription =
        when (repeatMode) {
            RepeatMode.OFF ->
                "Repeat off"

            RepeatMode.ONE ->
                "Repeat one"

            RepeatMode.ALL ->
                "Repeat all"
        }

    val abLabel =
        when {
            abRepeatStartMs == null ->
                "A-B"

            abRepeatEndMs == null ->
                "A"

            else ->
                "A-B"
        }

    val abDescription =
        when {
            abRepeatStartMs == null ->
                "Set A marker"

            abRepeatEndMs == null ->
                "Set B marker"

            else ->
                "Clear A-B repeat"
        }

    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(
                    start = 24.dp,
                    top = 12.dp,
                    end = 24.dp,
                    bottom = 12.dp,
                ),
    ) {
        Row(
            modifier =
                Modifier.fillMaxWidth(),
            horizontalArrangement =
                Arrangement.spacedBy(
                    8.dp,
                ),
            verticalAlignment =
                Alignment.CenterVertically,
        ) {
            AudioDeckControlButton(
                icon =
                    Icons.Filled.Replay10,
                contentDescription =
                    "Seek backward 10 seconds",
                caption = "-10s",
                enabled = !isBusy,
                modifier =
                    Modifier.weight(
                        1f,
                    ),
                onClick = {
                    onSeek(
                        (
                                positionMs -
                                        10_000L
                                )
                            .coerceAtLeast(
                                0L,
                            ),
                    )
                },
            )

            AudioDeckControlButton(
                icon =
                    Icons.Filled.Shuffle,
                contentDescription =
                    "Shuffle",
                caption = "Shuffle",
                active =
                    shuffleEnabled,
                enabled = !isBusy,
                modifier =
                    Modifier.weight(
                        1f,
                    ),
                onClick =
                    onToggleShuffle,
            )

            AudioDeckControlButton(
                label = abLabel,
                contentDescription =
                    abDescription,
                caption = "A-B",
                active =
                    abRepeatStartMs != null,
                enabled = !isBusy,
                modifier =
                    Modifier.weight(
                        1f,
                    ),
                onClick =
                    onToggleAbRepeat,
            )

            AudioDeckControlButton(
                icon =
                    Icons.Filled.PlaylistAdd,
                contentDescription =
                    "Add to Playlist",
                caption = "Add",
                enabled = !isBusy,
                modifier =
                    Modifier.weight(
                        1f,
                    ),
                onClick =
                    onAddToPlaylist,
            )

            AudioDeckControlButton(
                icon = repeatIcon,
                contentDescription =
                    repeatDescription,
                caption = "Repeat",
                active =
                    repeatMode !=
                            RepeatMode.OFF,
                enabled = !isBusy,
                modifier =
                    Modifier.weight(
                        1f,
                    ),
                onClick =
                    onCycleRepeat,
            )

            AudioDeckControlButton(
                icon =
                    Icons.Filled.Forward10,
                contentDescription =
                    "Seek forward 10 seconds",
                caption = "+10s",
                enabled = !isBusy,
                modifier =
                    Modifier.weight(
                        1f,
                    ),
                onClick = {
                    val target =
                        positionMs +
                                10_000L

                    onSeek(
                        if (
                            durationMs > 0L
                        ) {
                            target
                                .coerceAtMost(
                                    durationMs,
                                )
                        } else {
                            target
                        },
                    )
                },
            )
        }

        Spacer(
            modifier =
                Modifier.height(
                    10.dp,
                ),
        )

        Row(
            modifier =
                Modifier.fillMaxWidth(),
            horizontalArrangement =
                Arrangement.spacedBy(
                    8.dp,
                ),
            verticalAlignment =
                Alignment.CenterVertically,
        ) {
            AudioMainSideButton(
                icon =
                    Icons.Filled
                        .SkipPrevious,
                contentDescription =
                    "Previous",
                enabled =
                    canPrevious &&
                            !isBusy,
                modifier =
                    Modifier.weight(
                        1f,
                    ),
                onClick =
                    onPrevious,
            )

            AudioPrimaryTransportButton(
                isPlaying = isPlaying,
                enabled = !isBusy,
                modifier =
                    Modifier.weight(
                        3f,
                    ),
                onClick =
                    onTogglePlayPause,
            )

            AudioMainSideButton(
                icon =
                    Icons.Filled.SkipNext,
                contentDescription =
                    "Next",
                enabled =
                    canNext &&
                            !isBusy,
                modifier =
                    Modifier.weight(
                        1f,
                    ),
                onClick =
                    onNext,
            )
        }
    }
}

@Composable
internal fun AudioDeckControlButton(
    contentDescription: String,
    caption: String,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon:
        androidx.compose.ui.graphics.vector.ImageVector? = null,
    label: String? = null,
    active: Boolean = false,
) {
    val containerColor =
        when {
            !enabled ->
                MaterialTheme
                    .colorScheme
                    .surfaceVariant
                    .copy(
                        alpha = 0.55f,
                    )

            active ->
                MaterialTheme
                    .colorScheme
                    .primary
                    .copy(
                        alpha = 0.18f,
                    )

            else ->
                MaterialTheme
                    .colorScheme
                    .surfaceVariant
        }

    val contentColor =
        when {
            !enabled ->
                MaterialTheme
                    .colorScheme
                    .onSurfaceVariant
                    .copy(
                        alpha = 0.38f,
                    )

            active ->
                MaterialTheme
                    .colorScheme
                    .primary

            else ->
                MaterialTheme
                    .colorScheme
                    .onBackground
        }

    Column(
        modifier = modifier,
        horizontalAlignment =
            Alignment.CenterHorizontally,
    ) {
        Surface(
            onClick = onClick,
            enabled = enabled,
            modifier =
                Modifier.size(
                    52.dp,
                ),
            shape =
                RoundedCornerShape(
                    26.dp,
                ),
            color = containerColor,
            contentColor =
                contentColor,
            tonalElevation = 0.dp,
            shadowElevation = 0.dp,
        ) {
            Box(
                modifier =
                    Modifier.fillMaxSize(),
                contentAlignment =
                    Alignment.Center,
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription =
                            contentDescription,
                        modifier =
                            Modifier.size(
                                22.dp,
                            ),
                    )
                } else {
                    Text(
                        text =
                            label.orEmpty(),
                        style =
                            MaterialTheme
                                .typography
                                .labelMedium
                                .copy(
                                    fontWeight =
                                        FontWeight.Bold,
                                ),
                        color =
                            contentColor,
                    )
                }
            }
        }

        Spacer(
            modifier =
                Modifier.height(
                    7.dp,
                ),
        )

        Text(
            text = caption,
            maxLines = 1,
            style =
                MaterialTheme
                    .typography
                    .labelSmall,
            color =
                if (active) {
                    MaterialTheme
                        .colorScheme
                        .onBackground
                } else {
                    MaterialTheme
                        .colorScheme
                        .onSurfaceVariant
                },
        )
    }
}

@Composable
internal fun AudioMainSideButton(
    icon:
        androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val contentColor =
        if (enabled) {
            MaterialTheme
                .colorScheme
                .onBackground
        } else {
            MaterialTheme
                .colorScheme
                .onSurfaceVariant
                .copy(
                    alpha = 0.38f,
                )
        }

    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier =
            modifier.height(
                84.dp,
            ),
        shape =
            RoundedCornerShape(
                42.dp,
            ),
        color =
            MaterialTheme
                .colorScheme
                .background
                .copy(
                    alpha = 0f,
                ),
        contentColor =
            contentColor,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
    ) {
        Box(
            modifier =
                Modifier.fillMaxSize(),
            contentAlignment =
                Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription =
                    contentDescription,
                modifier =
                    Modifier.size(
                        32.dp,
                    ),
            )
        }
    }
}

@Composable
internal fun AudioPrimaryTransportButton(
    isPlaying: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val containerColor =
        if (enabled) {
            MaterialTheme
                .colorScheme
                .primary
        } else {
            MaterialTheme
                .colorScheme
                .primary
                .copy(
                    alpha = 0.38f,
                )
        }

    val contentColor =
        androidx.compose.ui.graphics.Color.White

    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier =
            modifier.height(
                60.dp,
            ),
        shape =
            RoundedCornerShape(
                18.dp,
            ),
        color = containerColor,
        contentColor =
            contentColor,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
    ) {
        Box(
            modifier =
                Modifier.fillMaxSize(),
            contentAlignment =
                Alignment.Center,
        ) {
            Icon(
                imageVector =
                    if (isPlaying) {
                        Icons.Rounded.Pause
                    } else {
                        Icons.Rounded
                            .PlayArrow
                    },
                contentDescription =
                    if (isPlaying) {
                        "Pause"
                    } else {
                        "Play"
                    },
                modifier =
                    Modifier.size(
                        36.dp,
                    ),
            )
        }
    }
}
