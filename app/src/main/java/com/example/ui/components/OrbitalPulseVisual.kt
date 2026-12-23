package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.StressTestPhase
import com.example.ui.theme.AuroraViolet
import com.example.ui.theme.BioMint
import com.example.ui.theme.CrystalIndigo
import com.example.ui.theme.DeepSlate
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.IceWhite
import com.example.ui.theme.PrismAqua
import com.example.ui.theme.SkyGlow
import com.example.ui.theme.SoftEmerald
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun OrbitalPulseVisual(
    phase: StressTestPhase,
    modifier: Modifier = Modifier,
    size: Dp = 232.dp,
) {
    val description = stringResource(id = R.string.cd_orb_visual)
    val isActivating = phase is StressTestPhase.Activating
    val isActivated = phase is StressTestPhase.Activated
    val progress = (phase as? StressTestPhase.Activating)?.progress ?: if (isActivated) 1f else 0f

    val infiniteTransition = rememberInfiniteTransition(label = "orbital_core")
    val orbitSpin by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = if (isActivating) 2400 else 7200,
                easing = LinearEasing,
            ),
            repeatMode = RepeatMode.Restart,
        ),
        label = "orbit_spin",
    )

    val ripplePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isActivated) 2000 else 3200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "ripple_phase",
    )

    val breath by infiniteTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "orb_breath",
    )

    val primaryGlow by animateColorAsState(
        targetValue = when {
            isActivated -> BioMint
            isActivating -> SkyGlow
            else -> ElectricCyan
        },
        animationSpec = tween(durationMillis = 550),
        label = "primary_glow",
    )

    val secondaryGlow by animateColorAsState(
        targetValue = when {
            isActivated -> ElectricCyan
            isActivating -> AuroraViolet
            else -> CrystalIndigo
        },
        animationSpec = tween(durationMillis = 550),
        label = "secondary_glow",
    )

    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = spring(dampingRatio = 0.85f, stiffness = 220f),
        label = "animated_progress",
    )

    Box(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(this.size.width / 2f, this.size.height / 2f)
            val minDim = this.size.minDimension
            val sphereRadius = minDim * (if (isActivating) 0.25f else 0.24f) * (if (isActivated) 1f + (breath - 1f) * 0.6f else breath)

            // 1. Outward ambient halo
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        primaryGlow.copy(alpha = if (isActivated) 0.42f else if (isActivating) 0.34f else 0.22f),
                        secondaryGlow.copy(alpha = 0.14f),
                        Color.Transparent,
                    ),
                    center = center,
                    radius = minDim * 0.50f,
                ),
                radius = minDim * 0.50f,
                center = center,
            )

            // 2. Shockwave ripples (subtle in idle, radiant in activated)
            if (isActivated || isActivating) {
                val waves = if (isActivated) 3 else 2
                for (i in 0 until waves) {
                    val t = (ripplePhase + i.toFloat() / waves) % 1f
                    val waveRadius = sphereRadius + (minDim * 0.49f - sphereRadius) * t
                    val alpha = (1f - t) * (if (isActivated) 0.45f else 0.30f)
                    drawCircle(
                        color = primaryGlow.copy(alpha = alpha),
                        radius = waveRadius,
                        center = center,
                        style = Stroke(width = (2.8.dp.toPx() * (1f - t * 0.5f))),
                    )
                }
            }

            // 3. Back halves of tilted 3D orbital rings
            drawTiltedOrbitArc(
                center = center,
                rx = minDim * 0.42f,
                ry = minDim * 0.16f,
                tiltDegrees = -24f,
                startAngle = 180f,
                sweepAngle = 180f,
                color = secondaryGlow.copy(alpha = 0.52f),
                strokeWidth = 3.2.dp.toPx(),
            )
            if (isActivating || isActivated) {
                drawTiltedOrbitArc(
                    center = center,
                    rx = minDim * 0.39f,
                    ry = minDim * 0.14f,
                    tiltDegrees = 32f,
                    startAngle = 180f,
                    sweepAngle = 180f,
                    color = primaryGlow.copy(alpha = 0.48f),
                    strokeWidth = 2.6.dp.toPx(),
                )
            }

            // 4. Sweeping progress halo arc during activation & full ring when active
            val arcRadius = minDim * 0.345f
            drawCircle(
                color = Color.White.copy(alpha = 0.08f),
                radius = arcRadius,
                center = center,
                style = Stroke(width = 4.dp.toPx()),
            )
            if (animatedProgress > 0.005f) {
                drawArc(
                    brush = Brush.sweepGradient(
                        colors = listOf(primaryGlow, PrismAqua, secondaryGlow, primaryGlow),
                        center = center,
                    ),
                    startAngle = -90f,
                    sweepAngle = 360f * animatedProgress,
                    useCenter = false,
                    topLeft = Offset(center.x - arcRadius, center.y - arcRadius),
                    size = Size(arcRadius * 2f, arcRadius * 2f),
                    style = Stroke(width = 5.5.dp.toPx(), cap = StrokeCap.Round),
                )
            }

            // 5. Central 3D translucent liquid glass sphere
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.32f),
                        primaryGlow.copy(alpha = if (isActivated) 0.58f else 0.40f),
                        secondaryGlow.copy(alpha = 0.52f),
                        DeepSlate.copy(alpha = 0.92f),
                    ),
                    center = Offset(
                        x = center.x - sphereRadius * 0.32f,
                        y = center.y - sphereRadius * 0.34f,
                    ),
                    radius = sphereRadius * 1.45f,
                ),
                radius = sphereRadius,
                center = center,
            )

            // Bottom internal caustic bounce glow inside sphere
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        (if (isActivated) SoftEmerald else PrismAqua).copy(alpha = 0.55f),
                        Color.Transparent,
                    ),
                    center = Offset(center.x + sphereRadius * 0.25f, center.y + sphereRadius * 0.42f),
                    radius = sphereRadius * 0.72f,
                ),
                radius = sphereRadius,
                center = center,
            )

            // Top-left crisp curved specular glass lens highlight
            drawOval(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.72f),
                        Color.White.copy(alpha = 0.08f),
                    ),
                    startY = center.y - sphereRadius * 0.85f,
                    endY = center.y - sphereRadius * 0.15f,
                ),
                topLeft = Offset(center.x - sphereRadius * 0.56f, center.y - sphereRadius * 0.82f),
                size = Size(sphereRadius * 0.96f, sphereRadius * 0.46f),
            )

            // Outer specular glass sphere rim
            drawCircle(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.85f),
                        primaryGlow.copy(alpha = 0.45f),
                        secondaryGlow.copy(alpha = 0.65f),
                    ),
                    start = Offset(center.x - sphereRadius, center.y - sphereRadius),
                    end = Offset(center.x + sphereRadius, center.y + sphereRadius),
                ),
                radius = sphereRadius,
                center = center,
                style = Stroke(width = 1.6.dp.toPx()),
            )

            // 6. Front halves of tilted 3D orbital rings wrapping around the orb
            drawTiltedOrbitArc(
                center = center,
                rx = minDim * 0.42f,
                ry = minDim * 0.16f,
                tiltDegrees = -24f,
                startAngle = 0f,
                sweepAngle = 180f,
                color = PrismAqua.copy(alpha = 0.90f),
                strokeWidth = 3.8.dp.toPx(),
            )
            if (isActivating || isActivated) {
                drawTiltedOrbitArc(
                    center = center,
                    rx = minDim * 0.39f,
                    ry = minDim * 0.14f,
                    tiltDegrees = 32f,
                    startAngle = 0f,
                    sweepAngle = 180f,
                    color = primaryGlow.copy(alpha = 0.88f),
                    strokeWidth = 3.0.dp.toPx(),
                )
            }

            // 7. Luminous orbiting beads gliding in 3D
            drawOrbitBead(
                center = center,
                rx = minDim * 0.42f,
                ry = minDim * 0.16f,
                tiltDegrees = -24f,
                angleDegrees = orbitSpin,
                color = Color.White,
                glowColor = primaryGlow,
                radius = 4.6.dp.toPx(),
            )
            drawOrbitBead(
                center = center,
                rx = minDim * 0.42f,
                ry = minDim * 0.16f,
                tiltDegrees = -24f,
                angleDegrees = orbitSpin + 180f,
                color = PrismAqua,
                glowColor = secondaryGlow,
                radius = 3.8.dp.toPx(),
            )
            if (isActivating || isActivated) {
                drawOrbitBead(
                    center = center,
                    rx = minDim * 0.39f,
                    ry = minDim * 0.14f,
                    tiltDegrees = 32f,
                    angleDegrees = -orbitSpin * 1.3f,
                    color = Color.White,
                    glowColor = BioMint,
                    radius = 4.2.dp.toPx(),
                )
            }
        }

        // Center crisp glass emblem / percentage readout
        when (phase) {
            is StressTestPhase.Idle -> {
                Icon(
                    imageVector = Icons.Rounded.Bolt,
                    contentDescription = null,
                    tint = IceWhite,
                    modifier = Modifier.size(44.dp),
                )
            }
            is StressTestPhase.Activating -> {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = stringResource(
                            id = R.string.activating_percent,
                            (animatedProgress * 100).toInt().coerceIn(0, 100),
                        ),
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = IceWhite,
                    )
                }
            }
            is StressTestPhase.Activated -> {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = stringResource(id = R.string.cd_status_active),
                    tint = IceWhite,
                    modifier = Modifier.size(48.dp),
                )
            }
        }
    }
}

private fun DrawScope.drawTiltedOrbitArc(
    center: Offset,
    rx: Float,
    ry: Float,
    tiltDegrees: Float,
    startAngle: Float,
    sweepAngle: Float,
    color: Color,
    strokeWidth: Float,
) {
    rotate(degrees = tiltDegrees, pivot = center) {
        drawArc(
            color = color,
            startAngle = startAngle,
            sweepAngle = sweepAngle,
            useCenter = false,
            topLeft = Offset(center.x - rx, center.y - ry),
            size = Size(rx * 2f, ry * 2f),
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
        )
    }
}

private fun DrawScope.drawOrbitBead(
    center: Offset,
    rx: Float,
    ry: Float,
    tiltDegrees: Float,
    angleDegrees: Float,
    color: Color,
    glowColor: Color,
    radius: Float,
) {
    val rad = angleDegrees * PI / 180.0
    val localX = (rx * cos(rad)).toFloat()
    val localY = (ry * sin(rad)).toFloat()

    val tiltRad = tiltDegrees * PI / 180.0
    val rotX = (localX * cos(tiltRad) - localY * sin(tiltRad)).toFloat()
    val rotY = (localX * sin(tiltRad) + localY * cos(tiltRad)).toFloat()
    val pos = Offset(center.x + rotX, center.y + rotY)

    drawCircle(
        color = glowColor.copy(alpha = 0.45f),
        radius = radius * 2.4f,
        center = pos,
    )
    drawCircle(
        color = color,
        radius = radius,
        center = pos,
    )
}
