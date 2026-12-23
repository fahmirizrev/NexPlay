package com.nexplay.app.ui.search

import androidx.compose.foundation.lazy.items
import com.nexplay.app.domain.model.AudioItem
import com.nexplay.app.domain.model.MediaItem
import com.nexplay.app.domain.model.VideoItem

internal fun filterSearchResults(
    items: List<MediaItem>,
    query: String,
): List<MediaItem> {
    val normalizedQuery =
        query
            .trim()
            .lowercase()

    if (normalizedQuery.isEmpty()) {
        return emptyList()
    }

    return items.filter { item ->
        val searchableValues =
            when (item) {
                is AudioItem ->
                    listOf(
                        item.title,
                        item.displayName,
                        item.artist,
                        item.album,
                        item.folder?.name,
                    )

                is VideoItem ->
                    listOf(
                        item.title,
                        item.displayName,
                        item.folder?.name,
                    )
            }

        searchableValues.any { value ->
            value
                ?.lowercase()
                ?.contains(normalizedQuery)
                ?: false
        }
    }
}

internal fun searchResultSubtitle(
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

internal fun formatSearchResultDuration(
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
