package com.nexa.callui.ui.call

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.outlined.OpenInFull
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nexa.callui.R
import com.nexa.callui.telecom.CallController
import com.nexa.callui.telecom.NexaCallState
import com.nexa.callui.telecom.formatCallDuration
import com.nexa.callui.ui.components.AcceptGlassButton
import com.nexa.callui.ui.components.CallerGlassAvatar
import com.nexa.callui.ui.components.GlassStatusBadge
import com.nexa.callui.ui.components.LiquidGlassCard
import com.nexa.callui.ui.components.RejectGlassButton
import com.nexa.callui.ui.theme.CrimsonRose
import com.nexa.callui.ui.theme.CrimsonRoseBorder
import com.nexa.callui.ui.theme.CrimsonRoseGlass
import com.nexa.callui.ui.theme.GlassBorderLight
import com.nexa.callui.ui.theme.GlassFillBottom
import com.nexa.callui.ui.theme.GlassFillTop
import com.nexa.callui.ui.theme.IceCyan
import com.nexa.callui.ui.theme.MintEmerald
import com.nexa.callui.ui.theme.ObsidianSurface
import com.nexa.callui.ui.theme.TextPrimary
import com.nexa.callui.ui.theme.TextSecondary
import kotlinx.coroutines.delay

/**
 * Compact floating Liquid Glass incoming call card shown over games when permitted.
 * Answering keeps the underlying game in the foreground without launching an Activity.
 */
@Composable
fun CompactIncomingGlassOverlay(
    onAccept: () -> Unit,
    onReject: () -> Unit,
    onExpand: () -> Unit
) {
    val call by CallController.primaryCall.collectAsStateWithLifecycle()
    val current = call ?: return

    AnimatedVisibility(
        visible = current.state == NexaCallState.RINGING,
        enter = slideInVertically { -it } + fadeIn(),
        exit = fadeOut()
    ) {
        LiquidGlassCard(
            shape = RoundedCornerShape(28.dp),
            elevatedDarkFill = ObsidianSurface.copy(alpha = 0.86f),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("compact_incoming_glass_card")
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    CallerGlassAvatar(
                        displayName = current.displayName,
                        photoUri = current.photoUri,
                        size = 48.dp,
                        isRinging = true
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            GlassStatusBadge(
                                text = stringResource(R.string.status_incoming_call),
                                dotColor = MintEmerald
                            )
                        }
                        Text(
                            text = current.displayName,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                        Text(
                            text = current.phoneNumber,
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(
                        onClick = onExpand,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("overlay_expand_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.OpenInFull,
                            contentDescription = "Open full call screen",
                            tint = TextSecondary
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(50))
                            .background(CrimsonRoseGlass)
                            .border(1.dp, CrimsonRoseBorder, RoundedCornerShape(50))
                            .clickable(onClick = onReject)
                            .padding(vertical = 10.dp)
                            .testTag("overlay_reject_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CallEnd,
                            contentDescription = stringResource(R.string.action_decline),
                            tint = Color(0xFFFEE2E2),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.action_decline),
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(0xFFFEE2E2)
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(50))
                            .background(Color(0x4D22C55E))
                            .border(1.dp, Color(0x994ADE80), RoundedCornerShape(50))
                            .clickable(onClick = onAccept)
                            .padding(vertical = 10.dp)
                            .testTag("overlay_accept_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Call,
                            contentDescription = stringResource(R.string.action_answer),
                            tint = Color(0xFFDCFCE7),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.action_answer),
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(0xFFDCFCE7)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Small draggable translucent Liquid Glass pill shown during active calls while gaming.
 * Tapping the pill opens the full Ongoing Call UI ("Return to Call").
 */
@Composable
fun FloatingReturnToCallPill(
    onReturnToCall: () -> Unit,
    onToggleMute: () -> Unit,
    onEndCall: () -> Unit,
    onDragDelta: (Float, Float) -> Unit
) {
    val call by CallController.primaryCall.collectAsStateWithLifecycle()
    val current = call ?: return

    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(current.state, current.connectTimeMillis) {
        while (current.state == NexaCallState.ACTIVE) {
            nowMillis = System.currentTimeMillis()
            delay(1000L)
        }
    }

    val statusText = when {
        current.state == NexaCallState.ACTIVE && current.connectTimeMillis > 0L -> {
            formatCallDuration(nowMillis - current.connectTimeMillis)
        }
        current.state == NexaCallState.HOLDING -> "HOLD"
        current.state == NexaCallState.DIALING -> "DIAL"
        else -> "CALL"
    }

    Surface(
        color = Color.Transparent,
        shape = RoundedCornerShape(50),
        border = BorderStroke(
            1.dp,
            Brush.linearGradient(listOf(GlassBorderLight, IceCyan.copy(alpha = 0.45f)))
        ),
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(ObsidianSurface.copy(alpha = 0.84f))
            .background(Brush.verticalGradient(listOf(GlassFillTop, GlassFillBottom)))
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    onDragDelta(dragAmount.x, dragAmount.y)
                }
            }
            .testTag("return_to_call_pill")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(start = 12.dp, end = 6.dp, top = 4.dp, bottom = 4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable(onClick = onReturnToCall)
                    .padding(vertical = 8.dp, horizontal = 4.dp)
                    .testTag("pill_return_area")
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(if (current.state == NexaCallState.HOLDING) IceCyan else MintEmerald)
                )
                Column {
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextPrimary
                    )
                    Text(
                        text = stringResource(R.string.action_return_to_call),
                        style = MaterialTheme.typography.bodyMedium,
                        color = IceCyan,
                        maxLines = 1
                    )
                }
            }

            IconButton(
                onClick = onToggleMute,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(if (current.isMuted) IceCyan.copy(alpha = 0.25f) else Color(0x1EFFFFFF))
                    .testTag("pill_mute_button")
            ) {
                Icon(
                    imageVector = if (current.isMuted) Icons.Filled.MicOff else Icons.Filled.Mic,
                    contentDescription = if (current.isMuted) {
                        stringResource(R.string.action_unmute)
                    } else {
                        stringResource(R.string.action_mute)
                    },
                    tint = if (current.isMuted) IceCyan else TextPrimary,
                    modifier = Modifier.size(18.dp)
                )
            }

            IconButton(
                onClick = onEndCall,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(CrimsonRoseGlass)
                    .testTag("pill_end_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.CallEnd,
                    contentDescription = stringResource(R.string.action_end_call),
                    tint = Color(0xFFFEE2E2),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
