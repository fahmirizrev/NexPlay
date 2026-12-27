package com.nexplay.app.ui.playhub

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.nexplay.app.BuildConfig
import com.nexplay.app.R
import com.nexplay.app.ui.update.UpdateSettingsSection

private enum class AboutSheet {
    UPDATES,
    SUPPORT,
    LICENSE,
}

@Composable
internal fun NexPlayAboutDialog(
    onDismiss: () -> Unit,
) {
    var sheet by remember {
        mutableStateOf<AboutSheet?>(null)
    }

    Dialog(
        onDismissRequest = onDismiss,
    ) {
        Surface(
            modifier =
                Modifier.fillMaxWidth(),
            shape =
                RoundedCornerShape(
                    28.dp,
                ),
            color =
                MaterialTheme
                    .colorScheme
                    .surface,
            tonalElevation = 0.dp,
            shadowElevation = 0.dp,
        ) {
            Column(
                modifier =
                    Modifier.padding(
                        start = 26.dp,
                        top = 26.dp,
                        end = 26.dp,
                        bottom = 18.dp,
                    ),
            ) {
                Row(
                    verticalAlignment =
                        Alignment.CenterVertically,
                ) {
                    Image(
                        painter =
                            painterResource(
                                id =
                                    R.drawable
                                        .nexplay_logo,
                            ),
                        contentDescription =
                            "NexPlay logo",
                        modifier =
                            Modifier
                                .size(
                                    74.dp,
                                )
                                .clip(
                                    RoundedCornerShape(
                                        22.dp,
                                    ),
                                ),
                        contentScale =
                            ContentScale.Crop,
                    )

                    Spacer(
                        modifier =
                            Modifier.width(
                                20.dp,
                            ),
                    )

                    Column(
                        modifier =
                            Modifier.weight(1f),
                    ) {
                        Text(
                            text = "NexPlay",
                            style =
                                MaterialTheme
                                    .typography
                                    .headlineSmall
                                    .copy(
                                        fontWeight =
                                            FontWeight
                                                .ExtraBold,
                                    ),
                        )

                        Spacer(
                            modifier =
                                Modifier.height(
                                    4.dp,
                                ),
                        )

                        Text(
                            text =
                                "Local-first Media Player",
                            style =
                                MaterialTheme
                                    .typography
                                    .bodyLarge,
                            color =
                                MaterialTheme
                                    .colorScheme
                                    .onSurfaceVariant,
                        )
                    }
                }

                Spacer(
                    modifier =
                        Modifier.height(
                            24.dp,
                        ),
                )

                AboutDivider()

                Text(
                    text =
                        "A local-first media player for audio and video.\nNo cloud. No account. Your media stays on your device.",
                    modifier =
                        Modifier.padding(
                            vertical = 18.dp,
                        ),
                    style =
                        MaterialTheme
                            .typography
                            .bodyLarge,
                    color =
                        MaterialTheme
                            .colorScheme
                            .onSurface,
                )

                AboutDivider()

                AboutInfoRow(
                    icon = Icons.Outlined.Info,
                    title = "Version",
                    subtitle = BuildConfig.VERSION_NAME,
                    showChevron = true,
                    onClick = {
                        sheet = AboutSheet.UPDATES
                    },
                )

                AboutDivider()

                AboutInfoRow(
                    icon =
                        Icons.Outlined.Person,
                    title = "Developed by",
                    subtitle =
                        "FRZDEV\nSoftware Architect • Product Engineer",
                    showChevron = true,
                    onClick = {
                        sheet = AboutSheet.SUPPORT
                    },
                )

                AboutDivider()

                AboutInfoRow(
                    icon =
                        Icons.Outlined.Description,
                    title = "License",
                    subtitle =
                        "GNU GPL v3.0 only\nCopyright © 2026 FRZDEV",
                    showChevron = true,
                    onClick = {
                        sheet = AboutSheet.LICENSE
                    },
                )

                AboutDivider()

                Spacer(
                    modifier =
                        Modifier.height(
                            14.dp,
                        ),
                )

                Row(
                    modifier =
                        Modifier.fillMaxWidth(),
                    horizontalArrangement =
                        Arrangement.End,
                ) {
                    TextButton(
                        onClick = onDismiss,
                    ) {
                        Text(
                            text = "Close",
                        )
                    }
                }
            }
        }
    }

    when (sheet) {
        AboutSheet.UPDATES ->
            AboutSheetDialog(
                title = "Updates",
                onDismiss = { sheet = null },
            ) {
                UpdateSettingsSection()
            }

        AboutSheet.SUPPORT ->
            AboutSheetDialog(
                title = "Support",
                onDismiss = { sheet = null },
            ) {
                SupportLinks()
            }

        AboutSheet.LICENSE ->
            AboutSheetDialog(
                title = "GNU GPL v3.0",
                onDismiss = { sheet = null },
            ) {
                LicenseText()
            }

        null -> Unit
    }
}

@Composable
private fun AboutSheetDialog(
    title: String,
    onDismiss: () -> Unit,
    content: @Composable () -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
    ) {
        Surface(
            modifier =
                Modifier.fillMaxWidth(),
            shape =
                RoundedCornerShape(
                    28.dp,
                ),
            color =
                MaterialTheme
                    .colorScheme
                    .surface,
            tonalElevation = 0.dp,
            shadowElevation = 0.dp,
        ) {
            Column(
                modifier =
                    Modifier.padding(
                        start = 26.dp,
                        top = 26.dp,
                        end = 26.dp,
                        bottom = 18.dp,
                    ),
            ) {
                Text(
                    text = title,
                    style =
                        MaterialTheme
                            .typography
                            .headlineSmall
                            .copy(
                                fontWeight =
                                    FontWeight
                                        .ExtraBold,
                            ),
                )

                Spacer(
                    modifier =
                        Modifier.height(
                            16.dp,
                        ),
                )

                content()

                Spacer(
                    modifier =
                        Modifier.height(
                            14.dp,
                        ),
                )

                Row(
                    modifier =
                        Modifier.fillMaxWidth(),
                    horizontalArrangement =
                        Arrangement.End,
                ) {
                    TextButton(
                        onClick = onDismiss,
                    ) {
                        Text(
                            text = "Close",
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SupportLinks() {
    val context = LocalContext.current

    Text(
        text =
            "Free and open source. If it helps " +
                "your listening, a star or a " +
                "coffee keeps it going.",
        style =
            MaterialTheme
                .typography
                .bodyLarge,
        color =
            MaterialTheme
                .colorScheme
                .onSurfaceVariant,
    )

    Spacer(
        modifier =
            Modifier.height(
                8.dp,
            ),
    )

    listOf(
        "Star on GitHub" to
            "https://github.com/fahmirizrev/NexPlay",
        "Saweria" to
            "https://saweria.co/fhmrzrv",
        "Trakteer" to
            "https://trakteer.id/fhmrzrv",
        "Ko-fi" to
            "https://ko-fi.com/fhmrzrv",
        "Report an issue" to
            "https://github.com/fahmirizrev/NexPlay/issues",
    ).forEachIndexed { index, (label, url) ->
        if (index > 0) {
            AboutDivider()
        }
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .clickable {
                        context.startActivity(
                            Intent(
                                Intent.ACTION_VIEW,
                                Uri.parse(url),
                            ),
                        )
                    }
                    .padding(
                        vertical = 16.dp,
                    ),
            verticalAlignment =
                Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style =
                    MaterialTheme
                        .typography
                        .titleMedium
                        .copy(
                            fontWeight =
                                FontWeight.Bold,
                        ),
                modifier =
                    Modifier.weight(1f),
            )

            Icon(
                imageVector =
                    Icons.Filled.ChevronRight,
                contentDescription = null,
                modifier =
                    Modifier.size(
                        30.dp,
                    ),
                tint =
                    MaterialTheme
                        .colorScheme
                        .onSurface,
            )
        }
    }
}

@Composable
private fun LicenseText() {
    val context = LocalContext.current
    val text =
        remember {
            context
                .resources
                .openRawResource(
                    R.raw.gpl_3_0,
                )
                .bufferedReader()
                .use { it.readText() }
        }

    Text(
        text = text,
        style =
            MaterialTheme
                .typography
                .bodySmall,
        color =
            MaterialTheme
                .colorScheme
                .onSurfaceVariant,
        modifier =
            Modifier
                .heightIn(
                    max = 420.dp,
                )
                .verticalScroll(
                    rememberScrollState(),
                ),
    )
}

@Composable
internal fun AboutInfoRow(
    icon:
        androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    showChevron: Boolean = false,
    onClick: (() -> Unit)? = null,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .then(
                    if (onClick != null) {
                        Modifier.clickable(
                            onClick = onClick,
                        )
                    } else {
                        Modifier
                    },
                )
                .padding(
                    vertical = 18.dp,
                ),
        verticalAlignment =
            Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier =
                Modifier.size(
                    28.dp,
                ),
            tint =
                MaterialTheme
                    .colorScheme
                    .onSurfaceVariant,
        )

        Spacer(
            modifier =
                Modifier.width(
                    18.dp,
                ),
        )

        Column(
            modifier =
                Modifier.weight(1f),
        ) {
            Text(
                text = title,
                style =
                    MaterialTheme
                        .typography
                        .titleMedium
                        .copy(
                            fontWeight =
                                FontWeight.Bold,
                        ),
            )

            Spacer(
                modifier =
                    Modifier.height(
                        4.dp,
                    ),
            )

            Text(
                text = subtitle,
                style =
                    MaterialTheme
                        .typography
                        .bodyLarge,
                color =
                    MaterialTheme
                        .colorScheme
                        .onSurfaceVariant,
            )
        }

        if (showChevron) {
            Icon(
                imageVector =
                    Icons.Filled.ChevronRight,
                contentDescription = null,
                modifier =
                    Modifier.size(
                        30.dp,
                    ),
                tint =
                    MaterialTheme
                        .colorScheme
                        .onSurface,
            )
        }
    }
}

@Composable
internal fun AboutDivider() {
    Surface(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(
                    1.dp,
                ),
        color =
            MaterialTheme
                .colorScheme
                .outlineVariant,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
    ) {}
}
