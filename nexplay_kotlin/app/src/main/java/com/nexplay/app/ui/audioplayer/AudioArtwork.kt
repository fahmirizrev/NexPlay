package com.nexplay.app.ui.audioplayer

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.sin

@Composable
internal fun AudioArtworkFallback(
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape =
            RoundedCornerShape(
                28.dp,
            ),
        color =
            MaterialTheme
                .colorScheme
                .primary
                .copy(
                    alpha = 0.16f,
                ),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
    ) {
        Column(
            horizontalAlignment =
                Alignment.CenterHorizontally,
            verticalArrangement =
                Arrangement.Center,
        ) {
            Text(
                text = "N E X P L A Y",
                style =
                    MaterialTheme
                        .typography
                        .labelLarge
                        .copy(
                            fontWeight =
                                FontWeight.Medium,
                            letterSpacing =
                                3.sp,
                        ),
                color =
                    MaterialTheme
                        .colorScheme
                        .primary,
            )

            Spacer(
                modifier =
                    Modifier.height(
                        10.dp,
                    ),
            )

            NexPlayArtworkSignal(
                modifier =
                    Modifier
                        .width(
                            104.dp,
                        )
                        .height(
                            20.dp,
                        ),
            )
        }
    }
}

@Composable
internal fun NexPlayArtworkSignal(
    modifier: Modifier = Modifier,
) {
    val signalColor =
        MaterialTheme
            .colorScheme
            .primary

    Canvas(
        modifier = modifier,
    ) {
        if (
            size.width <= 0f ||
            size.height <= 0f
        ) {
            return@Canvas
        }

        val centerY =
            size.height / 2f

        val amplitude =
            3.dp.toPx()

        val waveLength =
            32.dp.toPx()
                .coerceAtLeast(
                    1f,
                )

        val waveFrequency =
            (
                (
                    2.0 *
                        PI
                ) /
                    waveLength
            )
                .toFloat()

        val path =
            Path()

        fun waveY(
            x: Float,
        ): Float {
            return centerY +
                    (
                        amplitude *
                            sin(
                                (
                                    waveFrequency *
                                        x
                                )
                                    .toDouble(),
                            )
                                .toFloat()
                    )
        }

        var x = 0f

        path.moveTo(
            0f,
            waveY(0f),
        )

        val step =
            2.dp.toPx()
                .coerceAtLeast(
                    1f,
                )

        while (
            x + step <
            size.width
        ) {
            x += step

            path.lineTo(
                x,
                waveY(x),
            )
        }

        path.lineTo(
            size.width,
            waveY(
                size.width,
            ),
        )

        drawPath(
            path = path,
            color = signalColor,
            style =
                Stroke(
                    width =
                        2.5.dp.toPx(),
                    cap =
                        StrokeCap.Round,
                ),
        )
    }
}
