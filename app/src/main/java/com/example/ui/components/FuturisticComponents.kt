package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.ChampionshipGold
import com.example.ui.theme.CyanGlowSoft
import com.example.ui.theme.DeepNavySurface
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.LaserCrimson
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.TacticalCard
import com.example.ui.theme.TacticalCardBorder
import com.example.ui.theme.TacticalCardElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun CyberGridBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val gridLineColor = ElectricCyan.copy(alpha = 0.045f)
    val glowTop = ElectricCyan.copy(alpha = 0.14f)
    val glowBottom = LaserCrimson.copy(alpha = 0.10f)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val step = 36.dp.toPx()
            var x = 0f
            while (x < size.width) {
                drawLine(
                    color = gridLineColor,
                    start = Offset(x, 0f),
                    end = Offset(x, size.height),
                    strokeWidth = 1f
                )
                x += step
            }
            var y = 0f
            while (y < size.height) {
                drawLine(
                    color = gridLineColor,
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1f
                )
                y += step
            }

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(glowTop, Color.Transparent),
                    center = Offset(size.width * 0.85f, size.height * 0.08f),
                    radius = size.width * 0.72f
                ),
                center = Offset(size.width * 0.85f, size.height * 0.08f),
                radius = size.width * 0.72f
            )

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(glowBottom, Color.Transparent),
                    center = Offset(size.width * 0.1f, size.height * 0.88f),
                    radius = size.width * 0.65f
                ),
                center = Offset(size.width * 0.1f, size.height * 0.88f),
                radius = size.width * 0.65f
            )
        }
        content()
    }
}

@Composable
fun HeroBannerHeader(
    badgeText: String,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    val previewHero = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_hero_banner)
    } else null
    val previewLogo = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_jj_icon_clean)
    } else null

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(176.dp)
            .clip(RoundedCornerShape(24.dp))
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    listOf(
                        ElectricCyan.copy(alpha = 0.65f),
                        TacticalCardBorder,
                        LaserCrimson.copy(alpha = 0.55f)
                    )
                ),
                shape = RoundedCornerShape(24.dp)
            )
    ) {
        AsyncImage(
            model = R.drawable.img_hero_banner,
            contentDescription = "Banner futurista tático do Gerador JJ",
            placeholder = previewHero,
            error = previewHero,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        0f to ObsidianBg.copy(alpha = 0.94f),
                        0.58f to ObsidianBg.copy(alpha = 0.72f),
                        1f to ObsidianBg.copy(alpha = 0.25f)
                    )
                )
        )

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = ElectricCyan.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.55f))
                ) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall,
                        color = ElectricCyan,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Text(
                    text = title,
                    style = MaterialTheme.typography.displayMedium.copy(
                        fontSize = 26.sp,
                        letterSpacing = 1.6.sp
                    ),
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .border(
                        width = 1.5.dp,
                        brush = Brush.linearGradient(listOf(ElectricCyan, LaserCrimson)),
                        shape = RoundedCornerShape(18.dp)
                    )
                    .background(ObsidianBg)
            ) {
                AsyncImage(
                    model = R.drawable.img_jj_icon_clean,
                    contentDescription = "Ícone Gerador JJ",
                    placeholder = previewLogo,
                    error = previewLogo,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

@Composable
fun SectionHeader(
    indexBadge: String,
    title: String,
    icon: ImageVector,
    accentColor: Color = ElectricCyan,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(accentColor.copy(alpha = 0.14f))
                    .border(1.dp, accentColor.copy(alpha = 0.5f), RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = indexBadge,
                    style = MaterialTheme.typography.labelSmall,
                    color = accentColor
                )
            }
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (trailing != null) {
            trailing()
        }
    }
}

@Composable
fun TacticalSurfaceCard(
    modifier: Modifier = Modifier,
    borderColor: Color = TacticalCardBorder,
    glowColor: Color = Color.Transparent,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = TacticalCard.copy(alpha = 0.94f),
        border = BorderStroke(1.dp, borderColor),
        tonalElevation = 2.dp
    ) {
        Box(
            modifier = Modifier.background(
                if (glowColor != Color.Transparent) {
                    Brush.verticalGradient(listOf(glowColor, Color.Transparent))
                } else {
                    Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
                }
            )
        ) {
            content()
        }
    }
}

@Composable
fun DualOptionCard(
    selected: Boolean,
    title: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderColor by animateColorAsState(
        targetValue = if (selected) accentColor else TacticalCardBorder,
        animationSpec = tween(220),
        label = "dualBorder"
    )
    val bgColor by animateColorAsState(
        targetValue = if (selected) accentColor.copy(alpha = 0.14f) else TacticalCardElevated.copy(alpha = 0.65f),
        animationSpec = tween(220),
        label = "dualBg"
    )

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = bgColor,
        border = BorderStroke(if (selected) 1.5.dp else 1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (selected) accentColor.copy(alpha = 0.2f) else DeepNavySurface),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (selected) accentColor else TextSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (selected) TextPrimary else TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (selected) accentColor.copy(alpha = 0.9f) else TextSecondary.copy(alpha = 0.7f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun SensitivityGaugeBar(
    label: String,
    value: Int,
    accentColor: Color,
    icon: ImageVector,
    onCopy: () -> Unit,
    modifier: Modifier = Modifier
) {
    val progress by animateFloatAsState(
        targetValue = (value.coerceIn(0, 200) / 200f),
        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        label = "gauge_$label"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(TacticalCardElevated.copy(alpha = 0.75f))
            .border(1.dp, accentColor.copy(alpha = 0.28f), RoundedCornerShape(14.dp))
            .clickable(onClick = onCopy)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary
                )
            }
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = value.toString(),
                    style = MaterialTheme.typography.headlineLarge.copy(fontSize = 21.sp),
                    color = accentColor
                )
                Text(
                    text = "/200",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    modifier = Modifier.padding(start = 2.dp, bottom = 2.dp)
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(50))
                .background(ObsidianBg)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress)
                    .height(8.dp)
                    .clip(RoundedCornerShape(50))
                    .background(
                        Brush.horizontalGradient(
                            listOf(accentColor.copy(alpha = 0.65f), accentColor)
                        )
                    )
            )
        }
    }
}

@Composable
fun FireButtonSizePreview(
    sizePercent: Int,
    modifier: Modifier = Modifier
) {
    val fraction = (sizePercent.coerceIn(30, 85) / 100f)
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier.size(96.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val maxR = size.minDimension / 2f - 4.dp.toPx()
                val btnR = maxR * (0.45f + fraction * 0.55f)

                // Outer reference ring
                drawCircle(
                    color = TacticalCardBorder,
                    radius = maxR,
                    center = center,
                    style = Stroke(width = 1.5.dp.toPx())
                )
                // Fire button preview glow
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(LaserCrimson.copy(alpha = 0.45f), LaserCrimson.copy(alpha = 0.08f)),
                        center = center,
                        radius = btnR
                    ),
                    radius = btnR,
                    center = center
                )
                drawCircle(
                    color = LaserCrimson,
                    radius = btnR,
                    center = center,
                    style = Stroke(width = 2.5.dp.toPx())
                )
            }
            Text(
                text = "${sizePercent}%",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary
            )
        }
        Text(
            text = "Escala visual",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )
    }
}

@Composable
fun AiCalibratingOverlay(
    deviceName: String,
    styleName: String,
    statusMessage: String,
    stepIndex: Int
) {
    val infinite = rememberInfiniteTransition(label = "radar")
    val angle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "angle"
    )
    val pulse by infinite.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )
    val previewBot = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_ai_bot_emblem)
    } else null

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg.copy(alpha = 0.90f))
            .clickable(enabled = false) {},
        contentAlignment = Alignment.Center
    ) {
        TacticalSurfaceCard(
            modifier = Modifier
                .padding(horizontal = 24.dp),
            borderColor = ElectricCyan.copy(alpha = 0.65f),
            glowColor = CyanGlowSoft
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier.size(136.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val r = size.minDimension / 2f - 4.dp.toPx()

                        drawCircle(
                            color = ElectricCyan.copy(alpha = 0.16f),
                            radius = r,
                            center = center,
                            style = Stroke(width = 2.dp.toPx())
                        )

                        rotate(angle, pivot = center) {
                            drawArc(
                                color = ElectricCyan,
                                startAngle = 0f,
                                sweepAngle = 95f,
                                useCenter = false,
                                topLeft = Offset(center.x - r, center.y - r),
                                size = Size(r * 2f, r * 2f),
                                style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                            )
                            drawArc(
                                color = LaserCrimson,
                                startAngle = 180f,
                                sweepAngle = 70f,
                                useCenter = false,
                                topLeft = Offset(center.x - r, center.y - r),
                                size = Size(r * 2f, r * 2f),
                                style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }

                        drawCircle(
                            color = ElectricCyan.copy(alpha = 0.25f),
                            radius = r * 0.78f * pulse,
                            center = center,
                            style = Stroke(width = 1.5.dp.toPx())
                        )
                    }

                    AsyncImage(
                        model = R.drawable.img_ai_bot_emblem,
                        contentDescription = "Emblema do Bot de Inteligência Artificial JJ",
                        placeholder = previewBot,
                        error = previewBot,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(82.dp)
                            .clip(CircleShape)
                            .border(2.dp, ElectricCyan.copy(alpha = 0.7f), CircleShape)
                    )
                }

                Text(
                    text = "BOT JJ CALIBRANDO",
                    style = MaterialTheme.typography.headlineLarge,
                    color = ElectricCyan,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = "$deviceName • $styleName",
                    style = MaterialTheme.typography.titleSmall,
                    color = ChampionshipGold,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = statusMessage,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(4) { idx ->
                        val active = idx <= stepIndex
                        Box(
                            modifier = Modifier
                                .height(6.dp)
                                .width(if (idx == stepIndex) 28.dp else 12.dp)
                                .clip(RoundedCornerShape(50))
                                .background(
                                    if (active) ElectricCyan else TacticalCardBorder
                                )
                        )
                    }
                }
            }
        }
    }
}
