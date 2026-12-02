package com.nexa.callui.telecom

import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat

/**
 * Keeps call notifications and process priority stable on Android 14 / Xiaomi HyperOS 1
 * during active calls while the user remains in a game such as BGMI or Free Fire.
 */
class CallForegroundService : Service() {

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopForegroundCompat()
            stopSelf()
            return START_NOT_STICKY
        }

        val snapshot = CallController.primaryCall.value
        if (snapshot == null) {
            stopForegroundCompat()
            stopSelf()
            return START_NOT_STICKY
        }

        val attachFullScreen = intent?.getBooleanExtra(EXTRA_FULLSCREEN_INTENT, false) ?: false
        val notification = if (snapshot.state == NexaCallState.RINGING) {
            CallNotificationHelper.buildIncomingNotification(this, snapshot, attachFullScreen)
        } else {
            CallNotificationHelper.buildOngoingNotification(this, snapshot)
        }

        val fgsType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ServiceInfo.FOREGROUND_SERVICE_TYPE_PHONE_CALL
        } else {
            0
        }

        val started = runCatching {
            ServiceCompat.startForeground(
                this,
                CallNotificationHelper.CALL_NOTIFICATION_ID,
                notification,
                fgsType
            )
        }.isSuccess

        if (!started) {
            // Safe fallback if HyperOS or Android 14 FGS restrictions deny startForeground
            CallNotificationHelper.notifyDirect(this, notification)
        }

        return START_NOT_STICKY
    }

    private fun stopForegroundCompat() {
        runCatching {
            ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        }
    }

    companion object {
        private const val ACTION_UPDATE = "com.nexa.callui.fgs.UPDATE"
        private const val ACTION_STOP = "com.nexa.callui.fgs.STOP"
        private const val EXTRA_FULLSCREEN_INTENT = "extra_fullscreen_intent"

        fun syncCall(
            context: Context,
            snapshot: CallSnapshot,
            attachFullScreenIntent: Boolean
        ) {
            val notification = if (snapshot.state == NexaCallState.RINGING) {
                CallNotificationHelper.buildIncomingNotification(context, snapshot, attachFullScreenIntent)
            } else {
                CallNotificationHelper.buildOngoingNotification(context, snapshot)
            }

            val intent = Intent(context, CallForegroundService::class.java).apply {
                action = ACTION_UPDATE
                putExtra(EXTRA_FULLSCREEN_INTENT, attachFullScreenIntent)
            }

            val fgsStarted = runCatching {
                ContextCompat.startForegroundService(context, intent)
            }.isSuccess

            if (!fgsStarted) {
                CallNotificationHelper.notifyDirect(context, notification)
            }
        }

        fun stop(context: Context) {
            CallNotificationHelper.cancelAll(context)
            runCatching {
                context.stopService(Intent(context, CallForegroundService::class.java))
            }
        }
    }
}
