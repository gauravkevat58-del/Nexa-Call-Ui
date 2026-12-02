package com.nexa.callui

import android.app.Application
import com.nexa.callui.data.ContactsAndCallLogRepository
import com.nexa.callui.data.SettingsRepository
import com.nexa.callui.telecom.CallCoordinator
import com.nexa.callui.telecom.CallNotificationHelper

class NexaApplication : Application() {

    lateinit var settingsRepository: SettingsRepository
        private set

    lateinit var contactsAndCallLogRepository: ContactsAndCallLogRepository
        private set

    private lateinit var callCoordinator: CallCoordinator

    override fun onCreate() {
        super.onCreate()
        CallNotificationHelper.createNotificationChannels(this)
        settingsRepository = SettingsRepository(this)
        contactsAndCallLogRepository = ContactsAndCallLogRepository(this)
        callCoordinator = CallCoordinator(this, settingsRepository).also { it.start() }
    }
}
