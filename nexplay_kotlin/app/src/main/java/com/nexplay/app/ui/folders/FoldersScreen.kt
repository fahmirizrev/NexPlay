package com.nexplay.app.ui.folders

import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.nexplay.app.data.media.AudioMediaPermission
import com.nexplay.app.data.media.MediaLibraryRepository
import com.nexplay.app.data.media.MediaLibrarySourceStatus
import com.nexplay.app.data.media.VideoMediaPermission
import com.nexplay.app.data.preferences.NexPlayPreferences
import com.nexplay.app.data.preferences.NexPlayPreferencesRepository
import com.nexplay.app.domain.model.FolderInfo
import com.nexplay.app.ui.components.NexPlayAppHeader
import com.nexplay.app.ui.components.NexPlayEmptyState
import com.nexplay.app.ui.components.NexPlayHeaderActionButton
import com.nexplay.app.ui.components.NexPlayLoadingState
import com.nexplay.app.ui.components.NexPlayScrollbar
import com.nexplay.app.ui.components.NexPlaySpacing
import com.nexplay.app.ui.folders.buildFolderListItems
import com.nexplay.app.domain.model.folderKey
import com.nexplay.app.ui.folders.resolveFolderSortConfig
import com.nexplay.app.ui.folders.sortFolderItems
import com.nexplay.app.ui.theme.NexPlayThemeMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.nexplay.app.ui.folders.FolderSortField
import com.nexplay.app.ui.playhub.NexPlayAboutDialog
import com.nexplay.app.ui.shell.NexPlayBottomBarHeight

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FoldersScreen(
    repository: MediaLibraryRepository,
    preferencesRepository:
        NexPlayPreferencesRepository,
    onOpenSearch: () -> Unit,
    onOpenFolder: (FolderInfo) -> Unit,
    themeMode: NexPlayThemeMode,
    onThemeModeSelected:
        (NexPlayThemeMode) -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by repository.state.collectAsState()
    val scope = rememberCoroutineScope()
    val listState =
        rememberLazyListState()
    val context = LocalContext.current
    val activity =
        remember(context) {
            context.findActivity()
        }

    val requiredMediaPermissions =
        remember {
            listOf(
                AudioMediaPermission.requiredPermission(
                    Build.VERSION.SDK_INT,
                ),
                VideoMediaPermission.requiredPermission(
                    Build.VERSION.SDK_INT,
                ),
            )
                .distinct()
        }

    val preferences by
        preferencesRepository
            .preferences
            .collectAsState(
                initial =
                    NexPlayPreferences(),
            )

    val sortConfig =
        preferences
            .resolveFolderSortConfig()

    var isPullRefreshing by remember {
        mutableStateOf(false)
    }

    var hasRequestedMediaPermissions by remember {
        mutableStateOf(false)
    }

    var requiresMediaSettings by remember {
        mutableStateOf(false)
    }

    var showAboutDialog by
        remember {
            mutableStateOf(false)
        }

    val folders =
        sortFolderItems(
            items =
                buildFolderListItems(
                    folders = repository.getFolders(),
                    mediaItems = state.items,
                ),
            config = sortConfig,
        )

    fun missingMediaPermissions(): List<String> {
        return requiredMediaPermissions.filter { permission ->
            ContextCompat.checkSelfPermission(
                context,
                permission,
            ) != PackageManager.PERMISSION_GRANTED
        }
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

    val permissionLauncher =
        rememberLauncherForActivityResult(
            contract =
                ActivityResultContracts.RequestMultiplePermissions(),
        ) {
            val deniedPermissions =
                missingMediaPermissions()

            requiresMediaSettings =
                deniedPermissions.isNotEmpty() &&
                        activity != null &&
                        deniedPermissions.all { permission ->
                            !ActivityCompat
                                .shouldShowRequestPermissionRationale(
                                    activity,
                                    permission,
                                )
                        }

            refreshLibrary()
        }

    fun requestMediaPermissions() {
        val missingPermissions =
            missingMediaPermissions()

        if (missingPermissions.isEmpty()) {
            requiresMediaSettings = false
            refreshLibrary()
            return
        }

        hasRequestedMediaPermissions = true

        permissionLauncher.launch(
            missingPermissions.toTypedArray(),
        )
    }

    fun openMediaSettings() {
        context.startActivity(
            Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            ).apply {
                data =
                    Uri.fromParts(
                        "package",
                        context.packageName,
                        null,
                    )
            },
        )
    }

    LaunchedEffect(
        repository,
        activity,
    ) {
        val currentState =
            repository.state.value

        val requiresInitialScan =
            currentState.audioStatus ==
                    MediaLibrarySourceStatus.NOT_SCANNED ||
                    currentState.videoStatus ==
                    MediaLibrarySourceStatus.NOT_SCANNED

        if (!requiresInitialScan) {
            return@LaunchedEffect
        }

        val missingPermissions =
            missingMediaPermissions()

        if (
            missingPermissions.isNotEmpty() &&
            activity != null &&
            !hasRequestedMediaPermissions
        ) {
            hasRequestedMediaPermissions = true

            permissionLauncher.launch(
                missingPermissions.toTypedArray(),
            )
        } else {
            withContext(Dispatchers.IO) {
                repository.refresh()
            }
        }
    }

    Column(
        modifier = modifier.fillMaxSize(),
    ) {
        NexPlayAppHeader(
            title = "NexPlay",
            subtitle = "Local-first Media Player",
            isPrimaryScreen = true,
            actions = {
                NexPlayHeaderActionButton(
                    icon = Icons.Outlined.Search,
                    contentDescription = "Search",
                    onClick = onOpenSearch,
                )

                Spacer(
                    modifier =
                        Modifier.width(
                            NexPlaySpacing.headerActionGap,
                        ),
                )

                FolderMoreMenu(
                    config = sortConfig,
                    themeMode = themeMode,
                    onThemeModeSelected =
                        onThemeModeSelected,
                    onOpenAbout = {
                        showAboutDialog =
                            true
                    },
                    onSelected = { field ->
                        val nextConfig =
                            sortConfig.toggle(
                                field,
                            )

                        scope.launch {
                            preferencesRepository
                                .setFolderSort(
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
            },
        )

        PullToRefreshBox(
            isRefreshing = isPullRefreshing,
            onRefresh = ::refreshLibrary,
            modifier = Modifier.weight(1f),
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding =
                    PaddingValues(
                        top =
                            NexPlaySpacing
                                .contentPaddingTop,
                        bottom =
                            NexPlaySpacing
                                .contentPaddingBottom +
                                NexPlayBottomBarHeight,
                    ),
            ) {
                when {
                    state.isRefreshing &&
                            folders.isEmpty() -> {
                        item {
                            NexPlayLoadingState()
                        }
                    }

                    folders.isEmpty() &&
                            hasPermissionDenied(state) -> {
                        item {
                            NexPlayEmptyState(
                                icon = Icons.Outlined.Lock,
                                title =
                                    "Media access is not allowed",
                                subtitle =
                                    if (requiresMediaSettings) {
                                        "Media access is blocked. Open system settings to allow audio and video access, then pull to refresh."
                                    } else {
                                        "Allow audio and video access to show your media library."
                                    },
                                actionLabel =
                                    if (requiresMediaSettings) {
                                        "Open settings"
                                    } else {
                                        "Allow access"
                                    },
                                onAction =
                                    if (requiresMediaSettings) {
                                        ::openMediaSettings
                                    } else {
                                        ::requestMediaPermissions
                                    },
                            )
                        }
                    }

                    folders.isEmpty() &&
                            hasScanFailure(state) -> {
                        item {
                            NexPlayEmptyState(
                                icon =
                                    Icons.Outlined.ErrorOutline,
                                title =
                                    "Media scan failed",
                                subtitle =
                                    "Pull to refresh to try scanning the media library again.",
                            )
                        }
                    }

                    folders.isEmpty() -> {
                        item {
                            NexPlayEmptyState(
                                icon =
                                    Icons.Outlined.FolderOpen,
                                title =
                                    "No media folders found yet",
                                subtitle =
                                    "Pull to refresh after granting media access.",
                            )
                        }
                    }

                    else -> {
                        items(
                            items = folders,
                            key = { item ->
                                folderKey(item.folder)
                            },
                        ) { item ->
                            FolderRow(
                                item = item,
                                onClick = {
                                    onOpenFolder(
                                        item.folder,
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
                    Modifier.align(
                        Alignment.CenterEnd,
                    ),
            )
        }
    }

    if (showAboutDialog) {
        NexPlayAboutDialog(
            onDismiss = {
                showAboutDialog =
                    false
            },
        )
    }
}
