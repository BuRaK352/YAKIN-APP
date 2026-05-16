package com.yakin.app.core.utils

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat

object PermissionUtils {

    fun isGranted(context: Context, permission: String): Boolean =
        ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED

    fun isFineLocationGranted(context: Context) =
        isGranted(context, Manifest.permission.ACCESS_FINE_LOCATION)

    fun isBackgroundLocationGranted(context: Context) =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q)
            isGranted(context, Manifest.permission.ACCESS_BACKGROUND_LOCATION)
        else true

    fun isNotificationsGranted(context: Context) =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
            isGranted(context, Manifest.permission.POST_NOTIFICATIONS)
        else true

    fun isCallPhoneGranted(context: Context) =
        isGranted(context, Manifest.permission.CALL_PHONE)

    fun isReadPhoneStateGranted(context: Context) =
        isGranted(context, Manifest.permission.READ_PHONE_STATE)

    fun isReadContactsGranted(context: Context) =
        isGranted(context, Manifest.permission.READ_CONTACTS)

    fun isCameraGranted(context: Context) =
        isGranted(context, Manifest.permission.CAMERA)

    fun isRecordAudioGranted(context: Context) =
        isGranted(context, Manifest.permission.RECORD_AUDIO)

    /** Returns true if all critical permissions for Care Recipient mode are granted. */
    fun areCriticalPermissionsGranted(context: Context): Boolean =
        isFineLocationGranted(context) &&
                isNotificationsGranted(context) &&
                isCallPhoneGranted(context) &&
                isReadPhoneStateGranted(context)

    /** Returns list of missing permissions for onboarding walkthrough. */
    fun getMissingCriticalPermissions(context: Context): List<String> = buildList {
        if (!isFineLocationGranted(context)) add(Manifest.permission.ACCESS_FINE_LOCATION)
        if (!isNotificationsGranted(context) && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
            add(Manifest.permission.POST_NOTIFICATIONS)
        if (!isCallPhoneGranted(context)) add(Manifest.permission.CALL_PHONE)
        if (!isReadPhoneStateGranted(context)) add(Manifest.permission.READ_PHONE_STATE)
        if (!isReadContactsGranted(context)) add(Manifest.permission.READ_CONTACTS)
    }
}
