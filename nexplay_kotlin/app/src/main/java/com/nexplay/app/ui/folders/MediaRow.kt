package com.nexplay.app.ui.folders

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nexplay.app.domain.model.AudioItem
import com.nexplay.app.domain.model.MediaItem
import com.nexplay.app.domain.model.VideoItem
import com.nexplay.app.ui.components.MediaThumbnailBox
import com.nexplay.app.ui.components.NexPlaySpacing

@Composable
internal fun MediaRow(
    item: MediaItem,
    isCurrent: Boolean,
    isSelectionMode: Boolean,
    isSelected: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .heightIn(
                    min =
                        NexPlaySpacing
                            .listRowMinHeight,
                )
                .clip(
                    RoundedCornerShape(
                        8.dp,
                    ),
                )
                .background(
                    if (isSelected) {
                        MaterialTheme
                            .colorScheme
                            .surfaceVariant
                    } else {
                        Color.Transparent
                    },
                )
                .combinedClickable(
                    onClick = onClick,
                    onLongClick =
                        onLongClick,
                )
                .padding(
                    horizontal =
                        NexPlaySpacing
                            .screenPaddingX,
                    vertical =
                        NexPlaySpacing
                            .rowVerticalPadding,
                ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        MediaThumbnailBox(
            item = item,
            size =
                NexPlaySpacing
                    .listLeadingSize,
            fallbackIcon =
                when (item) {
                    is AudioItem ->
                        Icons.Filled.MusicNote

                    is VideoItem ->
                        Icons.Rounded.PlayArrow
                },
        )

        Spacer(
            modifier =
                Modifier.width(
                    NexPlaySpacing.itemGap,
                ),
        )

        Column(
            modifier = Modifier.weight(1f),
        ) {
            Text(
                text = item.title,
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
                        .titleMedium,
                color =
                    MaterialTheme
                        .colorScheme
                        .onBackground,
            )

            Spacer(
                modifier =
                    Modifier.height(
                        NexPlaySpacing.listTextGap,
                    ),
            )

            Text(
                text = formatMediaSubtitle(item),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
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

        Spacer(modifier = Modifier.width(12.dp))

        Box(
            modifier =
                Modifier.width(36.dp),
            contentAlignment = Alignment.CenterEnd,
        ) {
            Text(
                text =
                    formatMediaDuration(
                        item.durationMs,
                    ).orEmpty(),
                maxLines = 1,
                overflow = TextOverflow.Clip,
                textAlign = TextAlign.End,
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
                    if (isSelectionMode) {
                        if (isSelected) {
                            Icons.Filled
                                .CheckCircle
                        } else {
                            Icons.Outlined
                                .RadioButtonUnchecked
                        }
                    } else {
                        Icons.Filled
                            .MoreVert
                    },
                contentDescription =
                    if (isSelectionMode) {
                        if (isSelected) {
                            "Selected"
                        } else {
                            "Not selected"
                        }
                    } else {
                        null
                    },
                modifier =
                    Modifier
                        .size(
                            NexPlaySpacing
                                .trailingIconSize,
                        )
                        .offset(
                            x =
                                NexPlaySpacing
                                    .rightEdgeIconOffsetX,
                        ),
                tint =
                    if (
                        isSelectionMode &&
                        isSelected
                    ) {
                        MaterialTheme
                            .colorScheme
                            .primary
                    } else {
                        MaterialTheme
                            .colorScheme
                            .onBackground
                    },
            )
        }
    }
}

internal tailrec fun Context.findActivity():
        Activity? {
    return when (this) {
        is Activity ->
            this

        is ContextWrapper ->
            baseContext.findActivity()

        else ->
            null
    }
}
