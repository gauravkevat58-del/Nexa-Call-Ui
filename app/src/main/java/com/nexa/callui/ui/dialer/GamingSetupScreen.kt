package com.nexa.callui.ui.dialer

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.nexa.callui.R
import com.nexa.callui.data.NexaSettings
import com.nexa.callui.ui.components.GlassStatusBadge
import com.nexa.callui.ui.components.LiquidGlassCard
import com.nexa.callui.ui.theme.AmberGold
import com.nexa.callui.ui.theme.GlassBorderSubtle
import com.nexa.callui.ui.theme.IceCyan
import com.nexa.callui.ui.theme.MintEmerald
import com.nexa.callui.ui.theme.MintEmeraldGlass
import com.nexa.callui.ui.theme.TextMuted
import com.nexa.callui.ui.theme.TextPrimary
import com.nexa.callui.ui.theme.TextSecondary

@Composable
fun GamingSetupScreen(
    status: DeviceCapabilitiesStatus,
    settings: NexaSettings,
    onRequestDefaultDialer: () -> Unit,
    onRequestCorePermissions: () -> Unit,
    onRequestOverlayPermission: () -> Unit,
    onRequestFullScreenIntentSettings: () -> Unit,
    onOpenAppInfoSettings: () -> Unit,
    onOpenBatterySettings: () -> Unit,
    onToggleKeepGameInForeground: (Boolean) -> Unit,
    onToggleFloatingIncomingOverlay: (Boolean) -> Unit,
    onToggleFloatingReturnPill: (Boolean) -> Unit,
    onToggleDialpadHaptics: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(bottom = 24.dp),
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize()
        ) {
            item {
                Column(modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)) {
                    Text(
                        text = "Gaming & Dialer Setup",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = status.deviceSummary,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }

            // 1. Default Dialer Role Card
            item {
                LiquidGlassCard(
                    shape = RoundedCornerShape(26.dp),
                    contentPadding = PaddingValues(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            GlassStatusBadge(
                                text = if (status.isDefaultDialer) "ROLE_DIALER ACTIVE" else "ACTION REQUIRED",
                                dotColor = if (status.isDefaultDialer) MintEmerald else AmberGold
                            )
                            Icon(
                                imageVector = Icons.Filled.PhoneAndroid,
                                contentDescription = null,
                                tint = IceCyan
                            )
                        }
                        Text(
                            text = if (status.isDefaultDialer) {
                                stringResource(R.string.default_dialer_active)
                            } else {
                                stringResource(R.string.default_dialer_inactive)
                            },
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary
                        )
                        Text(
                            text = "Android binds NEXA's InCallService only when NEXA Call UI holds the Default Phone app role (RoleManager.ROLE_DIALER).",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                        Button(
                            onClick = onRequestDefaultDialer,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (status.isDefaultDialer) Color(0x28FFFFFF) else MintEmeraldGlass,
                                contentColor = TextPrimary
                            ),
                            border = BorderStroke(
                                1.dp,
                                if (status.isDefaultDialer) GlassBorderSubtle else MintEmerald.copy(alpha = 0.75f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("request_default_dialer_button")
                        ) {
                            Text(
                                text = if (status.isDefaultDialer) {
                                    "Default Dialer Active"
                                } else {
                                    stringResource(R.string.set_default_dialer)
                                }
                            )
                        }
                    }
                }
            }

            // 2. Gaming Call Behavior Card
            item {
                LiquidGlassCard(
                    shape = RoundedCornerShape(26.dp),
                    contentPadding = PaddingValues(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.SportsEsports,
                                contentDescription = null,
                                tint = IceCyan
                            )
                            Text(
                                text = "BGMI & Free Fire Call Behavior",
                                style = MaterialTheme.typography.titleLarge,
                                color = TextPrimary
                            )
                        }
                        SettingSwitchRow(
                            title = "Keep game in foreground",
                            subtitle = "Never auto-launch full-screen call UI when unlocked or after answering.",
                            checked = settings.keepGameInForeground,
                            onCheckedChange = onToggleKeepGameInForeground,
                            testTag = "switch_keep_game_foreground"
                        )
                        HorizontalDivider(color = GlassBorderSubtle)
                        SettingSwitchRow(
                            title = "Floating Glass incoming card",
                            subtitle = "Show compact top overlay when Display over other apps is granted (falls back to CallStyle heads-up notification).",
                            checked = settings.floatingIncomingOverlay,
                            onCheckedChange = onToggleFloatingIncomingOverlay,
                            testTag = "switch_floating_incoming"
                        )
                        HorizontalDivider(color = GlassBorderSubtle)
                        SettingSwitchRow(
                            title = "Floating Return-to-Call pill",
                            subtitle = "Draggable glass pill during active calls with live timer, Mute, End, and tap-to-open call UI.",
                            checked = settings.floatingReturnPill,
                            onCheckedChange = onToggleFloatingReturnPill,
                            testTag = "switch_floating_pill"
                        )
                        HorizontalDivider(color = GlassBorderSubtle)
                        SettingSwitchRow(
                            title = "Dialpad tactile feedback",
                            subtitle = "Subtle vibration when tapping keypad digits.",
                            checked = settings.dialpadHaptics,
                            onCheckedChange = onToggleDialpadHaptics,
                            testTag = "switch_dialpad_haptics"
                        )
                    }
                }
            }

            // 3. Permissions & System Capabilities Checklist
            item {
                LiquidGlassCard(
                    shape = RoundedCornerShape(26.dp),
                    contentPadding = PaddingValues(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Security,
                                contentDescription = null,
                                tint = MintEmerald
                            )
                            Text(
                                text = "Permissions & System Readiness",
                                style = MaterialTheme.typography.titleLarge,
                                color = TextPrimary
                            )
                        }

                        PermissionStatusRow(
                            title = "Phone & Calling Permissions",
                            subtitle = "CALL_PHONE, READ_PHONE_STATE, ANSWER_PHONE_CALLS, Contacts & Call Log",
                            granted = status.hasCallPhone && status.hasReadPhoneState && status.hasAnswerCalls,
                            actionLabel = "Grant",
                            onAction = onRequestCorePermissions
                        )
                        PermissionStatusRow(
                            title = "Notifications (Android 13+)",
                            subtitle = "Required for heads-up incoming alerts & ongoing Return-to-Call notification",
                            granted = status.hasPostNotifications,
                            actionLabel = "Grant",
                            onAction = onRequestCorePermissions
                        )
                        PermissionStatusRow(
                            title = "Display Over Other Apps",
                            subtitle = if (status.canDrawOverlays) {
                                "Floating Glass Card & Return-to-Call Pill enabled"
                            } else {
                                "Optional: grants compact overlay over BGMI / Free Fire; notifications still work without it"
                            },
                            granted = status.canDrawOverlays,
                            actionLabel = "Allow",
                            onAction = onRequestOverlayPermission
                        )
                        PermissionStatusRow(
                            title = "Lock-Screen Full Intent (Android 14)",
                            subtitle = "Allows full-screen call screen only when phone is locked or screen is off",
                            granted = status.canUseFullScreenIntent,
                            actionLabel = "Check",
                            onAction = onRequestFullScreenIntentSettings
                        )

                        HorizontalDivider(color = GlassBorderSubtle)

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Optional Shizuku Helper",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary
                                )
                                Text(
                                    text = if (status.isShizukuInstalled) {
                                        "Shizuku detected (not required — NEXA works natively via Android Telecom)."
                                    } else {
                                        "Not installed. NEXA does NOT require Shizuku, root, or Accessibility Service."
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextMuted
                                )
                            }
                        }
                    }
                }
            }

            // 4. Xiaomi HyperOS 1 & Redmi 12C Setup Guide
            item {
                LiquidGlassCard(
                    shape = RoundedCornerShape(26.dp),
                    contentPadding = PaddingValues(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Tune,
                                contentDescription = null,
                                tint = IceCyan
                            )
                            Text(
                                text = stringResource(R.string.hyperos_guide_title),
                                style = MaterialTheme.typography.titleLarge,
                                color = TextPrimary
                            )
                        }

                        Text(
                            text = "HyperOS 1 (1.0.13.0.UCVINXM) on Redmi 12C applies aggressive background limits. Complete these manual steps once for reliable gaming calls:",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )

                        HyperOsGuideStep(
                            icon = Icons.Filled.BatteryChargingFull,
                            title = "1. Battery Saver → No Restrictions",
                            body = "Open App Info → Battery saver → select \"No restrictions\" so HyperOS does not suppress incoming call alerts."
                        )
                        HyperOsGuideStep(
                            icon = Icons.Filled.Layers,
                            title = "2. Background Autostart & Pop-up Windows",
                            body = "In App Info → enable \"Autostart\", and under \"Other permissions\" allow \"Display pop-up windows while running in the background\"."
                        )
                        HyperOsGuideStep(
                            icon = Icons.Filled.NotificationsActive,
                            title = "3. HyperOS Game Turbo Exceptions",
                            body = "Inside Security → Game Turbo settings, ensure Floating Notifications are allowed for NEXA Call UI, or turn off \"Block notifications during games\"."
                        )
                        HyperOsGuideStep(
                            icon = Icons.Filled.WarningAmber,
                            title = "Honest HyperOS 1 Limitation",
                            body = "If HyperOS Game Turbo or Android 14 restricts floating overlays over a full-screen game, NEXA cannot bypass system rules silently—instead, it automatically falls back to a high-priority CallStyle heads-up & ongoing Return-to-Call notification without interrupting your game."
                        )

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedButton(
                                onClick = onOpenAppInfoSettings,
                                border = BorderStroke(1.dp, GlassBorderSubtle),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Open App Info", color = TextPrimary)
                            }
                            OutlinedButton(
                                onClick = onOpenBatterySettings,
                                border = BorderStroke(1.dp, GlassBorderSubtle),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Battery Settings", color = TextPrimary)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = TextPrimary,
                checkedTrackColor = MintEmerald.copy(alpha = 0.65f),
                uncheckedThumbColor = TextSecondary,
                uncheckedTrackColor = Color(0x28FFFFFF)
            ),
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
private fun PermissionStatusRow(
    title: String,
    subtitle: String,
    granted: Boolean,
    actionLabel: String,
    onAction: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Icon(
            imageVector = if (granted) Icons.Filled.CheckCircle else Icons.Filled.WarningAmber,
            contentDescription = null,
            tint = if (granted) MintEmerald else AmberGold,
            modifier = Modifier.size(22.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        }
        if (!granted) {
            OutlinedButton(
                onClick = onAction,
                border = BorderStroke(1.dp, IceCyan.copy(alpha = 0.6f)),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Text(actionLabel, color = IceCyan)
            }
        }
    }
}

@Composable
private fun HyperOsGuideStep(
    icon: ImageVector,
    title: String,
    body: String
) {
    Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0x14FFFFFF))
            .border(1.dp, GlassBorderSubtle, RoundedCornerShape(18.dp))
            .padding(12.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(Color(0x2438BDF8))
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = IceCyan,
                modifier = Modifier.size(18.dp)
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary
            )
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        }
    }
}
