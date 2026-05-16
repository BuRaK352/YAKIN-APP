package com.yakin.app.core.services

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import androidx.core.content.ContextCompat
import com.yakin.app.core.utils.PermissionUtils
import com.yakin.app.features.fall_detection.FallDetectionService
import com.yakin.app.features.tracking.LocationForegroundService
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class BootReceiver : BroadcastReceiver() {

    @Inject lateinit var prefs: SharedPreferences

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action != Intent.ACTION_BOOT_COMPLETED &&
            action != "android.intent.action.QUICKBOOT_POWERON") return

        val isSignedIn = prefs.getString("current_user_id", null) != null
        if (!isSignedIn) return

        if (PermissionUtils.isFineLocationGranted(context)) {
            ContextCompat.startForegroundService(
                context,
                Intent(context, LocationForegroundService::class.java),
            )
        }
        ContextCompat.startForegroundService(
            context,
            Intent(context, FallDetectionService::class.java),
        )
        // WorkManager reschedules its own periodic workers automatically after boot
    }
}
