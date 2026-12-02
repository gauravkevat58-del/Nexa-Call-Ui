package com.nexa.callui.telecom

import android.Manifest
import android.annotation.SuppressLint
import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.telecom.Call
import android.telecom.CallAudioState
import android.telecom.InCallService
import android.telecom.TelecomManager
import android.telecom.VideoProfile
import androidx.core.content.ContextCompat
import com.nexa.callui.data.ContactsAndCallLogRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.concurrent.ConcurrentHashMap

/**
 * Central state coordinator between Android Telecom's InCallService,
 * notification actions, floating gaming overlays, and InCallActivity.
 */
object CallController {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private var inCallService: InCallService? = null
    private var contactsRepo: ContactsAndCallLogRepository? = null

    private val trackedCalls = ConcurrentHashMap<String, Call>()
    private val callCallbacks = ConcurrentHashMap<String, Call.Callback>()
    private val resolvedNames = ConcurrentHashMap<String, Pair<String?, String?>>()

    private val _primaryCall = MutableStateFlow<CallSnapshot?>(null)
    val primaryCall: StateFlow<CallSnapshot?> = _primaryCall.asStateFlow()

    private val _allCalls = MutableStateFlow<List<CallSnapshot>>(emptyList())
    val allCalls: StateFlow<List<CallSnapshot>> = _allCalls.asStateFlow()

    private var isMuted: Boolean = false
    private var currentAudioRoute: AudioRoute = AudioRoute.EARPIECE
    private var supportedRoutes: Set<AudioRoute> = setOf(AudioRoute.EARPIECE, AudioRoute.SPEAKER)

    fun init(context: Context) {
        if (contactsRepo == null) {
            contactsRepo = ContactsAndCallLogRepository(context.applicationContext)
        }
    }

    fun attachService(service: InCallService) {
        inCallService = service
        init(service.applicationContext)
        @Suppress("DEPRECATION")
        service.callAudioState?.let { onAudioStateChanged(it) }
    }

    fun detachService(service: InCallService) {
        if (inCallService === service) {
            inCallService = null
        }
    }

    fun onCallAdded(call: Call) {
        val callId = callIdFor(call)
        trackedCalls[callId] = call

        val callback = object : Call.Callback() {
            override fun onStateChanged(call: Call, state: Int) {
                refreshSnapshot()
            }

            override fun onDetailsChanged(call: Call, details: Call.Details) {
                lookupCallerIfNeeded(call, callId)
                refreshSnapshot()
            }

            override fun onCallDestroyed(call: Call) {
                removeCallInternal(callId)
            }
        }
        callCallbacks[callId] = callback
        call.registerCallback(callback)

        lookupCallerIfNeeded(call, callId)
        refreshSnapshot()
    }

    fun onCallRemoved(call: Call) {
        removeCallInternal(callIdFor(call))
    }

    private fun removeCallInternal(callId: String) {
        val call = trackedCalls.remove(callId)
        val callback = callCallbacks.remove(callId)
        if (call != null && callback != null) {
            runCatching { call.unregisterCallback(callback) }
        }
        resolvedNames.remove(callId)
        refreshSnapshot()
    }

    @Suppress("DEPRECATION")
    fun onAudioStateChanged(audioState: CallAudioState) {
        isMuted = audioState.isMuted
        currentAudioRoute = mapRoute(audioState.route)
        val supported = mutableSetOf<AudioRoute>()
        val mask = audioState.supportedRouteMask
        if (mask and CallAudioState.ROUTE_EARPIECE != 0) supported += AudioRoute.EARPIECE
        if (mask and CallAudioState.ROUTE_SPEAKER != 0) supported += AudioRoute.SPEAKER
        if (mask and CallAudioState.ROUTE_BLUETOOTH != 0) supported += AudioRoute.BLUETOOTH
        if (mask and CallAudioState.ROUTE_WIRED_HEADSET != 0) supported += AudioRoute.WIRED_HEADSET
        if (supported.isEmpty()) {
            supported += AudioRoute.EARPIECE
            supported += AudioRoute.SPEAKER
        }
        supportedRoutes = supported
        refreshSnapshot()
    }

    private fun lookupCallerIfNeeded(call: Call, callId: String) {
        val number = extractNumber(call)
        if (number.isBlank()) return
        val repo = contactsRepo ?: return
        scope.launch {
            val result = repo.lookupCaller(number)
            if (result.displayName != null || result.photoUri != null) {
                resolvedNames[callId] = result.displayName to result.photoUri
                refreshSnapshot()
            }
        }
    }

    private fun refreshSnapshot() {
        val snapshots = trackedCalls.entries.mapNotNull { (callId, call) ->
            val state = mapCallState(call)
            if (state == NexaCallState.DISCONNECTED) return@mapNotNull null

            val details = call.details
            val number = extractNumber(call)
            val resolved = resolvedNames[callId]
            val telecomName = details?.callerDisplayName?.takeIf { it.isNotBlank() }
                ?: details?.contactDisplayName?.takeIf { it.isNotBlank() }
            val displayName = resolved?.first
                ?: telecomName
                ?: number.ifBlank { "Unknown Caller" }
            val photoUri = resolved?.second ?: details?.contactPhotoUri?.toString()

            val isIncoming = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                details?.callDirection == Call.Details.DIRECTION_INCOMING
            } else {
                state == NexaCallState.RINGING
            }

            val canHold = ((details?.callCapabilities ?: 0) and Call.Details.CAPABILITY_HOLD) != 0 ||
                ((details?.callCapabilities ?: 0) and Call.Details.CAPABILITY_SUPPORT_HOLD) != 0

            CallSnapshot(
                callId = callId,
                phoneNumber = number.ifBlank { "Private Number" },
                displayName = displayName,
                photoUri = photoUri,
                state = state,
                isIncoming = isIncoming,
                connectTimeMillis = details?.connectTimeMillis ?: 0L,
                isMuted = isMuted,
                audioRoute = currentAudioRoute,
                supportedRoutes = supportedRoutes,
                canHold = canHold
            )
        }.sortedBy { snapshot ->
            when (snapshot.state) {
                NexaCallState.RINGING -> 0
                NexaCallState.ACTIVE -> 1
                NexaCallState.DIALING, NexaCallState.CONNECTING -> 2
                NexaCallState.HOLDING -> 3
                else -> 4
            }
        }

        _allCalls.value = snapshots
        _primaryCall.value = snapshots.firstOrNull()
    }

    fun answerCall(callId: String? = null) {
        val call = targetCall(callId) ?: return
        runCatching {
            call.answer(VideoProfile.STATE_AUDIO_ONLY)
        }
    }

    fun rejectCall(callId: String? = null) {
        val call = targetCall(callId) ?: return
        runCatching {
            if (mapCallState(call) == NexaCallState.RINGING) {
                call.reject(false, null)
            } else {
                call.disconnect()
            }
        }
    }

    fun endCall(callId: String? = null) {
        val call = targetCall(callId) ?: return
        runCatching {
            if (mapCallState(call) == NexaCallState.RINGING) {
                call.reject(false, null)
            } else {
                call.disconnect()
            }
        }
    }

    fun toggleMute() {
        val service = inCallService ?: return
        val next = !isMuted
        isMuted = next
        runCatching { service.setMuted(next) }
        refreshSnapshot()
    }

    @Suppress("DEPRECATION")
    fun toggleSpeaker() {
        val service = inCallService ?: return
        val nextRoute = if (currentAudioRoute == AudioRoute.SPEAKER) {
            if (supportedRoutes.contains(AudioRoute.WIRED_HEADSET)) {
                CallAudioState.ROUTE_WIRED_HEADSET
            } else if (supportedRoutes.contains(AudioRoute.BLUETOOTH)) {
                CallAudioState.ROUTE_BLUETOOTH
            } else {
                CallAudioState.ROUTE_EARPIECE
            }
        } else {
            CallAudioState.ROUTE_SPEAKER
        }
        runCatching { service.setAudioRoute(nextRoute) }
    }

    @Suppress("DEPRECATION")
    fun setAudioRoute(route: AudioRoute) {
        val service = inCallService ?: return
        val androidRoute = when (route) {
            AudioRoute.EARPIECE -> CallAudioState.ROUTE_EARPIECE
            AudioRoute.SPEAKER -> CallAudioState.ROUTE_SPEAKER
            AudioRoute.BLUETOOTH -> CallAudioState.ROUTE_BLUETOOTH
            AudioRoute.WIRED_HEADSET -> CallAudioState.ROUTE_WIRED_HEADSET
        }
        runCatching { service.setAudioRoute(androidRoute) }
    }

    fun toggleHold(callId: String? = null) {
        val call = targetCall(callId) ?: return
        runCatching {
            if (mapCallState(call) == NexaCallState.HOLDING) {
                call.unhold()
            } else {
                call.hold()
            }
        }
    }

    fun playDtmfTone(digit: Char, callId: String? = null) {
        val call = targetCall(callId) ?: return
        runCatching {
            call.playDtmfTone(digit)
            call.stopDtmfTone()
        }
    }

    @SuppressLint("MissingPermission")
    fun placeOutgoingCall(context: Context, rawNumber: String): PlaceCallResult {
        val sanitized = rawNumber.trim().filter { it.isDigit() || it in setOf('+', '*', '#') }
        if (sanitized.isEmpty()) {
            return PlaceCallResult.Failed("Enter a valid phone number")
        }

        val telUri = Uri.fromParts("tel", sanitized, null)
        val hasCallPhone = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CALL_PHONE
        ) == PackageManager.PERMISSION_GRANTED

        if (hasCallPhone) {
            val telecomManager = context.getSystemService(TelecomManager::class.java)
            if (telecomManager != null) {
                val placed = runCatching {
                    telecomManager.placeCall(telUri, Bundle())
                }.isSuccess
                if (placed) return PlaceCallResult.PlacedDirect
            }
        }

        // Fallback to ACTION_DIAL if CALL_PHONE isn't granted or Telecom rejects direct call
        return runCatching {
            val intent = Intent(Intent.ACTION_DIAL, telUri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            PlaceCallResult.OpenedSystemDialerFallback
        }.getOrElse { err ->
            PlaceCallResult.Failed(err.message ?: "Unable to initiate call")
        }
    }

    fun isDefaultDialer(context: Context): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roleManager = context.getSystemService(RoleManager::class.java)
            if (roleManager != null && roleManager.isRoleAvailable(RoleManager.ROLE_DIALER)) {
                return roleManager.isRoleHeld(RoleManager.ROLE_DIALER)
            }
        }
        val telecomManager = context.getSystemService(TelecomManager::class.java)
        return telecomManager?.defaultDialerPackage == context.packageName
    }

    private fun targetCall(callId: String?): Call? {
        if (callId != null) {
            trackedCalls[callId]?.let { return it }
        }
        val primaryId = _primaryCall.value?.callId
        return if (primaryId != null) trackedCalls[primaryId] else trackedCalls.values.firstOrNull()
    }

    private fun callIdFor(call: Call): String = System.identityHashCode(call).toString()

    private fun extractNumber(call: Call): String {
        val handle = call.details?.handle ?: return ""
        return handle.schemeSpecificPart.orEmpty()
    }

    private fun mapCallState(call: Call): NexaCallState {
        val rawState = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            call.details?.state ?: @Suppress("DEPRECATION") call.state
        } else {
            @Suppress("DEPRECATION") call.state
        }
        return when (rawState) {
            Call.STATE_RINGING -> NexaCallState.RINGING
            Call.STATE_DIALING -> NexaCallState.DIALING
            Call.STATE_CONNECTING, Call.STATE_SELECT_PHONE_ACCOUNT -> NexaCallState.CONNECTING
            Call.STATE_ACTIVE -> NexaCallState.ACTIVE
            Call.STATE_HOLDING -> NexaCallState.HOLDING
            Call.STATE_DISCONNECTING -> NexaCallState.DISCONNECTING
            Call.STATE_DISCONNECTED -> NexaCallState.DISCONNECTED
            else -> NexaCallState.IDLE
        }
    }

    @Suppress("DEPRECATION")
    private fun mapRoute(route: Int): AudioRoute {
        return when (route) {
            CallAudioState.ROUTE_SPEAKER -> AudioRoute.SPEAKER
            CallAudioState.ROUTE_BLUETOOTH -> AudioRoute.BLUETOOTH
            CallAudioState.ROUTE_WIRED_HEADSET -> AudioRoute.WIRED_HEADSET
            else -> AudioRoute.EARPIECE
        }
    }
}
