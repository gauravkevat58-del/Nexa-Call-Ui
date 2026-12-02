package com.nexa.callui.telecom

enum class NexaCallState {
    IDLE,
    RINGING,
    DIALING,
    CONNECTING,
    ACTIVE,
    HOLDING,
    DISCONNECTING,
    DISCONNECTED
}

enum class AudioRoute {
    EARPIECE,
    SPEAKER,
    BLUETOOTH,
    WIRED_HEADSET
}

data class CallSnapshot(
    val callId: String,
    val phoneNumber: String,
    val displayName: String,
    val photoUri: String? = null,
    val state: NexaCallState,
    val isIncoming: Boolean,
    val connectTimeMillis: Long = 0L,
    val isMuted: Boolean = false,
    val audioRoute: AudioRoute = AudioRoute.EARPIECE,
    val supportedRoutes: Set<AudioRoute> = setOf(AudioRoute.EARPIECE, AudioRoute.SPEAKER),
    val canHold: Boolean = false
)

sealed interface PlaceCallResult {
    data object PlacedDirect : PlaceCallResult
    data object OpenedSystemDialerFallback : PlaceCallResult
    data class Failed(val reason: String) : PlaceCallResult
}

fun formatCallDuration(elapsedMillis: Long): String {
    val totalSeconds = (elapsedMillis / 1000L).coerceAtLeast(0L)
    val hours = totalSeconds / 3600L
    val minutes = (totalSeconds % 3600L) / 60L
    val seconds = totalSeconds % 60L
    return if (hours > 0) {
        String.format("%d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format("%02d:%02d", minutes, seconds)
    }
}
