package com.nexa.callui.telecom

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.RingtoneManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.app.Person
import androidx.core.content.ContextCompat
import com.nexa.callui.R
import com.nexa.callui.ui.call.InCallActivity

object CallNotificationHelper {

    const val CHANNEL_INCOMING_CALLS = "nexa_incoming_calls_v1"
    const val CHANNEL_ONGOING_CALLS = "nexa_ongoing_calls_v1"
    const val CALL_NOTIFICATION_ID = 41001

    fun createNotificationChannels(context: Context) {
        val manager = context.getSystemService(NotificationManager::class.java) ?: return

        val ringtoneUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
        val ringtoneAudioAttrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_NOTIFICATION_RINGTONE)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        val incomingChannel = NotificationChannel(
            CHANNEL_INCOMING_CALLS,
            context.getString(R.string.channel_incoming_call_name),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = context.getString(R.string.channel_incoming_call_desc)
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            enableVibration(true)
            vibrationPattern = longArrayOf(0, 600, 400, 600)
            setSound(ringtoneUri, ringtoneAudioAttrs)
            setShowBadge(false)
        }

        val ongoingChannel = NotificationChannel(
            CHANNEL_ONGOING_CALLS,
            context.getString(R.string.channel_ongoing_call_name),
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = context.getString(R.string.channel_ongoing_call_desc)
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            setSound(null, null)
            enableVibration(false)
            setShowBadge(false)
        }

        manager.createNotificationChannel(incomingChannel)
        manager.createNotificationChannel(ongoingChannel)
    }

    fun buildIncomingNotification(
        context: Context,
        snapshot: CallSnapshot,
        attachFullScreenIntent: Boolean
    ): Notification {
        createNotificationChannels(context)

        val caller = Person.Builder()
            .setName(snapshot.displayName)
            .setImportant(true)
            .build()

        val answerPendingIntent = broadcastActionIntent(
            context = context,
            action = CallActionReceiver.ACTION_ANSWER,
            callId = snapshot.callId,
            requestCode = 101
        )
        val declinePendingIntent = broadcastActionIntent(
            context = context,
            action = CallActionReceiver.ACTION_DECLINE,
            callId = snapshot.callId,
            requestCode = 102
        )
        val openUiPendingIntent = activityPendingIntent(context, requestCode = 103)

        val builder = NotificationCompat.Builder(context, CHANNEL_INCOMING_CALLS)
            .setSmallIcon(R.drawable.ic_call_notification)
            .setContentTitle(snapshot.displayName)
            .setContentText("${context.getString(R.string.status_incoming_call)} • ${snapshot.phoneNumber}")
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_CALL)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOngoing(true)
            .setAutoCancel(false)
            .setContentIntent(openUiPendingIntent)
            .addPerson(caller)
            .setStyle(
                NotificationCompat.CallStyle.forIncomingCall(
                    caller,
                    declinePendingIntent,
                    answerPendingIntent
                )
            )

        if (attachFullScreenIntent) {
            builder.setFullScreenIntent(openUiPendingIntent, true)
        }

        return builder.build()
    }

    fun buildOngoingNotification(
        context: Context,
        snapshot: CallSnapshot
    ): Notification {
        createNotificationChannels(context)

        val caller = Person.Builder()
            .setName(snapshot.displayName)
            .setImportant(true)
            .build()

        val endCallPendingIntent = broadcastActionIntent(
            context = context,
            action = CallActionReceiver.ACTION_END_CALL,
            callId = snapshot.callId,
            requestCode = 201
        )
        val mutePendingIntent = broadcastActionIntent(
            context = context,
            action = CallActionReceiver.ACTION_TOGGLE_MUTE,
            callId = snapshot.callId,
            requestCode = 202
        )
        val returnToCallPendingIntent = activityPendingIntent(context, requestCode = 203)

        val statusLabel = when (snapshot.state) {
            NexaCallState.DIALING -> context.getString(R.string.status_dialing)
            NexaCallState.CONNECTING -> context.getString(R.string.status_connecting)
            NexaCallState.HOLDING -> context.getString(R.string.status_on_hold)
            NexaCallState.DISCONNECTING -> context.getString(R.string.status_disconnecting)
            else -> context.getString(R.string.status_active)
        }

        val muteLabel = if (snapshot.isMuted) {
            context.getString(R.string.action_unmute)
        } else {
            context.getString(R.string.action_mute)
        }

        val builder = NotificationCompat.Builder(context, CHANNEL_ONGOING_CALLS)
            .setSmallIcon(R.drawable.ic_call_notification)
            .setContentTitle(snapshot.displayName)
            .setContentText("$statusLabel • ${snapshot.phoneNumber}")
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_CALL)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setContentIntent(returnToCallPendingIntent)
            .addPerson(caller)
            .setStyle(
                NotificationCompat.CallStyle.forOngoingCall(
                    caller,
                    endCallPendingIntent
                )
            )
            .addAction(0, context.getString(R.string.action_return_to_call), returnToCallPendingIntent)
            .addAction(0, muteLabel, mutePendingIntent)

        if (snapshot.connectTimeMillis > 0L && snapshot.state == NexaCallState.ACTIVE) {
            builder.setUsesChronometer(true)
            builder.setWhen(snapshot.connectTimeMillis)
        }

        return builder.build()
    }

    fun notifyDirect(context: Context, notification: Notification) {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }
        runCatching {
            NotificationManagerCompat.from(context).notify(CALL_NOTIFICATION_ID, notification)
        }
    }

    fun cancelAll(context: Context) {
        runCatching {
            NotificationManagerCompat.from(context).cancel(CALL_NOTIFICATION_ID)
        }
    }

    private fun broadcastActionIntent(
        context: Context,
        action: String,
        callId: String,
        requestCode: Int
    ): PendingIntent {
        val intent = Intent(context, CallActionReceiver::class.java).apply {
            this.action = action
            putExtra(CallActionReceiver.EXTRA_CALL_ID, callId)
        }
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun activityPendingIntent(
        context: Context,
        requestCode: Int
    ): PendingIntent {
        val intent = InCallActivity.createIntent(context)
        return PendingIntent.getActivity(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
