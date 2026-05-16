package com.yakin.app.core.utils

import android.annotation.SuppressLint
import android.content.Context
import android.os.Build
import android.provider.Settings
import java.util.UUID

object DeviceUtils {

    @SuppressLint("HardwareIds")
    fun getStableDeviceId(context: Context): String {
        val androidId = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ANDROID_ID,
        )
        // "9774d56d682e549c" is the known invalid ANDROID_ID on some emulators/devices
        if (!androidId.isNullOrBlank() && androidId != "9774d56d682e549c") {
            return androidId
        }
        val prefs = context.getSharedPreferences("yakin_device", Context.MODE_PRIVATE)
        return prefs.getString("device_id", null) ?: run {
            val uuid = UUID.randomUUID().toString()
            prefs.edit().putString("device_id", uuid).apply()
            uuid
        }
    }

    fun getOsVersion(): String = "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})"

    fun getDeviceModel(): String = "${Build.MANUFACTURER} ${Build.MODEL}"

    fun getAppVersionCode(context: Context): Int = try {
        context.packageManager.getPackageInfo(context.packageName, 0).versionCode
    } catch (e: Exception) {
        0
    }

    /** Returns true if the OEM is known for aggressive battery killing. */
    fun isAggressiveBatteryOem(): Boolean {
        val manufacturer = Build.MANUFACTURER.lowercase()
        return manufacturer in setOf(
            "xiaomi", "redmi", "poco",
            "huawei", "honor",
            "oppo", "realme", "oneplus",
            "vivo", "iqoo",
            "samsung",
        )
    }
}
