package com.nexplay.app.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.ui.text.font.FontWeight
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
import androidx.compose.runtime.mutableStateOf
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
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.annotation.OptIn
import androidx.media3.common.util.UnstableApi
import com.nexplay.app.R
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
    onOpenVideos: () -> Unit = {},
    onOpenAudio: () -> Unit = {},
    onPlayAudio: (
        AudioItem,
        List<MediaItem>,
    ) -> Unit,
    onPlayVideo: (
        VideoItem,
        List<MediaItem>,
    ) -> Unit,
    isBannerPreviewEnabled: Boolean = true,
    previewPlayer: androidx.media3.common.Player? = null,
    onStartPreview: (VideoItem) -> Unit = {},
    onStopPreview: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val state by repository.state.collectAsState()

    val launchSeed =
        remember {
            System.nanoTime()
        }

    val videos =
        remember(state.items, launchSeed) {
            state.items
                .filterIsInstance<VideoItem>()
                .shuffled(
                    kotlin.random.Random(launchSeed),
                )
        }

    val audios =
        remember(state.items, launchSeed) {
            state.items
                .filterIsInstance<AudioItem>()
                .shuffled(
                    kotlin.random.Random(launchSeed + 1),
                )
        }

    val featuredItems =
        (
            recentPlayed + videos + audios
            ).distinctBy { it.id }

    var featuredIndex by remember {
        mutableIntStateOf(0)
    }

    LaunchedEffect(
        featuredItems.size,
    ) {
        if (featuredItems.size > 1) {
            while (true) {
                kotlinx.coroutines.delay(
                    if (
                        featuredItems[
                            featuredIndex %
                                featuredItems.size
                        ] is VideoItem
                    ) {
                        12_000L
                    } else {
                        5_000L
                    },
                )
                featuredIndex =
                    (
                        featuredIndex + 1
                        ) % featuredItems.size
            }
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(bottom = 96.dp),
            verticalArrangement =
                Arrangement.spacedBy(
                    NexPlaySpacing.sectionGap,
                ),
        ) {
            if (featuredItems.isNotEmpty()) {
                val featured =
                    featuredItems[
                        featuredIndex %
                            featuredItems.size
                    ]

                Crossfade(
                    targetState = featured,
                    label = "home-hero",
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .weight(1f),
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
                        isBannerPreviewEnabled =
                            isBannerPreviewEnabled,
                        previewPlayer = previewPlayer,
                        onStartPreview = onStartPreview,
                        onStopPreview = onStopPreview,
                        modifier =
                            Modifier.fillMaxSize(),
                    )
                }
            }

            if (videos.isNotEmpty()) {
                HomeCarousel(
                    title = "Videos",
                    items = videos,
                    onOpenAll = onOpenVideos,
                    onPlayAudio = onPlayAudio,
                    onPlayVideo = onPlayVideo,
                )
            }

            if (audios.isNotEmpty()) {
                HomeCarousel(
                    title = "Audio",
                    items = audios,
                    onOpenAll = onOpenAudio,
                    onPlayAudio = onPlayAudio,
                    onPlayVideo = onPlayVideo,
                )
            }
        }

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
    }
}

@Composable
private fun HomeCarousel(
    title: String,
    items: List<MediaItem>,
    onOpenAll: () -> Unit = {},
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
                Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenAll)
                    .padding(
                        horizontal =
                            NexPlaySpacing.screenPaddingX,
                        vertical = 4.dp,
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

        Spacer(
            modifier = Modifier.weight(1f),
        )

        Text(
            text = "›",
            style =
                MaterialTheme.typography.titleLarge,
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
                .width(88.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(
                    MaterialTheme.colorScheme.surfaceVariant
                        .copy(alpha = 0.45f),
                )
                .clickable(onClick = onClick)
                .padding(8.dp),
    ) {
        Box {
            MediaVisualBox(
                item = item,
                size = 72.dp,
                cornerRadius = 10.dp,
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
                        .padding(4.dp)
                        .clip(CircleShape)
                        .background(
                            MaterialTheme.colorScheme.primary,
                        )
                        .padding(4.dp),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = "Play",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp),
                )
            }
        }

        Spacer(
            modifier = Modifier.height(6.dp),
        )

        Text(
            text =
                item.title
                    .takeIf { it.isNotBlank() }
                    ?: item.displayName,
            style =
                MaterialTheme.typography.bodySmall,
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
    modifier: Modifier = Modifier,
    queue: List<MediaItem>,
    onPlayAudio: (
        AudioItem,
        List<MediaItem>,
    ) -> Unit,
    onPlayVideo: (
        VideoItem,
        List<MediaItem>,
    ) -> Unit,
    isBannerPreviewEnabled: Boolean,
    previewPlayer: androidx.media3.common.Player? = null,
    onStartPreview: (VideoItem) -> Unit = {},
    onStopPreview: () -> Unit = {},
) {
    BoxWithConstraints(
        modifier =
            modifier
                .clip(RectangleShape)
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
        val heroSize = maxWidth

        Box(
            modifier =
                Modifier
                    .align(Alignment.Center),
        ) {
            MediaVisualBox(
                item = item,
                size = heroSize,
                cornerRadius = 0.dp,
                highQualityAudioArtwork = true,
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

        if (item is VideoItem && isBannerPreviewEnabled) {
            BannerVideoPreview(
                item = item,
                player = previewPlayer,
                onStartPreview = onStartPreview,
                onStopPreview = onStopPreview,
                modifier = Modifier.fillMaxSize(),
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
                                    MaterialTheme.colorScheme.background,
                                    MaterialTheme.colorScheme.background
                                        .copy(alpha = 0.6f),
                                    Color.Transparent,
                                    Color.Transparent,
                                    MaterialTheme.colorScheme.background
                                        .copy(alpha = 0.6f),
                                    MaterialTheme.colorScheme.background
                                        .copy(alpha = 0.95f),
                                    MaterialTheme.colorScheme.background,
                                ),
                        ),
                    ),
        )

        Column(
            modifier =
                Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(
                        start =
                            NexPlaySpacing.screenPaddingX,
                        end =
                            NexPlaySpacing.screenPaddingX,
                        bottom = 24.dp,
                    ),
        ) {
            Text(
                text =
                    item.title
                        .takeIf { it.isNotBlank() }
                        ?: item.displayName,
                style =
                    MaterialTheme.typography.displaySmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                    ),
                color =
                    MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            Spacer(
                modifier = Modifier.height(6.dp),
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
                    MaterialTheme.typography.titleMedium,
                color =
                    MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            Spacer(
                modifier = Modifier.height(18.dp),
            )

            Box(
                modifier =
                    Modifier
                        .clip(RoundedCornerShape(50))
                        .background(
                            MaterialTheme.colorScheme.primary,
                        )
                        .height(56.dp)
                        .padding(
                            horizontal = 32.dp,
                            vertical = 16.dp,
                        ),
            ) {
                Text(
                    text = "Play",
                    style =
                        MaterialTheme.typography.titleMedium,
                    color = Color.White,
                )
            }
        }
    }
}

@Composable
@OptIn(UnstableApi::class)
private fun BannerVideoPreview(
    item: VideoItem,
    player: androidx.media3.common.Player?,
    onStartPreview: (VideoItem) -> Unit,
    onStopPreview: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (player == null) {
        return
    }

    var started by remember(item.id) {
        mutableStateOf(false)
    }

    LaunchedEffect(item.id) {
        kotlinx.coroutines.delay(800L)
        onStartPreview(item)
        started = true
    }

    androidx.compose.runtime.DisposableEffect(item.id) {
        onDispose {
            onStopPreview()
        }
    }

    if (!started) {
        return
    }

    androidx.compose.ui.viewinterop.AndroidView(
        factory = { ctx ->
            (
                android.view.LayoutInflater.from(ctx).inflate(
                    R.layout.nexplay_player_view,
                    null,
                ) as androidx.media3.ui.PlayerView
                ).apply {
                useController = false
                setBackgroundColor(
                    android.graphics.Color.TRANSPARENT,
                )
                setShutterBackgroundColor(
                    android.graphics.Color.TRANSPARENT,
                )
                resizeMode =
                    androidx.media3.ui.AspectRatioFrameLayout
                        .RESIZE_MODE_ZOOM
                this.player = player
            }
        },
        update = { view ->
            if (view.player !== player) {
                view.player = player
            }
        },
        modifier = modifier,
    )
}
