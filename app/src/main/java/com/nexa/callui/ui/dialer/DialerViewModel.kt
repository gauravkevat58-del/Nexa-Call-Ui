package com.nexa.callui.ui.dialer

import android.Manifest
import android.app.Application
import android.app.NotificationManager
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.nexa.callui.NexaApplication
import com.nexa.callui.data.DeviceContact
import com.nexa.callui.data.NexaSettings
import com.nexa.callui.data.RecentCallEntry
import com.nexa.callui.telecom.CallController
import com.nexa.callui.telecom.PlaceCallResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DeviceCapabilitiesStatus(
    val isDefaultDialer: Boolean = false,
    val hasCallPhone: Boolean = false,
    val hasReadPhoneState: Boolean = false,
    val hasAnswerCalls: Boolean = false,
    val hasPostNotifications: Boolean = false,
    val hasReadContacts: Boolean = false,
    val hasReadCallLog: Boolean = false,
    val hasBluetoothConnect: Boolean = false,
    val canDrawOverlays: Boolean = false,
    val canUseFullScreenIntent: Boolean = true,
    val isShizukuInstalled: Boolean = false,
    val deviceSummary: String = ""
) {
    val corePermissionsReady: Boolean
        get() = isDefaultDialer && hasCallPhone && hasReadPhoneState && hasPostNotifications
}

class DialerViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as NexaApplication
    private val settingsRepo = app.settingsRepository
    private val contactsRepo = app.contactsAndCallLogRepository

    val settings: StateFlow<NexaSettings> = settingsRepo.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), NexaSettings())

    private val _dialedNumber = MutableStateFlow("")
    val dialedNumber: StateFlow<String> = _dialedNumber.asStateFlow()

    private val _contacts = MutableStateFlow<List<DeviceContact>>(emptyList())
    val contacts: StateFlow<List<DeviceContact>> = _contacts.asStateFlow()

    private val _recentCalls = MutableStateFlow<List<RecentCallEntry>>(emptyList())
    val recentCalls: StateFlow<List<RecentCallEntry>> = _recentCalls.asStateFlow()

    private val _contactSearchQuery = MutableStateFlow("")
    val contactSearchQuery: StateFlow<String> = _contactSearchQuery.asStateFlow()

    private val _status = MutableStateFlow(DeviceCapabilitiesStatus())
    val status: StateFlow<DeviceCapabilitiesStatus> = _status.asStateFlow()

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    val filteredContacts: StateFlow<List<DeviceContact>> = combine(
        _contacts,
        _contactSearchQuery
    ) { list, query ->
        val trimmed = query.trim()
        if (trimmed.isEmpty()) {
            list
        } else {
            list.filter {
                it.name.contains(trimmed, ignoreCase = true) ||
                    it.number.contains(trimmed, ignoreCase = true)
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val matchingContactForDialpad: StateFlow<DeviceContact?> = combine(
        _dialedNumber,
        _contacts
    ) { number, list ->
        val digits = number.filter { it.isDigit() }
        if (digits.length < 3) {
            null
        } else {
            list.firstOrNull { contact ->
                contact.number.filter { it.isDigit() }.contains(digits)
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    init {
        refreshAll()
    }

    fun refreshAll() {
        refreshCapabilities()
        refreshContactsAndLogs()
    }

    fun refreshCapabilities() {
        val ctx = getApplication<Application>()
        val hasPostNotif = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            hasPermission(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            true
        }
        val hasBtConnect = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            hasPermission(Manifest.permission.BLUETOOTH_CONNECT)
        } else {
            true
        }
        val canFsi = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            ctx.getSystemService(NotificationManager::class.java)?.canUseFullScreenIntent() ?: true
        } else {
            true
        }
        val shizukuInstalled = runCatching {
            ctx.packageManager.getPackageInfo("moe.shizuku.privileged.api", 0)
            true
        }.getOrDefault(false)

        _status.value = DeviceCapabilitiesStatus(
            isDefaultDialer = CallController.isDefaultDialer(ctx),
            hasCallPhone = hasPermission(Manifest.permission.CALL_PHONE),
            hasReadPhoneState = hasPermission(Manifest.permission.READ_PHONE_STATE),
            hasAnswerCalls = hasPermission(Manifest.permission.ANSWER_PHONE_CALLS),
            hasPostNotifications = hasPostNotif,
            hasReadContacts = hasPermission(Manifest.permission.READ_CONTACTS),
            hasReadCallLog = hasPermission(Manifest.permission.READ_CALL_LOG),
            hasBluetoothConnect = hasBtConnect,
            canDrawOverlays = Settings.canDrawOverlays(ctx),
            canUseFullScreenIntent = canFsi,
            isShizukuInstalled = shizukuInstalled,
            deviceSummary = "${Build.MANUFACTURER.replaceFirstChar { it.uppercase() }} ${Build.MODEL} • Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})"
        )
    }

    fun refreshContactsAndLogs() {
        viewModelScope.launch {
            _contacts.value = contactsRepo.loadContacts()
            _recentCalls.value = contactsRepo.loadRecentCalls()
        }
    }

    fun appendDigit(digit: String) {
        if (_dialedNumber.value.length < 24) {
            _dialedNumber.value += digit
        }
    }

    fun setDialedNumber(number: String) {
        _dialedNumber.value = number.filter { it.isDigit() || it in setOf('+', '*', '#', '-', ' ') }.take(24)
    }

    fun backspaceDigit() {
        val current = _dialedNumber.value
        if (current.isNotEmpty()) {
            _dialedNumber.value = current.dropLast(1)
        }
    }

    fun clearDialedNumber() {
        _dialedNumber.value = ""
    }

    fun updateContactSearch(query: String) {
        _contactSearchQuery.value = query
    }

    fun placeCall(rawNumber: String = _dialedNumber.value) {
        val ctx = getApplication<Application>()
        when (val result = CallController.placeOutgoingCall(ctx, rawNumber)) {
            PlaceCallResult.PlacedDirect -> Unit
            PlaceCallResult.OpenedSystemDialerFallback -> {
                _feedbackMessage.value = "Grant Phone permission or set Default Dialer for direct calling."
            }
            is PlaceCallResult.Failed -> {
                _feedbackMessage.value = result.reason
            }
        }
    }

    fun clearFeedback() {
        _feedbackMessage.value = null
    }

    fun setKeepGameInForeground(enabled: Boolean) {
        viewModelScope.launch { settingsRepo.setKeepGameInForeground(enabled) }
    }

    fun setFloatingIncomingOverlay(enabled: Boolean) {
        viewModelScope.launch { settingsRepo.setFloatingIncomingOverlay(enabled) }
    }

    fun setFloatingReturnPill(enabled: Boolean) {
        viewModelScope.launch { settingsRepo.setFloatingReturnPill(enabled) }
    }

    fun setDialpadHaptics(enabled: Boolean) {
        viewModelScope.launch { settingsRepo.setDialpadHaptics(enabled) }
    }

    private fun hasPermission(permission: String): Boolean {
        return ContextCompat.checkSelfPermission(
            getApplication(),
            permission
        ) == PackageManager.PERMISSION_GRANTED
    }
}
