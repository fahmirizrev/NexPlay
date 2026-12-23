package com.nexplay.app.ui.audioplayer

import com.nexplay.app.domain.model.AudioItem
import com.nexplay.app.domain.model.MediaItem
import com.nexplay.app.domain.model.VideoItem
import java.util.Locale

internal fun playerDisplayTitle(
    item: MediaItem,
): String {
    return when (item) {
        is AudioItem ->
            audioDisplayTitle(
                item,
            )

        is VideoItem ->
            item.title
                .cleanOrNull()
                ?: item.displayName
                    .cleanOrNull()
                    ?.substringBeforeLast(
                        delimiter = ".",
                        missingDelimiterValue =
                            item.displayName,
                    )
                    ?.trim()
                    ?.takeIf {
                        it.isNotEmpty()
                    }
                ?: item.id
    }
}

internal fun audioDisplayTitle(
    item: AudioItem,
): String {
    val title =
        item.title.cleanOrNull()

    val filename =
        item.displayName
            .cleanOrNull()

    if (
        title != null &&
        filename != null &&
        !title.equals(
            filename,
            ignoreCase = true,
        )
    ) {
        return title
    }

    val fallback =
        filename
            ?.substringBeforeLast(
                delimiter = ".",
                missingDelimiterValue =
                    filename,
            )
            ?.trim()
            ?.takeIf {
                it.isNotEmpty()
            }

    return fallback
        ?: title
        ?: item.id
}

internal fun String?.cleanOrNull():
        String? {
    return this
        ?.trim()
        ?.takeIf {
            it.isNotEmpty()
        }
}

internal fun formatPlaybackTime(
    milliseconds: Long,
): String {
    val totalSeconds =
        milliseconds
            .coerceAtLeast(0L) /
                1_000L

    val hours =
        totalSeconds /
                3_600L

    val minutes =
        (
                totalSeconds %
                        3_600L
                ) /
                60L

    val seconds =
        totalSeconds %
                60L

    return if (hours > 0L) {
        String.format(
            Locale.US,
            "%d:%02d:%02d",
            hours,
            minutes,
            seconds,
        )
    } else {
        String.format(
            Locale.US,
            "%d:%02d",
            minutes,
            seconds,
        )
    }
}
