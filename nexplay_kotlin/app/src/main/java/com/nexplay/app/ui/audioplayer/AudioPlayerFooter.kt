package com.nexplay.app.ui.audioplayer

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
internal fun AudioPlayerFooter() {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(
                    start = 24.dp,
                    top = 2.dp,
                    end = 24.dp,
                    bottom = 10.dp,
                ),
        verticalAlignment =
            Alignment.CenterVertically,
    ) {
        Icon(
            imageVector =
                Icons.Filled.GraphicEq,
            contentDescription = null,
            modifier =
                Modifier.size(
                    22.dp,
                ),
            tint =
                MaterialTheme
                    .colorScheme
                    .onSurfaceVariant,
        )

        Spacer(
            modifier =
                Modifier.width(
                    10.dp,
                ),
        )

        Text(
            text = "Audio Player",
            style =
                MaterialTheme
                    .typography
                    .labelSmall,
            color =
                MaterialTheme
                    .colorScheme
                    .onSurfaceVariant,
        )

        Spacer(
            modifier =
                Modifier.width(
                    14.dp,
                ),
        )

        Surface(
            modifier =
                Modifier
                    .weight(
                        1f,
                    )
                    .height(
                        1.dp,
                    ),
            color =
                MaterialTheme
                    .colorScheme
                    .outline,
            tonalElevation = 0.dp,
            shadowElevation = 0.dp,
        ) {}

        Spacer(
            modifier =
                Modifier.width(
                    14.dp,
                ),
        )

        Text(
            text = "/  N E X P L A Y",
            style =
                MaterialTheme
                    .typography
                    .labelSmall
                    .copy(
                        letterSpacing =
                            2.sp,
                    ),
            color =
                MaterialTheme
                    .colorScheme
                    .onSurfaceVariant,
        )
    }
}
