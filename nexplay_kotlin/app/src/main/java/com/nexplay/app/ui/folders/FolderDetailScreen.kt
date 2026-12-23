package com.nexplay.app.ui.folders

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.PlaylistAdd
import androidx.compose.material.icons.outlined.FolderOff
import androidx.compose.material.icons.outlined.PermMedia
import androidx.compose.material.icons.outlined.SelectAll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nexplay.app.data.media.MediaLibraryRepository
import com.nexplay.app.data.playlist.PlaylistRepository
import com.nexplay.app.data.preferences.NexPlayPreferences
import com.nexplay.app.data.preferences.NexPlayPreferencesRepository
import com.nexplay.app.domain.model.AudioItem
import com.nexplay.app.domain.model.FolderInfo
import com.nexplay.app.domain.model.MediaItem
import com.nexplay.app.domain.model.VideoItem
import com.nexplay.app.ui.components.NexPlayAppHeader
import com.nexplay.app.ui.components.NexPlayEmptyState
import com.nexplay.app.ui.components.NexPlayHeaderActionButton
import com.nexplay.app.ui.components.NexPlayLoadingState
import com.nexplay.app.ui.components.NexPlayScrollbar
import com.nexplay.app.ui.components.NexPlaySpacing
import com.nexplay.app.ui.folders.buildFolderListItems
import com.nexplay.app.domain.model.folderKey
import com.nexplay.app.ui.playlist.AddToPlaylistSheet
import com.nexplay.app.ui.folders.resolveMediaSortConfig
import com.nexplay.app.ui.folders.sortMediaItems
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.nexplay.app.ui.folders.FolderListItem
import com.nexplay.app.ui.folders.MediaSortField

internal val FolderDetailSelectionActionBarHeight =
    64.dp

@OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalFoundationApi::class,
)
@Composable
fun FolderDetailScreen(
    repository: MediaLibraryRepository,
    playlistRepository:
        PlaylistRepository,
    preferencesRepository:
        NexPlayPreferencesRepository,
    folder: FolderInfo?,
    currentMediaUri: String?,
    onBack: () -> Unit,
    onSelectionModeChanged:
        (Boolean) -> Unit,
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
    val scope = rememberCoroutineScope()
    val listState =
        rememberLazyListState()

    val preferences by
        preferencesRepository
            .preferences
            .collectAsState(
                initial =
                    NexPlayPreferences(),
            )

    val sortConfig =
        preferences
            .resolveMediaSortConfig()

    var isPullRefreshing by remember {
        mutableStateOf(false)
    }

    var selectedMediaUris by
        remember(folder) {
            mutableStateOf<Set<String>>(
                emptySet(),
            )
        }

    var isAddToPlaylistOpen by
        remember {
            mutableStateOf(false)
        }

    val folderItems =
        buildFolderListItems(
            folders = repository.getFolders(),
            mediaItems = state.items,
        )

    val resolvedFolder =
        folder?.let { selectedFolder ->
            folderItems.firstOrNull { item ->
                folderKey(item.folder) ==
                        folderKey(selectedFolder)
            }
        }

    val mediaItems =
        sortMediaItems(
            items =
                resolvedFolder
                    ?.folder
                    ?.let(
                        repository::getMediaInFolder,
                    )
                    .orEmpty(),
            config = sortConfig,
        )

    val isSelectionMode =
        selectedMediaUris.isNotEmpty()

    val selectedItems =
        mediaItems.filter { item ->
            item.uri in
                selectedMediaUris
        }

    val areAllItemsSelected =
        mediaItems.isNotEmpty() &&
            selectedItems.size ==
            mediaItems.size

    fun updateSelection(
        nextSelection:
            Set<String>,
    ) {
        selectedMediaUris =
            nextSelection

        onSelectionModeChanged(
            nextSelection
                .isNotEmpty(),
        )
    }

    fun toggleSelection(
        item: MediaItem,
    ) {
        val nextSelection =
            selectedMediaUris
                .toMutableSet()

        if (
            !nextSelection.add(
                item.uri,
            )
        ) {
            nextSelection.remove(
                item.uri,
            )
        }

        updateSelection(
            nextSelection,
        )
    }

    fun selectAll() {
        updateSelection(
            mediaItems
                .map(
                    MediaItem::uri,
                )
                .toSet(),
        )
    }

    fun clearSelection() {
        updateSelection(
            emptySet(),
        )
    }

    DisposableEffect(Unit) {
        onDispose {
            onSelectionModeChanged(
                false,
            )
        }
    }

    BackHandler(
        enabled = isSelectionMode,
    ) {
        clearSelection()
    }

    fun refreshLibrary() {
        scope.launch {
            isPullRefreshing = true

            try {
                withContext(Dispatchers.IO) {
                    repository.refresh()
                }
            } finally {
                isPullRefreshing = false
            }
        }
    }

    Column(
        modifier = modifier.fillMaxSize(),
    ) {
        NexPlayAppHeader(
            title =
                resolvedFolder
                    ?.folder
                    ?.name
                    ?: "Folder not found",
            subtitle =
                resolvedFolder
                    ?.let(::formatFolderSubtitle)
                    ?: "Pull to refresh",
            onBack =
                if (isSelectionMode) {
                    ::clearSelection
                } else {
                    onBack
                },
            actions = {
                if (isSelectionMode) {
                    NexPlayHeaderActionButton(
                        icon =
                            if (
                                areAllItemsSelected
                            ) {
                                Icons.Filled
                                    .CheckCircle
                            } else {
                                Icons.Outlined
                                    .SelectAll
                            },
                        contentDescription =
                            if (
                                areAllItemsSelected
                            ) {
                                "Deselect all"
                            } else {
                                "Select all"
                            },
                        onClick =
                            if (
                                areAllItemsSelected
                            ) {
                                ::clearSelection
                            } else {
                                ::selectAll
                            },
                    )
                } else {
                    MediaSortMenu(
                        config = sortConfig,
                        onSelected = { field ->
                            val nextConfig =
                                sortConfig.toggle(
                                    field,
                                )

                            scope.launch {
                                preferencesRepository
                                    .setMediaSort(
                                        fieldName =
                                            nextConfig
                                                .field
                                                .name,
                                        directionName =
                                            nextConfig
                                                .direction
                                                .name,
                                    )
                            }
                        },
                    )
                }
            },
        )

        Box(
            modifier =
                Modifier.weight(1f),
        ) {
            PullToRefreshBox(
                isRefreshing =
                    isPullRefreshing,
                onRefresh =
                    ::refreshLibrary,
                modifier =
                    Modifier.fillMaxSize(),
            ) {
                LazyColumn(
                    state = listState,
                    modifier =
                        Modifier.fillMaxSize(),
                    contentPadding =
                        PaddingValues(
                            top =
                                NexPlaySpacing
                                    .contentPaddingTop,
                            bottom =
                                NexPlaySpacing
                                    .contentPaddingBottom +
                                    if (
                                        isSelectionMode
                                    ) {
                                        FolderDetailSelectionActionBarHeight
                                    } else {
                                        0.dp
                                    },
                        ),
                ) {
                when {
                    state.isRefreshing &&
                            mediaItems.isEmpty() -> {
                        item {
                            NexPlayLoadingState()
                        }
                    }

                    resolvedFolder == null -> {
                        item {
                            NexPlayEmptyState(
                                icon =
                                    Icons.Outlined.FolderOff,
                                title =
                                    "Folder is no longer available",
                                subtitle =
                                    "Pull to refresh the media library.",
                            )
                        }
                    }

                    mediaItems.isEmpty() -> {
                        item {
                            NexPlayEmptyState(
                                icon =
                                    Icons.Outlined.PermMedia,
                                title =
                                    "No media in this folder",
                                subtitle =
                                    "Pull to refresh if files were recently added.",
                            )
                        }
                    }

                    else -> {
                        items(
                            items = mediaItems,
                            key = MediaItem::uri,
                        ) { item ->
                            MediaRow(
                                item = item,
                                isCurrent =
                                    item.uri ==
                                        currentMediaUri,
                                isSelectionMode =
                                    isSelectionMode,
                                isSelected =
                                    item.uri in
                                        selectedMediaUris,
                                onClick = {
                                    if (
                                        isSelectionMode
                                    ) {
                                        toggleSelection(
                                            item,
                                        )
                                    } else {
                                        when (item) {
                                            is AudioItem ->
                                                onPlayAudio(
                                                    item,
                                                    mediaItems,
                                                )

                                            is VideoItem ->
                                                onPlayVideo(
                                                    item,
                                                    mediaItems,
                                                )
                                        }
                                    }
                                },
                                onLongClick = {
                                    toggleSelection(
                                        item,
                                    )
                                },
                            )
                        }
                    }
                }
            }

            NexPlayScrollbar(
                listState = listState,
                modifier =
                    Modifier
                        .align(
                            Alignment.CenterEnd,
                        )
                        .padding(
                            bottom =
                                if (
                                    isSelectionMode
                                ) {
                                    FolderDetailSelectionActionBarHeight
                                } else {
                                    0.dp
                                },
                        ),
            )
        }

            if (isSelectionMode) {
                FolderDetailSelectionActionBar(
                    selectedCount =
                        selectedItems.size,
                    onAdd = {
                        if (
                            selectedItems
                                .isNotEmpty()
                        ) {
                            isAddToPlaylistOpen =
                                true
                        }
                    },
                    onClear =
                        ::clearSelection,
                    modifier =
                        Modifier.align(
                            Alignment.BottomCenter,
                        ),
                )
            }
        }
    }

    if (isAddToPlaylistOpen) {
        AddToPlaylistSheet(
            playlistRepository =
                playlistRepository,
            mediaItems =
                selectedItems,
            onDismiss = {
                isAddToPlaylistOpen =
                    false
                clearSelection()
            },
        )
    }
}

@Composable
internal fun FolderDetailSelectionActionBar(
    selectedCount: Int,
    onAdd: () -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier =
            modifier
                .fillMaxWidth()
                .height(
                    FolderDetailSelectionActionBarHeight,
                ),
        color =
            MaterialTheme
                .colorScheme
                .background,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
    ) {
        Row(
            modifier =
                Modifier.padding(
                    horizontal =
                        NexPlaySpacing
                            .screenPaddingX,
                ),
            verticalAlignment =
                Alignment.CenterVertically,
        ) {
            Text(
                text =
                    "$selectedCount selected",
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
                        .onBackground,
            )

            TextButton(
                onClick = onAdd,
                enabled =
                    selectedCount > 0,
            ) {
                Icon(
                    imageVector =
                        Icons.Filled
                            .PlaylistAdd,
                    contentDescription =
                        null,
                )

                Spacer(
                    modifier =
                        Modifier.width(
                            6.dp,
                        ),
                )

                Text(
                    text = "Add",
                )
            }

            IconButton(
                onClick = onClear,
            ) {
                Icon(
                    imageVector =
                        Icons.Filled.Close,
                    contentDescription =
                        "Clear selection",
                )
            }
        }
    }
}
