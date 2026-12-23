package com.nexplay.app.ui.playhub

import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.QueueMusic
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nexplay.app.domain.model.MediaItem
import com.nexplay.app.domain.queue.QueueState
import com.nexplay.app.ui.components.NexPlayAppHeader
import com.nexplay.app.ui.components.NexPlayEmptyState
import com.nexplay.app.ui.components.NexPlayScrollbar
import com.nexplay.app.ui.components.NexPlaySpacing

@Composable
internal fun PlayHubQueueScreen(
    queueState: QueueState,
    onBack: () -> Unit,
    onPlayItem: (
        Int,
        MediaItem,
    ) -> Unit,
    modifier: Modifier = Modifier,
) {
    val itemCount = queueState.items.size
    val listState =
        rememberLazyListState()

    Column(
        modifier = modifier.fillMaxSize(),
    ) {
        NexPlayAppHeader(
            title = "Queue",
            subtitle =
                if (itemCount == 1) {
                    "1 item"
                } else {
                    "$itemCount items"
                },
            onBack = onBack,
        )

        Box(
            modifier =
                Modifier.fillMaxSize(),
        ) {
            LazyColumn(
                state = listState,
                modifier =
                    Modifier.fillMaxSize(),
                contentPadding =
                    PaddingValues(
                        start =
                            NexPlaySpacing.screenPaddingX,
                        top =
                            NexPlaySpacing.contentPaddingTop,
                        end =
                            NexPlaySpacing.screenPaddingX,
                        bottom =
                            NexPlaySpacing.contentPaddingBottom,
                    ),
            ) {
                if (queueState.items.isEmpty()) {
                    item(
                        key = "queue-empty",
                    ) {
                        NexPlayEmptyState(
                            icon =
                                Icons.AutoMirrored.Outlined.QueueMusic,
                            title = "Queue is empty",
                            subtitle =
                                "Play something from your library to start a queue.",
                        )
                    }
                } else {
                    itemsIndexed(
                        items = queueState.items,
                        key = {
                                _,
                                item ->
                            item.uri
                        },
                    ) {
                            index,
                            item ->
                        PlayHubQueueRow(
                            item = item,
                            isCurrent =
                                index ==
                                    queueState.currentIndex,
                            onClick = {
                                onPlayItem(
                                    index,
                                    item,
                                )
                            },
                        )
                    }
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

@Composable
internal fun PlayHubQueueRow(
    item: MediaItem,
    isCurrent: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(
                    RoundedCornerShape(
                        12.dp,
                    ),
                )
                .clickable(
                    onClick = onClick,
                )
                .padding(
                    vertical = 8.dp,
                ),
        verticalAlignment =
            Alignment.CenterVertically,
    ) {
        PlayHubMediaPreview(
            item = item,
            size = 48.dp,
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
                    playHubDisplayTitle(
                        item,
                    ),
                modifier =
                    if (isCurrent) {
                        Modifier.basicMarquee(
                            iterations =
                                Int.MAX_VALUE,
                        )
                    } else {
                        Modifier
                    },
                maxLines = 1,
                overflow =
                    if (isCurrent) {
                        TextOverflow.Clip
                    } else {
                        TextOverflow.Ellipsis
                    },
                style =
                    MaterialTheme
                        .typography
                        .titleMedium
                        .copy(
                            fontWeight =
                                if (isCurrent) {
                                    FontWeight.Bold
                                } else {
                                    FontWeight.Normal
                                },
                        ),
                color =
                    if (isCurrent) {
                        MaterialTheme
                            .colorScheme
                            .primary
                    } else {
                        MaterialTheme
                            .colorScheme
                            .onBackground
                    },
            )

            Spacer(
                modifier =
                    Modifier.height(
                        2.dp,
                    ),
            )

            Text(
                text =
                    playHubArtistLabel(
                        item,
                    ),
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
                        2.dp,
                    ),
            )

            Text(
                text =
                    playHubAlbumOrSourceLabel(
                        item,
                    ),
                maxLines = 1,
                overflow =
                    TextOverflow.Ellipsis,
                style =
                    MaterialTheme
                        .typography
                        .bodySmall,
                color =
                    MaterialTheme
                        .colorScheme
                        .onSurfaceVariant,
            )
        }

        Spacer(
            modifier =
                Modifier.width(
                    12.dp,
                ),
        )

        if (isCurrent) {
            Icon(
                imageVector =
                    Icons.Rounded.PlayArrow,
                contentDescription =
                    "Currently playing",
                modifier =
                    Modifier.size(
                        22.dp,
                    ),
                tint =
                    MaterialTheme
                        .colorScheme
                        .primary,
            )
        } else {
            Text(
                text =
                    item.durationMs
                        ?.takeIf { duration ->
                            duration > 0L
                        }
                        ?.let(
                            ::formatPlayHubDuration,
                        )
                        ?: "--",
                maxLines = 1,
                overflow =
                    TextOverflow.Clip,
                style =
                    MaterialTheme
                        .typography
                        .bodySmall,
                color =
                    MaterialTheme
                        .colorScheme
                        .onSurfaceVariant,
            )
        }
    }
}
