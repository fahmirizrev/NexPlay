package com.nexplay.app.ui.videoplayer

import android.app.Activity
import android.app.ActivityManager
import android.content.Context
import android.content.ContextWrapper

internal fun Activity.stopLockTaskIfActive() {
    val activityManager =
        getSystemService(
            ActivityManager::class.java,
        )

    if (
        activityManager
            .lockTaskModeState !=
        ActivityManager.LOCK_TASK_MODE_NONE
    ) {
        stopLockTask()
    }
}

internal fun formatVideoPlayerTime(
    positionMs: Long,
): String {
    val totalSeconds =
        positionMs
            .coerceAtLeast(0L) /
                1_000L

    val hours =
        totalSeconds / 3_600L

    val minutes =
        (totalSeconds % 3_600L) /
                60L

    val seconds =
        totalSeconds % 60L

    return if (hours > 0L) {
        "%d:%02d:%02d".format(
            hours,
            minutes,
            seconds,
        )
    } else {
        "%02d:%02d".format(
            minutes,
            seconds,
        )
    }
}

internal tailrec fun Context.findVideoPlayerActivity():
        Activity? {
    return when (this) {
        is Activity ->
            this

        is ContextWrapper ->
            baseContext
                .findVideoPlayerActivity()

        else ->
            null
    }
}
