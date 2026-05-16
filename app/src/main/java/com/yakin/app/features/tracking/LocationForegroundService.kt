package com.yakin.app.features.tracking

import android.app.Notification
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.SharedPreferences
import android.os.IBinder
import android.os.Looper
import androidx.core.app.NotificationCompat
import com.google.android.gms.location.Geofence
import com.google.android.gms.location.GeofencingClient
import com.google.android.gms.location.GeofencingRequest
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.yakin.app.core.constants.NotificationConstants
import com.yakin.app.core.utils.BatteryUtils
import com.yakin.app.core.utils.DeviceUtils
import com.yakin.app.core.utils.NetworkUtils
import com.yakin.app.core.utils.PermissionUtils
import com.yakin.app.data.local.dao.DeviceStatusDao
import com.yakin.app.data.local.entity.DeviceStatusEntity
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Named

@AndroidEntryPoint
class LocationForegroundService : Service() {

    @Inject lateinit var deviceStatusDao: DeviceStatusDao
    @Inject lateinit var prefs: SharedPreferences
    @Inject @Named("deviceId") lateinit var deviceId: String

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var geofencingClient: GeofencingClient
    private lateinit var locationCallback: LocationCallback

    override fun onCreate() {
        super.onCreate()
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        geofencingClient = LocationServices.getGeofencingClient(this)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (!PermissionUtils.isFineLocationGranted(this)) {
            stopSelf()
            return START_NOT_STICKY
        }
        startForeground(NotificationConstants.NOTIFICATION_ID_LOCATION_SERVICE, buildNotification())
        ensureDeviceStatusRow()
        startLocationUpdates()
        registerGeofenceIfEnabled()
        return START_STICKY
    }

    private fun ensureDeviceStatusRow() {
        val uid = prefs.getString("current_user_id", null) ?: return
        serviceScope.launch {
            // REPLACE conflict strategy — safe to call unconditionally on service start
            deviceStatusDao.upsert(
                DeviceStatusEntity(
                    deviceId = deviceId,
                    userId = uid,
                    batteryLevel = BatteryUtils.getBatteryLevel(this@LocationForegroundService),
                    isCharging = BatteryUtils.isCharging(this@LocationForegroundService),
                    isOnline = NetworkUtils.isConnected(this@LocationForegroundService),
                    appVersionCode = DeviceUtils.getAppVersionCode(this@LocationForegroundService),
                    osVersion = android.os.Build.VERSION.RELEASE,
                )
            )
        }
    }

    private fun startLocationUpdates() {
        val request = LocationRequest.Builder(Priority.PRIORITY_BALANCED_POWER_ACCURACY, 30_000L)
            .setMinUpdateIntervalMillis(15_000L)
            .build()

        locationCallback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                val loc = result.lastLocation ?: return
                serviceScope.launch {
                    deviceStatusDao.updateLocation(deviceId, loc.latitude, loc.longitude)
                }
            }
        }

        try {
            fusedLocationClient.requestLocationUpdates(
                request,
                locationCallback,
                Looper.getMainLooper(),
            )
        } catch (_: SecurityException) {
            stopSelf()
        }
    }

    private fun registerGeofenceIfEnabled() {
        if (!prefs.getBoolean("geofence_enabled", false)) return
        val homeLat = prefs.getFloat("geofence_home_lat", 0f).toDouble()
        val homeLng = prefs.getFloat("geofence_home_lng", 0f).toDouble()
        if (homeLat == 0.0 && homeLng == 0.0) return

        val geofence = Geofence.Builder()
            .setRequestId("yakin_home")
            .setCircularRegion(homeLat, homeLng, prefs.getInt("geofence_radius_m", 300).toFloat())
            .setExpirationDuration(Geofence.NEVER_EXPIRE)
            .setTransitionTypes(Geofence.GEOFENCE_TRANSITION_EXIT or Geofence.GEOFENCE_TRANSITION_ENTER)
            .build()

        val request = GeofencingRequest.Builder()
            .setInitialTrigger(GeofencingRequest.INITIAL_TRIGGER_ENTER)
            .addGeofence(geofence)
            .build()

        val pi = PendingIntent.getBroadcast(
            this, 0,
            Intent(this, GeofenceBroadcastReceiver::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        try {
            geofencingClient.addGeofences(request, pi)
        } catch (_: SecurityException) {}
    }

    override fun onDestroy() {
        if (::locationCallback.isInitialized) {
            fusedLocationClient.removeLocationUpdates(locationCallback)
        }
        serviceScope.cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun buildNotification(): Notification =
        NotificationCompat.Builder(this, NotificationConstants.CHANNEL_LOCATION)
            .setContentTitle("YAKIN aktif")
            .setContentText("Konumunuz bakıcınızla paylaşılıyor")
            .setSmallIcon(android.R.drawable.ic_menu_mylocation)
            .setOngoing(true)
            .setSilent(true)
            .build()
}
