package com.nexplay.app.ui.folders

import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.SortByAlpha
import androidx.compose.material.icons.outlined.BrightnessAuto
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.nexplay.app.ui.components.NexPlayHeaderActionButton
import com.nexplay.app.ui.components.NexPlaySpacing
import com.nexplay.app.ui.folders.folderSortLabel
import com.nexplay.app.ui.folders.mediaSortLabel
import com.nexplay.app.ui.theme.NexPlayThemeMode
import com.nexplay.app.ui.folders.FolderSortField
import com.nexplay.app.ui.folders.MediaSortField
import com.nexplay.app.ui.folders.SortConfig
import com.nexplay.app.ui.folders.SortDirection

@Composable
internal fun FolderMoreMenu(
    config: SortConfig<FolderSortField>,
    themeMode: NexPlayThemeMode,
    onThemeModeSelected:
        (NexPlayThemeMode) -> Unit,
    onOpenAbout: () -> Unit,
    onSelected: (FolderSortField) -> Unit,
) {
    var expanded by remember {
        mutableStateOf(false)
    }

    Box(
        modifier =
            Modifier.size(
                NexPlaySpacing.headerIconButtonSize,
            ),
    ) {
        NexPlayHeaderActionButton(
            icon = Icons.Filled.MoreVert,
            contentDescription = "More menu",
            onClick = {
                expanded = !expanded
            },
        )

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
            expanded = expanded,
            onDismissRequest = {
                expanded = false
            },
            modifier =
                Modifier
                    .width(
                        224.dp,
                    )
                    .clip(
                        RoundedCornerShape(
                            16.dp,
                        ),
                    ),
            offset =
                DpOffset(
                    x = (-204).dp,
                    y = (-8).dp,
                ),
            containerColor =
                MaterialTheme
                    .colorScheme
                    .surface,
            tonalElevation = 0.dp,
            shadowElevation = 0.dp,
        ) {
            Spacer(
                modifier =
                    Modifier.height(
                        8.dp,
                    ),
            )

            FolderSortField.entries.forEach { field ->
                SortMenuItem(
                    label =
                        folderSortLabel(
                            field,
                        ),
                    isActive =
                        config.field ==
                                field,
                    direction =
                        config.direction,
                    onClick = {
                        onSelected(field)
                        expanded = false
                    },
                )
            }


            DropdownMenuItem(
                text = {
                    Text(
                        text = "About NexPlay",
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector =
                            Icons.Outlined.Info,
                        contentDescription =
                            null,
                    )
                },
                onClick = {
                    expanded = false
                    onOpenAbout()
                },
                modifier =
                    Modifier
                        .padding(
                            horizontal = 8.dp,
                            vertical = 3.dp,
                        )
                        .height(
                            48.dp,
                        )
                        .clip(
                            RoundedCornerShape(
                                16.dp,
                            ),
                        )
                        .background(
                            Color.Transparent,
                        ),
                contentPadding =
                    PaddingValues(
                        horizontal = 18.dp,
                    ),
            )

            androidx.compose.material3.HorizontalDivider(
                modifier =
                    Modifier.padding(
                        horizontal = 16.dp,
                        vertical = 4.dp,
                    ),
                color =
                    MaterialTheme
                        .colorScheme
                        .outlineVariant
                        .copy(alpha = 0.85f),
            )

            val themeOptions =
                listOf(
                    Triple(
                        NexPlayThemeMode.SYSTEM,
                        Icons.Outlined.BrightnessAuto,
                        "System theme",
                    ),
                    Triple(
                        NexPlayThemeMode.DARK,
                        Icons.Outlined.DarkMode,
                        "Dark theme",
                    ),
                    Triple(
                        NexPlayThemeMode.LIGHT,
                        Icons.Outlined.LightMode,
                        "Light theme",
                    ),
                )

            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = 8.dp,
                            vertical = 3.dp,
                        )
                        .clip(
                            RoundedCornerShape(16.dp),
                        )
                        .background(
                            Color.Transparent,
                        )
                        .padding(
                            horizontal = 10.dp,
                            vertical = 6.dp,
                        ),
                horizontalArrangement =
                    Arrangement.SpaceEvenly,
            ) {
                themeOptions.forEach {
                        (
                            mode,
                            icon,
                            description,
                        ) ->
                    val isSelected =
                        themeMode == mode

                    Surface(
                        modifier =
                            Modifier.size(
                                48.dp,
                            ),
                        shape =
                            RoundedCornerShape(
                                16.dp,
                            ),
                        color =
                            if (isSelected) {
                                MaterialTheme
                                    .colorScheme
                                    .primary
                            } else {
                                Color.Transparent
                            },
                        tonalElevation = 0.dp,
                        shadowElevation = 0.dp,
                    ) {
                        IconButton(
                            onClick = {
                                onThemeModeSelected(
                                    mode,
                                )
                                expanded = false
                            },
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription =
                                    description,
                                tint =
                                    if (isSelected) {
                                        MaterialTheme
                                            .colorScheme
                                            .onPrimary
                                    } else {
                                        MaterialTheme
                                            .colorScheme
                                            .onSurfaceVariant
                                    },
                            )
                        }
                    }
                }
            }


            Spacer(
                modifier =
                    Modifier.height(
                        8.dp,
                    ),
            )
        }
    }
}

@Composable
internal fun MediaSortMenu(
    config: SortConfig<MediaSortField>,
    onSelected: (MediaSortField) -> Unit,
) {
    var expanded by remember {
        mutableStateOf(false)
    }

    Box(
        modifier =
            Modifier.size(
                NexPlaySpacing.headerIconButtonSize,
            ),
    ) {
        NexPlayHeaderActionButton(
            icon = Icons.Filled.MoreVert,
            contentDescription = "More menu",
            onClick = {
                expanded = !expanded
            },
        )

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
            expanded = expanded,
            onDismissRequest = {
                expanded = false
            },
            modifier = Modifier
                .width(208.dp)
                .clip(
                    RoundedCornerShape(16.dp),
                ),
            offset = DpOffset(
                x = (-188).dp,
                y = (-8).dp,
            ),
            containerColor =
                MaterialTheme.colorScheme.surface,
            tonalElevation = 0.dp,
            shadowElevation = 4.dp,
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            MediaSortField.entries.forEach { field ->
                SortMenuItem(
                    label = mediaSortLabel(field),
                    isActive =
                        config.field == field,
                    direction =
                        config.direction,
                    onClick = {
                        onSelected(field)
                        expanded = false
                    },
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
internal fun SortMenuItem(
    label: String,
    isActive: Boolean,
    direction: SortDirection,
    onClick: () -> Unit,
) {
    DropdownMenuItem(
        leadingIcon = {
            Icon(
                imageVector =
                    when (label) {
                        "Title", "Folder name" ->
                            Icons.Rounded.SortByAlpha
                        "Album" ->
                            Icons.Rounded.Album
                        "Track" ->
                            Icons.Rounded.QueueMusic
                        "Duration" ->
                            Icons.Rounded.Timer
                        "Date Modified",
                        "Date modified" ->
                            Icons.Rounded.CalendarMonth
                        "Media count" ->
                            Icons.Rounded.Storage
                        else ->
                            Icons.Rounded.Folder
                    },
                contentDescription = null,
            )
        },
        text = {
            Text(
                text = label,
                style =
                    MaterialTheme
                        .typography
                        .bodyMedium,
            )
        },
        trailingIcon = {
            if (isActive) {
                Icon(
                    imageVector =
                        if (
                            direction ==
                            SortDirection.ASCENDING
                        ) {
                            Icons.Filled.ArrowUpward
                        } else {
                            Icons.Filled.ArrowDownward
                        },
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
            }
        },
        onClick = onClick,
        modifier = Modifier
            .padding(
                horizontal = 8.dp,
                vertical = 3.dp,
            )
            .height(48.dp)
            .clip(
                RoundedCornerShape(16.dp),
            )
            .background(
                Color.Transparent,
            ),
        contentPadding =
            PaddingValues(
                horizontal = 18.dp,
            ),
    )
}
