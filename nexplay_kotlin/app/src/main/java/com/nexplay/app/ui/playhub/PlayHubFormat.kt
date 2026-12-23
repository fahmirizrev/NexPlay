package com.nexplay.app.ui.playhub

import com.nexplay.app.domain.model.AudioItem
import com.nexplay.app.domain.model.MediaItem
import com.nexplay.app.domain.model.VideoItem
import com.nexplay.app.ui.components.formatDurationMs

internal fun clampPlayHubPosition(
    positionMs: Long,
    durationMs: Long,
): Long {
    if (durationMs <= 0L) {
        return positionMs.coerceAtLeast(0L)
    }

    return positionMs.coerceIn(
        0L,
        durationMs,
    )
}

internal fun playHubProgressRatio(
    positionMs: Long,
    durationMs: Long,
): Float {
    if (durationMs <= 0L) {
        return 0f
    }

    return (
        clampPlayHubPosition(
            positionMs = positionMs,
            durationMs = durationMs,
        ).toFloat() /
            durationMs.toFloat()
    )
        .coerceIn(
            0f,
            1f,
        )
}

internal fun playHubDisplayTitle(
    item: MediaItem,
): String {
    return item.title
        .trim()
        .takeIf(String::isNotEmpty)
        ?: item.displayName
            .trim()
            .takeIf(String::isNotEmpty)
            ?.substringBeforeLast(
                delimiter = ".",
                missingDelimiterValue =
                    item.displayName,
            )
        ?: item.id
}

internal fun playHubArtistLabel(
    item: MediaItem,
): String {
    return when (item) {
        is AudioItem ->
            item.artist
                ?.trim()
                ?.takeIf(String::isNotEmpty)
                ?: "Unknown Artist"

        is VideoItem ->
            "Video"
    }
}

internal fun playHubAlbumOrSourceLabel(
    item: MediaItem,
): String {
    return when (item) {
        is AudioItem ->
            item.album
                ?.trim()
                ?.takeIf(String::isNotEmpty)
                ?: item.folder
                    ?.name
                    ?.trim()
                    ?.takeIf(String::isNotEmpty)
                ?: "Unknown Album"

        is VideoItem ->
            item.folder
                ?.name
                ?.trim()
                ?.takeIf(String::isNotEmpty)
                ?: "Unknown Folder"
    }
}

internal fun formatPlayHubDuration(
    durationMs: Long,
): String {
    return formatDurationMs(durationMs)
}
