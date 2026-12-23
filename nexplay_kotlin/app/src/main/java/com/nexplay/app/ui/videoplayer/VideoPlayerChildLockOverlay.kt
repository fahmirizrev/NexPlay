package com.nexplay.app.ui.videoplayer

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.withTimeoutOrNull

@Composable
internal fun BoxScope.VideoPlayerChildLockOverlay(
    isControlsLocked: Boolean,
    onHoldUnlock: () -> Unit,
) {
    val hapticFeedback =
        LocalHapticFeedback.current

    if (isControlsLocked) {
        Box(
            modifier =
                Modifier
                    .align(
                        Alignment.CenterStart,
                    )
                    .padding(
                        start = 12.dp,
                    )
                    .background(
                        color =
                            Color.Black.copy(
                                alpha = 0.62f,
                            ),
                        shape =
                            RoundedCornerShape(
                                16.dp,
                            ),
                    )
                    .size(
                        48.dp,
                    )
                    .pointerInput(
                        isControlsLocked,
                    ) {
                        detectTapGestures(
                            onPress = {
                                val releasedBeforeTimeout =
                                    withTimeoutOrNull(
                                        ChildLockUnlockHoldMillis,
                                    ) {
                                        tryAwaitRelease()
                                    }

                                if (
                                    releasedBeforeTimeout ==
                                    null &&
                                    isControlsLocked
                                ) {
                                    hapticFeedback
                                        .performHapticFeedback(
                                            HapticFeedbackType
                                                .LongPress,
                                        )

                                    onHoldUnlock()
                                }
                            },
                        )
                    },
            contentAlignment =
                Alignment.Center,
        ) {
            Icon(
                imageVector =
                    Icons.Filled.Lock,
                contentDescription =
                    "Hold to unlock child lock",
                tint = Color.White,
            )
        }
    }
}
