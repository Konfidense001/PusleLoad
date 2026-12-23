package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.BioMint
import com.example.ui.theme.CrystalIndigo
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.IceWhite
import com.example.ui.theme.MistText
import com.example.ui.theme.PrismAqua
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun PulseWaveformCard(
    modifier: Modifier = Modifier,
) {
    val waveformDescription = stringResource(id = R.string.cd_waveform)
    val infiniteTransition = rememberInfiniteTransition(label = "waveform_motion")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "waveform_phase",
    )

    LiquidGlassCard(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = 24.dp,
        accentRim = BioMint,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(id = R.string.waveform_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = IceWhite,
                )
                Text(
                    text = stringResource(id = R.string.waveform_live),
                    style = MaterialTheme.typography.labelSmall,
                    color = BioMint,
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .semantics { contentDescription = waveformDescription },
            ) {
                val midY = size.height / 2f
                val maxAmp = size.height * 0.34f
                val steps = 90

                // Subtle center baseline
                drawLine(
                    color = Color.White.copy(alpha = 0.12f),
                    start = androidx.compose.ui.geometry.Offset(0f, midY),
                    end = androidx.compose.ui.geometry.Offset(size.width, midY),
                    strokeWidth = 1.dp.toPx(),
                )

                // Back secondary harmonic wave
                val backPath = Path()
                for (i in 0..steps) {
                    val x = size.width * (i.toFloat() / steps)
                    val envelope = sin((i.toFloat() / steps) * PI).toFloat()
                    val y = midY + sin(i * 0.20f - phase * 1.3f) * maxAmp * 0.62f * envelope
                    if (i == 0) backPath.moveTo(x, y) else backPath.lineTo(x, y)
                }
                drawPath(
                    path = backPath,
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            CrystalIndigo.copy(alpha = 0.65f),
                            ElectricCyan.copy(alpha = 0.55f),
                            Color.Transparent,
                        ),
                    ),
                    style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round),
                )

                // Front primary glowing liquid wave
                val frontPath = Path()
                val fillPath = Path()
                for (i in 0..steps) {
                    val x = size.width * (i.toFloat() / steps)
                    val envelope = sin((i.toFloat() / steps) * PI).toFloat()
                    val y = midY + sin(i * 0.16f + phase) * maxAmp * envelope +
                        sin(i * 0.34f - phase * 2f) * maxAmp * 0.20f * envelope
                    if (i == 0) {
                        frontPath.moveTo(x, y)
                        fillPath.moveTo(x, midY)
                        fillPath.lineTo(x, y)
                    } else {
                        frontPath.lineTo(x, y)
                        fillPath.lineTo(x, y)
                    }
                }
                fillPath.lineTo(size.width, midY)
                fillPath.close()

                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            BioMint.copy(alpha = 0.22f),
                            Color.Transparent,
                        ),
                    ),
                )
                drawPath(
                    path = frontPath,
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            ElectricCyan.copy(alpha = 0.15f),
                            PrismAqua,
                            BioMint,
                            ElectricCyan.copy(alpha = 0.15f),
                        ),
                    ),
                    style = Stroke(width = 2.8.dp.toPx(), cap = StrokeCap.Round),
                )
            }
        }
    }
}
