package com.nexplay.app.ui.folders

import androidx.compose.material.icons.filled.Folder
import com.nexplay.app.data.media.MediaLibrarySourceStatus
import com.nexplay.app.data.media.MediaLibraryState
import com.nexplay.app.domain.model.AudioItem
import com.nexplay.app.domain.model.MediaItem
import com.nexplay.app.domain.model.VideoItem
import com.nexplay.app.ui.folders.FolderListItem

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
    val resolvedDuration =
        durationMs
            ?.takeIf { duration ->
                duration > 0L
            }
            ?: return null

    val totalSeconds =
        resolvedDuration / 1_000L

    val hours =
        totalSeconds / 3_600L

    val minutes =
        (totalSeconds % 3_600L) / 60L

    val seconds =
        totalSeconds % 60L

    return if (hours > 0L) {
        "$hours:" +
                minutes
                    .toString()
                    .padStart(2, '0') +
                ":" +
                seconds
                    .toString()
                    .padStart(2, '0')
    } else {
        "$minutes:" +
                seconds
                    .toString()
                    .padStart(2, '0')
    }
}
