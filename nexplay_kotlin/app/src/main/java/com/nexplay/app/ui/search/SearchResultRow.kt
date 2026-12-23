package com.nexplay.app.ui.search

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nexplay.app.domain.model.AudioItem
import com.nexplay.app.domain.model.MediaItem
import com.nexplay.app.domain.model.VideoItem
import com.nexplay.app.ui.components.MediaThumbnailBox
import com.nexplay.app.ui.components.NexPlaySpacing

@Composable
internal fun SearchResultRow(
    item: MediaItem,
    onClick: () -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .heightIn(
                    min = NexPlaySpacing.listRowMinHeight,
                )
                .clip(
                    RoundedCornerShape(8.dp),
                )
                .clickable(onClick = onClick)
                .padding(
                    horizontal =
                        NexPlaySpacing.screenPaddingX,
                    vertical =
                        NexPlaySpacing.rowVerticalPadding,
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
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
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
                text = searchResultSubtitle(item),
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

        Spacer(
            modifier = Modifier.width(12.dp),
        )

        Box(
            modifier = Modifier.width(48.dp),
            contentAlignment = Alignment.CenterEnd,
        ) {
            Text(
                text =
                    formatSearchResultDuration(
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
    }
}
