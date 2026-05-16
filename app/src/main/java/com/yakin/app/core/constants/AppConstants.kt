package com.yakin.app.core.constants

object AppConstants {
    // Network
    const val NETWORK_CONNECT_TIMEOUT_SECONDS = 30L
    const val NETWORK_READ_TIMEOUT_SECONDS = 30L
    const val NETWORK_WRITE_TIMEOUT_SECONDS = 30L

    // Sync
    const val SYNC_MAX_RETRY_COUNT = 5
    const val SYNC_INITIAL_DELAY_SECONDS = 5L
    const val SYNC_BACKOFF_MULTIPLIER = 2.0
    const val SYNC_MAX_DELAY_MINUTES = 60L
    const val PENDING_SYNC_BATCH_SIZE = 50

    // SOS
    const val SOS_CANCEL_WINDOW_SECONDS = 10
    const val SOS_CALL_TIMEOUT_SECONDS = 30

    // Medication
    const val MEDICATION_MISSED_ALERT_DELAY_MINUTES = 30
    const val MEDICATION_LATE_THRESHOLD_MINUTES = 15

    // Location
    const val LOCATION_UPDATE_INTERVAL_MS = 30_000L
    const val LOCATION_FASTEST_INTERVAL_MS = 10_000L
    const val LOCATION_UPDATE_INTERVAL_IDLE_MS = 300_000L
    const val LOCATION_SIGNIFICANT_CHANGE_METERS = 50.0f

    // Pairing
    const val PAIRING_CODE_EXPIRY_MINUTES = 15
    const val PAIRING_CODE_LENGTH = 6

    // Battery
    const val BATTERY_CRITICAL_THRESHOLD = 10
    const val BATTERY_LOW_THRESHOLD = 20

    // Inactivity
    const val INACTIVITY_ALERT_THRESHOLD_HOURS = 8L

    // Heartbeat
    const val HEARTBEAT_INTERVAL_MINUTES = 15L
    const val HEARTBEAT_OFFLINE_THRESHOLD_MINUTES = 45L

    // Voice recording silence detection
    const val VOICE_SILENCE_STOP_THRESHOLD_MS = 2000L
}
