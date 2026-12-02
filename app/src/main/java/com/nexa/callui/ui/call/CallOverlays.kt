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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nexa.callui.R
import com.nexa.callui.telecom.CallController
import com.nexa.callui.telecom.NexaCallState
import com.nexa.callui.telecom.formatCallDuration
import com.nexa.callui.ui.components.CallerGlassAvatar
import com.nexa.callui.ui.components.GlassStatusBadge
import com.nexa.callui.ui.components.LiquidGlassCard
import com.nexa.callui.ui.theme.InkPrimary
import com.nexa.callui.ui.theme.InkSecondary
import com.nexa.callui.ui.theme.LightGlassBorderBottom
import com.nexa.callui.ui.theme.LightGlassShadow
import com.nexa.callui.ui.theme.RealmeBlue
import com.nexa.callui.ui.theme.RealmeBlueSoft
import com.nexa.callui.ui.theme.RealmeGreen
import com.nexa.callui.ui.theme.RealmeGreenVibrant
import com.nexa.callui.ui.theme.RealmeRed
import com.nexa.callui.ui.theme.RealmeRedDeep
import kotlinx.coroutines.delay

/**
 * Compact floating realme UI 7 Light Glass incoming call card shown over games when permitted.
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
            shape = RoundedCornerShape(30.dp),
            tintTop = Color(0xF0FFFFFF),
            tintBottom = Color(0xDCF2F6FD),
            elevation = 16.dp,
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
                        size = 50.dp,
                        isRinging = true
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        GlassStatusBadge(
                            text = stringResource(R.string.status_incoming_call),
                            dotColor = RealmeGreen
                        )
                        Text(
                            text = current.displayName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = InkPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                        Text(
                            text = current.phoneNumber,
                            style = MaterialTheme.typography.labelSmall,
                            color = InkSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(
                        onClick = onExpand,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color(0x99FFFFFF))
                            .testTag("overlay_expand_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.OpenInFull,
                            contentDescription = "Open full call screen",
                            tint = InkSecondary,
                            modifier = Modifier.size(20.dp)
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
                            .background(
                                Brush.verticalGradient(listOf(RealmeRed, RealmeRedDeep))
                            )
                            .clickable(onClick = onReject)
                            .padding(vertical = 11.dp)
                            .testTag("overlay_reject_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CallEnd,
                            contentDescription = stringResource(R.string.action_decline),
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.action_decline),
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(50))
                            .background(
                                Brush.verticalGradient(listOf(RealmeGreenVibrant, RealmeGreen))
                            )
                            .clickable(onClick = onAccept)
                            .padding(vertical = 11.dp)
                            .testTag("overlay_accept_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Call,
                            contentDescription = stringResource(R.string.action_answer),
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.action_answer),
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

/**
 * Small draggable frosted Light Glass pill shown during active calls while gaming.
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
            Brush.linearGradient(listOf(Color.White, LightGlassBorderBottom))
        ),
        modifier = Modifier
            .shadow(
                elevation = 12.dp,
                shape = RoundedCornerShape(50),
                ambientColor = LightGlassShadow,
                spotColor = LightGlassShadow
            )
            .clip(RoundedCornerShape(50))
            .background(
                Brush.verticalGradient(listOf(Color(0xF2FFFFFF), Color(0xDCF1F5F9)))
            )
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
                        .background(if (current.state == NexaCallState.HOLDING) RealmeBlue else RealmeGreen)
                )
                Column {
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.labelSmall,
                        color = InkPrimary
                    )
                    Text(
                        text = stringResource(R.string.action_return_to_call),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = RealmeBlue,
                        maxLines = 1
                    )
                }
            }

            IconButton(
                onClick = onToggleMute,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(if (current.isMuted) RealmeBlueSoft else Color(0x99E2E8F0))
                    .border(
                        1.dp,
                        if (current.isMuted) RealmeBlue.copy(alpha = 0.4f) else Color.White,
                        CircleShape
                    )
                    .testTag("pill_mute_button")
            ) {
                Icon(
                    imageVector = if (current.isMuted) Icons.Filled.MicOff else Icons.Filled.Mic,
                    contentDescription = if (current.isMuted) {
                        stringResource(R.string.action_unmute)
                    } else {
                        stringResource(R.string.action_mute)
                    },
                    tint = if (current.isMuted) RealmeBlue else InkPrimary,
                    modifier = Modifier.size(18.dp)
                )
            }

            IconButton(
                onClick = onEndCall,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Brush.verticalGradient(listOf(RealmeRed, RealmeRedDeep)))
                    .testTag("pill_end_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.CallEnd,
                    contentDescription = stringResource(R.string.action_end_call),
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
