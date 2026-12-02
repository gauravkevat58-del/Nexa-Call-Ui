package com.nexa.callui.telecom

import android.app.KeyguardManager
import android.content.Context
import android.os.PowerManager
import com.nexa.callui.data.SettingsRepository
import com.nexa.callui.ui.call.InCallActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

/**
 * Coordinates non-intrusive Gaming Mode call handling:
 * - Incoming calls while unlocked & gaming NEVER auto-launch a full-screen Activity.
 * - Answering keeps the running game in the foreground and displays a compact ongoing notification
 *   + optional floating Return-to-Call glass pill.
 * - Tapping Return to Call opens InCallActivity on demand.
 */
class CallCoordinator(
    private val context: Context,
    private val settingsRepository: SettingsRepository
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var lastLaunchedOutgoingCallId: String? = null
    private var lastLaunchedLockedIncomingCallId: String? = null

    fun start() {
        CallController.init(context)
        scope.launch {
            combine(
                CallController.primaryCall,
                settingsRepository.settingsFlow,
                CallOverlayManager.isInCallActivityVisible
            ) { call, settings, isUiVisible ->
                Triple(call, settings, isUiVisible)
            }.collect { (call, settings, isUiVisible) ->
                if (call == null) {
                    lastLaunchedOutgoingCallId = null
                    lastLaunchedLockedIncomingCallId = null
                    CallOverlayManager.dismissAll(context)
                    CallForegroundService.stop(context)
                    return@collect
                }

                val isLockedOrScreenOff = isDeviceLockedOrScreenOff()

                when (call.state) {
                    NexaCallState.RINGING -> {
                        val shouldUseFullScreen = isLockedOrScreenOff || !settings.keepGameInForeground
                        CallForegroundService.syncCall(
                            context = context,
                            snapshot = call,
                            attachFullScreenIntent = shouldUseFullScreen
                        )

                        if (shouldUseFullScreen) {
                            CallOverlayManager.dismissIncomingCard(context)
                            if (!isUiVisible && lastLaunchedLockedIncomingCallId != call.callId) {
                                lastLaunchedLockedIncomingCallId = call.callId
                                launchInCallActivity()
                            }
                        } else {
                            // Gaming / Active-app mode: show compact Glass overlay if permitted,
                            // and NEVER force-open the full-screen Activity.
                            if (settings.floatingIncomingOverlay && !isUiVisible) {
                                CallOverlayManager.showIncomingCard(
                                    context = context,
                                    onOpenFullScreen = { launchInCallActivity() }
                                )
                            } else {
                                CallOverlayManager.dismissIncomingCard(context)
                            }
                        }
                    }

                    NexaCallState.DIALING, NexaCallState.CONNECTING -> {
                        CallOverlayManager.dismissIncomingCard(context)
                        CallForegroundService.syncCall(
                            context = context,
                            snapshot = call,
                            attachFullScreenIntent = false
                        )
                        // For outgoing calls initiated by the user, show InCallActivity once
                        if (!call.isIncoming && lastLaunchedOutgoingCallId != call.callId) {
                            lastLaunchedOutgoingCallId = call.callId
                            launchInCallActivity()
                        } else if (!isUiVisible && settings.floatingReturnPill) {
                            CallOverlayManager.showReturnPill(context) { launchInCallActivity() }
                        } else {
                            CallOverlayManager.dismissReturnPill(context)
                        }
                    }

                    NexaCallState.ACTIVE, NexaCallState.HOLDING -> {
                        CallOverlayManager.dismissIncomingCard(context)
                        CallForegroundService.syncCall(
                            context = context,
                            snapshot = call,
                            attachFullScreenIntent = false
                        )
                        // CRITICAL: Do NOT launch InCallActivity automatically after answering!
                        // Keep the running game in the foreground; show Return-to-Call pill if enabled.
                        if (!isUiVisible && settings.floatingReturnPill) {
                            CallOverlayManager.showReturnPill(context) { launchInCallActivity() }
                        } else {
                            CallOverlayManager.dismissReturnPill(context)
                        }
                    }

                    NexaCallState.DISCONNECTING, NexaCallState.DISCONNECTED, NexaCallState.IDLE -> {
                        CallOverlayManager.dismissAll(context)
                        CallForegroundService.stop(context)
                    }
                }
            }
        }
    }

    private fun launchInCallActivity() {
        runCatching {
            context.startActivity(InCallActivity.createIntent(context))
        }
    }

    private fun isDeviceLockedOrScreenOff(): Boolean {
        val powerManager = context.getSystemService(PowerManager::class.java)
        val keyguardManager = context.getSystemService(KeyguardManager::class.java)
        val interactive = powerManager?.isInteractive ?: true
        val locked = keyguardManager?.isKeyguardLocked ?: false
        return !interactive || locked
    }
}
