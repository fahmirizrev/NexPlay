package com.nexplay.app.ui.audioplayer

import com.nexplay.app.domain.model.AudioItem
import com.nexplay.app.domain.model.MediaItem
import com.nexplay.app.domain.model.VideoItem
import com.nexplay.app.ui.components.formatDurationMs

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
    return formatDurationMs(milliseconds)
}
