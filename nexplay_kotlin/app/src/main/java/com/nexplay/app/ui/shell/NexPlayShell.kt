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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
    themeMode: NexPlayThemeMode,
    onThemeModeSelected:
        (NexPlayThemeMode) -> Unit,
    onSelectRootTab: (NexPlayRootTab) -> Unit,
    onOpenFolder: (FolderInfo) -> Unit,
    onCloseFolder: () -> Unit,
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

    val rootProgress by animateFloatAsState(
        targetValue =
            when (rootTab) {
                NexPlayRootTab.HOME -> 0f
                NexPlayRootTab.FOLDERS -> 1f
                NexPlayRootTab.PLAYHUB -> 2f
            },
        animationSpec =
            tween(
                NexPlayRootTabMotionDurationMillis,
            ),
        label = "root-tab-progress",
    )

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
                        (
                            nestedLayer == null &&
                                rootTab ==
                                NexPlayRootTab.FOLDERS
                        )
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

    Box(
        modifier = modifier,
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

        NexPlayBottomBarLayer(

            visible = isBottomBarVisible,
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
        )

        AnimatedVisibility(
            visible =
                isAudioMiniPlayerVisible,
            modifier =
                Modifier
                    .align(
                        Alignment.BottomCenter,
                    )
                    .padding(
                        start =
                            NexPlaySpacing
                                .screenPaddingX,
                        end =
                            NexPlaySpacing
                                .screenPaddingX,
                        bottom =
                            audioMiniPlayerBottomPadding,
                    ),
            enter =
                slideInVertically(
                    animationSpec =
                        tween(
                            NexPlayBottomBarMotionDurationMillis,
                        ),
                    initialOffsetY = {
                        it / 2
                    },
                ) +
                        fadeIn(
                            animationSpec =
                                tween(
                                    NexPlayBottomBarMotionDurationMillis,
                                ),
                        ),
            exit =
                slideOutVertically(
                    animationSpec =
                        tween(
                            NexPlayBottomBarMotionDurationMillis,
                        ),
                    targetOffsetY = {
                        it / 2
                    },
                ) +
                        fadeOut(
                            animationSpec =
                                tween(
                                    NexPlayBottomBarMotionDurationMillis,
                                ),
                        ),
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
            )
        }
    }
}
