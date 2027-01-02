package com.nexplay.app.ui.videoplayer

import android.content.pm.ActivityInfo
import android.graphics.Color as AndroidColor
import android.view.LayoutInflater
import androidx.activity.compose.BackHandler
import androidx.annotation.OptIn
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FastRewind
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.PlayerView
import com.nexplay.app.R
import com.nexplay.app.domain.model.VideoItem
import com.nexplay.app.domain.queue.QueueState
import com.nexplay.app.domain.queue.RepeatMode
import com.nexplay.app.playback.PlaybackState
import com.nexplay.app.playback.PlaybackStatus
import com.nexplay.app.data.preferences.ChildLockPatternPreferenceStore
import com.nexplay.app.ui.components.MediaDetailsDialog
import com.nexplay.app.ui.components.MediaVisualBox
import com.nexplay.app.ui.childlock.SetChildLockPatternDialog
import com.nexplay.app.ui.childlock.VerifyChildLockPatternDialog
import com.nexplay.app.ui.components.shareMedia
import kotlinx.coroutines.delay
import kotlinx.coroutines.withTimeoutOrNull

@Composable
@OptIn(UnstableApi::class)
internal fun VideoPlayerScreen(
    queueState: QueueState,
    playbackState: PlaybackState,
    player: Player,
    onBack: () -> Unit,
    onSwitchToAudioOnly: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSeek: (Long) -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current

    val activity =
        remember(context) {
            context.findVideoPlayerActivity()
        }

    val childLockPatternStore =
        remember(
            context.applicationContext,
        ) {
            ChildLockPatternPreferenceStore(
                context.applicationContext,
            )
        }

    val hapticFeedback =
        LocalHapticFeedback.current

    val currentVideo =
        queueState.currentItem as? VideoItem
            ?: playbackState.currentMedia
                    as? VideoItem

    var isFirstFrameRendered by
    remember(currentVideo?.id) {
        mutableStateOf(false)
    }

    var isPlaybackReady by
    remember(currentVideo?.id) {
        mutableStateOf(false)
    }

    DisposableEffect(
        player,
        currentVideo?.id,
    ) {
        val listener =
            object : Player.Listener {
                override fun onRenderedFirstFrame() {
                    isFirstFrameRendered = true
                }

                override fun onPlaybackStateChanged(
                    playbackState: Int,
                ) {
                    if (
                        playbackState ==
                        Player.STATE_READY
                    ) {
                        isPlaybackReady = true
                    }
                }

                override fun onMediaItemTransition(
                    mediaItem:
                        androidx.media3.common.MediaItem?,
                    reason: Int,
                ) {
                    isFirstFrameRendered = false
                    isPlaybackReady = false
                }
            }
        player.addListener(listener)
        onDispose {
            player.removeListener(listener)
        }
    }

    var isFullscreen by
    rememberSaveable {
        mutableStateOf(false)
    }

    var pendingSeekPositionMs by
    remember(currentVideo?.id) {
        mutableStateOf<Long?>(null)
    }

    var areControlsVisible by
        rememberSaveable {
            mutableStateOf(true)
        }

    var isControlsLocked by
        rememberSaveable {
            mutableStateOf(false)
        }

    var isMoreMenuOpen by
        remember {
            mutableStateOf(false)
        }

    var isSetChildLockPatternDialogOpen by
        rememberSaveable {
            mutableStateOf(false)
        }

    var isVerifyChildLockPatternDialogOpen by
        rememberSaveable {
            mutableStateOf(false)
        }

    var isDetailsDialogOpen by
        rememberSaveable {
            mutableStateOf(false)
        }

    var controlsAutoHideRequest by
        remember {
            mutableStateOf(0)
        }

    fun activateChildLock() {
        activity?.startLockTask()

        isControlsLocked = true
        areControlsVisible = false
    }

    fun exitChildLock() {
        activity?.stopLockTaskIfActive()

        isControlsLocked = false
        areControlsVisible = true
        controlsAutoHideRequest += 1
    }

    fun openChildLockPatternVerification() {
        isVerifyChildLockPatternDialogOpen =
            true
    }

    fun showControls() {
        if (isControlsLocked) {
            return
        }

        areControlsVisible = true
        controlsAutoHideRequest += 1
    }

    fun toggleControls() {
        if (isControlsLocked) {
            return
        }

        if (areControlsVisible) {
            areControlsVisible = false
        } else {
            showControls()
        }
    }

    LaunchedEffect(
        playbackState.isPlaying,
        currentVideo?.id,
        isFullscreen,
        isControlsLocked,
    ) {
        if (isControlsLocked) {
            areControlsVisible = false
            return@LaunchedEffect
        }

        if (playbackState.isPlaying) {
            showControls()
        } else {
            areControlsVisible = true
        }
    }

    LaunchedEffect(
        playbackState.isPlaying,
        areControlsVisible,
        controlsAutoHideRequest,
        isMoreMenuOpen,
        isControlsLocked,
    ) {
        if (
            isControlsLocked ||
            isMoreMenuOpen ||
            !playbackState.isPlaying ||
            !areControlsVisible
        ) {
            return@LaunchedEffect
        }

        delay(
            VideoControlsAutoHideMillis,
        )

        if (
            playbackState.isPlaying &&
            !isMoreMenuOpen &&
            !isControlsLocked
        ) {
            areControlsVisible = false
        }
    }

    BackHandler(
        enabled =
            isFullscreen ||
                isControlsLocked,
    ) {
        if (!isControlsLocked) {
            isFullscreen = false
        }
    }

    VideoPlayerSystemBarsEffect(
        activity = activity,
        isFullscreen = isFullscreen,
        areControlsVisible = areControlsVisible,
        isControlsLocked = isControlsLocked,
    )

    val playerView =
        remember(context) {
            (
                LayoutInflater.from(context).inflate(
                    R.layout.nexplay_player_view,
                    null,
                ) as PlayerView
                ).apply {
                useController = false
                setBackgroundColor(
                    AndroidColor.TRANSPARENT,
                )
                setShutterBackgroundColor(
                    AndroidColor.TRANSPARENT,
                )
                setKeepContentOnPlayerReset(true)
                keepScreenOn = true
            }
        }

    DisposableEffect(
        playerView,
        player,
    ) {
        playerView.player = player

        onDispose {
            playerView.player = null
        }
    }

    val durationMs =
        (
                playbackState.durationMs
                    ?: currentVideo?.durationMs
                    ?: 0L
                )
            .coerceAtLeast(0L)

    val runtimePositionMs =
        playbackState
            .positionMs
            .coerceAtLeast(0L)

    val safeRuntimePositionMs =
        if (durationMs > 0L) {
            runtimePositionMs.coerceAtMost(
                durationMs,
            )
        } else {
            runtimePositionMs
        }

    val displayedPositionMs =
        pendingSeekPositionMs
            ?: safeRuntimePositionMs

    val latestPlaybackPositionMs by
        rememberUpdatedState(
            playbackState.positionMs,
        )

    val latestOnSeek by
        rememberUpdatedState(
            onSeek,
        )

    val latestOnTogglePlayPause by
        rememberUpdatedState(
            onTogglePlayPause,
        )

    val canPrevious =
        queueState.hasPrevious ||
                (
                        queueState.repeatMode ==
                                RepeatMode.ALL &&
                                queueState
                                    .items
                                    .isNotEmpty()
                        )

    val canNext =
        queueState.hasNext ||
                (
                        queueState.repeatMode ==
                                RepeatMode.ALL &&
                                queueState
                                    .items
                                    .isNotEmpty()
                        )

    Box(
        modifier =
            modifier
                .fillMaxSize()
                .background(
                    Color.Black,
                ),
    ) {
        if (
            !(isFirstFrameRendered && isPlaybackReady) &&
            currentVideo != null
        ) {
            BoxWithConstraints(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                MediaVisualBox(
                    item = currentVideo,
                    size = maxWidth,
                    cornerRadius = 0.dp,
                    fallback = {},
                )
            }
        }

        AndroidView(
            factory = {
                playerView
            },
            modifier =
                Modifier.fillMaxSize(),
        )

        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .pointerInput(
                        currentVideo?.id,
                        durationMs,
                        isControlsLocked,
                    ) {
                        detectTapGestures(
                            onTap = {
                                if (!isControlsLocked) {
                                    toggleControls()
                                }
                            },
                            onDoubleTap = {
                                    offset ->
                                if (isControlsLocked) {
                                    return@detectTapGestures
                                }

                                val width =
                                    size.width
                                        .toFloat()

                                if (width <= 0f) {
                                    return@detectTapGestures
                                }

                                val currentPositionMs =
                                    latestPlaybackPositionMs
                                        .coerceAtLeast(
                                            0L,
                                        )

                                when {
                                    offset.x <
                                            width / 3f -> {
                                        latestOnSeek(
                                            (
                                                currentPositionMs -
                                                    10_000L
                                            )
                                                .coerceAtLeast(
                                                    0L,
                                                ),
                                        )
                                    }

                                    offset.x >
                                            width *
                                                2f /
                                                3f -> {
                                        val target =
                                            currentPositionMs +
                                                10_000L

                                        latestOnSeek(
                                            if (
                                                durationMs >
                                                0L
                                            ) {
                                                target
                                                    .coerceAtMost(
                                                        durationMs,
                                                    )
                                            } else {
                                                target
                                            },
                                        )
                                    }

                                    else -> {
                                        latestOnTogglePlayPause()
                                    }
                                }
                            },
                        )
                    },
        )

        VideoPlayerChildLockOverlay(
            isControlsLocked = isControlsLocked,
            onHoldUnlock = ::openChildLockPatternVerification,
        )

        VideoPlayerTopBar(
            areControlsVisible = areControlsVisible,
            isFullscreen = isFullscreen,
            currentVideo = currentVideo,
            isMoreMenuOpen = isMoreMenuOpen,
            onBackOrExitFullscreen = {
                if (isFullscreen) {
                    isFullscreen = false
                } else {
                    onBack()
                }
            },
            onSwitchToAudioOnly = onSwitchToAudioOnly,
            onToggleFullscreen = {
                isFullscreen = !isFullscreen
            },
            onMoreMenuOpenChange = { open ->
                isMoreMenuOpen = open
            },
            onShare = {
                isMoreMenuOpen = false

                currentVideo?.let { video ->
                    shareMedia(
                        context = context,
                        item = video,
                    )
                }
            },
            onDetails = {
                isMoreMenuOpen = false
                isDetailsDialogOpen = true
            },
            onChildLock = {
                isMoreMenuOpen = false

                if (
                    childLockPatternStore
                        .hasPattern()
                ) {
                    activateChildLock()
                } else {
                    isSetChildLockPatternDialogOpen =
                        true
                }
            },
        )

        if (
            playbackState.status ==
            PlaybackStatus.PREPARING ||
            playbackState.status ==
            PlaybackStatus.BUFFERING
        ) {
            CircularProgressIndicator(
                modifier =
                    Modifier
                        .align(
                            Alignment.Center,
                        )
                        .size(42.dp),
                color = Color.White,
            )
        }

        // Transport controls are rendered below the progress bar.

        if (
            playbackState.status ==
            PlaybackStatus.ERROR
        ) {
            Column(
                modifier =
                    Modifier
                        .align(
                            Alignment.Center,
                        )
                        .background(
                            Color.Black.copy(
                                alpha = 0.72f,
                            ),
                        )
                        .padding(20.dp),
                horizontalAlignment =
                    Alignment.CenterHorizontally,
                verticalArrangement =
                    Arrangement.spacedBy(
                        6.dp,
                    ),
            ) {
                Text(
                    text =
                        playbackState
                            .error
                            ?.message
                            ?: "Unable to play this video.",
                    style =
                        MaterialTheme
                            .typography
                            .bodyLarge,
                    color = Color.White,
                )

                playbackState
                    .error
                    ?.diagnosticCode
                    ?.let { code ->
                        Text(
                            text = code,
                            style =
                                MaterialTheme
                                    .typography
                                    .bodySmall,
                            color =
                                Color.White.copy(
                                    alpha = 0.7f,
                                ),
                        )
                    }
            }
        }

        VideoPlayerBottomControls(
            areControlsVisible = areControlsVisible,
            displayedPositionMs = displayedPositionMs,
            durationMs = durationMs,
            safeRuntimePositionMs =
                safeRuntimePositionMs,
            isError =
                playbackState.status ==
                    PlaybackStatus.ERROR,
            isPlaying = playbackState.isPlaying,
            hasCurrentVideo = currentVideo != null,
            canPrevious = canPrevious,
            canNext = canNext,
            onPendingSeekChange = { position ->
                pendingSeekPositionMs = position
            },
            onSeekFinished = {
                pendingSeekPositionMs
                    ?.let { position ->
                        onSeek(position)
                    }

                pendingSeekPositionMs = null
            },
            onSeek = onSeek,
            onPrevious = onPrevious,
            onNext = onNext,
            onTogglePlayPause = onTogglePlayPause,
        )
    }

    if (isSetChildLockPatternDialogOpen) {
        SetChildLockPatternDialog(
            onDismiss = {
                isSetChildLockPatternDialogOpen =
                    false
            },
            onPatternSaved = {
                    pattern ->
                childLockPatternStore.save(
                    pattern,
                )

                isSetChildLockPatternDialogOpen =
                    false

                activateChildLock()
            },
        )
    }


    if (isVerifyChildLockPatternDialogOpen) {
        VerifyChildLockPatternDialog(
            patternStore =
                childLockPatternStore,
            onDismiss = {
                isVerifyChildLockPatternDialogOpen =
                    false
            },
            onVerified = {
                isVerifyChildLockPatternDialogOpen =
                    false

                exitChildLock()
            },
        )
    }

    if (
        isDetailsDialogOpen &&
        currentVideo != null
    ) {
        MediaDetailsDialog(
            item = currentVideo,
            onDismiss = {
                isDetailsDialogOpen =
                    false
            },
        )
    }
}
