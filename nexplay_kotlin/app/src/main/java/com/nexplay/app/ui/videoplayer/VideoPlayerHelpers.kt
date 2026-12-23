package com.nexplay.app.ui.videoplayer

import android.app.Activity
import android.app.ActivityManager
import android.content.Context
import android.content.ContextWrapper
import com.nexplay.app.ui.components.formatDurationMs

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
    return formatDurationMs(
        durationMs = positionMs,
        padMinutes = true,
    )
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
