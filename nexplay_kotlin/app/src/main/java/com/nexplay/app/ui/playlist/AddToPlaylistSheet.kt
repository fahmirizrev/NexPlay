package com.nexplay.app.ui.playlist

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.window.Dialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nexplay.app.data.playlist.PlaylistRepository
import com.nexplay.app.domain.model.MediaItem
import com.nexplay.app.ui.playhub.PlayHubPlaylistSummaryRow
import kotlinx.coroutines.launch
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.nexplay.app.ui.components.NexPlayScrollbar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AddToPlaylistSheet(
    playlistRepository:
        PlaylistRepository,
    mediaItems:
        List<MediaItem>,
    onDismiss: () -> Unit,
) {
    if (mediaItems.isEmpty()) {
        return
    }

    val playlists by
        playlistRepository
            .playlists
            .collectAsState(
                initial = emptyList(),
            )

    val scope =
        rememberCoroutineScope()


    val listState =
        rememberLazyListState()

    var playlistName by
        remember {
            mutableStateOf(
                "New Playlist",
            )
        }

    Dialog(
        onDismissRequest = onDismiss,
    ) {
        Surface(
            shape =
                androidx.compose.foundation.shape
                    .RoundedCornerShape(24.dp),
            color =
                MaterialTheme
                    .colorScheme
                    .background,
            border =
                androidx.compose.foundation
                    .BorderStroke(
                        width = 2.dp,
                        color =
                            MaterialTheme
                                .colorScheme
                                .outlineVariant
                                .copy(alpha = 0.70f),
                    ),
        ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(
                        0.8f,
                    )
                    .padding(
                        start = 20.dp,
                        top = 16.dp,
                        end = 20.dp,
                        bottom = 20.dp,
                    ),
        ) {
            Text(
                text =
                    "Add to Playlist",
                style =
                    MaterialTheme
                        .typography
                        .titleLarge
                        .copy(
                            fontWeight =
                                FontWeight.Bold,
                        ),
            )

            Spacer(
                modifier =
                    Modifier.height(
                        4.dp,
                    ),
            )

            Text(
                text =
                    if (
                        mediaItems.size ==
                        1
                    ) {
                        mediaItems
                            .first()
                            .title
                            .trim()
                            .ifEmpty {
                                mediaItems
                                    .first()
                                    .displayName
                            }
                    } else {
                        "${mediaItems.size} selected media"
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

            Spacer(
                modifier =
                    Modifier.height(
                        16.dp,
                    ),
            )

            OutlinedTextField(
                value = playlistName,
                onValueChange = {
                    playlistName = it
                },
                modifier =
                    Modifier.fillMaxWidth(),
                singleLine = true,
                label = {
                    Text(
                        text =
                            "Playlist name",
                    )
                },
            )

            Spacer(
                modifier =
                    Modifier.height(
                        12.dp,
                    ),
            )

            Button(
                onClick = {
                    scope.launch {
                        playlistRepository
                            .createPlaylist(
                                name =
                                    playlistName,
                                initialMediaUris =
                                    mediaItems.map(
                                        MediaItem::uri,
                                    ),
                            )

                        onDismiss()
                    }
                },
                modifier =
                    Modifier.fillMaxWidth(),
            ) {
                Text(
                    text =
                        "Create playlist",
                )
            }

            Spacer(
                modifier =
                    Modifier.height(
                        18.dp,
                    ),
            )

            Text(
                text =
                    "Existing playlists",
                style =
                    MaterialTheme
                        .typography
                        .labelMedium,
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

            if (playlists.isEmpty()) {
                Text(
                    text =
                        "No playlists yet. Create one to add selected media.",
                    modifier =
                        Modifier.padding(
                            vertical =
                                12.dp,
                        ),
                    style =
                        MaterialTheme
                            .typography
                            .bodyMedium,
                    color =
                        MaterialTheme
                            .colorScheme
                            .onSurfaceVariant,
                )
            } else {
                Box(
                    modifier =
                        Modifier.weight(1f),
                ) {
                    LazyColumn(
                        state = listState,
                        modifier =
                            Modifier.fillMaxSize(),
                    ) {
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
                                    scope.launch {
                                        playlistRepository
                                            .addMedia(
                                                playlistId =
                                                    playlist.id,
                                                mediaUris =
                                                    mediaItems.map(
                                                        MediaItem::uri,
                                                    ),
                                            )

                                        onDismiss()
                                    }
                                },
                            )
                        }
                    }

                    NexPlayScrollbar(
                        listState = listState,
                        modifier =
                            Modifier.align(
                                Alignment.CenterEnd,
                            ),
                    )
                }
            }
        }
    }
}
        }
