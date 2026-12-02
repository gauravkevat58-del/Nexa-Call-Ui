package com.nexa.callui.telecom

import android.content.Intent
import android.os.IBinder
import android.telecom.Call
import android.telecom.CallAudioState
import android.telecom.InCallService
import com.nexa.callui.ui.call.InCallActivity

/**
 * Real Android Telecom InCallService implementation for NEXA Call UI.
 * Bound by the Android Telecom system service whenever the app holds RoleManager.ROLE_DIALER.
 */
class NexaInCallService : InCallService() {

    override fun onBind(intent: Intent?): IBinder? {
        CallController.attachService(this)
        return super.onBind(intent)
    }

    override fun onUnbind(intent: Intent?): Boolean {
        CallController.detachService(this)
        return super.onUnbind(intent)
    }

    override fun onCallAdded(call: Call) {
        super.onCallAdded(call)
        CallController.attachService(this)
        CallController.onCallAdded(call)
    }

    override fun onCallRemoved(call: Call) {
        super.onCallRemoved(call)
        CallController.onCallRemoved(call)
    }

    @Deprecated("Deprecated in Java")
    override fun onCallAudioStateChanged(audioState: CallAudioState) {
        @Suppress("DEPRECATION")
        super.onCallAudioStateChanged(audioState)
        CallController.onAudioStateChanged(audioState)
    }

    override fun onBringToForeground(showDialpad: Boolean) {
        super.onBringToForeground(showDialpad)
        // Triggered only when the user taps the system's Return-to-Call status chip
        val intent = InCallActivity.createIntent(this, showDialpad = showDialpad)
        startActivity(intent)
    }
}
