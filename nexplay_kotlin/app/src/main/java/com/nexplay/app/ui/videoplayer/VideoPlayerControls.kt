package com.nexplay.app.ui.videoplayer

import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
internal fun VideoPlayerControlButton(
    enabled: Boolean,
    icon:
    androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    prominent: Boolean = false,
) {
    IconButton(
        onClick = onClick,
        enabled = enabled,
        modifier =
            Modifier.size(
                if (prominent) {
                    60.dp
                } else {
                    50.dp
                },
            ),
    ) {
        Icon(
            imageVector = icon,
            contentDescription =
                contentDescription,
            modifier =
                Modifier.size(
                    if (prominent) {
                        40.dp
                    } else {
                        30.dp
                    },
                ),
            tint =
                if (enabled) {
                    Color.White
                } else {
                    Color.White.copy(
                        alpha = 0.34f,
                    )
                },
        )
    }
}

internal const val VideoControlsAutoHideMillis =
    3_000L

internal const val ChildLockUnlockHoldMillis =
    2_000L
