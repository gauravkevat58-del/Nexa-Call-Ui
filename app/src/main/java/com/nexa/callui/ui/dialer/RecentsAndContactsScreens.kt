package com.nexa.callui.ui.dialer

import android.text.format.DateUtils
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CallMade
import androidx.compose.material.icons.automirrored.filled.CallMissed
import androidx.compose.material.icons.automirrored.filled.CallReceived
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nexa.callui.data.DeviceContact
import com.nexa.callui.data.RecentCallEntry
import com.nexa.callui.data.RecentCallType
import com.nexa.callui.telecom.formatCallDuration
import com.nexa.callui.ui.components.CallerGlassAvatar
import com.nexa.callui.ui.components.LiquidGlassCard
import com.nexa.callui.ui.theme.InkMuted
import com.nexa.callui.ui.theme.InkPrimary
import com.nexa.callui.ui.theme.InkSecondary
import com.nexa.callui.ui.theme.JetBrainsMonoFamily
import com.nexa.callui.ui.theme.LightGlassBorderBottom
import com.nexa.callui.ui.theme.RealmeBlue
import com.nexa.callui.ui.theme.RealmeBlueSoft
import com.nexa.callui.ui.theme.RealmeGreen
import com.nexa.callui.ui.theme.RealmeRed

@Composable
fun RecentsScreen(
    recentCalls: List<RecentCallEntry>,
    hasCallLogPermission: Boolean,
    onRequestCallLogPermission: () -> Unit,
    onCallNumber: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Column(modifier = Modifier.widthIn(max = 600.dp).fillMaxSize()) {
            Text(
                text = "Recent Calls",
                style = MaterialTheme.typography.headlineMedium,
                color = InkPrimary,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp)
            )

            if (!hasCallLogPermission) {
                PermissionEmptyStateCard(
                    icon = Icons.Filled.History,
                    title = "Call Log Access Needed",
                    description = "Grant Call Log permission to view real incoming, outgoing, and missed calls directly in NEXA Call UI.",
                    buttonLabel = "Grant Call Log Access",
                    onAction = onRequestCallLogPermission,
                    testTag = "grant_call_log_button"
                )
            } else if (recentCalls.isEmpty()) {
                PermissionEmptyStateCard(
                    icon = Icons.Filled.History,
                    title = "No Recent Calls",
                    description = "Your call history from this device will appear here once calls are placed or received.",
                    buttonLabel = null,
                    onAction = {},
                    testTag = "empty_recents_card"
                )
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    items(recentCalls, key = { it.id }) { entry ->
                        val (icon, tint, label) = when (entry.type) {
                            RecentCallType.INCOMING -> Triple(Icons.AutoMirrored.Filled.CallReceived, RealmeGreen, "Incoming")
                            RecentCallType.OUTGOING -> Triple(Icons.AutoMirrored.Filled.CallMade, RealmeBlue, "Outgoing")
                            RecentCallType.MISSED -> Triple(Icons.AutoMirrored.Filled.CallMissed, RealmeRed, "Missed")
                            RecentCallType.REJECTED -> Triple(Icons.AutoMirrored.Filled.CallMissed, RealmeRed, "Declined")
                            RecentCallType.OTHER -> Triple(Icons.Filled.Call, InkSecondary, "Call")
                        }
                        val relativeTime = DateUtils.getRelativeTimeSpanString(
                            entry.timestampMillis,
                            System.currentTimeMillis(),
                            DateUtils.MINUTE_IN_MILLIS
                        ).toString()
                        val durationText = if (entry.durationSeconds > 0L) {
                            " • ${formatCallDuration(entry.durationSeconds * 1000L)}"
                        } else {
                            ""
                        }

                        LiquidGlassCard(
                            shape = RoundedCornerShape(24.dp),
                            elevation = 6.dp,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onCallNumber(entry.number) }
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(tint.copy(alpha = 0.12f))
                                        .border(1.dp, tint.copy(alpha = 0.30f), CircleShape)
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = label,
                                        tint = tint,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = entry.cachedName ?: entry.number,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (entry.type == RecentCallType.MISSED) RealmeRed else InkPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "$label • $relativeTime$durationText",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = InkSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                IconButton(
                                    onClick = { onCallNumber(entry.number) },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Call,
                                        contentDescription = "Call ${entry.cachedName ?: entry.number}",
                                        tint = RealmeGreen
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ContactsScreen(
    contacts: List<DeviceContact>,
    searchQuery: String,
    hasContactsPermission: Boolean,
    onSearchChange: (String) -> Unit,
    onRequestContactsPermission: () -> Unit,
    onCallContact: (DeviceContact) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Column(modifier = Modifier.widthIn(max = 600.dp).fillMaxSize()) {
            Text(
                text = "Contacts",
                style = MaterialTheme.typography.headlineMedium,
                color = InkPrimary,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp)
            )

            if (!hasContactsPermission) {
                PermissionEmptyStateCard(
                    icon = Icons.Filled.Contacts,
                    title = "Contacts Access Needed",
                    description = "Grant Contacts permission so NEXA Call UI can display saved contacts and resolve incoming caller names.",
                    buttonLabel = "Grant Contacts Access",
                    onAction = onRequestContactsPermission,
                    testTag = "grant_contacts_button"
                )
            } else {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = { Text("Search contacts or numbers", color = InkMuted) },
                    leadingIcon = {
                        Icon(Icons.Filled.Search, contentDescription = null, tint = InkSecondary)
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchChange("") }) {
                                Icon(Icons.Filled.Close, contentDescription = "Clear search", tint = InkSecondary)
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = RealmeBlue,
                        unfocusedBorderColor = LightGlassBorderBottom,
                        focusedContainerColor = Color(0xD9FFFFFF),
                        unfocusedContainerColor = Color(0xB8FFFFFF),
                        focusedTextColor = InkPrimary,
                        unfocusedTextColor = InkPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                        .testTag("contacts_search_input")
                )

                if (contacts.isEmpty()) {
                    PermissionEmptyStateCard(
                        icon = Icons.Filled.Contacts,
                        title = if (searchQuery.isBlank()) "No Contacts Found" else "No Matches",
                        description = if (searchQuery.isBlank()) {
                            "No phone contacts were found on this device."
                        } else {
                            "No contacts match \"$searchQuery\"."
                        },
                        buttonLabel = null,
                        onAction = {},
                        testTag = "empty_contacts_card"
                    )
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 16.dp)
                    ) {
                        items(contacts, key = { "${it.id}_${it.number}" }) { contact ->
                            LiquidGlassCard(
                                shape = RoundedCornerShape(24.dp),
                                elevation = 6.dp,
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onCallContact(contact) }
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    CallerGlassAvatar(
                                        displayName = contact.name,
                                        photoUri = contact.photoUri,
                                        size = 46.dp
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = contact.name,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = InkPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = contact.number,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontFamily = JetBrainsMonoFamily,
                                            color = InkSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    IconButton(
                                        onClick = { onCallContact(contact) },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Call,
                                            contentDescription = "Call ${contact.name}",
                                            tint = RealmeGreen
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PermissionEmptyStateCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    description: String,
    buttonLabel: String?,
    onAction: () -> Unit,
    testTag: String
) {
    LiquidGlassCard(
        shape = RoundedCornerShape(28.dp),
        contentPadding = PaddingValues(22.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(RealmeBlueSoft)
                    .border(1.dp, RealmeBlue.copy(alpha = 0.25f), CircleShape)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = RealmeBlue,
                    modifier = Modifier.size(28.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = InkPrimary
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = InkSecondary
            )
            if (buttonLabel != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Button(
                    onClick = onAction,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RealmeGreen,
                        contentColor = Color.White
                    ),
                    border = BorderStroke(1.dp, RealmeGreen.copy(alpha = 0.8f)),
                    modifier = Modifier.testTag(testTag)
                ) {
                    Text(buttonLabel)
                }
            }
        }
    }
}
