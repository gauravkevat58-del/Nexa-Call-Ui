package com.nexa.callui

import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.test.core.app.ApplicationProvider
import com.nexa.callui.telecom.CallNotificationHelper
import com.nexa.callui.telecom.CallSnapshot
import com.nexa.callui.telecom.NexaCallState
import com.nexa.callui.telecom.formatCallDuration
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class NexaCallUiRobolectricTest {

    @Test
    fun `app name matches NEXA Call UI`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("NEXA Call UI", context.getString(R.string.app_name))
    }

    @Test
    fun `manifest resolves ACTION_DIAL and InCallService`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val pm = context.packageManager

        val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:123456"))
        val dialActivities = pm.queryIntentActivities(dialIntent, PackageManager.MATCH_DEFAULT_ONLY)
        assertTrue(dialActivities.any { it.activityInfo.packageName == context.packageName })

        val serviceIntent = Intent("android.telecom.InCallService")
        val services = pm.queryIntentServices(serviceIntent, PackageManager.GET_META_DATA)
        val nexaService = services.firstOrNull { it.serviceInfo.packageName == context.packageName }
        assertNotNull(nexaService)
        assertTrue(nexaService!!.serviceInfo.metaData.getBoolean("android.telecom.IN_CALL_SERVICE_UI"))
        assertTrue(nexaService.serviceInfo.metaData.getBoolean("android.telecom.IN_CALL_SERVICE_RINGING"))
    }

    @Test
    fun `notification channels and CallStyle notifications build cleanly on Android 14`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        CallNotificationHelper.createNotificationChannels(context)

        val nm = context.getSystemService(NotificationManager::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            assertNotNull(nm.getNotificationChannel(CallNotificationHelper.CHANNEL_INCOMING_CALLS))
            assertNotNull(nm.getNotificationChannel(CallNotificationHelper.CHANNEL_ONGOING_CALLS))
        }

        val incoming = CallNotificationHelper.buildIncomingNotification(
            context = context,
            snapshot = CallSnapshot(
                callId = "1",
                phoneNumber = "+919876543210",
                displayName = "Squad Mate",
                state = NexaCallState.RINGING,
                isIncoming = true
            ),
            attachFullScreenIntent = false
        )
        assertNotNull(incoming)

        val ongoing = CallNotificationHelper.buildOngoingNotification(
            context = context,
            snapshot = CallSnapshot(
                callId = "1",
                phoneNumber = "+919876543210",
                displayName = "Squad Mate",
                state = NexaCallState.ACTIVE,
                isIncoming = true,
                connectTimeMillis = System.currentTimeMillis() - 12_000L
            )
        )
        assertNotNull(ongoing)
    }

    @Test
    fun `call duration formatter formats mm_ss and hh_mm_ss`() {
        assertEquals("00:00", formatCallDuration(0L))
        assertEquals("01:05", formatCallDuration(65_000L))
        assertEquals("1:01:01", formatCallDuration(3_661_000L))
    }
}
