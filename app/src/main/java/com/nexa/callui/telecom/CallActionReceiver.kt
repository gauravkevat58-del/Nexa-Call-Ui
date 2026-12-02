package com.nexa.callui.telecom

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * Handles CallStyle notification actions (Answer, Decline, End Call, Mute, Speaker)
 * directly in the background without launching any Activity over active games.
 */
class CallActionReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        CallController.init(context.applicationContext)
        val callId = intent.getStringExtra(EXTRA_CALL_ID)
        when (intent.action) {
            ACTION_ANSWER -> CallController.answerCall(callId)
            ACTION_DECLINE -> CallController.rejectCall(callId)
            ACTION_END_CALL -> CallController.endCall(callId)
            ACTION_TOGGLE_MUTE -> CallController.toggleMute()
            ACTION_TOGGLE_SPEAKER -> CallController.toggleSpeaker()
        }
    }

    companion object {
        const val ACTION_ANSWER = "com.nexa.callui.action.ANSWER_CALL"
        const val ACTION_DECLINE = "com.nexa.callui.action.DECLINE_CALL"
        const val ACTION_END_CALL = "com.nexa.callui.action.END_CALL"
        const val ACTION_TOGGLE_MUTE = "com.nexa.callui.action.TOGGLE_MUTE"
        const val ACTION_TOGGLE_SPEAKER = "com.nexa.callui.action.TOGGLE_SPEAKER"
        const val EXTRA_CALL_ID = "extra_call_id"
    }
}
