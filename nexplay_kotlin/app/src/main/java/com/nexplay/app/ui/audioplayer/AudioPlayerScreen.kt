package com.nexplay.app.ui.audioplayer

import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nexplay.app.data.playlist.PlaylistRepository
import com.nexplay.app.domain.model.AudioItem
import com.nexplay.app.domain.model.VideoItem
import com.nexplay.app.domain.queue.QueueState
import com.nexplay.app.domain.queue.RepeatMode
import com.nexplay.app.playback.PlaybackState
import com.nexplay.app.playback.PlaybackStatus
import com.nexplay.app.ui.components.MediaDetailsDialog
import com.nexplay.app.ui.components.MediaVisualBox
import com.nexplay.app.ui.components.NexPlayEmptyState
import com.nexplay.app.ui.components.NexPlayHeaderActionButton
import com.nexplay.app.ui.playlist.AddToPlaylistSheet
import com.nexplay.app.ui.components.shareMedia
import kotlin.math.abs

@Composable
internal fun AudioPlayerScreen(
    queueState: QueueState,
    playbackState: PlaybackState,
    playlistRepository:
        PlaylistRepository,
    onBack: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSeek: (Long) -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onToggleAbRepeat: () -> Unit,
    onOpenQueue: () -> Unit,
    onSwitchToVideo: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val item =
        queueState.currentItem

    if (item == null) {
        Box(
            modifier =
                modifier.fillMaxSize(),
            contentAlignment =
                Alignment.Center,
        ) {
            NexPlayEmptyState(
                icon = Icons.Filled.MusicNote,
                title = "No audio selected",
                subtitle =
                    "Choose an audio file from a folder.",
            )
        }

        return
    }

    val context =
        LocalContext.current

    var isMoreMenuOpen by
        remember {
            mutableStateOf(false)
        }

    var isAddToPlaylistOpen by
        remember {
            mutableStateOf(false)
        }

    var isDetailsDialogOpen by
        remember {
            mutableStateOf(false)
        }

    var dragPositionMs by
    remember(item.uri) {
        mutableStateOf<Float?>(null)
    }

    val durationMs =
        (
                playbackState.durationMs
                    ?: item.durationMs
                    ?: 0L
                )
            .coerceAtLeast(0L)

    val runtimePositionMs =
        playbackState.positionMs
            .coerceIn(
                0L,
                durationMs
                    .takeIf { it > 0L }
                    ?: playbackState
                        .positionMs
                        .coerceAtLeast(0L),
            )

    val displayedPositionMs =
        dragPositionMs
            ?.toLong()
            ?: runtimePositionMs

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

    val density =
        LocalDensity.current

    val minimizeThresholdPx =
        with(density) {
            72.dp.toPx()
        }

    Column(
        modifier =
            modifier
                .fillMaxSize()
                .pointerInput(
                    onBack,
                    onOpenQueue,
                    minimizeThresholdPx,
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
                        },
                        onDragEnd = {
                            when {
                                dragDistanceY >=
                                    minimizeThresholdPx &&
                                    abs(dragDistanceY) >
                                    abs(dragDistanceX) -> {
                                    onBack()
                                }

                                dragDistanceX <=
                                    -minimizeThresholdPx &&
                                    abs(dragDistanceX) >
                                    abs(dragDistanceY) -> {
                                    onOpenQueue()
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
                        },
                    )
                },
    ) {
        AudioPlayerHeader(
            isMoreMenuOpen =
                isMoreMenuOpen,
            onBack = onBack,
            onSwitchToVideo =
                onSwitchToVideo,
            onToggleMore = {
                isMoreMenuOpen =
                    !isMoreMenuOpen
            },
            onDismissMore = {
                isMoreMenuOpen = false
            },
            onShare = {
                isMoreMenuOpen = false
                shareMedia(
                    context = context,
                    item = item,
                )
            },
            onOpenDetails = {
                isMoreMenuOpen = false
                isDetailsDialogOpen =
                    true
            },
        )

        AudioPlayerIdentity()

        Column(
            modifier =
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(
                        start = 24.dp,
                        end = 24.dp,
                        bottom = 12.dp,
                    ),
        ) {
            BoxWithConstraints(
                modifier =
                    Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                contentAlignment =
                    Alignment.Center,
            ) {
                val artworkSize =
                    minOf(
                        maxWidth * 0.80f,
                        maxHeight - 24.dp,
                        316.dp,
                    )
                        .coerceAtLeast(
                            190.dp,
                        )

                MediaVisualBox(
                    item = item,
                    size =
                        artworkSize,
                    cornerRadius =
                        28.dp,
                    fallback = {
                        AudioArtworkFallback(
                            modifier =
                                Modifier.fillMaxSize(),
                        )
                    },
                    highQualityAudioArtwork =
                        item is AudioItem,
                )
            }

            Spacer(
                modifier =
                    Modifier.height(
                        16.dp,
                    ),
            )

            Text(
                text =
                    playerDisplayTitle(
                        item,
                    ),
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .basicMarquee(
                            iterations =
                                Int.MAX_VALUE,
                        ),
                maxLines = 1,
                overflow =
                    TextOverflow.Clip,
                style =
                    MaterialTheme
                        .typography
                        .headlineLarge,
                color =
                    MaterialTheme
                        .colorScheme
                        .onBackground,
            )

            Spacer(
                modifier =
                    Modifier.height(
                        6.dp,
                    ),
            )

            Text(
                text =
                    when (item) {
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
                        .bodyLarge,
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
                    when (item) {
                        is AudioItem ->
                            item.album
                                .cleanOrNull()
                                ?: "Unknown Album"

                        is VideoItem ->
                            item.displayName
                                .cleanOrNull()
                                ?: "Video"
                    },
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

            playbackState.error
                ?.message
                ?.takeIf {
                    playbackState.status ==
                            PlaybackStatus.ERROR
                }
                ?.let { message ->
                    Spacer(
                        modifier =
                            Modifier.height(
                                8.dp,
                            ),
                    )

                    Text(
                        text = message,
                        maxLines = 2,
                        overflow =
                            TextOverflow
                                .Ellipsis,
                        style =
                            MaterialTheme
                                .typography
                                .bodySmall,
                        color =
                            MaterialTheme
                                .colorScheme
                                .error,
                    )
                }
        }

        AudioProgressControls(
            positionMs =
                displayedPositionMs,
            durationMs = durationMs,
            isPlaying =
                playbackState.isPlaying,
            isBusy = isBusy,
            onSeek = onSeek,
            onDragPositionChanged = {
                    value ->
                dragPositionMs = value
            },
            onDragFinished = {
                dragPositionMs = null
            },
        )

        AudioTransportControls(
            isPlaying =
                playbackState.isPlaying,
            isBusy = isBusy,
            canPrevious = canPrevious,
            canNext = canNext,
            shuffleEnabled =
                queueState.shuffleEnabled,
            repeatMode =
                queueState.repeatMode,
            abRepeatStartMs =
                playbackState.abRepeatStartMs,
            abRepeatEndMs =
                playbackState.abRepeatEndMs,
            positionMs =
                playbackState.positionMs,
            durationMs = durationMs,
            onTogglePlayPause =
                onTogglePlayPause,
            onSeek = onSeek,
            onPrevious = onPrevious,
            onNext = onNext,
            onToggleShuffle =
                onToggleShuffle,
            onCycleRepeat =
                onCycleRepeat,
            onToggleAbRepeat =
                onToggleAbRepeat,
            onAddToPlaylist = {
                isAddToPlaylistOpen =
                    true
            },
        )

        AudioPlayerFooter()
    }

    if (isAddToPlaylistOpen) {
        AddToPlaylistSheet(
            playlistRepository =
                playlistRepository,
            mediaItems =
                listOf(
                    item,
                ),
            onDismiss = {
                isAddToPlaylistOpen =
                    false
            },
        )
    }

    if (isDetailsDialogOpen) {
        MediaDetailsDialog(
            item = item,
            onDismiss = {
                isDetailsDialogOpen =
                    false
            },
        )
    }
}

@Composable
internal fun AudioPlayerHeader(
    isMoreMenuOpen: Boolean,
    onBack: () -> Unit,
    onSwitchToVideo: (() -> Unit)?,
    onToggleMore: () -> Unit,
    onDismissMore: () -> Unit,
    onShare: () -> Unit,
    onOpenDetails: () -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(
                    start = 12.dp,
                    top = 8.dp,
                    end = 12.dp,
                    bottom = 4.dp,
                ),
        verticalAlignment =
            Alignment.CenterVertically,
    ) {
        NexPlayHeaderActionButton(
            icon =
                Icons.Filled
                    .KeyboardArrowDown,
            contentDescription =
                "Collapse player",
            onClick = onBack,
        )

        Spacer(
            modifier =
                Modifier.weight(1f),
        )

        if (onSwitchToVideo != null) {
            NexPlayHeaderActionButton(
                icon =
                    Icons.Filled.Videocam,
                contentDescription =
                    "Switch to video",
                onClick =
                    onSwitchToVideo,
            )
        }

        Box {
            NexPlayHeaderActionButton(
                icon =
                    Icons.Filled.MoreVert,
                contentDescription =
                    "More",
                onClick = onToggleMore,
            )

            DropdownMenu(
                shape = RoundedCornerShape(16.dp),
                border =
                    BorderStroke(
                        width = 2.dp,
                        color =
                            MaterialTheme.colorScheme
                                .outlineVariant
                                .copy(alpha = 0.70f),
                    ),
                expanded =
                    isMoreMenuOpen,
                onDismissRequest =
                    onDismissMore,
                offset =
                    DpOffset(
                        x = (-148).dp,
                        y = (-8).dp,
                    ),
            ) {
                DropdownMenuItem(
                    text = {
                        Text(
                            text =
                                "Rhythm Analyzer",
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector =
                                Icons.Filled.GraphicEq,
                            contentDescription =
                                null,
                        )
                    },
                    enabled = false,
                    onClick = {},
                )

                DropdownMenuItem(
                    text = {
                        Text(
                            text = "Share",
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector =
                                Icons.Filled.Share,
                            contentDescription =
                                null,
                        )
                    },
                    onClick = onShare,
                )

                DropdownMenuItem(
                    text = {
                        Text(
                            text = "Details",
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector =
                                Icons.Filled.Info,
                            contentDescription =
                                null,
                        )
                    },
                    onClick =
                        onOpenDetails,
                )
            }
        }
    }
}

@Composable
internal fun AudioPlayerIdentity() {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(
                    start = 24.dp,
                    top = 6.dp,
                    end = 24.dp,
                    bottom = 2.dp,
                ),
        verticalAlignment =
            Alignment.CenterVertically,
    ) {
        Column {
            Text(
                text = "N E X P L A Y",
                style =
                    MaterialTheme
                        .typography
                        .labelSmall
                        .copy(
                            letterSpacing =
                                3.sp,
                        ),
                color =
                    MaterialTheme
                        .colorScheme
                        .onSurfaceVariant,
            )

            Spacer(
                modifier =
                    Modifier.height(
                        4.dp,
                    ),
            )

            Text(
                text = "Play the moment",
                style =
                    MaterialTheme
                        .typography
                        .labelSmall
                        .copy(
                            letterSpacing =
                                2.sp,
                        ),
                color =
                    MaterialTheme
                        .colorScheme
                        .onSurfaceVariant,
            )
        }

        Spacer(
            modifier =
                Modifier.weight(
                    1f,
                ),
        )

        Row(
            verticalAlignment =
                Alignment.CenterVertically,
        ) {
            Column(
                horizontalAlignment =
                    Alignment.End,
            ) {
                Text(
                    text = "Music",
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
                    text = "Lives",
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
                    text = "Local",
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

            Spacer(
                modifier =
                    Modifier.width(
                        10.dp,
                    ),
            )

            Surface(
                modifier =
                    Modifier
                        .width(
                            1.dp,
                        )
                        .height(
                            46.dp,
                        ),
                color =
                    MaterialTheme
                        .colorScheme
                        .outline,
                tonalElevation = 0.dp,
                shadowElevation = 0.dp,
            ) {}
        }
    }
}
