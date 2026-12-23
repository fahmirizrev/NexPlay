package com.nexplay.app.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.animation.Crossfade
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nexplay.app.data.media.MediaLibraryRepository
import com.nexplay.app.domain.model.AudioItem
import com.nexplay.app.domain.model.MediaItem
import com.nexplay.app.domain.model.VideoItem
import com.nexplay.app.ui.components.MediaVisualBox
import com.nexplay.app.ui.components.NexPlayAppHeader
import com.nexplay.app.ui.components.NexPlaySpacing

@Composable
internal fun HomeScreen(
    repository: MediaLibraryRepository,
    recentPlayed: List<MediaItem>,
    onOpenSearch: () -> Unit,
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
    val state by repository.state.collectAsState()

    val videos =
        state.items.filterIsInstance<VideoItem>()

    val audios =
        state.items.filterIsInstance<AudioItem>()

    Column(
        modifier = modifier.fillMaxSize(),
    ) {
        NexPlayAppHeader(
            title = "NexPlay",
            subtitle = "Local-first Media Player",
            isPrimaryScreen = true,
            actions = {
                IconButton(
                    onClick = onOpenSearch,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = "Search",
                    )
                }
            },
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding =
                PaddingValues(
                    bottom =
                        NexPlaySpacing.contentPaddingBottom,
                ),
            verticalArrangement =
                Arrangement.spacedBy(
                    NexPlaySpacing.sectionGap,
                ),
        ) {
            item {
                val featuredItems =
                    (
                        recentPlayed + videos + audios
                        ).distinctBy { it.id }

                if (featuredItems.isNotEmpty()) {
                    var featuredIndex by remember {
                        mutableIntStateOf(0)
                    }

                    LaunchedEffect(
                        featuredItems.size,
                    ) {
                        if (featuredItems.size > 1) {
                            while (true) {
                                kotlinx.coroutines.delay(
                                    5_000L,
                                )
                                featuredIndex =
                                    (
                                        featuredIndex + 1
                                        ) % featuredItems.size
                            }
                        }
                    }

                    val featured =
                        featuredItems[
                            featuredIndex %
                                featuredItems.size
                        ]

                    Crossfade(
                        targetState = featured,
                        label = "home-banner",
                    ) { current ->
                        HomeBanner(
                            item = current,
                            queue =
                                when (current) {
                                    is AudioItem -> audios
                                    is VideoItem -> videos
                                },
                            onPlayAudio = onPlayAudio,
                            onPlayVideo = onPlayVideo,
                        )
                    }
                }
            }

            if (recentPlayed.isNotEmpty()) {
                item {
                    HomeCarousel(
                        title = "Recent Played",
                        items = recentPlayed,
                        onPlayAudio = onPlayAudio,
                        onPlayVideo = onPlayVideo,
                    )
                }
            }

            if (videos.isNotEmpty()) {
                item {
                    HomeCarousel(
                        title = "Videos",
                        items = videos,
                        onPlayAudio = onPlayAudio,
                        onPlayVideo = onPlayVideo,
                    )
                }
            }

            if (audios.isNotEmpty()) {
                item {
                    HomeCarousel(
                        title = "Audio",
                        items = audios,
                        onPlayAudio = onPlayAudio,
                        onPlayVideo = onPlayVideo,
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeCarousel(
    title: String,
    items: List<MediaItem>,
    onPlayAudio: (
        AudioItem,
        List<MediaItem>,
    ) -> Unit,
    onPlayVideo: (
        VideoItem,
        List<MediaItem>,
    ) -> Unit,
) {
    Column {
        Row(
            modifier =
                Modifier.padding(
                    horizontal =
                        NexPlaySpacing.screenPaddingX,
                ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
        Text(
            text = title,
            style =
                MaterialTheme.typography.titleMedium,
            color =
                MaterialTheme.colorScheme.onBackground,
        )

        Spacer(
            modifier = Modifier.width(8.dp),
        )

        Text(
            text = items.size.toString(),
            style =
                MaterialTheme.typography.labelMedium,
            color =
                MaterialTheme.colorScheme.onSurfaceVariant,
        )
        }

        Spacer(
            modifier = Modifier.height(8.dp),
        )

        LazyRow(
            contentPadding =
                PaddingValues(
                    horizontal =
                        NexPlaySpacing.screenPaddingX,
                ),
            horizontalArrangement =
                Arrangement.spacedBy(12.dp),
        ) {
            items(
                items = items,
                key = { it.id },
            ) { item ->
                HomeMediaCard(
                    item = item,
                    onClick = {
                        when (item) {
                            is AudioItem ->
                                onPlayAudio(item, items)

                            is VideoItem ->
                                onPlayVideo(item, items)
                        }
                    },
                )
            }
        }
    }
}

@Composable
private fun HomeMediaCard(
    item: MediaItem,
    onClick: () -> Unit,
) {
    Column(
        modifier =
            Modifier
                .width(150.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(
                    MaterialTheme.colorScheme.surfaceVariant
                        .copy(alpha = 0.45f),
                )
                .clickable(onClick = onClick)
                .padding(10.dp),
    ) {
        Box {
            MediaVisualBox(
                item = item,
                size = 130.dp,
                cornerRadius = 12.dp,
                fallback = {
                    Icon(
                        imageVector = Icons.Filled.MusicNote,
                        contentDescription = null,
                        tint =
                            MaterialTheme.colorScheme.primary,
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
                            MaterialTheme.colorScheme.primary,
                        )
                        .padding(6.dp),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = "Play",
                    tint = Color.White,
                )
            }
        }

        Spacer(
            modifier = Modifier.height(8.dp),
        )

        Text(
            text =
                item.title
                    .takeIf { it.isNotBlank() }
                    ?: item.displayName,
            style =
                MaterialTheme.typography.bodyMedium,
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
            style =
                MaterialTheme.typography.bodySmall,
            color =
                MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}


@Composable
private fun HomeBanner(
    item: MediaItem,
    queue: List<MediaItem>,
    onPlayAudio: (
        AudioItem,
        List<MediaItem>,
    ) -> Unit,
    onPlayVideo: (
        VideoItem,
        List<MediaItem>,
    ) -> Unit,
) {
    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(
                    horizontal =
                        NexPlaySpacing.screenPaddingX,
                )
                .height(300.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(
                    MaterialTheme.colorScheme.surfaceVariant
                        .copy(alpha = 0.45f),
                )
                .clickable {
                    when (item) {
                        is AudioItem ->
                            onPlayAudio(item, queue)

                        is VideoItem ->
                            onPlayVideo(item, queue)
                    }
                },
    ) {
        Box(
            modifier =
                Modifier
                    .align(Alignment.Center),
        ) {
            MediaVisualBox(
                item = item,
                size = 420.dp,
                cornerRadius = 0.dp,
                fallback = {
                    Icon(
                        imageVector = Icons.Filled.MusicNote,
                        contentDescription = null,
                        tint =
                            MaterialTheme.colorScheme.primary,
                    )
                },
            )
        }

        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors =
                                listOf(
                                    Color.Transparent,
                                    MaterialTheme.colorScheme.background
                                        .copy(alpha = 0.92f),
                                ),
                        ),
                    ),
        )

        Column(
            modifier =
                Modifier
                    .align(Alignment.BottomStart)
                    .padding(20.dp),
        ) {
            Text(
                text =
                    item.title
                        .takeIf { it.isNotBlank() }
                        ?: item.displayName,
                style =
                    MaterialTheme.typography.headlineMedium,
                color =
                    MaterialTheme.colorScheme.onBackground,
                maxLines = 2,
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
                style =
                    MaterialTheme.typography.bodyMedium,
                color =
                    MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            Spacer(
                modifier = Modifier.height(12.dp),
            )

            Box(
                modifier =
                    Modifier
                        .clip(RoundedCornerShape(50))
                        .background(
                            MaterialTheme.colorScheme.primary,
                        )
                        .padding(
                            horizontal = 28.dp,
                            vertical = 12.dp,
                        ),
            ) {
                Text(
                    text = "Play",
                    style =
                        MaterialTheme.typography.labelLarge,
                    color = Color.White,
                )
            }
        }
    }
}
