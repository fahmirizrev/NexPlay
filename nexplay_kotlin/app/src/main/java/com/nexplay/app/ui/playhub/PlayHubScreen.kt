package com.nexplay.app.ui.playhub

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.QueueMusic
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.nexplay.app.data.playlist.PlaylistRepository
import com.nexplay.app.data.playlist.PlaylistSummary
import com.nexplay.app.domain.queue.QueueState
import com.nexplay.app.playback.PlaybackState
import com.nexplay.app.ui.components.NexPlayAppHeader
import com.nexplay.app.ui.shell.NexPlayBottomBarHeight
import com.nexplay.app.ui.components.NexPlayHeaderActionButton
import com.nexplay.app.ui.components.NexPlayScrollbar
import com.nexplay.app.ui.components.NexPlaySpacing

@Composable
internal fun PlayHubScreen(
    queueState: QueueState,
    playbackState: PlaybackState,
    playlistRepository:
        PlaylistRepository,
    onOpenSearch: () -> Unit,
    onOpenQueue: () -> Unit,
    onOpenCurrentPlayer: () -> Unit,
    onOpenPlaylist:
        (String) -> Unit,
    onTogglePlayPause: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val playlists by
        playlistRepository
            .playlists
            .collectAsState(
                initial = emptyList(),
            )

    var showAboutDialog by
        remember {
            mutableStateOf(false)
        }

    PlayHubRootContent(
        queueState = queueState,
        playbackState = playbackState,
        playlists = playlists,
        onOpenSearch = onOpenSearch,
        onOpenAbout = {
            showAboutDialog = true
        },
        onOpenQueue = onOpenQueue,
        onOpenCurrentPlayer =
            onOpenCurrentPlayer,
        onOpenPlaylist =
            onOpenPlaylist,
        onTogglePlayPause =
            onTogglePlayPause,
        onPrevious = onPrevious,
        onNext = onNext,
        modifier = modifier,
    )

    if (showAboutDialog) {
        NexPlayAboutDialog(
            onDismiss = {
                showAboutDialog = false
            },
        )
    }
}

@Composable
internal fun PlayHubRootContent(
    queueState: QueueState,
    playbackState: PlaybackState,
    playlists:
        List<PlaylistSummary>,
    onOpenSearch: () -> Unit,
    onOpenAbout: () -> Unit,
    onOpenQueue: () -> Unit,
    onOpenCurrentPlayer: () -> Unit,
    onOpenPlaylist:
        (String) -> Unit,
    onTogglePlayPause: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val playlistListState =
        rememberLazyListState()

    Column(
        modifier = modifier.fillMaxSize(),
    ) {
        NexPlayAppHeader(
            title = "NexPlay",
            subtitle = "Local-first Media Player",
            isPrimaryScreen = true,
            actions = {
                PlayHubMoreMenu(
                    onOpenSearch = onOpenSearch,
                    onOpenAbout = onOpenAbout,
                )
            },
        )

        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(
                        top =
                            NexPlaySpacing.contentPaddingTop,
                    ),
        ) {
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal =
                                NexPlaySpacing.screenPaddingX,
                        ),
            ) {
                PlayHubQueueCard(
                    queueState = queueState,
                    playbackState = playbackState,
                    onOpenQueue = onOpenQueue,
                    onOpenCurrentPlayer =
                        onOpenCurrentPlayer,
                    onTogglePlayPause =
                        onTogglePlayPause,
                    onPrevious = onPrevious,
                    onNext = onNext,
                )
            }

            Spacer(
                modifier =
                    Modifier.height(
                        NexPlaySpacing.sectionGap,
                    ),
            )

            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal =
                                NexPlaySpacing.screenPaddingX,
                        ),
            ) {
                PlayHubSectionTitleRow(
                    title = "Playlists",
                )
            }

            Spacer(
                modifier =
                    Modifier.height(
                        2.dp,
                    ),
            )

            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .weight(1f),
            ) {
                LazyColumn(
                    state = playlistListState,
                    modifier =
                        Modifier.fillMaxSize(),
                    contentPadding =
                        PaddingValues(
                            bottom =
                                NexPlaySpacing.contentPaddingBottom +
                                    NexPlayBottomBarHeight,
                        ),
                ) {
                    if (playlists.isEmpty()) {
                        item(
                            key =
                                "playlists-empty",
                        ) {
                            PlayHubCompactEmptyRow(
                                icon =
                                    Icons.AutoMirrored
                                        .Outlined
                                        .QueueMusic,
                                title =
                                    "No playlists yet",
                                subtitle =
                                    "Create one to organize your media.",
                            )
                        }
                    } else {
                        items(
                            items = playlists,
                            key = {
                                it.id
                            },
                        ) { playlist ->
                            PlayHubPlaylistSummaryRow(
                                playlist =
                                    playlist,
                                onClick = {
                                    onOpenPlaylist(
                                        playlist.id,
                                    )
                                },
                            )
                        }
                    }
                }

                NexPlayScrollbar(
                    listState =
                        playlistListState,
                    modifier =
                        Modifier.align(
                            Alignment.CenterEnd,
                        ),
                )
            }
        }
    }
}

@Composable
internal fun PlayHubMoreMenu(
    onOpenSearch: () -> Unit,
    onOpenAbout: () -> Unit,
) {
    var expanded by
        remember {
            mutableStateOf(false)
        }

    Box(
        modifier =
            Modifier.size(
                NexPlaySpacing.headerIconButtonSize,
            ),
    ) {
        NexPlayHeaderActionButton(
            icon = Icons.Filled.MoreVert,
            contentDescription = "More menu",
            onClick = {
                expanded = !expanded
            },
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
            expanded = expanded,
            onDismissRequest = {
                expanded = false
            },
            modifier =
                Modifier
                    .width(
                        208.dp,
                    )
                    .clip(
                        RoundedCornerShape(
                            18.dp,
                        ),
                    ),
            offset =
                DpOffset(
                    x = (-188).dp,
                    y = (-8).dp,
                ),
            containerColor =
                MaterialTheme
                    .colorScheme
                    .background,
            tonalElevation = 0.dp,
            shadowElevation = 0.dp,
        ) {
            Spacer(
                modifier =
                    Modifier.height(
                        8.dp,
                    ),
            )

            DropdownMenuItem(
                text = {
                    Text(
                        text = "Search",
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector =
                            Icons.Outlined.Search,
                        contentDescription = null,
                    )
                },
                onClick = {
                    expanded = false
                    onOpenSearch()
                },
                modifier =
                    Modifier
                        .height(
                            52.dp,
                        )
                        .clip(
                            RoundedCornerShape(
                                12.dp,
                            ),
                        ),
                contentPadding =
                    PaddingValues(
                        horizontal = 18.dp,
                    ),
            )

            DropdownMenuItem(
                text = {
                    Text(
                        text = "About NexPlay",
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector =
                            Icons.Outlined.Info,
                        contentDescription =
                            null,
                    )
                },
                onClick = {
                    expanded = false
                    onOpenAbout()
                },
                modifier =
                    Modifier
                        .height(
                            52.dp,
                        )
                        .clip(
                            RoundedCornerShape(
                                12.dp,
                            ),
                        ),
                contentPadding =
                    PaddingValues(
                        horizontal = 18.dp,
                    ),
            )

            Spacer(
                modifier =
                    Modifier.height(
                        8.dp,
                    ),
            )
        }
    }
}
