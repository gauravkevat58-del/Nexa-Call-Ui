package com.nexa.callui

import android.Manifest
import android.app.role.RoleManager
import android.content.Intent
import android.graphics.Color as AndroidColor
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.telecom.TelecomManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.Dialpad
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.PhoneInTalk
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.outlined.Contacts
import androidx.compose.material.icons.outlined.Dialpad
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nexa.callui.telecom.CallController
import com.nexa.callui.telecom.CallSnapshot
import com.nexa.callui.telecom.NexaCallState
import com.nexa.callui.ui.call.InCallActivity
import com.nexa.callui.ui.components.LiquidGlassBackground
import com.nexa.callui.ui.components.LiquidGlassCard
import com.nexa.callui.ui.dialer.ContactsScreen
import com.nexa.callui.ui.dialer.DialPadScreen
import com.nexa.callui.ui.dialer.DialerViewModel
import com.nexa.callui.ui.dialer.GamingSetupScreen
import com.nexa.callui.ui.dialer.RecentsScreen
import com.nexa.callui.ui.theme.InkPrimary
import com.nexa.callui.ui.theme.InkSecondary
import com.nexa.callui.ui.theme.LightGlassBorderBottom
import com.nexa.callui.ui.theme.NexaCallUiTheme
import com.nexa.callui.ui.theme.RealmeBlue
import com.nexa.callui.ui.theme.RealmeBlueSoft
import com.nexa.callui.ui.theme.RealmeGreen
import com.nexa.callui.ui.theme.RealmeGreenGlass

private enum class DialerTab(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    KEYPAD("keypad", R.string.nav_keypad, Icons.Filled.Dialpad, Icons.Outlined.Dialpad),
    RECENTS("recents", R.string.nav_recents, Icons.Filled.History, Icons.Outlined.History),
    CONTACTS("contacts", R.string.nav_contacts, Icons.Filled.Contacts, Icons.Outlined.Contacts),
    SETUP("setup", R.string.nav_gaming_setup, Icons.Filled.SportsEsports, Icons.Outlined.SportsEsports)
}

class MainActivity : ComponentActivity() {

    private val viewModel: DialerViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
        )
        handleDialIntent(intent)

        setContent {
            NexaCallUiTheme {
                NexaDialerApp(viewModel = viewModel)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleDialIntent(intent)
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshAll()
    }

    private fun handleDialIntent(intent: Intent?) {
        val data = intent?.data ?: return
        if (data.scheme == "tel") {
            val number = data.schemeSpecificPart.orEmpty()
            if (number.isNotBlank()) {
                viewModel.setDialedNumber(number)
            }
        }
    }
}

@Composable
private fun NexaDialerApp(viewModel: DialerViewModel) {
    val context = LocalContext.current
    val status by viewModel.status.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val dialedNumber by viewModel.dialedNumber.collectAsStateWithLifecycle()
    val matchingContact by viewModel.matchingContactForDialpad.collectAsStateWithLifecycle()
    val recentCalls by viewModel.recentCalls.collectAsStateWithLifecycle()
    val contacts by viewModel.filteredContacts.collectAsStateWithLifecycle()
    val searchQuery by viewModel.contactSearchQuery.collectAsStateWithLifecycle()
    val feedback by viewModel.feedbackMessage.collectAsStateWithLifecycle()
    val activeCall by CallController.primaryCall.collectAsStateWithLifecycle()

    var currentTab by rememberSaveable { mutableStateOf(DialerTab.KEYPAD) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(feedback) {
        val msg = feedback ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearFeedback()
    }

    val defaultDialerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        viewModel.refreshAll()
    }

    val permissionsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) {
        viewModel.refreshAll()
    }

    val settingsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        viewModel.refreshAll()
    }

    val requestDefaultDialer: () -> Unit = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roleManager = context.getSystemService(RoleManager::class.java)
            if (roleManager != null && roleManager.isRoleAvailable(RoleManager.ROLE_DIALER)) {
                val intent = roleManager.createRequestRoleIntent(RoleManager.ROLE_DIALER)
                defaultDialerLauncher.launch(intent)
            }
        } else {
            @Suppress("DEPRECATION")
            val intent = Intent(TelecomManager.ACTION_CHANGE_DEFAULT_DIALER).apply {
                putExtra(TelecomManager.EXTRA_CHANGE_DEFAULT_DIALER_PACKAGE_NAME, context.packageName)
            }
            defaultDialerLauncher.launch(intent)
        }
    }

    val requestCorePermissions: () -> Unit = {
        val perms = buildList {
            add(Manifest.permission.CALL_PHONE)
            add(Manifest.permission.READ_PHONE_STATE)
            add(Manifest.permission.ANSWER_PHONE_CALLS)
            add(Manifest.permission.READ_CONTACTS)
            add(Manifest.permission.READ_CALL_LOG)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                add(Manifest.permission.POST_NOTIFICATIONS)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                add(Manifest.permission.BLUETOOTH_CONNECT)
            }
        }.toTypedArray()
        permissionsLauncher.launch(perms)
    }

    val requestOverlayPermission: () -> Unit = {
        val intent = Intent(
            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            Uri.parse("package:${context.packageName}")
        )
        settingsLauncher.launch(intent)
    }

    val requestFullScreenIntentSettings: () -> Unit = {
        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            Intent(
                Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT,
                Uri.parse("package:${context.packageName}")
            )
        } else {
            Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.parse("package:${context.packageName}")
            )
        }
        settingsLauncher.launch(intent)
    }

    val openAppInfoSettings: () -> Unit = {
        val intent = Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.parse("package:${context.packageName}")
        )
        settingsLauncher.launch(intent)
    }

    val openBatterySettings: () -> Unit = {
        val intent = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
        runCatching { settingsLauncher.launch(intent) }
            .onFailure { openAppInfoSettings() }
    }

    LiquidGlassBackground(showBackdropArtwork = true) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp

            Scaffold(
                containerColor = Color.Transparent,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                bottomBar = {
                    if (!useRail) {
                        NexaBottomNavBar(
                            currentTab = currentTab,
                            onSelectTab = { currentTab = it }
                        )
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useRail) {
                        NexaNavRail(
                            currentTab = currentTab,
                            onSelectTab = { currentTab = it }
                        )
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .windowInsetsPadding(WindowInsets.statusBars)
                    ) {
                        AnimatedVisibility(visible = activeCall != null) {
                            activeCall?.let { call ->
                                ReturnToActiveCallBanner(
                                    call = call,
                                    onReturnClick = {
                                        context.startActivity(InCallActivity.createIntent(context))
                                    }
                                )
                            }
                        }

                        Box(modifier = Modifier.weight(1f)) {
                            when (currentTab) {
                                DialerTab.KEYPAD -> DialPadScreen(
                                    dialedNumber = dialedNumber,
                                    matchingContact = matchingContact,
                                    isDefaultDialer = status.isDefaultDialer,
                                    hapticsEnabled = settings.dialpadHaptics,
                                    onDigitClick = viewModel::appendDigit,
                                    onBackspace = viewModel::backspaceDigit,
                                    onClearNumber = viewModel::clearDialedNumber,
                                    onCallClick = { viewModel.placeCall() },
                                    onOpenSetup = { currentTab = DialerTab.SETUP }
                                )

                                DialerTab.RECENTS -> RecentsScreen(
                                    recentCalls = recentCalls,
                                    hasCallLogPermission = status.hasReadCallLog,
                                    onRequestCallLogPermission = requestCorePermissions,
                                    onCallNumber = { number -> viewModel.placeCall(number) }
                                )

                                DialerTab.CONTACTS -> ContactsScreen(
                                    contacts = contacts,
                                    searchQuery = searchQuery,
                                    hasContactsPermission = status.hasReadContacts,
                                    onSearchChange = viewModel::updateContactSearch,
                                    onRequestContactsPermission = requestCorePermissions,
                                    onCallContact = { contact -> viewModel.placeCall(contact.number) }
                                )

                                DialerTab.SETUP -> GamingSetupScreen(
                                    status = status,
                                    settings = settings,
                                    onRequestDefaultDialer = requestDefaultDialer,
                                    onRequestCorePermissions = requestCorePermissions,
                                    onRequestOverlayPermission = requestOverlayPermission,
                                    onRequestFullScreenIntentSettings = requestFullScreenIntentSettings,
                                    onOpenAppInfoSettings = openAppInfoSettings,
                                    onOpenBatterySettings = openBatterySettings,
                                    onToggleKeepGameInForeground = viewModel::setKeepGameInForeground,
                                    onToggleFloatingIncomingOverlay = viewModel::setFloatingIncomingOverlay,
                                    onToggleFloatingReturnPill = viewModel::setFloatingReturnPill,
                                    onToggleDialpadHaptics = viewModel::setDialpadHaptics
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReturnToActiveCallBanner(
    call: CallSnapshot,
    onReturnClick: () -> Unit
) {
    LiquidGlassCard(
        shape = RoundedCornerShape(24.dp),
        tintTop = Color(0xECFFFFFF),
        tintBottom = Color(0xD6ECFDF5),
        borderBrush = Brush.linearGradient(
            listOf(RealmeGreen.copy(alpha = 0.6f), RealmeBlue.copy(alpha = 0.35f))
        ),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .clickable(onClick = onReturnClick)
            .testTag("main_return_to_call_banner")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(RealmeGreenGlass)
                ) {
                    Icon(
                        imageVector = Icons.Filled.PhoneInTalk,
                        contentDescription = null,
                        tint = RealmeGreen,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = call.displayName,
                        style = MaterialTheme.typography.titleMedium,
                        color = InkPrimary
                    )
                    Text(
                        text = if (call.state == NexaCallState.RINGING) {
                            "Incoming call • Tap to open"
                        } else {
                            "Ongoing call • Tap to Return to Call"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkSecondary
                    )
                }
            }
            Text(
                text = stringResource(R.string.action_return_to_call),
                style = MaterialTheme.typography.labelLarge,
                color = RealmeGreen
            )
        }
    }
}

@Composable
private fun NexaBottomNavBar(
    currentTab: DialerTab,
    onSelectTab: (DialerTab) -> Unit
) {
    Surface(
        color = Color(0xEBFFFFFF),
        border = BorderStroke(1.dp, LightGlassBorderBottom),
        shadowElevation = 8.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        NavigationBar(
            containerColor = Color.Transparent,
            windowInsets = WindowInsets.navigationBars
        ) {
            DialerTab.entries.forEach { tab ->
                val selected = tab == currentTab
                NavigationBarItem(
                    selected = selected,
                    onClick = { onSelectTab(tab) },
                    icon = {
                        Icon(
                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                            contentDescription = stringResource(tab.labelRes)
                        )
                    },
                    label = {
                        Text(
                            text = stringResource(tab.labelRes),
                            maxLines = 1
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = RealmeBlue,
                        selectedTextColor = RealmeBlue,
                        indicatorColor = RealmeBlueSoft,
                        unselectedIconColor = InkSecondary,
                        unselectedTextColor = InkSecondary
                    ),
                    modifier = Modifier.testTag("nav_tab_${tab.route}")
                )
            }
        }
    }
}

@Composable
private fun NexaNavRail(
    currentTab: DialerTab,
    onSelectTab: (DialerTab) -> Unit
) {
    Surface(
        color = Color(0xEBFFFFFF),
        border = BorderStroke(1.dp, LightGlassBorderBottom),
        shadowElevation = 8.dp,
        modifier = Modifier.fillMaxHeight()
    ) {
        NavigationRail(
            containerColor = Color.Transparent,
            modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
        ) {
            DialerTab.entries.forEach { tab ->
                val selected = tab == currentTab
                NavigationRailItem(
                    selected = selected,
                    onClick = { onSelectTab(tab) },
                    icon = {
                        Icon(
                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                            contentDescription = stringResource(tab.labelRes)
                        )
                    },
                    label = { Text(stringResource(tab.labelRes)) },
                    colors = NavigationRailItemDefaults.colors(
                        selectedIconColor = RealmeBlue,
                        selectedTextColor = RealmeBlue,
                        indicatorColor = RealmeBlueSoft,
                        unselectedIconColor = InkSecondary,
                        unselectedTextColor = InkSecondary
                    ),
                    modifier = Modifier.testTag("nav_rail_${tab.route}")
                )
            }
        }
    }
}
