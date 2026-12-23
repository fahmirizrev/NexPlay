package com.nexplay.app.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nexplay.app.data.media.MediaLibraryRepository
import com.nexplay.app.domain.model.AudioItem
import com.nexplay.app.domain.model.MediaItem
import com.nexplay.app.domain.model.VideoItem
import com.nexplay.app.ui.components.MediaVisualBox
import com.nexplay.app.ui.components.NexPlaySpacing

@Composable
internal fun LibraryScreen(
    title: String,
    videosOnly: Boolean,
    repository: MediaLibraryRepository,
    onBack: () -> Unit,
    onPlayAudio: (AudioItem, List<MediaItem>) -> Unit,
    onPlayVideo: (VideoItem, List<MediaItem>) -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by repository.state.collectAsState()
    val items: List<MediaItem> =
        if (videosOnly) {
            state.items.filterIsInstance<VideoItem>()
        } else {
            state.items.filterIsInstance<AudioItem>()
        }

    Column(
        modifier =
            modifier
                .fillMaxSize()
                .background(
                    MaterialTheme.colorScheme.background,
                ),
    ) {
        Row(
            modifier =
                Modifier.padding(
                    horizontal = 8.dp,
                    vertical = 12.dp,
                ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector =
                        Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = items.size.toString(),
                style = MaterialTheme.typography.labelMedium,
                color =
                    MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        LazyVerticalGrid(
            columns = GridCells.Adaptive(112.dp),
            contentPadding =
                PaddingValues(
                    start = NexPlaySpacing.screenPaddingX,
                    end = NexPlaySpacing.screenPaddingX,
                    bottom = 96.dp,
                ),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            items(items, key = { it.id }) { item ->
                Column(
                    modifier =
                        Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                MaterialTheme.colorScheme
                                    .surfaceVariant
                                    .copy(alpha = 0.45f),
                            )
                            .clickable {
                                when (item) {
                                    is AudioItem ->
                                        onPlayAudio(item, items)
                                    is VideoItem ->
                                        onPlayVideo(item, items)
                                }
                            }
                            .padding(10.dp),
                ) {
                    Box {
                        MediaVisualBox(
                            item = item,
                            size = 92.dp,
                            cornerRadius = 12.dp,
                            fallback = {
                                Icon(
                                    imageVector =
                                        Icons.Filled.MusicNote,
                                    contentDescription = null,
                                    tint =
                                        MaterialTheme.colorScheme
                                            .primary,
                                )
                            },
                        )
                        Box(
                            modifier =
                                Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(6.dp)
                                    .clip(CircleShape)
                                    .background(
                                        MaterialTheme.colorScheme
                                            .primary,
                                    )
                                    .padding(6.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector =
                                    Icons.Rounded.PlayArrow,
                                contentDescription = "Play",
                                tint = Color.White,
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text =
                            item.title.takeIf { it.isNotBlank() }
                                ?: item.displayName,
                        style = MaterialTheme.typography.bodyMedium,
                        color =
                            MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text =
                            when (item) {
                                is AudioItem ->
                                    item.artist
                                        ?.takeIf { it.isNotBlank() }
                                        ?: item.folder?.name
                                        ?: "Audio"
                                is VideoItem ->
                                    item.folder?.name ?: "Video"
                            },
                        style = MaterialTheme.typography.bodySmall,
                        color =
                            MaterialTheme.colorScheme
                                .onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}
