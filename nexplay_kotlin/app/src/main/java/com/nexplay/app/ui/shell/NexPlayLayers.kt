package com.nexplay.app.ui.shell

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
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
import com.nexplay.app.ui.search.SearchScreen
import com.nexplay.app.ui.videoplayer.VideoPlayerScreen
import com.nexplay.app.ui.audioplayer.AudioPlayerScreen
import com.nexplay.app.ui.folders.FolderDetailScreen
import com.nexplay.app.ui.folders.FoldersScreen
import com.nexplay.app.ui.home.HomeScreen
import com.nexplay.app.ui.home.LibraryScreen
import com.nexplay.app.ui.playhub.PlayHubQueueScreen
import com.nexplay.app.ui.playhub.PlayHubScreen
import com.nexplay.app.ui.playlist.PlaylistDetailScreen
import com.nexplay.app.ui.theme.NexPlayThemeMode

@Composable
internal fun NexPlayRootLayer(
    rootProgress: Float,
    mediaLibraryRepository: MediaLibraryRepository,
    playlistRepository:
        PlaylistRepository,
    preferencesRepository:
        NexPlayPreferencesRepository,
    queueState: QueueState,
    playbackState: PlaybackState,
    themeMode: NexPlayThemeMode,
    onThemeModeSelected:
        (NexPlayThemeMode) -> Unit,
    onOpenFolder: (FolderInfo) -> Unit,
    onOpenVideos: () -> Unit = {},
    onOpenAudio: () -> Unit = {},
    onOpenSearch: () -> Unit,
    onOpenQueue: () -> Unit,
    onOpenCurrentPlayer: () -> Unit,
    onOpenPlaylist:
        (String) -> Unit,
    onTogglePlayPause: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    recentPlayed: List<MediaItem>,
    onPlayAudio: (
        AudioItem,
        List<MediaItem>,
    ) -> Unit,
    onPlayVideo: (
        VideoItem,
        List<MediaItem>,
    ) -> Unit,
    isHomeBannerPreviewEnabled: Boolean,
    previewPlayer: Player? = null,
    onStartPreview: (VideoItem) -> Unit = {},
    onStopPreview: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .clipToBounds(),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    translationX =
                        -size.width * rootProgress
                },
        ) {
            HomeScreen(
                repository = mediaLibraryRepository,
                recentPlayed = recentPlayed,
                onOpenSearch = onOpenSearch,
                onOpenVideos = onOpenVideos,
                onOpenAudio = onOpenAudio,
                onPlayAudio = onPlayAudio,
                onPlayVideo = onPlayVideo,
                isBannerPreviewEnabled =
                    isHomeBannerPreviewEnabled,
                previewPlayer = previewPlayer,
                onStartPreview = onStartPreview,
                onStopPreview = onStopPreview,
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    translationX =
                        size.width *
                                (1f - rootProgress)
                },
        ) {
            FoldersScreen(
                repository = mediaLibraryRepository,
                preferencesRepository =
                    preferencesRepository,
                onOpenSearch = onOpenSearch,
                onOpenFolder = onOpenFolder,
                themeMode = themeMode,
                onThemeModeSelected =
                    onThemeModeSelected,
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    translationX =
                        size.width *
                                (2f - rootProgress)
                },
        ) {
            PlayHubScreen(
                playlistRepository =
                    playlistRepository,
                onOpenSearch = onOpenSearch,
                onOpenPlaylist =
                    onOpenPlaylist,
            )
        }
    }
}

@Composable
internal fun NexPlayFolderDetailLayer(
    visible: Boolean,
    repository:
        MediaLibraryRepository,
    playlistRepository:
        PlaylistRepository,
    preferencesRepository:
        NexPlayPreferencesRepository,
    folder: FolderInfo?,
    currentMediaUri: String?,
    onBack: () -> Unit,
    onSelectionModeChanged:
        (Boolean) -> Unit,
    onPlayAudio: (
        AudioItem,
        List<MediaItem>,
    ) -> Unit,
    onPlayVideo: (
        VideoItem,
        List<MediaItem>,
    ) -> Unit,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter =
            slideInHorizontally(
                animationSpec =
                    tween(
                        NexPlayFolderDetailMotionDurationMillis,
                    ),
                initialOffsetX = { it / 4 },
            ) +
                    fadeIn(
                        animationSpec =
                            tween(
                                NexPlayFolderDetailMotionDurationMillis,
                            ),
                    ),
        exit =
            slideOutHorizontally(
                animationSpec =
                    tween(
                        NexPlayFolderDetailMotionDurationMillis,
                    ),
                targetOffsetX = { it / 4 },
            ) +
                    fadeOut(
                        animationSpec =
                            tween(
                                NexPlayFolderDetailMotionDurationMillis,
                            ),
                    ),
    ) {
        NexPlayLayerSurface {
            FolderDetailScreen(
                repository = repository,
                playlistRepository =
                    playlistRepository,
                preferencesRepository =
                    preferencesRepository,
                folder = folder,
                currentMediaUri =
                    currentMediaUri,
                onBack = onBack,
                onSelectionModeChanged =
                    onSelectionModeChanged,
                onPlayAudio = onPlayAudio,
                onPlayVideo = onPlayVideo,
            )
        }
    }
}

@Composable
internal fun NexPlayPlaylistLayer(
    visible: Boolean,
    playlistId: String?,
    playlistRepository:
        PlaylistRepository,
    mediaLibraryRepository:
        MediaLibraryRepository,
    onBack: () -> Unit,
    onPlayPlaylist: (
        String,
        String,
        List<MediaItem>,
        Int,
    ) -> Unit,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(
        visible =
            visible &&
                playlistId != null,
        modifier = modifier,
        enter =
            slideInHorizontally(
                animationSpec =
                    tween(
                        NexPlayPlaylistDetailMotionDurationMillis,
                    ),
                initialOffsetX = {
                    it / 4
                },
            ) +
                fadeIn(
                    animationSpec =
                        tween(
                            NexPlayPlaylistDetailMotionDurationMillis,
                        ),
                ),
        exit =
            slideOutHorizontally(
                animationSpec =
                    tween(
                        NexPlayPlaylistDetailMotionDurationMillis,
                    ),
                targetOffsetX = {
                    it / 4
                },
            ) +
                fadeOut(
                    animationSpec =
                        tween(
                            NexPlayPlaylistDetailMotionDurationMillis,
                        ),
                ),
    ) {
        playlistId?.let { resolvedPlaylistId ->
            NexPlayLayerSurface {
                PlaylistDetailScreen(
                    playlistId =
                        resolvedPlaylistId,
                    playlistRepository =
                        playlistRepository,
                    mediaLibraryRepository =
                        mediaLibraryRepository,
                    onBack = onBack,
                    onPlayPlaylist =
                        onPlayPlaylist,
                )
            }
        }
    }
}

@Composable
internal fun NexPlayQueueLayer(
    visible: Boolean,
    queueState: QueueState,
    onBack: () -> Unit,
    onPlayItem: (
        Int,
        MediaItem,
    ) -> Unit,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter =
            slideInHorizontally(
                animationSpec =
                    tween(
                        NexPlayFolderDetailMotionDurationMillis,
                    ),
                initialOffsetX = { it / 4 },
            ) +
                    fadeIn(
                        animationSpec =
                            tween(
                                NexPlayFolderDetailMotionDurationMillis,
                            ),
                    ),
        exit =
            slideOutHorizontally(
                animationSpec =
                    tween(
                        NexPlayFolderDetailMotionDurationMillis,
                    ),
                targetOffsetX = { it / 4 },
            ) +
                    fadeOut(
                        animationSpec =
                            tween(
                                NexPlayFolderDetailMotionDurationMillis,
                            ),
                    ),
    ) {
        NexPlayLayerSurface {
            PlayHubQueueScreen(
                queueState = queueState,
                onBack = onBack,
                onPlayItem = onPlayItem,
            )
        }
    }
}

@Composable
internal fun NexPlaySearchLayer(
    visible: Boolean,
    repository: MediaLibraryRepository,
    onBack: () -> Unit,
    onPlayResult: (MediaItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter =
            slideInVertically(
                animationSpec =
                    tween(
                        NexPlaySearchMotionDurationMillis,
                    ),
                initialOffsetY = { -it / 4 },
            ) +
                    fadeIn(
                        animationSpec =
                            tween(
                                NexPlaySearchMotionDurationMillis,
                            ),
                    ),
        exit =
            slideOutVertically(
                animationSpec =
                    tween(
                        NexPlaySearchMotionDurationMillis,
                    ),
                targetOffsetY = { -it / 4 },
            ) +
                    fadeOut(
                        animationSpec =
                            tween(
                                NexPlaySearchMotionDurationMillis,
                            ),
                    ),
    ) {
        NexPlayLayerSurface {
            SearchScreen(
                repository = repository,
                onBack = onBack,
                onPlayResult = onPlayResult,
            )
        }
    }
}

@Composable
internal fun NexPlayAudioPlayerLayer(
    visible: Boolean,
    enterFromRight: Boolean,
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
    onSwitchToVideo: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter =
            if (enterFromRight) {
                slideInHorizontally(
                    animationSpec =
                        tween(
                            NexPlayFolderDetailMotionDurationMillis,
                        ),
                    initialOffsetX = {
                        it / 4
                    },
                ) +
                    fadeIn(
                        animationSpec =
                            tween(
                                NexPlayFolderDetailMotionDurationMillis,
                            ),
                    )
            } else {
                slideInVertically(
                    animationSpec =
                        tween(
                            NexPlayMotionDurationMillis,
                        ),
                    initialOffsetY = { it },
                )
            },
        exit =
            slideOutVertically(
                animationSpec =
                    tween(
                        NexPlayMotionDurationMillis,
                    ),
                targetOffsetY = { it },
            ),
    ) {
        NexPlayLayerSurface {
            AudioPlayerScreen(
                queueState = queueState,
                playbackState =
                    playbackState,
                playlistRepository =
                    playlistRepository,
                onBack = onBack,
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
                onOpenQueue =
                    onOpenQueue,
                onSwitchToVideo =
                    if (
                        queueState.currentItem
                        is VideoItem
                    ) {
                        onSwitchToVideo
                    } else {
                        null
                    },
            )
        }
    }
}

@Composable
internal fun NexPlayVideoPlayerLayer(
    visible: Boolean,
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
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter =
            fadeIn(
                animationSpec =
                    tween(
                        NexPlayMotionDurationMillis,
                    ),
            ),
        exit =
            fadeOut(
                animationSpec =
                    tween(
                        NexPlayMotionDurationMillis,
                    ),
            ),
    ) {
        NexPlayLayerSurface {
        VideoPlayerScreen(
            queueState = queueState,
            playbackState = playbackState,
            player = player,
            onBack = onBack,
            onSwitchToAudioOnly =
                onSwitchToAudioOnly,
            onTogglePlayPause =
                onTogglePlayPause,
            onSeek = onSeek,
            onPrevious = onPrevious,
            onNext = onNext,
        )
        }
    }
}

@Composable
internal fun NexPlayLayerSurface(
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        content = content,
    )
}

@Composable
internal fun NexPlayLibraryLayer(
    visible: Boolean,
    title: String,
    videosOnly: Boolean,
    repository: MediaLibraryRepository,
    onBack: () -> Unit,
    onOpenSearch: () -> Unit,
    onPlayAudio: (AudioItem, List<MediaItem>) -> Unit,
    onPlayVideo: (VideoItem, List<MediaItem>) -> Unit,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter =
            slideInHorizontally(
                animationSpec =
                    tween(
                        NexPlayFolderDetailMotionDurationMillis,
                    ),
                initialOffsetX = { it },
            ) + fadeIn(),
        exit =
            slideOutHorizontally(
                animationSpec =
                    tween(
                        NexPlayFolderDetailMotionDurationMillis,
                    ),
                targetOffsetX = { it },
            ) + fadeOut(),
    ) {
        LibraryScreen(
            title = title,
            videosOnly = videosOnly,
            repository = repository,
            onBack = onBack,
            onOpenSearch = onOpenSearch,
            onPlayAudio = onPlayAudio,
            onPlayVideo = onPlayVideo,
            modifier = Modifier.fillMaxSize(),
        )
    }
}
