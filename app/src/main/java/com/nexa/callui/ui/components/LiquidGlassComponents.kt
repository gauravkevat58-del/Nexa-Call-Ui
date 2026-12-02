package com.nexa.callui.ui.components

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nexa.callui.R
import com.nexa.callui.ui.theme.InkPrimary
import com.nexa.callui.ui.theme.InkSecondary
import com.nexa.callui.ui.theme.LightGlassBorderBottom
import com.nexa.callui.ui.theme.LightGlassBorderTop
import com.nexa.callui.ui.theme.LightGlassFillBottom
import com.nexa.callui.ui.theme.LightGlassFillTop
import com.nexa.callui.ui.theme.LightGlassShadow
import com.nexa.callui.ui.theme.PearlMistBg
import com.nexa.callui.ui.theme.RealmeBlue
import com.nexa.callui.ui.theme.RealmeGreen
import com.nexa.callui.ui.theme.RealmeGreenVibrant
import com.nexa.callui.ui.theme.RealmeRed
import com.nexa.callui.ui.theme.RealmeRedDeep
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun LiquidGlassBackground(
    modifier: Modifier = Modifier,
    showBackdropArtwork: Boolean = true,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(PearlMistBg)
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x55BAE6FD), Color.Transparent),
                        center = Offset(size.width * 0.16f, size.height * 0.14f),
                        radius = size.width * 0.85f
                    )
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x45D1FAE5), Color.Transparent),
                        center = Offset(size.width * 0.85f, size.height * 0.72f),
                        radius = size.width * 0.80f
                    )
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x40E0E7FF), Color.Transparent),
                        center = Offset(size.width * 0.50f, size.height * 0.42f),
                        radius = size.width * 0.72f
                    )
                )
            }
    ) {
        if (showBackdropArtwork) {
            Image(
                painter = painterResource(id = R.drawable.img_realme_light_glass_1796200242379),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(0.68f)
            )
        }
        content()
    }
}

@Composable
fun LiquidGlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(28.dp),
    tintTop: Color = LightGlassFillTop,
    tintBottom: Color = LightGlassFillBottom,
    borderBrush: Brush = Brush.linearGradient(
        colors = listOf(LightGlassBorderTop, LightGlassBorderBottom, Color(0x99FFFFFF))
    ),
    elevation: Dp = 10.dp,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .shadow(
                elevation = elevation,
                shape = shape,
                ambientColor = LightGlassShadow,
                spotColor = LightGlassShadow
            )
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(tintTop, tintBottom)
                )
            )
            .border(width = 1.dp, brush = borderBrush, shape = shape)
            .padding(contentPadding),
        content = content
    )
}

@Composable
fun LiquidGlassActionCircle(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 66.dp,
    enabled: Boolean = true,
    isActive: Boolean = false,
    containerTop: Color = if (isActive) Color(0xE62563EB) else Color(0xD9FFFFFF),
    containerBottom: Color = if (isActive) Color(0xCC1D6FE8) else Color(0xA6F1F5F9),
    borderColor: Color = if (isActive) Color(0x9993C5FD) else Color(0xFFFFFFFF),
    iconTint: Color = if (isActive) Color.White else InkPrimary,
    label: String? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier.alpha(if (enabled) 1f else 0.45f)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(size)
                .shadow(
                    elevation = if (isActive) 10.dp else 6.dp,
                    shape = CircleShape,
                    ambientColor = if (isActive) RealmeBlue.copy(alpha = 0.25f) else LightGlassShadow,
                    spotColor = if (isActive) RealmeBlue.copy(alpha = 0.25f) else LightGlassShadow
                )
                .clip(CircleShape)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(containerTop, containerBottom)
                    )
                )
                .border(
                    BorderStroke(
                        1.dp,
                        Brush.linearGradient(
                            listOf(borderColor, LightGlassBorderBottom)
                        )
                    ),
                    CircleShape
                )
                .clickable(
                    enabled = enabled,
                    interactionSource = interactionSource,
                    indication = ripple(bounded = true, color = if (isActive) Color.White else RealmeBlue),
                    role = Role.Button,
                    onClick = onClick
                )
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = iconTint,
                modifier = Modifier.size(size * 0.40f)
            )
        }
        if (label != null) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = if (isActive) RealmeBlue else InkSecondary,
                fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Medium,
                maxLines = 1
            )
        }
    }
}

@Composable
fun AcceptGlassButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 72.dp,
    pulse: Boolean = false,
    label: String? = null
) {
    val scale = if (pulse) {
        val transition = rememberInfiniteTransition(label = "accept_pulse")
        val anim by transition.animateFloat(
            initialValue = 1.0f,
            targetValue = 1.06f,
            animationSpec = infiniteRepeatable(
                animation = tween(850),
                repeatMode = RepeatMode.Reverse
            ),
            label = "accept_scale"
        )
        anim
    } else {
        1.0f
    }

    LiquidGlassActionCircle(
        icon = icon,
        contentDescription = contentDescription,
        onClick = onClick,
        modifier = modifier.graphicsLayer {
            scaleX = scale
            scaleY = scale
        },
        size = size,
        isActive = true,
        containerTop = RealmeGreenVibrant,
        containerBottom = RealmeGreen,
        borderColor = Color(0xCCBBF7D0),
        iconTint = Color.White,
        label = label
    )
}

@Composable
fun RejectGlassButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 72.dp,
    label: String? = null
) {
    LiquidGlassActionCircle(
        icon = icon,
        contentDescription = contentDescription,
        onClick = onClick,
        modifier = modifier,
        size = size,
        isActive = true,
        containerTop = RealmeRed,
        containerBottom = RealmeRedDeep,
        borderColor = Color(0xCCFECACA),
        iconTint = Color.White,
        label = label
    )
}

@Composable
fun CallerGlassAvatar(
    displayName: String,
    photoUri: String?,
    modifier: Modifier = Modifier,
    size: Dp = 96.dp,
    isRinging: Boolean = false
) {
    val context = LocalContext.current
    var bitmap by remember(photoUri) { mutableStateOf<ImageBitmap?>(null) }

    LaunchedEffect(photoUri) {
        bitmap = if (photoUri.isNullOrBlank()) {
            null
        } else {
            withContext(Dispatchers.IO) {
                runCatching {
                    context.contentResolver.openInputStream(Uri.parse(photoUri))?.use { stream ->
                        BitmapFactory.decodeStream(stream)?.asImageBitmap()
                    }
                }.getOrNull()
            }
        }
    }

    val initials = remember(displayName) {
        val parts = displayName.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
        when {
            parts.size >= 2 -> "${parts.first().first().uppercaseChar()}${parts[1].first().uppercaseChar()}"
            parts.size == 1 && parts.first().first().isLetter() -> parts.first().take(2).uppercase()
            else -> "#"
        }
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.size(if (isRinging) size + 36.dp else size)
    ) {
        if (isRinging) {
            val transition = rememberInfiniteTransition(label = "avatar_rings")
            val wave1 by transition.animateFloat(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(1800, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart
                ),
                label = "wave_1"
            )
            val wave2 by transition.animateFloat(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(1800, delayMillis = 900, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart
                ),
                label = "wave_2"
            )
            listOf(wave1, wave2).forEach { progress ->
                val ringScale = 1.0f + (progress * 0.34f)
                val ringAlpha = (1f - progress) * 0.42f
                Box(
                    modifier = Modifier
                        .size(size)
                        .graphicsLayer {
                            scaleX = ringScale
                            scaleY = ringScale
                            alpha = ringAlpha
                        }
                        .clip(CircleShape)
                        .border(
                            width = 2.dp,
                            color = RealmeBlue.copy(alpha = 0.55f),
                            shape = CircleShape
                        )
                        .background(Color(0x33FFFFFF))
                )
            }
        }

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(size)
                .shadow(
                    elevation = 14.dp,
                    shape = CircleShape,
                    ambientColor = LightGlassShadow,
                    spotColor = LightGlassShadow
                )
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        colors = listOf(Color(0xFFE0F2FE), Color(0xFFE0E7FF), Color(0xFFD1FAE5))
                    )
                )
                .border(
                    width = 3.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(Color.White, Color(0xCCFFFFFF), Color(0x99CBD5E1))
                    ),
                    shape = CircleShape
                )
        ) {
            val loaded = bitmap
            if (loaded != null) {
                Image(
                    bitmap = loaded,
                    contentDescription = displayName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                )
            } else {
                Text(
                    text = initials,
                    color = InkPrimary,
                    fontSize = (size.value * 0.34f).sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
fun GlassStatusBadge(
    text: String,
    dotColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = Color(0xCCFFFFFF),
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, Color(0xFFFFFFFF)),
        shadowElevation = 3.dp,
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                color = InkPrimary
            )
        }
    }
}
