package com.yakin.app.features.onboarding.data

import android.content.SharedPreferences
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PairingCodeLocalStore @Inject constructor(
    private val prefs: SharedPreferences,
) {

    fun saveCode(uid: String, code: String, expiresAt: Long) {
        prefs.edit()
            .putString(KEY_CODE, code)
            .putLong(KEY_EXPIRES_AT, expiresAt)
            .putString(KEY_CODE_UID, uid)
            .apply()
    }

    /** Returns the uid that owns the code if valid and unexpired, otherwise null. */
    fun findValidCode(code: String): String? {
        val stored = prefs.getString(KEY_CODE, null) ?: return null
        if (stored != code) return null
        val expiresAt = prefs.getLong(KEY_EXPIRES_AT, 0L)
        if (System.currentTimeMillis() > expiresAt) return null
        return prefs.getString(KEY_CODE_UID, null)
    }

    fun clearCode(uid: String) {
        if (prefs.getString(KEY_CODE_UID, null) == uid) {
            prefs.edit()
                .remove(KEY_CODE)
                .remove(KEY_EXPIRES_AT)
                .remove(KEY_CODE_UID)
                .apply()
        }
    }

    fun savePairedUsers(myUid: String, pairedUid: String) {
        prefs.edit()
            .putString(pairedUidKey(myUid), pairedUid)
            .putString(pairedUidKey(pairedUid), myUid)
            .apply()
    }

    fun getPairedUid(myUid: String): String? =
        prefs.getString(pairedUidKey(myUid), null)

    companion object {
        private const val KEY_CODE = "pairing_code"
        private const val KEY_EXPIRES_AT = "pairing_code_expires_at"
        private const val KEY_CODE_UID = "pairing_code_uid"
        private fun pairedUidKey(uid: String) = "paired_uid_$uid"
    }
}
