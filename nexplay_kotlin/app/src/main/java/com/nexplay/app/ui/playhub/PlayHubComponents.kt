package com.nexplay.app.ui.playhub

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nexplay.app.domain.model.AudioItem
import com.nexplay.app.domain.model.MediaItem
import com.nexplay.app.domain.model.VideoItem
import com.nexplay.app.ui.components.MediaThumbnailBox
import com.nexplay.app.ui.components.NexPlaySpacing

@Composable
internal fun PlayHubMediaPreview(
    item: MediaItem,
    size: androidx.compose.ui.unit.Dp,
) {
    MediaThumbnailBox(
        item = item,
        size = size,
        fallbackIcon =
            when (item) {
                is AudioItem ->
                    Icons.Filled.MusicNote

                is VideoItem ->
                    Icons.Rounded.PlayArrow
            },
        cornerRadius = 12.dp,
    )
}

@Composable
internal fun PlayHubSectionTitleRow(
    title: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment =
            Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            modifier =
                Modifier.weight(1f),
            maxLines = 1,
            overflow =
                TextOverflow.Ellipsis,
            style =
                MaterialTheme
                    .typography
                    .titleSmall,
            color =
                MaterialTheme
                    .colorScheme
                    .onSurfaceVariant,
        )

        if (
            actionLabel != null &&
            onAction != null
        ) {
            Text(
                text = actionLabel,
                modifier =
                    Modifier
                        .clip(
                            RoundedCornerShape(
                                6.dp,
                            ),
                        )
                        .clickable(
                            onClick = onAction,
                        )
                        .padding(
                            vertical = 2.dp,
                        ),
                style =
                    MaterialTheme
                        .typography
                        .titleSmall,
                color =
                    MaterialTheme
                        .colorScheme
                        .primary,
            )
        }
    }
}

@Composable
internal fun PlayHubCompactEmptyRow(
    icon:
        androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(
                    horizontal =
                        NexPlaySpacing.screenPaddingX,
                    vertical = 7.dp,
                ),
        verticalAlignment =
            Alignment.CenterVertically,
    ) {
        Surface(
            modifier =
                Modifier.size(
                    40.dp,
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
                    imageVector = icon,
                    contentDescription = null,
                    modifier =
                        Modifier.size(
                            22.dp,
                        ),
                    tint =
                        MaterialTheme
                            .colorScheme
                            .onBackground,
                )
            }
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
                    MaterialTheme
                        .colorScheme
                        .onSurfaceVariant,
            )
        }

        Spacer(
            modifier =
                Modifier.width(
                    8.dp,
                ),
        )

        Box(
            modifier =
                Modifier.size(
                    NexPlaySpacing
                        .trailingIconBoxSize,
                ),
            contentAlignment =
                Alignment.Center,
        ) {
            Icon(
                imageVector =
                    Icons.Filled
                        .ChevronRight,
                contentDescription = null,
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
    }
}
