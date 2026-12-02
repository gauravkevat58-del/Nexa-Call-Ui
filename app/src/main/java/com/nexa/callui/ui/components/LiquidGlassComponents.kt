package com.nexa.callui.ui.components

import android.graphics.BitmapFactory
import android.net.Uri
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asImageBitmap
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
import com.nexa.callui.ui.theme.CrimsonRose
import com.nexa.callui.ui.theme.CrimsonRoseBorder
import com.nexa.callui.ui.theme.CrimsonRoseGlass
import com.nexa.callui.ui.theme.GlassBorderLight
import com.nexa.callui.ui.theme.GlassBorderSubtle
import com.nexa.callui.ui.theme.GlassFillBottom
import com.nexa.callui.ui.theme.GlassFillTop
import com.nexa.callui.ui.theme.IceCyan
import com.nexa.callui.ui.theme.MintEmerald
import com.nexa.callui.ui.theme.MintEmeraldBorder
import com.nexa.callui.ui.theme.MintEmeraldGlass
import com.nexa.callui.ui.theme.ObsidianSurface
import com.nexa.callui.ui.theme.ObsidianVoid
import com.nexa.callui.ui.theme.TextPrimary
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
            .background(ObsidianVoid)
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x2838BDF8), Color.Transparent),
                        center = Offset(size.width * 0.18f, size.height * 0.12f),
                        radius = size.width * 0.85f
                    )
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x2022C55E), Color.Transparent),
                        center = Offset(size.width * 0.86f, size.height * 0.78f),
                        radius = size.width * 0.75f
                    )
                )
            }
    ) {
        if (showBackdropArtwork) {
            Image(
                painter = painterResource(id = R.drawable.img_glass_backdrop_1796197184585),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(0.32f)
            )
        }
        content()
    }
}

@Composable
fun LiquidGlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(26.dp),
    tintTop: Color = GlassFillTop,
    tintBottom: Color = GlassFillBottom,
    elevatedDarkFill: Color = ObsidianSurface.copy(alpha = 0.74f),
    borderBrush: Brush = Brush.linearGradient(
        colors = listOf(GlassBorderLight, GlassBorderSubtle, Color(0x3838BDF8))
    ),
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .clip(shape)
            .background(elevatedDarkFill)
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
    size: Dp = 64.dp,
    containerColor: Color = Color(0x24FFFFFF),
    borderColor: Color = GlassBorderLight,
    iconTint: Color = TextPrimary,
    label: String? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = modifier
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            containerColor.copy(alpha = (containerColor.alpha + 0.14f).coerceAtMost(0.95f)),
                            containerColor
                        )
                    )
                )
                .border(
                    BorderStroke(
                        1.2.dp,
                        Brush.linearGradient(
                            listOf(borderColor, borderColor.copy(alpha = 0.25f))
                        )
                    ),
                    CircleShape
                )
                .clickable(
                    interactionSource = interactionSource,
                    indication = ripple(bounded = true, color = Color.White),
                    role = Role.Button,
                    onClick = onClick
                )
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = iconTint,
                modifier = Modifier.size(size * 0.42f)
            )
        }
        if (label != null) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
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
    size: Dp = 64.dp,
    label: String? = null
) {
    LiquidGlassActionCircle(
        icon = icon,
        contentDescription = contentDescription,
        onClick = onClick,
        modifier = modifier,
        size = size,
        containerColor = MintEmeraldGlass,
        borderColor = MintEmeraldBorder,
        iconTint = Color(0xFFDCFCE7),
        label = label
    )
}

@Composable
fun RejectGlassButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 64.dp,
    label: String? = null
) {
    LiquidGlassActionCircle(
        icon = icon,
        contentDescription = contentDescription,
        onClick = onClick,
        modifier = modifier,
        size = size,
        containerColor = CrimsonRoseGlass,
        borderColor = CrimsonRoseBorder,
        iconTint = Color(0xFFFEE2E2),
        label = label
    )
}

@Composable
fun CallerGlassAvatar(
    displayName: String,
    photoUri: String?,
    modifier: Modifier = Modifier,
    size: Dp = 76.dp,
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

    val pulseAlpha = if (isRinging) {
        val transition = rememberInfiniteTransition(label = "avatar_pulse")
        val anim by transition.animateFloat(
            initialValue = 0.2f,
            targetValue = 0.75f,
            animationSpec = infiniteRepeatable(
                animation = tween(900),
                repeatMode = RepeatMode.Reverse
            ),
            label = "pulse_alpha"
        )
        anim
    } else {
        0.35f
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0x3838BDF8), Color(0x2822C55E))
                )
            )
            .border(
                width = 1.5.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        IceCyan.copy(alpha = pulseAlpha + 0.2f),
                        MintEmerald.copy(alpha = pulseAlpha)
                    )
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
                color = TextPrimary,
                fontSize = (size.value * 0.34f).sp,
                fontWeight = FontWeight.SemiBold
            )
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
        color = Color(0x22FFFFFF),
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, GlassBorderSubtle),
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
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
                color = TextPrimary
            )
        }
    }
}
