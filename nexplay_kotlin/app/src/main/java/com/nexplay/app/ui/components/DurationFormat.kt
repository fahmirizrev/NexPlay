package com.nexplay.app.ui.components

import java.util.Locale

internal fun formatDurationMs(
    durationMs: Long,
    padMinutes: Boolean = false,
): String {
    val totalSeconds =
        durationMs
            .coerceAtLeast(0L) / 1_000L

    val hours = totalSeconds / 3_600L
    val minutes =
        (totalSeconds % 3_600L) / 60L
    val seconds = totalSeconds % 60L

    return when {
        hours > 0L ->
            String.format(
                Locale.US,
                "%d:%02d:%02d",
                hours,
                minutes,
                seconds,
            )

        padMinutes ->
            String.format(
                Locale.US,
                "%02d:%02d",
                minutes,
                seconds,
            )

        else ->
            String.format(
                Locale.US,
                "%d:%02d",
                minutes,
                seconds,
            )
    }
}

internal fun formatNullableDurationMs(
    durationMs: Long?,
): String? {
    val resolvedDuration =
        durationMs
            ?.takeIf { duration ->
                duration > 0L
            }
            ?: return null

    return formatDurationMs(resolvedDuration)
}
