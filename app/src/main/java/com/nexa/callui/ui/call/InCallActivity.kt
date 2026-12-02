package com.nexa.callui.ui.call

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.BluetoothAudio
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.Dialpad
import androidx.compose.material.icons.filled.Headset
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PhoneInTalk
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nexa.callui.R
import com.nexa.callui.telecom.AudioRoute
import com.nexa.callui.telecom.CallController
import com.nexa.callui.telecom.CallOverlayManager
import com.nexa.callui.telecom.CallSnapshot
import com.nexa.callui.telecom.NexaCallState
import com.nexa.callui.telecom.formatCallDuration
import com.nexa.callui.ui.components.AcceptGlassButton
import com.nexa.callui.ui.components.CallerGlassAvatar
import com.nexa.callui.ui.components.GlassStatusBadge
import com.nexa.callui.ui.components.LiquidGlassActionCircle
import com.nexa.callui.ui.components.LiquidGlassBackground
import com.nexa.callui.ui.components.LiquidGlassCard
import com.nexa.callui.ui.components.RejectGlassButton
import com.nexa.callui.ui.theme.GlassBorderLight
import com.nexa.callui.ui.theme.GlassBorderSubtle
import com.nexa.callui.ui.theme.IceCyan
import com.nexa.callui.ui.theme.JetBrainsMonoFamily
import com.nexa.callui.ui.theme.MintEmerald
import com.nexa.callui.ui.theme.NexaCallUiTheme
import com.nexa.callui.ui.theme.ObsidianSurface
import com.nexa.callui.ui.theme.TextPrimary
import com.nexa.callui.ui.theme.TextSecondary
import kotlinx.coroutines.delay

/**
 * Full Liquid Glass Call Interface opened on demand via "Return to Call",
 * outgoing calls, or lock-screen incoming calls.
 * Never auto-launched when answering a call over an active game.
 */
class InCallActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val initialShowDialpad = intent.getBooleanExtra(EXTRA_SHOW_DIALPAD, false)

        setContent {
            NexaCallUiTheme {
                val call by CallController.primaryCall.collectAsStateWithLifecycle()

                LaunchedEffect(call) {
                    if (call == null) {
                        finish()
                    }
                }

                call?.let { snapshot ->
                    InCallScreen(
                        snapshot = snapshot,
                        initialShowDialpad = initialShowDialpad,
                        onMinimizeToGame = {
                            moveTaskToBack(true)
                            finish()
                        }
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        CallOverlayManager.setInCallActivityVisible(true)
    }

    override fun onPause() {
        CallOverlayManager.setInCallActivityVisible(false)
        super.onPause()
    }

    override fun onDestroy() {
        CallOverlayManager.setInCallActivityVisible(false)
        super.onDestroy()
    }

    companion object {
        private const val EXTRA_SHOW_DIALPAD = "extra_show_dialpad"

        fun createIntent(context: Context, showDialpad: Boolean = false): Intent {
            return Intent(context, InCallActivity::class.java).apply {
                addFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_SINGLE_TOP or
                        Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
                )
                putExtra(EXTRA_SHOW_DIALPAD, showDialpad)
            }
        }
    }
}

@Composable
private fun InCallScreen(
    snapshot: CallSnapshot,
    initialShowDialpad: Boolean,
    onMinimizeToGame: () -> Unit
) {
    var showKeypad by remember { mutableStateOf(initialShowDialpad) }
    var dtmfInput by remember { mutableStateOf("") }
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(snapshot.state, snapshot.connectTimeMillis) {
        while (snapshot.state == NexaCallState.ACTIVE) {
            nowMillis = System.currentTimeMillis()
            delay(1000L)
        }
    }

    val statusText = when (snapshot.state) {
        NexaCallState.RINGING -> stringResource(R.string.status_incoming_call)
        NexaCallState.DIALING -> stringResource(R.string.status_dialing)
        NexaCallState.CONNECTING -> stringResource(R.string.status_connecting)
        NexaCallState.ACTIVE -> {
            if (snapshot.connectTimeMillis > 0L) {
                formatCallDuration(nowMillis - snapshot.connectTimeMillis)
            } else {
                stringResource(R.string.status_active)
            }
        }
        NexaCallState.HOLDING -> stringResource(R.string.status_on_hold)
        NexaCallState.DISCONNECTING -> stringResource(R.string.status_disconnecting)
        else -> stringResource(R.string.status_ended)
    }

    val badgeColor = when (snapshot.state) {
        NexaCallState.ACTIVE -> MintEmerald
        NexaCallState.RINGING, NexaCallState.DIALING -> IceCyan
        else -> TextSecondary
    }

    LiquidGlassBackground(showBackdropArtwork = true) {
        BoxWithConstraints(
            contentAlignment = Alignment.TopCenter,
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxSize()
            ) {
                // Top bar: Minimize back to game + Brand badge
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Surface(
                        color = Color(0x22FFFFFF),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, GlassBorderSubtle),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable(onClick = onMinimizeToGame)
                            .testTag("incall_minimize_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.KeyboardArrowDown,
                                contentDescription = stringResource(R.string.action_back_to_game),
                                tint = TextPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = stringResource(R.string.action_back_to_game),
                                style = MaterialTheme.typography.labelLarge,
                                color = TextPrimary
                            )
                        }
                    }

                    GlassStatusBadge(
                        text = if (snapshot.state == NexaCallState.ACTIVE) "HD VOICE" else "NEXA CALL",
                        dotColor = badgeColor
                    )
                }

                // Caller Identity Card
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(top = 12.dp)
                ) {
                    CallerGlassAvatar(
                        displayName = snapshot.displayName,
                        photoUri = snapshot.photoUri,
                        size = 104.dp,
                        isRinging = snapshot.state == NexaCallState.RINGING ||
                            snapshot.state == NexaCallState.DIALING
                    )
                    Text(
                        text = snapshot.displayName,
                        style = MaterialTheme.typography.displaySmall,
                        color = TextPrimary,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = snapshot.phoneNumber,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontFamily = JetBrainsMonoFamily
                        ),
                        color = TextSecondary
                    )
                    GlassStatusBadge(
                        text = statusText,
                        dotColor = badgeColor
                    )
                }

                // Inline DTMF Keypad when toggled
                AnimatedVisibility(visible = showKeypad && snapshot.state != NexaCallState.RINGING) {
                    LiquidGlassCard(
                        shape = RoundedCornerShape(26.dp),
                        contentPadding = PaddingValues(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (dtmfInput.isNotEmpty()) {
                                Text(
                                    text = dtmfInput,
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontFamily = JetBrainsMonoFamily
                                    ),
                                    color = IceCyan,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            val rows = listOf(
                                listOf('1', '2', '3'),
                                listOf('4', '5', '6'),
                                listOf('7', '8', '9'),
                                listOf('*', '0', '#')
                            )
                            rows.forEach { row ->
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    row.forEach { digit ->
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp)
                                                .clip(RoundedCornerShape(16.dp))
                                                .background(Color(0x1CFFFFFF))
                                                .border(
                                                    1.dp,
                                                    GlassBorderSubtle,
                                                    RoundedCornerShape(16.dp)
                                                )
                                                .clickable {
                                                    dtmfInput += digit
                                                    CallController.playDtmfTone(digit, snapshot.callId)
                                                }
                                        ) {
                                            Text(
                                                text = digit.toString(),
                                                fontFamily = JetBrainsMonoFamily,
                                                fontSize = 20.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = TextPrimary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Controls Dock
                LiquidGlassCard(
                    shape = RoundedCornerShape(32.dp),
                    elevatedDarkFill = ObsidianSurface.copy(alpha = 0.78f),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 22.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (snapshot.state == NexaCallState.RINGING) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            RejectGlassButton(
                                icon = Icons.Filled.CallEnd,
                                contentDescription = stringResource(R.string.action_decline),
                                onClick = { CallController.rejectCall(snapshot.callId) },
                                size = 72.dp,
                                label = stringResource(R.string.action_decline),
                                modifier = Modifier.testTag("incall_reject_button")
                            )
                            AcceptGlassButton(
                                icon = Icons.Filled.Call,
                                contentDescription = stringResource(R.string.action_answer),
                                onClick = { CallController.answerCall(snapshot.callId) },
                                size = 72.dp,
                                label = stringResource(R.string.action_answer),
                                modifier = Modifier.testTag("incall_accept_button")
                            )
                        }
                    } else {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(20.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                LiquidGlassActionCircle(
                                    icon = if (snapshot.isMuted) Icons.Filled.MicOff else Icons.Filled.Mic,
                                    contentDescription = stringResource(R.string.action_mute),
                                    onClick = { CallController.toggleMute() },
                                    containerColor = if (snapshot.isMuted) {
                                        IceCyan.copy(alpha = 0.30f)
                                    } else {
                                        Color(0x22FFFFFF)
                                    },
                                    borderColor = if (snapshot.isMuted) IceCyan else GlassBorderLight,
                                    iconTint = if (snapshot.isMuted) IceCyan else TextPrimary,
                                    label = if (snapshot.isMuted) {
                                        stringResource(R.string.action_unmute)
                                    } else {
                                        stringResource(R.string.action_mute)
                                    },
                                    modifier = Modifier.testTag("incall_mute_button")
                                )

                                LiquidGlassActionCircle(
                                    icon = Icons.Filled.Dialpad,
                                    contentDescription = stringResource(R.string.action_keypad),
                                    onClick = { showKeypad = !showKeypad },
                                    containerColor = if (showKeypad) {
                                        IceCyan.copy(alpha = 0.30f)
                                    } else {
                                        Color(0x22FFFFFF)
                                    },
                                    borderColor = if (showKeypad) IceCyan else GlassBorderLight,
                                    iconTint = if (showKeypad) IceCyan else TextPrimary,
                                    label = stringResource(R.string.action_keypad),
                                    modifier = Modifier.testTag("incall_keypad_button")
                                )

                                val isSpeaker = snapshot.audioRoute == AudioRoute.SPEAKER
                                val audioIcon = when (snapshot.audioRoute) {
                                    AudioRoute.SPEAKER -> Icons.AutoMirrored.Filled.VolumeUp
                                    AudioRoute.BLUETOOTH -> Icons.Filled.BluetoothAudio
                                    AudioRoute.WIRED_HEADSET -> Icons.Filled.Headset
                                    AudioRoute.EARPIECE -> Icons.Filled.PhoneInTalk
                                }
                                val audioLabel = when (snapshot.audioRoute) {
                                    AudioRoute.SPEAKER -> "Speaker"
                                    AudioRoute.BLUETOOTH -> "Bluetooth"
                                    AudioRoute.WIRED_HEADSET -> "Headset"
                                    AudioRoute.EARPIECE -> "Earpiece"
                                }
                                LiquidGlassActionCircle(
                                    icon = audioIcon,
                                    contentDescription = stringResource(R.string.action_speaker),
                                    onClick = { CallController.toggleSpeaker() },
                                    containerColor = if (isSpeaker) {
                                        IceCyan.copy(alpha = 0.30f)
                                    } else {
                                        Color(0x22FFFFFF)
                                    },
                                    borderColor = if (isSpeaker) IceCyan else GlassBorderLight,
                                    iconTint = if (isSpeaker) IceCyan else TextPrimary,
                                    label = audioLabel,
                                    modifier = Modifier.testTag("incall_speaker_button")
                                )

                                if (snapshot.canHold) {
                                    val isHold = snapshot.state == NexaCallState.HOLDING
                                    LiquidGlassActionCircle(
                                        icon = if (isHold) Icons.Filled.PlayArrow else Icons.Filled.Pause,
                                        contentDescription = if (isHold) {
                                            stringResource(R.string.action_resume)
                                        } else {
                                            stringResource(R.string.action_hold)
                                        },
                                        onClick = { CallController.toggleHold(snapshot.callId) },
                                        containerColor = if (isHold) {
                                            IceCyan.copy(alpha = 0.30f)
                                        } else {
                                            Color(0x22FFFFFF)
                                        },
                                        borderColor = if (isHold) IceCyan else GlassBorderLight,
                                        iconTint = if (isHold) IceCyan else TextPrimary,
                                        label = if (isHold) {
                                            stringResource(R.string.action_resume)
                                        } else {
                                            stringResource(R.string.action_hold)
                                        }
                                    )
                                }
                            }

                            RejectGlassButton(
                                icon = Icons.Filled.CallEnd,
                                contentDescription = stringResource(R.string.action_end_call),
                                onClick = { CallController.endCall(snapshot.callId) },
                                size = 70.dp,
                                modifier = Modifier.testTag("incall_end_button")
                            )
                        }
                    }
                }
            }
        }
    }
}
