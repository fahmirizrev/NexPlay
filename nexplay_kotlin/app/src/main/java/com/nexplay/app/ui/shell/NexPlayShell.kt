package com.nexplay.app.ui.shell

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import kotlinx.coroutines.launch
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.media3.common.Player
import com.nexplay.app.data.media.MediaLibraryRepository
import com.nexplay.app.data.playlist.PlaylistRepository
import com.nexplay.app.data.preferences.NexPlayPreferencesRepository
import com.nexplay.app.domain.model.AudioItem
import com.nexplay.app.domain.model.FolderInfo
import com.nexplay.app.domain.model.MediaItem
import com.nexplay.app.domain.model.VideoItem
import com.nexplay.app.domain.queue.QueueState
import com.nexplay.app.playback.PlaybackState
import com.nexplay.app.ui.components.NexPlaySpacing
import com.nexplay.app.ui.audioplayer.AudioMiniPlayer
import com.nexplay.app.ui.folders.FolderDetailSelectionActionBarHeight
import com.nexplay.app.ui.theme.NexPlayThemeMode

@Composable
internal fun NexPlayShell(
    rootTab: NexPlayRootTab,
    nestedLayer: NexPlayNestedLayer?,
    overlayLayer: NexPlayOverlayLayer?,
    verticalLayer: NexPlayVerticalLayer?,
    audioPlayerEnterFromRight: Boolean,
    selectedFolder: FolderInfo?,
    selectedPlaylistId: String?,
    mediaLibraryRepository: MediaLibraryRepository,
    playlistRepository:
        PlaylistRepository,
    preferencesRepository:
        NexPlayPreferencesRepository,
    queueState: QueueState,
    playbackState: PlaybackState,
    recentPlayed: List<MediaItem>,
    videoPlayer: Player,
    onStartPreview: (VideoItem) -> Unit = {},
    onStopPreview: () -> Unit = {},
    themeMode: NexPlayThemeMode,
    onThemeModeSelected:
        (NexPlayThemeMode) -> Unit,
    onSelectRootTab: (NexPlayRootTab) -> Unit,
    onOpenFolder: (FolderInfo) -> Unit,
    onCloseFolder: () -> Unit,
    onOpenVideos: () -> Unit = {},
    onOpenAudio: () -> Unit = {},
    onCloseLibrary: () -> Unit = {},
    onOpenSearch: () -> Unit,
    onCloseSearch: () -> Unit,
    onPlaySearchResult: (MediaItem) -> Unit,
    onOpenQueue: () -> Unit,
    onOpenQueueFromPlayer: () -> Unit,
    onCloseQueue: () -> Unit,
    onOpenCurrentPlayer: () -> Unit,
    onOpenPlaylist:
        (String) -> Unit,
    onClosePlaylist: () -> Unit,
    onPlayPlaylist: (
        String,
        String,
        List<MediaItem>,
        Int,
    ) -> Unit,
    onQueueItemSelected: (
        Int,
        MediaItem,
    ) -> Unit,
    onOpenAudioPlayer: () -> Unit,
    onPlayAudio: (
        AudioItem,
        List<MediaItem>,
    ) -> Unit,
    onPlayVideo: (
        VideoItem,
        List<MediaItem>,
    ) -> Unit,
    onSwitchVideoToAudioOnly: () -> Unit,
    onSwitchAudioOnlyToVideo: () -> Unit,
    onTogglePlayerPlayPause: () -> Unit,
    onPlayerSeek: (Long) -> Unit,
    onPlayerPrevious: () -> Unit,
    onPlayerNext: () -> Unit,
    onTogglePlayerShuffle: () -> Unit,
    onCyclePlayerRepeat: () -> Unit,
    onTogglePlayerAbRepeat: () -> Unit,
    onStopAudio: () -> Unit,
    onCloseVerticalLayer: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var isFolderSelectionMode by
        remember {
            mutableStateOf(false)
        }

    var dockDragX by remember {
        mutableStateOf<Float?>(null)
    }

    val rootTarget =
        when (rootTab) {
            NexPlayRootTab.HOME -> 0f
            NexPlayRootTab.FOLDERS -> 1f
            NexPlayRootTab.PLAYHUB -> 2f
        }

    val rootProgressAnimated by animateFloatAsState(
        targetValue = rootTarget,
        animationSpec =
            tween(
                NexPlayRootTabMotionDurationMillis,
            ),
        label = "root-tab-progress",
    )

    var releaseProgress by remember {
        mutableStateOf<Float?>(null)
    }

    val scope =
        androidx.compose.runtime
            .rememberCoroutineScope()

    val rootProgress =
        dockDragX
            ?: releaseProgress
            ?: rootProgressAnimated

    val detailProgress by animateFloatAsState(
        targetValue =
            if (
                nestedLayer ==
                    NexPlayNestedLayer
                        .FOLDER_DETAIL ||
                nestedLayer ==
                    NexPlayNestedLayer
                        .PLAYLIST_DETAIL ||
                nestedLayer ==
                    NexPlayNestedLayer
                        .QUEUE
            ) {
                1f
            } else {
                0f
            },
        animationSpec =
            tween(
                NexPlayFolderDetailMotionDurationMillis,
            ),
        label = "folder-detail-progress",
    )

    val isBottomBarVisible =
        nestedLayer == null &&
                overlayLayer == null &&
                verticalLayer == null

    val isAudioMiniPlayerVisible =
        playbackState.currentMedia != null &&
                (
                    queueState.currentItem is AudioItem ||
                        queueState.currentItem is VideoItem
                ) &&
                overlayLayer == null &&
                verticalLayer !=
                NexPlayVerticalLayer.AUDIO_PLAYER &&
                verticalLayer !=
                NexPlayVerticalLayer.VIDEO_PLAYER &&
                (
                    nestedLayer ==
                        NexPlayNestedLayer.FOLDER_DETAIL ||
                        nestedLayer ==
                        NexPlayNestedLayer.PLAYLIST_DETAIL ||
                        nestedLayer ==
                        NexPlayNestedLayer.QUEUE ||
                        nestedLayer ==
                        NexPlayNestedLayer.VIDEO_LIBRARY ||
                        nestedLayer ==
                        NexPlayNestedLayer.AUDIO_LIBRARY ||
                        nestedLayer == null
                )

    val audioMiniPlayerBottomPadding =
        (
            if (isBottomBarVisible) {
                NexPlayBottomBarHeight +
                    8.dp
            } else {
                12.dp
            }
        ) +
            if (isFolderSelectionMode) {
                FolderDetailSelectionActionBarHeight
            } else {
                0.dp
            }

    val isDockVisibleByScroll =
        remember {
            mutableStateOf(true)
        }
    val dockScrollAccumulator =
        remember {
            mutableFloatStateOf(0f)
        }
    val dockScrollThresholdPx =
        with(LocalDensity.current) {
            48.dp.toPx()
        }
    val dockNestedScrollConnection =
        remember(dockScrollThresholdPx) {
            object : NestedScrollConnection {
                override fun onPostScroll(
                    consumed: Offset,
                    available: Offset,
                    source: NestedScrollSource,
                ): Offset {
                    if (consumed.y != 0f) {
                        dockScrollAccumulator.floatValue +=
                            consumed.y
                        when {
                            dockScrollAccumulator.floatValue <=
                                -dockScrollThresholdPx -> {
                                isDockVisibleByScroll.value =
                                    false
                                dockScrollAccumulator.floatValue =
                                    0f
                            }
                            dockScrollAccumulator.floatValue >=
                                dockScrollThresholdPx -> {
                                isDockVisibleByScroll.value =
                                    true
                                dockScrollAccumulator.floatValue =
                                    0f
                            }
                        }
                    }
                    return Offset.Zero
                }
            }
        }

    LaunchedEffect(
        rootTab,
        nestedLayer,
        overlayLayer,
        verticalLayer,
    ) {
        isDockVisibleByScroll.value = true
        dockScrollAccumulator.floatValue = 0f
    }

    Box(
        modifier =
            modifier.nestedScroll(
                dockNestedScrollConnection,
            ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    translationX =
                        -size.width *
                                0.07f *
                                detailProgress
                    alpha =
                        1f -
                                (0.12f * detailProgress)
                },
        ) {
            NexPlayRootLayer(
                rootProgress = rootProgress,
                mediaLibraryRepository =
                    mediaLibraryRepository,
                playlistRepository =
                    playlistRepository,
                preferencesRepository =
                    preferencesRepository,
                queueState = queueState,
                playbackState = playbackState,
                themeMode = themeMode,
                onThemeModeSelected =
                    onThemeModeSelected,
                onOpenFolder = onOpenFolder,
                onOpenVideos = onOpenVideos,
                onOpenAudio = onOpenAudio,
                onOpenSearch = onOpenSearch,
                onOpenQueue = onOpenQueue,
                onOpenCurrentPlayer =
                    onOpenCurrentPlayer,
                onOpenPlaylist =
                    onOpenPlaylist,
                onTogglePlayPause =
                    onTogglePlayerPlayPause,
                onPrevious = onPlayerPrevious,
                onNext = onPlayerNext,
                recentPlayed = recentPlayed,
                onPlayAudio = onPlayAudio,
                onPlayVideo = onPlayVideo,
                isHomeBannerPreviewEnabled =
                    nestedLayer == null &&
                            overlayLayer == null &&
                            verticalLayer == null &&
                            queueState.currentItem == null,
                previewPlayer = videoPlayer,
                onStartPreview = onStartPreview,
                onStopPreview = onStopPreview,
            )
        }

        NexPlayFolderDetailLayer(
            visible =
                nestedLayer ==
                    NexPlayNestedLayer
                        .FOLDER_DETAIL,
            repository =
                mediaLibraryRepository,
            playlistRepository =
                playlistRepository,
            preferencesRepository =
                preferencesRepository,
            folder = selectedFolder,
            currentMediaUri =
                queueState.currentItem?.uri,
            onBack = onCloseFolder,
            onSelectionModeChanged = {
                    isSelectionMode ->
                isFolderSelectionMode =
                    isSelectionMode
            },
            onPlayAudio = onPlayAudio,
            onPlayVideo = onPlayVideo,
            modifier =
                Modifier.fillMaxSize(),
        )

        NexPlayPlaylistLayer(
            visible =
                nestedLayer ==
                    NexPlayNestedLayer
                        .PLAYLIST_DETAIL,
            playlistId =
                selectedPlaylistId,
            playlistRepository =
                playlistRepository,
            mediaLibraryRepository =
                mediaLibraryRepository,
            onBack = onClosePlaylist,
            onPlayPlaylist =
                onPlayPlaylist,
            modifier =
                Modifier.fillMaxSize(),
        )

        NexPlayQueueLayer(
            visible =
                nestedLayer ==
                        NexPlayNestedLayer.QUEUE,
            queueState = queueState,
            onBack = onCloseQueue,
            onPlayItem =
                onQueueItemSelected,
            modifier = Modifier.fillMaxSize(),
        )

        NexPlayLibraryLayer(
            visible =
                nestedLayer ==
                        NexPlayNestedLayer.VIDEO_LIBRARY,
            title = "Videos",
            videosOnly = true,
            repository = mediaLibraryRepository,
            onBack = onCloseLibrary,
            onOpenSearch = onOpenSearch,
            onPlayAudio = onPlayAudio,
            onPlayVideo = onPlayVideo,
            modifier = Modifier.fillMaxSize(),
        )

        NexPlayLibraryLayer(
            visible =
                nestedLayer ==
                        NexPlayNestedLayer.AUDIO_LIBRARY,
            title = "Audio",
            videosOnly = false,
            repository = mediaLibraryRepository,
            onBack = onCloseLibrary,
            onOpenSearch = onOpenSearch,
            onPlayAudio = onPlayAudio,
            onPlayVideo = onPlayVideo,
            modifier = Modifier.fillMaxSize(),
        )

        NexPlaySearchLayer(
            visible =
                overlayLayer ==
                        NexPlayOverlayLayer.SEARCH,
            repository = mediaLibraryRepository,
            onBack = onCloseSearch,
            onPlayResult = onPlaySearchResult,
            modifier = Modifier.fillMaxSize(),
        )

        NexPlayAudioPlayerLayer(
            visible =
                verticalLayer ==
                        NexPlayVerticalLayer
                            .AUDIO_PLAYER,
            enterFromRight =
                audioPlayerEnterFromRight,
            queueState = queueState,
            playbackState = playbackState,
            playlistRepository =
                playlistRepository,
            onBack = onCloseVerticalLayer,
            onTogglePlayPause =
                onTogglePlayerPlayPause,
            onSeek = onPlayerSeek,
            onPrevious = onPlayerPrevious,
            onNext = onPlayerNext,
            onToggleShuffle =
                onTogglePlayerShuffle,
            onCycleRepeat =
                onCyclePlayerRepeat,
            onToggleAbRepeat =
                onTogglePlayerAbRepeat,
            onOpenQueue =
                onOpenQueueFromPlayer,
            onSwitchToVideo =
                onSwitchAudioOnlyToVideo,
            modifier = Modifier.fillMaxSize(),
        )

        NexPlayVideoPlayerLayer(
            visible =
                verticalLayer ==
                        NexPlayVerticalLayer
                            .VIDEO_PLAYER,
            queueState = queueState,
            playbackState = playbackState,
            player = videoPlayer,
            onBack = onCloseVerticalLayer,
            onSwitchToAudioOnly =
                onSwitchVideoToAudioOnly,
            onTogglePlayPause =
                onTogglePlayerPlayPause,
            onSeek = onPlayerSeek,
            onPrevious = onPlayerPrevious,
            onNext = onPlayerNext,
            modifier = Modifier.fillMaxSize(),
        )

        NexPlayDock(
            showMiniPlayer =
                isAudioMiniPlayerVisible,
            showTabs = isBottomBarVisible,
            visibleByScroll =
                isDockVisibleByScroll.value,
            currentTab = rootTab,
            onHomeSelected = {
                onSelectRootTab(
                    NexPlayRootTab.HOME,
                )
            },
            onFoldersSelected = {
                onSelectRootTab(
                    NexPlayRootTab.FOLDERS,
                )
            },
            onPlayhubSelected = {
                onSelectRootTab(
                    NexPlayRootTab.PLAYHUB,
                )
            },
            modifier =
                Modifier.align(
                    Alignment.BottomCenter,
                ),
            onDockDrag = { drag ->
                dockDragX = drag
            },
            onDockRelease = { progress ->
                releaseProgress = progress
                scope.launch {
                    val anim =
                        androidx.compose.animation.core
                            .Animatable(progress)
                    anim.animateTo(
                        targetValue =
                            kotlin.math
                                .round(progress),
                        animationSpec =
                            androidx.compose.animation.core
                                .spring(
                                    dampingRatio =
                                        androidx.compose.animation.core
                                            .Spring
                                            .DampingRatioMediumBouncy,
                                    stiffness =
                                        androidx.compose.animation.core
                                            .Spring
                                            .StiffnessMediumLow,
                                ),
                    ) {
                        releaseProgress = value
                    }
                    kotlinx.coroutines.delay(250L)
                    releaseProgress = null
                }
                when (
                    kotlin.math.round(progress)
                        .toInt()
                ) {
                    0 ->
                        onSelectRootTab(
                            NexPlayRootTab.HOME,
                        )
                    1 ->
                        onSelectRootTab(
                            NexPlayRootTab.FOLDERS,
                        )
                    else ->
                        onSelectRootTab(
                            NexPlayRootTab.PLAYHUB,
                        )
                }
            },
        ) {
            AudioMiniPlayer(
                queueState = queueState,
                playbackState =
                    playbackState,
                onExpand =
                    onOpenAudioPlayer,
                onTogglePlayPause =
                    onTogglePlayerPlayPause,
                onStop =
                    onStopAudio,
                bare = true,
            )
        }
    }
}
