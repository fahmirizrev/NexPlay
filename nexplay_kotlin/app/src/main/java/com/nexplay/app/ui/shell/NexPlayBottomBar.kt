package com.nexplay.app.ui.shell

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.automirrored.outlined.QueueMusic
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.nexplay.app.ui.components.NexPlaySpacing
import androidx.compose.material.icons.rounded.Home

@Composable
internal fun NexPlayBottomBarLayer(
    visible: Boolean,
    currentTab: NexPlayRootTab,
    onHomeSelected: () -> Unit,
    onFoldersSelected: () -> Unit,
    onPlayhubSelected: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter =
            slideInVertically(
                animationSpec =
                    tween(
                        NexPlayBottomBarMotionDurationMillis,
                    ),
                initialOffsetY = { it },
            ),
        exit =
            slideOutVertically(
                animationSpec =
                    tween(
                        NexPlayBottomBarMotionDurationMillis,
                    ),
                targetOffsetY = { it },
            ),
    ) {
        NexPlayBottomBar(
            currentTab = currentTab,
            onHomeSelected = onHomeSelected,
            onFoldersSelected = onFoldersSelected,
            onPlayhubSelected = onPlayhubSelected,
        )
    }
}

@Composable
internal fun NexPlayBottomBar(
    currentTab: NexPlayRootTab,
    onHomeSelected: () -> Unit,
    onFoldersSelected: () -> Unit,
    onPlayhubSelected: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(NexPlayBottomBarHeight)
            .padding(
                horizontal =
                    NexPlaySpacing.screenPaddingX,
                vertical = 8.dp,
            ),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(NexPlayBottomBarSurfaceHeight),
            shape = MaterialTheme.shapes.large,
            color =
                MaterialTheme.colorScheme.background,
            border =
                BorderStroke(
                    width = 2.dp,
                    color =
                        MaterialTheme.colorScheme.outlineVariant.copy(
                            alpha = 0.70f,
                        ),
                ),
            tonalElevation = 0.dp,
            shadowElevation = 0.dp,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .selectableGroup(),
                verticalAlignment =
                    Alignment.CenterVertically,
            ) {
                NexPlayBottomBarItem(
                    label = "Home",
                    icon = Icons.Rounded.Home,
                    selectedIcon = Icons.Rounded.Home,
                    selected =
                        currentTab ==
                                NexPlayRootTab.HOME,
                    modifier = Modifier.weight(1f),
                    onClick = onHomeSelected,
                )

                NexPlayBottomBarItem(
                    label = "Folders",
                    icon = Icons.Outlined.Folder,
                    selectedIcon = Icons.Filled.Folder,
                    selected =
                        currentTab ==
                                NexPlayRootTab.FOLDERS,
                    modifier = Modifier.weight(1f),
                    onClick = onFoldersSelected,
                )

                NexPlayBottomBarItem(
                    label = "Playhub",
                    icon =
                        Icons.AutoMirrored.Outlined.QueueMusic,
                    selectedIcon =
                        Icons.AutoMirrored.Filled.QueueMusic,
                    selected =
                        currentTab ==
                                NexPlayRootTab.PLAYHUB,
                    modifier = Modifier.weight(1f),
                    onClick = onPlayhubSelected,
                )
            }
        }
    }
}

@Composable
internal fun NexPlayBottomBarItem(
    label: String,
    icon: ImageVector,
    selectedIcon: ImageVector,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val color by animateColorAsState(
        targetValue =
            if (selected) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
        label = "bottom-bar-item-color",
    )


    Column(
        modifier = modifier
            .fillMaxHeight()
            .selectable(
                selected = selected,
                onClick = onClick,
                role = Role.Tab,
                interactionSource =
                    remember {
                        MutableInteractionSource()
                    },
                indication = null,
            ),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment =
            Alignment.CenterHorizontally,
    ) {
        Box(
            modifier =
                Modifier
                    .width(48.dp)
                    .height(48.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                horizontalAlignment =
                    Alignment.CenterHorizontally,
            ) {
                Icon(
                    imageVector =
                        if (selected) {
                            selectedIcon
                        } else {
                            icon
                        },
                    contentDescription = null,
                    modifier = Modifier.size(28.dp),
                    tint = color,
                )

            }
        }
    }
}

@Composable
internal fun NexPlayDock(
    showMiniPlayer: Boolean,
    showTabs: Boolean,
    visibleByScroll: Boolean = true,
    currentTab: NexPlayRootTab,
    onHomeSelected: () -> Unit,
    onFoldersSelected: () -> Unit,
    onPlayhubSelected: () -> Unit,
    modifier: Modifier = Modifier,
    onDockDrag: (Float?) -> Unit = {},
    onDockRelease: (Float) -> Unit = {},
    miniPlayer: @Composable () -> Unit,
) {
    AnimatedVisibility(
        visible =
            (showMiniPlayer || showTabs) &&
                visibleByScroll,
        modifier = modifier,
        enter =
            slideInVertically(
                animationSpec =
                    tween(
                        NexPlayBottomBarMotionDurationMillis,
                    ),
                initialOffsetY = { it },
            ) + fadeIn(),
        exit =
            slideOutVertically(
                animationSpec =
                    tween(
                        NexPlayBottomBarMotionDurationMillis,
                    ),
                targetOffsetY = { it },
            ) + fadeOut(),
    ) {
        Surface(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal =
                            NexPlaySpacing.screenPaddingX,
                        vertical = 8.dp,
                    )
                    .pointerInput(currentTab) {
                        awaitPointerEventScope {
                            while (true) {
                                val down =
                                    awaitPointerEvent()
                                        .changes
                                        .firstOrNull {
                                            it.pressed
                                        }
                                if (down == null) {
                                    continue
                                }
                                val width =
                                    size.width.toFloat()
                                fun progress(
                                    x: Float,
                                ): Float =
                                    ((x / width) * 3f - 0.5f)
                                        .coerceIn(0f, 2f)
                                var last =
                                    progress(
                                        down.position.x,
                                    )
                                var moved = false
                                while (true) {
                                    val event =
                                        awaitPointerEvent()
                                    val change =
                                        event.changes
                                            .firstOrNull()
                                            ?: break
                                    if (!change.pressed) {
                                        if (moved) {
                                            onDockRelease(
                                                last,
                                            )
                                        }
                                        onDockDrag(null)
                                        break
                                    }
                                    val next =
                                        progress(
                                            change.position.x,
                                        )
                                    if (
                                        kotlin.math.abs(
                                            next - last,
                                        ) > 0.01f
                                    ) {
                                        moved = true
                                    }
                                    last = next
                                    if (moved) {
                                        change.consume()
                                        onDockDrag(last)
                                    }
                                }
                            }
                        }
                    },
            shape = MaterialTheme.shapes.large,
            color =
                MaterialTheme.colorScheme.background,
            border =
                BorderStroke(
                    width = 2.dp,
                    color =
                        MaterialTheme.colorScheme
                            .outlineVariant
                            .copy(alpha = 0.70f),
                ),
            tonalElevation = 0.dp,
            shadowElevation = 0.dp,
        ) {
            Column(
                modifier =
                    Modifier.animateContentSize(
                        animationSpec =
                            spring(
                                dampingRatio =
                                    Spring.DampingRatioLowBouncy,
                                stiffness =
                                    Spring.StiffnessMediumLow,
                            ),
                    ),
            ) {
                AnimatedVisibility(
                    visible = showMiniPlayer,
                    enter =
                        expandVertically(
                            animationSpec =
                                spring(
                                    dampingRatio =
                                        Spring.DampingRatioLowBouncy,
                                    stiffness =
                                        Spring.StiffnessMediumLow,
                                ),
                        ) + fadeIn(),
                    exit =
                        shrinkVertically(
                            animationSpec =
                                spring(
                                    dampingRatio =
                                        Spring.DampingRatioNoBouncy,
                                    stiffness =
                                        Spring.StiffnessMedium,
                                ),
                        ) + fadeOut(),
                ) {
                    miniPlayer()
                }

                AnimatedVisibility(
                    visible = showTabs,
                    enter =
                        expandVertically() + fadeIn(),
                    exit =
                        shrinkVertically() + fadeOut(),
                ) {
                    Row(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .height(
                                    NexPlayBottomBarSurfaceHeight,
                                )
                                .selectableGroup(),
                        verticalAlignment =
                            Alignment.CenterVertically,
                    ) {
                        NexPlayBottomBarItem(
                            label = "Home",
                            icon = Icons.Rounded.Home,
                            selectedIcon = Icons.Rounded.Home,
                            selected =
                                currentTab ==
                                        NexPlayRootTab.HOME,
                            modifier = Modifier.weight(1f),
                            onClick = onHomeSelected,
                        )

                        NexPlayBottomBarItem(
                            label = "Folders",
                            icon = Icons.Outlined.Folder,
                            selectedIcon = Icons.Filled.Folder,
                            selected =
                                currentTab ==
                                        NexPlayRootTab.FOLDERS,
                            modifier = Modifier.weight(1f),
                            onClick = onFoldersSelected,
                        )

                        NexPlayBottomBarItem(
                            label = "Playhub",
                            icon =
                                Icons.AutoMirrored
                                    .Outlined.QueueMusic,
                            selectedIcon =
                                Icons.AutoMirrored
                                    .Filled.QueueMusic,
                            selected =
                                currentTab ==
                                        NexPlayRootTab.PLAYHUB,
                            modifier = Modifier.weight(1f),
                            onClick = onPlayhubSelected,
                        )
                    }
                }
            }
        }
    }
}
