package com.nexplay.app.ui.folders

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nexplay.app.ui.components.NexPlaySpacing
import com.nexplay.app.ui.folders.FolderListItem

@Composable
internal fun FolderRow(
    item: FolderListItem,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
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
        Box(
            modifier =
                Modifier
                    .size(
                        NexPlaySpacing.listLeadingSize,
                    ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Filled.Folder,
                contentDescription = null,
                modifier =
                    Modifier
                        .size(
                            NexPlaySpacing.folderIconSize,
                        )
                        .graphicsLayer {
                            scaleX = 1.18f
                            scaleY = 1.18f
                        },
                tint =
                    MaterialTheme
                        .colorScheme
                        .primary,
            )
        }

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
                text = item.folder.name,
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
                text =
                    formatFolderSubtitle(item),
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

        Spacer(modifier = Modifier.width(8.dp))

        Box(
            modifier =
                Modifier.size(
                    NexPlaySpacing
                        .trailingIconBoxSize,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector =
                    Icons.Filled.ChevronRight,
                contentDescription = null,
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
                    MaterialTheme
                        .colorScheme
                        .onSurfaceVariant,
            )
        }
    }
}
