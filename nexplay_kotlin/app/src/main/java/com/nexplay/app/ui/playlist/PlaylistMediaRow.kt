package com.nexplay.app.ui.playlist

import androidx.compose.foundation.clickable
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.nexplay.app.domain.model.AudioItem
import com.nexplay.app.domain.model.MediaItem
import com.nexplay.app.domain.model.VideoItem
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.nexplay.app.ui.components.MediaThumbnailBox
import com.nexplay.app.ui.components.NexPlayHeaderActionButton
import com.nexplay.app.ui.components.NexPlaySpacing

@Composable
internal fun PlaylistMediaRow(
    media: MediaItem?,
    mediaUri: String,
    onClick: () -> Unit,
    onDragStart: (Float) -> Unit,
    onDrag: (Float) -> Unit,
    onDragEnd: () -> Unit,
    onDragCancel: () -> Unit,
    onAddToPlaylist: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showRowMenu by
        remember {
            mutableStateOf(false)
        }

    val currentOnDragStart =
        rememberUpdatedState(
            onDragStart,
        )

    val currentOnDrag =
        rememberUpdatedState(
            onDrag,
        )

    val currentOnDragEnd =
        rememberUpdatedState(
            onDragEnd,
        )

    val currentOnDragCancel =
        rememberUpdatedState(
            onDragCancel,
        )

    val title =
        media
            ?.title
            ?.trim()
            ?.takeIf(
                String::isNotEmpty,
            )
            ?: media
                ?.displayName
                ?.trim()
                ?.takeIf(
                    String::isNotEmpty,
                )
            ?: mediaUri
                .substringAfterLast(
                    '/',
                )
                .ifBlank {
                    "Unavailable media"
                }

    val subtitle =
        when (media) {
            is AudioItem ->
                media.artist
                    ?.trim()
                    ?.takeIf(
                        String::isNotEmpty,
                    )
                    ?: "Unknown Artist"

            is VideoItem ->
                "Video"

            null ->
                "Unavailable on this device"
        }

    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .clip(
                    RoundedCornerShape(
                        8.dp,
                    ),
                )
                .clickable(
                    enabled =
                        media != null,
                    onClick = onClick,
                )
                .padding(
                    horizontal =
                        NexPlaySpacing.screenPaddingX,
                    vertical =
                        NexPlaySpacing
                            .rowVerticalPadding,
                ),
        verticalAlignment =
            Alignment.CenterVertically,
    ) {
        if (media == null) {
            Surface(
                modifier =
                    Modifier.size(
                        NexPlaySpacing
                            .listLeadingSize,
                    ),
                shape =
                    RoundedCornerShape(
                        8.dp,
                    ),
                color =
                    MaterialTheme
                        .colorScheme
                        .surfaceVariant,
                tonalElevation = 0.dp,
                shadowElevation = 0.dp,
            ) {
                Box(
                    contentAlignment =
                        Alignment.Center,
                ) {
                    Icon(
                        imageVector =
                            Icons.Outlined
                                .ErrorOutline,
                        contentDescription =
                            null,
                        modifier =
                            Modifier.size(
                                NexPlaySpacing
                                    .listLeadingIconSize,
                            ),
                        tint =
                            MaterialTheme
                                .colorScheme
                                .error,
                    )
                }
            }
        } else {
            MediaThumbnailBox(
                item = media,
                size =
                    NexPlaySpacing
                        .listLeadingSize,
                fallbackIcon =
                    when (media) {
                        is VideoItem ->
                            Icons.Filled
                                .Videocam

                        is AudioItem ->
                            Icons.Filled
                                .MusicNote
                    },
            )
        }

        Spacer(
            modifier =
                Modifier.width(
                    10.dp,
                ),
        )

        Column(
            modifier =
                Modifier.weight(1f),
        ) {
            Text(
                text = title,
                maxLines = 1,
                overflow =
                    TextOverflow.Ellipsis,
                style =
                    MaterialTheme
                        .typography
                        .titleMedium,
                color =
                    MaterialTheme
                        .colorScheme
                        .onBackground,
            )

            Spacer(
                modifier =
                    Modifier.height(
                        2.dp,
                    ),
            )

            Text(
                text = subtitle,
                maxLines = 1,
                overflow =
                    TextOverflow.Ellipsis,
                style =
                    MaterialTheme
                        .typography
                        .bodyMedium,
                color =
                    if (media == null) {
                        MaterialTheme
                            .colorScheme
                            .error
                    } else {
                        MaterialTheme
                            .colorScheme
                            .onSurfaceVariant
                    },
            )
        }

        Box(
            modifier =
                Modifier
                    .size(
                        NexPlaySpacing
                            .trailingIconBoxSize,
                    )
                    .pointerInput(
                        mediaUri,
                    ) {
                        detectDragGestures(
                            onDragStart = {
                                    offset ->
                                currentOnDragStart
                                    .value(
                                        offset.y,
                                    )
                            },
                            onDragEnd = {
                                currentOnDragEnd
                                    .value()
                            },
                            onDragCancel = {
                                currentOnDragCancel
                                    .value()
                            },
                            onDrag = {
                                    change,
                                    dragAmount ->
                                change.consume()

                                currentOnDrag
                                    .value(
                                        dragAmount.y,
                                    )
                            },
                        )
                    },
            contentAlignment =
                Alignment.Center,
        ) {
            Icon(
                imageVector =
                    Icons.Filled
                        .DragHandle,
                contentDescription =
                    "Reorder",
                modifier =
                    Modifier.size(
                        NexPlaySpacing
                            .trailingIconSize,
                    ),
                tint =
                    MaterialTheme
                        .colorScheme
                        .onSurfaceVariant,
            )
        }

        Box(
            modifier =
                Modifier
                    .size(
                        NexPlaySpacing
                            .headerIconButtonSize,
                    )
                    .offset(
                        x =
                            NexPlaySpacing
                                .rightEdgeIconOffsetX,
                    ),
        ) {
            NexPlayHeaderActionButton(
                icon =
                    Icons.Filled
                        .MoreVert,
                contentDescription =
                    "Media actions",
                onClick = {
                    showRowMenu =
                        !showRowMenu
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
                expanded = showRowMenu,
                onDismissRequest = {
                    showRowMenu =
                        false
                },
                modifier =
                    Modifier
                        .width(
                            224.dp,
                        )
                        .clip(
                            RoundedCornerShape(
                                18.dp,
                            ),
                        ),
                offset =
                    DpOffset(
                        x = (-204).dp,
                        y = (-8).dp,
                    ),
                containerColor =
                    MaterialTheme
                        .colorScheme
                        .surface,
                tonalElevation = 0.dp,
                shadowElevation = 0.dp,
            ) {
                DropdownMenuItem(
                    text = {
                        Text(
                            text = "Delete",
                        )
                    },
                    onClick = {
                        showRowMenu =
                            false
                        onRemove()
                    },
                )

                DropdownMenuItem(
                    text = {
                        Text(
                            text =
                                "Add to Playlist",
                        )
                    },
                    enabled =
                        media != null,
                    onClick = {
                        showRowMenu =
                            false
                        onAddToPlaylist()
                    },
                )
            }
        }
    }
}
