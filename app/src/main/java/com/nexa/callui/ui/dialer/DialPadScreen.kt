package com.nexa.callui.ui.dialer

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nexa.callui.R
import com.nexa.callui.data.DeviceContact
import com.nexa.callui.ui.components.AcceptGlassButton
import com.nexa.callui.ui.components.GlassStatusBadge
import com.nexa.callui.ui.components.LiquidGlassCard
import com.nexa.callui.ui.theme.InkMuted
import com.nexa.callui.ui.theme.InkPrimary
import com.nexa.callui.ui.theme.InkSecondary
import com.nexa.callui.ui.theme.JetBrainsMonoFamily
import com.nexa.callui.ui.theme.LightGlassBorderBottom
import com.nexa.callui.ui.theme.LightGlassDockBottom
import com.nexa.callui.ui.theme.LightGlassDockTop
import com.nexa.callui.ui.theme.LightGlassShadow
import com.nexa.callui.ui.theme.RealmeAmber
import com.nexa.callui.ui.theme.RealmeBlue
import com.nexa.callui.ui.theme.RealmeGreen

private data class DialKeySpec(val digit: String, val letters: String)

private val DIAL_ROWS = listOf(
    listOf(DialKeySpec("1", ""), DialKeySpec("2", "ABC"), DialKeySpec("3", "DEF")),
    listOf(DialKeySpec("4", "GHI"), DialKeySpec("5", "JKL"), DialKeySpec("6", "MNO")),
    listOf(DialKeySpec("7", "PQRS"), DialKeySpec("8", "TUV"), DialKeySpec("9", "WXYZ")),
    listOf(DialKeySpec("*", ""), DialKeySpec("0", "+"), DialKeySpec("#", ""))
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DialPadScreen(
    dialedNumber: String,
    matchingContact: DeviceContact?,
    isDefaultDialer: Boolean,
    hapticsEnabled: Boolean,
    onDigitClick: (String) -> Unit,
    onBackspace: () -> Unit,
    onClearNumber: () -> Unit,
    onCallClick: () -> Unit,
    onOpenSetup: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 10.dp)
    ) {
        // Top status pill
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxWidth()
        ) {
            Text(
                text = "NEXA",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = InkPrimary,
                letterSpacing = 1.2.sp
            )

            Surface(
                color = Color(0xCCFFFFFF),
                shape = RoundedCornerShape(50),
                shadowElevation = 3.dp,
                border = BorderStroke(
                    1.dp,
                    if (isDefaultDialer) RealmeGreen.copy(alpha = 0.45f) else RealmeAmber.copy(alpha = 0.55f)
                ),
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable(onClick = onOpenSetup)
                    .testTag("dialpad_role_status_pill")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Shield,
                        contentDescription = null,
                        tint = if (isDefaultDialer) RealmeGreen else RealmeAmber,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (isDefaultDialer) "Default Dialer" else "Set Default Dialer",
                        style = MaterialTheme.typography.labelSmall,
                        color = InkPrimary
                    )
                }
            }
        }

        // Number Display & Contact Match
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxWidth()
                .weight(1f)
        ) {
            AnimatedVisibility(visible = matchingContact != null) {
                matchingContact?.let { contact ->
                    GlassStatusBadge(
                        text = contact.name,
                        dotColor = RealmeBlue,
                        modifier = Modifier
                            .padding(bottom = 10.dp)
                            .clickable { onCallClick() }
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = dialedNumber.ifEmpty { "Enter number" },
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = if (dialedNumber.length > 12) 26.sp else 34.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (dialedNumber.isEmpty()) InkMuted else InkPrimary,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("dialpad_number_display")
                )
            }
        }

        // realme UI 7 Light Glass Keypad Dock
        LiquidGlassCard(
            shape = RoundedCornerShape(34.dp),
            tintTop = LightGlassDockTop,
            tintBottom = LightGlassDockBottom,
            elevation = 12.dp,
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 18.dp),
            modifier = Modifier
                .widthIn(max = 460.dp)
                .fillMaxWidth()
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                DIAL_ROWS.forEach { row ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        row.forEach { key ->
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(62.dp)
                                    .shadow(
                                        elevation = 3.dp,
                                        shape = RoundedCornerShape(22.dp),
                                        ambientColor = LightGlassShadow,
                                        spotColor = LightGlassShadow
                                    )
                                    .clip(RoundedCornerShape(22.dp))
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(Color(0xEBFFFFFF), Color(0xC4F1F5F9))
                                        )
                                    )
                                    .border(
                                        1.dp,
                                        Brush.linearGradient(listOf(Color.White, LightGlassBorderBottom)),
                                        RoundedCornerShape(22.dp)
                                    )
                                    .combinedClickable(
                                        onClick = {
                                            if (hapticsEnabled) {
                                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            }
                                            onDigitClick(key.digit)
                                        },
                                        onLongClick = {
                                            if (key.digit == "0") {
                                                if (hapticsEnabled) {
                                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                                }
                                                onDigitClick("+")
                                            }
                                        }
                                    )
                                    .testTag("dial_key_${key.digit}")
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = key.digit,
                                        fontFamily = JetBrainsMonoFamily,
                                        fontSize = 24.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = InkPrimary
                                    )
                                    if (key.letters.isNotEmpty()) {
                                        Text(
                                            text = key.letters,
                                            fontSize = 10.sp,
                                            letterSpacing = 1.4.sp,
                                            color = InkSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Spacer(modifier = Modifier.size(56.dp))

                    AcceptGlassButton(
                        icon = Icons.Filled.Call,
                        contentDescription = stringResource(R.string.action_answer),
                        onClick = onCallClick,
                        size = 68.dp,
                        modifier = Modifier.testTag("dialpad_call_button")
                    )

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .combinedClickable(
                                enabled = dialedNumber.isNotEmpty(),
                                onClick = onBackspace,
                                onLongClick = onClearNumber
                            )
                            .testTag("dialpad_backspace_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Backspace,
                            contentDescription = "Backspace",
                            tint = if (dialedNumber.isNotEmpty()) InkPrimary else InkMuted,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
        }
    }
}
