package com.nexplay.app.ui.folders

import androidx.compose.material.icons.filled.Folder
import com.nexplay.app.data.media.MediaLibrarySourceStatus
import com.nexplay.app.data.media.MediaLibraryState
import com.nexplay.app.domain.model.AudioItem
import com.nexplay.app.domain.model.MediaItem
import com.nexplay.app.domain.model.VideoItem
import com.nexplay.app.ui.folders.FolderListItem
import com.nexplay.app.ui.components.formatDurationMs
import com.nexplay.app.ui.components.formatNullableDurationMs

internal fun hasPermissionDenied(
    state: MediaLibraryState,
): Boolean {
    return state.audioStatus ==
            MediaLibrarySourceStatus.PERMISSION_DENIED ||
            state.videoStatus ==
            MediaLibrarySourceStatus.PERMISSION_DENIED
}

internal fun hasScanFailure(
    state: MediaLibraryState,
): Boolean {
    return state.audioStatus ==
            MediaLibrarySourceStatus.FAILED ||
            state.videoStatus ==
            MediaLibrarySourceStatus.FAILED
}

internal fun formatFolderSubtitle(
    item: FolderListItem,
): String {
    return "${item.audioCount} audios \u2022 ${item.videoCount} videos"
}

internal fun formatMediaSubtitle(
    item: MediaItem,
): String {
    return when (item) {
        is AudioItem ->
            item.artist
                ?.trim()
                ?.takeIf(String::isNotEmpty)
                ?: item.folder
                    ?.name
                    ?.trim()
                    ?.takeIf(String::isNotEmpty)
                ?: "Unknown Artist"

        is VideoItem ->
            item.folder
                ?.name
                ?.trim()
                ?.takeIf(String::isNotEmpty)
                ?: "Unknown Folder"
    }
}

internal fun formatMediaDuration(
    durationMs: Long?,
): String? {
    return formatNullableDurationMs(durationMs)
}
