package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.AbyssNavy
import com.example.ui.theme.AuroraViolet
import com.example.ui.theme.BioMint
import com.example.ui.theme.CrystalIndigo
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.GlassBorderHighlight
import com.example.ui.theme.GlassBorderMid
import com.example.ui.theme.GlassBorderSoft
import com.example.ui.theme.GlassFillBottom
import com.example.ui.theme.GlassFillMid
import com.example.ui.theme.GlassFillStrongBottom
import com.example.ui.theme.GlassFillStrongTop
import com.example.ui.theme.GlassFillTop
import com.example.ui.theme.GlassShadowAmbient
import com.example.ui.theme.IceWhite
import com.example.ui.theme.OnAccentDark
import com.example.ui.theme.PrismAqua
import com.example.ui.theme.SkyGlow
import com.example.ui.theme.SoftEmerald
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun LiquidGlassBackground(
    accentColor: Color,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "liquid_backdrop_drift")
    val drift by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (Math.PI * 2.0).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "drift_angle",
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(AbyssNavy),
    ) {
        // Generated 3D liquid glass backdrop image
        Image(
            painter = painterResource(id = R.drawable.img_liquid_backdrop_1798018052642),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alpha = 0.72f,
            modifier = Modifier.fillMaxSize(),
        )

        // Subtle atmospheric veil + drifting refractive caustic glow orbs
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawBehind {
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                AbyssNavy.copy(alpha = 0.42f),
                                AbyssNavy.copy(alpha = 0.58f),
                                AbyssNavy.copy(alpha = 0.48f),
                            ),
                        ),
                    )
                    val orb1 = Offset(
                        x = size.width * (0.28f + 0.10f * cos(drift)),
                        y = size.height * (0.22f + 0.05f * sin(drift)),
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                accentColor.copy(alpha = 0.22f),
                                Color.Transparent,
                            ),
                            center = orb1,
                            radius = size.width * 0.75f,
                        ),
                        radius = size.width * 0.75f,
                        center = orb1,
                    )

                    val orb2 = Offset(
                        x = size.width * (0.76f - 0.09f * sin(drift)),
                        y = size.height * (0.72f + 0.06f * cos(drift)),
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                CrystalIndigo.copy(alpha = 0.20f),
                                Color.Transparent,
                            ),
                            center = orb2,
                            radius = size.width * 0.70f,
                        ),
                        radius = size.width * 0.70f,
                        center = orb2,
                    )
                },
        )

        content()
    }
}

@Composable
fun LiquidGlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 28.dp,
    strong: Boolean = false,
    accentRim: Color? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val shape = RoundedCornerShape(cornerRadius)
    val fillBrush = if (strong) {
        Brush.verticalGradient(
            colors = listOf(GlassFillStrongTop, GlassFillMid, GlassFillStrongBottom),
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(GlassFillTop, GlassFillMid, GlassFillBottom),
        )
    }
    val borderBrush = Brush.linearGradient(
        colors = listOf(
            GlassBorderHighlight,
            accentRim?.copy(alpha = 0.55f) ?: GlassBorderMid,
            accentRim?.copy(alpha = 0.25f) ?: GlassBorderSoft,
        ),
    )

    Box(
        modifier = modifier
            .shadow(
                elevation = if (strong) 22.dp else 14.dp,
                shape = shape,
                ambientColor = GlassShadowAmbient,
                spotColor = (accentRim ?: ElectricCyan).copy(alpha = 0.25f),
            )
            .clip(shape)
            .background(brush = fillBrush)
            .border(width = 1.dp, brush = borderBrush, shape = shape)
            .drawWithContent {
                drawContent()
                // Subtle top specular inner glass gleam
                val gleamInset = 2.dp.toPx()
                val gleamHeight = size.height * 0.42f
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.14f),
                            Color.Transparent,
                        ),
                        startY = 0f,
                        endY = gleamHeight,
                    ),
                    topLeft = Offset(gleamInset, gleamInset),
                    size = androidx.compose.ui.geometry.Size(
                        width = (size.width - gleamInset * 2).coerceAtLeast(0f),
                        height = gleamHeight,
                    ),
                    cornerRadius = CornerRadius(cornerRadius.toPx(), cornerRadius.toPx()),
                )
            },
        content = content,
    )
}

@Composable
fun LiquidGlassButton(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isDestructive: Boolean = false,
    enabled: Boolean = true,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.96f else 1f,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = 420f),
        label = "liquid_button_scale",
    )

    val shape = RoundedCornerShape(22.dp)
    val bodyBrush = if (isDestructive) {
        Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.22f),
                Color.White.copy(alpha = 0.10f),
            ),
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                PrismAqua,
                ElectricCyan,
                SkyGlow,
                CrystalIndigo,
            ),
        )
    }

    val contentColor = if (isDestructive) IceWhite else OnAccentDark
    val borderBrush = if (isDestructive) {
        Brush.linearGradient(
            colors = listOf(GlassBorderHighlight, GlassBorderMid),
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.85f),
                PrismAqua.copy(alpha = 0.45f),
                AuroraViolet.copy(alpha = 0.55f),
            ),
        )
    }

    Box(
        modifier = modifier
            .scale(scale)
            .fillMaxWidth()
            .height(58.dp)
            .shadow(
                elevation = if (isDestructive) 10.dp else 20.dp,
                shape = shape,
                ambientColor = GlassShadowAmbient,
                spotColor = if (isDestructive) CrystalIndigo.copy(alpha = 0.28f) else ElectricCyan.copy(alpha = 0.55f),
            )
            .clip(shape)
            .background(bodyBrush)
            .border(width = 1.dp, brush = borderBrush, shape = shape)
            .drawWithContent {
                drawContent()
                // Glossy liquid glass upper lens reflection
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = if (isDestructive) 0.16f else 0.42f),
                            Color.Transparent,
                        ),
                        startY = 0f,
                        endY = size.height * 0.52f,
                    ),
                    topLeft = Offset(1.dp.toPx(), 1.dp.toPx()),
                    size = androidx.compose.ui.geometry.Size(
                        width = (size.width - 2.dp.toPx()).coerceAtLeast(0f),
                        height = size.height * 0.52f,
                    ),
                    cornerRadius = CornerRadius(22.dp.toPx(), 22.dp.toPx()),
                )
                drawRoundRect(
                    color = Color.White.copy(alpha = if (isDestructive) 0.08f else 0.18f),
                    style = Stroke(width = 1.dp.toPx()),
                    cornerRadius = CornerRadius(22.dp.toPx(), 22.dp.toPx()),
                )
            }
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = ripple(bounded = true, color = Color.White.copy(alpha = 0.35f)),
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 20.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = contentColor,
            )
        }
    }
}

@Composable
fun GlassStatusPill(
    label: String,
    dotColor: Color,
    modifier: Modifier = Modifier,
    pulseDot: Boolean = false,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pill_pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "dot_pulse_scale",
    )

    val shape: Shape = CircleShape
    Surface(
        modifier = modifier,
        shape = shape,
        color = Color.White.copy(alpha = 0.10f),
        border = BorderStroke(
            width = 1.dp,
            brush = Brush.linearGradient(
                colors = listOf(GlassBorderHighlight.copy(alpha = 0.65f), dotColor.copy(alpha = 0.35f)),
            ),
        ),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
        ) {
            Box(
                modifier = Modifier.size(10.dp),
                contentAlignment = Alignment.Center,
            ) {
                if (pulseDot) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .scale(pulseScale)
                            .clip(CircleShape)
                            .background(dotColor.copy(alpha = 0.42f)),
                    )
                }
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(dotColor),
                )
            }
            Spacer(modifier = Modifier.width(7.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = IceWhite,
            )
        }
    }
}

@Composable
fun BrandOrbMark(
    modifier: Modifier = Modifier,
    size: Dp = 36.dp,
    active: Boolean = false,
) {
    val ringColor = if (active) BioMint else ElectricCyan
    Box(
        modifier = modifier
            .size(size)
            .shadow(
                elevation = 10.dp,
                shape = CircleShape,
                spotColor = ringColor.copy(alpha = 0.55f),
            )
            .clip(CircleShape)
            .background(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.45f),
                        ringColor.copy(alpha = 0.55f),
                        if (active) SoftEmerald.copy(alpha = 0.85f) else CrystalIndigo.copy(alpha = 0.85f),
                    ),
                    center = Offset(size.value * 0.6f, size.value * 0.55f),
                ),
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(Color.White.copy(alpha = 0.85f), ringColor.copy(alpha = 0.35f)),
                ),
                shape = CircleShape,
            ),
    )
}
