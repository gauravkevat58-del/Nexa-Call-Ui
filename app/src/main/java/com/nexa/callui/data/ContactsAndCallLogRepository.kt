package com.nexa.callui.data

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.CallLog
import android.provider.ContactsContract
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class DeviceContact(
    val id: Long,
    val name: String,
    val number: String,
    val photoUri: String?
)

enum class RecentCallType {
    INCOMING,
    OUTGOING,
    MISSED,
    REJECTED,
    OTHER
}

data class RecentCallEntry(
    val id: Long,
    val number: String,
    val cachedName: String?,
    val timestampMillis: Long,
    val durationSeconds: Long,
    val type: RecentCallType
)

data class CallerLookupResult(
    val displayName: String?,
    val photoUri: String?
)

class ContactsAndCallLogRepository(private val context: Context) {

    fun hasContactsPermission(): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS) ==
            PackageManager.PERMISSION_GRANTED

    fun hasCallLogPermission(): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CALL_LOG) ==
            PackageManager.PERMISSION_GRANTED

    suspend fun lookupCaller(phoneNumber: String): CallerLookupResult = withContext(Dispatchers.IO) {
        if (phoneNumber.isBlank() || !hasContactsPermission()) {
            return@withContext CallerLookupResult(displayName = null, photoUri = null)
        }
        val uri = Uri.withAppendedPath(
            ContactsContract.PhoneLookup.CONTENT_FILTER_URI,
            Uri.encode(phoneNumber)
        )
        val projection = arrayOf(
            ContactsContract.PhoneLookup.DISPLAY_NAME,
            ContactsContract.PhoneLookup.PHOTO_THUMBNAIL_URI
        )
        runCatching {
            context.contentResolver.query(uri, projection, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val nameIdx = cursor.getColumnIndex(ContactsContract.PhoneLookup.DISPLAY_NAME)
                    val photoIdx = cursor.getColumnIndex(ContactsContract.PhoneLookup.PHOTO_THUMBNAIL_URI)
                    val name = if (nameIdx >= 0) cursor.getString(nameIdx) else null
                    val photo = if (photoIdx >= 0) cursor.getString(photoIdx) else null
                    CallerLookupResult(displayName = name, photoUri = photo)
                } else {
                    CallerLookupResult(null, null)
                }
            }
        }.getOrNull() ?: CallerLookupResult(null, null)
    }

    suspend fun loadContacts(limit: Int = 250): List<DeviceContact> = withContext(Dispatchers.IO) {
        if (!hasContactsPermission()) return@withContext emptyList()
        val results = mutableListOf<DeviceContact>()
        val seenKeys = HashSet<String>()
        val projection = arrayOf(
            ContactsContract.CommonDataKinds.Phone.CONTACT_ID,
            ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME_PRIMARY,
            ContactsContract.CommonDataKinds.Phone.NUMBER,
            ContactsContract.CommonDataKinds.Phone.PHOTO_THUMBNAIL_URI
        )
        runCatching {
            context.contentResolver.query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                projection,
                null,
                null,
                "${ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME_PRIMARY} ASC"
            )?.use { cursor ->
                val idIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.CONTACT_ID)
                val nameIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME_PRIMARY)
                val numIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
                val photoIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.PHOTO_THUMBNAIL_URI)

                while (cursor.moveToNext() && results.size < limit) {
                    val id = if (idIdx >= 0) cursor.getLong(idIdx) else results.size.toLong()
                    val name = if (nameIdx >= 0) cursor.getString(nameIdx).orEmpty() else ""
                    val number = if (numIdx >= 0) cursor.getString(numIdx).orEmpty() else ""
                    val photo = if (photoIdx >= 0) cursor.getString(photoIdx) else null
                    val normalizedKey = "$name|${number.filter { it.isDigit() || it == '+' }}"
                    if (number.isNotBlank() && seenKeys.add(normalizedKey)) {
                        results.add(
                            DeviceContact(
                                id = id,
                                name = name.ifBlank { number },
                                number = number,
                                photoUri = photo
                            )
                        )
                    }
                }
            }
        }
        results
    }

    suspend fun loadRecentCalls(limit: Int = 100): List<RecentCallEntry> = withContext(Dispatchers.IO) {
        if (!hasCallLogPermission()) return@withContext emptyList()
        val results = mutableListOf<RecentCallEntry>()
        val projection = arrayOf(
            CallLog.Calls._ID,
            CallLog.Calls.NUMBER,
            CallLog.Calls.CACHED_NAME,
            CallLog.Calls.DATE,
            CallLog.Calls.DURATION,
            CallLog.Calls.TYPE
        )
        runCatching {
            context.contentResolver.query(
                CallLog.Calls.CONTENT_URI,
                projection,
                null,
                null,
                "${CallLog.Calls.DATE} DESC"
            )?.use { cursor ->
                val idIdx = cursor.getColumnIndex(CallLog.Calls._ID)
                val numIdx = cursor.getColumnIndex(CallLog.Calls.NUMBER)
                val nameIdx = cursor.getColumnIndex(CallLog.Calls.CACHED_NAME)
                val dateIdx = cursor.getColumnIndex(CallLog.Calls.DATE)
                val durIdx = cursor.getColumnIndex(CallLog.Calls.DURATION)
                val typeIdx = cursor.getColumnIndex(CallLog.Calls.TYPE)

                while (cursor.moveToNext() && results.size < limit) {
                    val id = if (idIdx >= 0) cursor.getLong(idIdx) else results.size.toLong()
                    val number = if (numIdx >= 0) cursor.getString(numIdx).orEmpty() else ""
                    val cachedName = if (nameIdx >= 0) cursor.getString(nameIdx) else null
                    val date = if (dateIdx >= 0) cursor.getLong(dateIdx) else 0L
                    val duration = if (durIdx >= 0) cursor.getLong(durIdx) else 0L
                    val rawType = if (typeIdx >= 0) cursor.getInt(typeIdx) else CallLog.Calls.INCOMING_TYPE

                    val callType = when (rawType) {
                        CallLog.Calls.INCOMING_TYPE -> RecentCallType.INCOMING
                        CallLog.Calls.OUTGOING_TYPE -> RecentCallType.OUTGOING
                        CallLog.Calls.MISSED_TYPE -> RecentCallType.MISSED
                        CallLog.Calls.REJECTED_TYPE -> RecentCallType.REJECTED
                        else -> RecentCallType.OTHER
                    }
                    results.add(
                        RecentCallEntry(
                            id = id,
                            number = number.ifBlank { "Private Number" },
                            cachedName = cachedName?.takeIf { it.isNotBlank() },
                            timestampMillis = date,
                            durationSeconds = duration,
                            type = callType
                        )
                    )
                }
            }
        }
        results
    }
}
