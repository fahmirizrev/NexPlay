package com.nexplay.app.ui.videoplayer

import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.nexplay.app.domain.model.VideoItem

@Composable
internal fun BoxScope.VideoPlayerTopBar(
    areControlsVisible: Boolean,
    isFullscreen: Boolean,
    currentVideo: VideoItem?,
    isMoreMenuOpen: Boolean,
    onBackOrExitFullscreen: () -> Unit,
    onSwitchToAudioOnly: () -> Unit,
    onToggleFullscreen: () -> Unit,
    onMoreMenuOpenChange: (Boolean) -> Unit,
    onShare: () -> Unit,
    onDetails: () -> Unit,
    onChildLock: () -> Unit,
) {
    if (areControlsVisible) {
        Row(
            modifier =
                Modifier
                    .align(
                        Alignment.TopCenter,
                    )
                    .fillMaxWidth()
                    .background(
                        Color.Black.copy(
                            alpha = 0.52f,
                        ),
                    )
                    .padding(
                        horizontal = 8.dp,
                        vertical = 6.dp,
                    ),
            verticalAlignment =
                Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = onBackOrExitFullscreen,
            ) {
                Icon(
                    imageVector =
                        Icons.Filled.ArrowBack,
                    contentDescription =
                        if (isFullscreen) {
                            "Exit fullscreen"
                        } else {
                            "Back"
                        },
                    tint = Color.White,
                )
            }

            Text(
                text =
                    currentVideo
                        ?.title
                        ?.takeIf {
                            it.isNotBlank()
                        }
                        ?: currentVideo
                            ?.displayName
                        ?: "Video",
                modifier =
                    Modifier
                        .weight(1f)
                        .padding(
                            horizontal = 8.dp,
                        )
                        .basicMarquee(
                            iterations =
                                Int.MAX_VALUE,
                        ),
                style =
                    MaterialTheme
                        .typography
                        .titleMedium,
                color = Color.White,
                maxLines = 1,
                overflow =
                    TextOverflow.Clip,
            )

            IconButton(
                onClick =
                    onSwitchToAudioOnly,
            ) {
                Icon(
                    imageVector =
                        Icons.Filled.MusicNote,
                    contentDescription =
                        "Switch to audio only",
                    tint = Color.White,
                )
            }

            IconButton(
                onClick = onToggleFullscreen,
            ) {
                Icon(
                    imageVector =
                        if (isFullscreen) {
                            Icons.Filled
                                .FullscreenExit
                        } else {
                            Icons.Filled
                                .Fullscreen
                        },
                    contentDescription =
                        if (isFullscreen) {
                            "Exit fullscreen"
                        } else {
                            "Fullscreen"
                        },
                    tint = Color.White,
                )
            }

            Box {
                IconButton(
                    onClick = {
                        onMoreMenuOpenChange(
                            !isMoreMenuOpen,
                        )
                    },
                ) {
                    Icon(
                        imageVector =
                            Icons.Filled.MoreVert,
                        contentDescription =
                            "More",
                        tint = Color.White,
                    )
                }

                DropdownMenu(
                    shape = RoundedCornerShape(16.dp),
                    border =
                        BorderStroke(
                            width = 2.dp,
                            color =
                                MaterialTheme.colorScheme
                                    .outlineVariant
                                    .copy(alpha = 0.70f),
                        ),
                    expanded =
                        isMoreMenuOpen,
                    onDismissRequest = {
                        onMoreMenuOpenChange(false)
                    },
                    offset =
                        DpOffset(
                            x = (-92).dp,
                            y = (-8).dp,
                        ),
                ) {
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = "Share",
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector =
                                    Icons.Filled.Share,
                                contentDescription =
                                    null,
                            )
                        },
                        enabled =
                            currentVideo != null,
                        onClick = onShare,
                    )

                    DropdownMenuItem(
                        text = {
                            Text(
                                text = "Details",
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector =
                                    Icons.Filled.Info,
                                contentDescription =
                                    null,
                            )
                        },
                        enabled =
                            currentVideo != null,
                        onClick = onDetails,
                    )

                    if (isFullscreen) {
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text =
                                        "Child lock",
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector =
                                        Icons.Filled.Lock,
                                    contentDescription =
                                        null,
                                )
                            },
                            onClick = onChildLock,
                        )
                    }
                }
            }
        }
    }

}
