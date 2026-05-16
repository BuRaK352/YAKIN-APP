package com.yakin.app.core.constants

object NotificationConstants {
    // Channel IDs
    const val CHANNEL_SOS = "channel_sos"
    const val CHANNEL_MEDICATION = "channel_medication"
    const val CHANNEL_CAREGIVER_ALERTS = "channel_caregiver_alerts"
    const val CHANNEL_CALL_BLOCKING = "channel_call_blocking"
    const val CHANNEL_LOCATION = "channel_location_service"
    const val CHANNEL_GENERAL = "channel_general"

    // Foreground service notification IDs (must be > 0 and stable)
    const val NOTIFICATION_ID_LOCATION_SERVICE = 1001
    const val NOTIFICATION_ID_FALL_DETECTION = 1002
    const val NOTIFICATION_ID_SOS_ACTIVE = 1003
    const val NOTIFICATION_ID_MEDICATION_REMINDER = 2001
    const val NOTIFICATION_ID_MEDICATION_MISSED = 2002
    const val NOTIFICATION_ID_LOW_BATTERY = 3001
    const val NOTIFICATION_ID_INACTIVITY = 3002
    const val NOTIFICATION_ID_GEOFENCE_EXIT = 3003
    const val NOTIFICATION_ID_DEVICE_OFFLINE = 3004
    const val NOTIFICATION_ID_HYDRATION = 5001
    const val NOTIFICATION_ID_APPOINTMENT = 6001

    // Notification action IDs
    const val ACTION_MEDICATION_TAKEN = "action_medication_taken"
    const val ACTION_MEDICATION_DISMISS = "action_medication_dismiss"
    const val ACTION_SOS_CANCEL = "action_sos_cancel"
    const val ACTION_CALL_CAREGIVER = "action_call_caregiver"
    const val ACTION_EMERGENCY_ASSISTANCE = "action_emergency_assistance"

    // FCM data payload keys
    const val FCM_KEY_TYPE = "type"
    const val FCM_KEY_PAYLOAD = "payload"
    const val FCM_KEY_USER_ID = "userId"
    const val FCM_KEY_ENTITY_ID = "entityId"

    // FCM push notification types
    const val PUSH_TYPE_SOS = "SOS_ALERT"
    const val PUSH_TYPE_MEDICATION_REMINDER = "MEDICATION_REMINDER"
    const val PUSH_TYPE_MEDICATION_MISSED = "MEDICATION_MISSED"
    const val PUSH_TYPE_LOW_BATTERY = "LOW_BATTERY"
    const val PUSH_TYPE_GEOFENCE_EXIT = "GEOFENCE_EXIT"
    const val PUSH_TYPE_FALL_DETECTED = "FALL_DETECTED"
    const val PUSH_TYPE_PAIRING_REQUEST = "PAIRING_REQUEST"
    const val PUSH_TYPE_INACTIVITY = "INACTIVITY_ALERT"
    const val PUSH_TYPE_DEVICE_OFFLINE = "DEVICE_OFFLINE"
    const val PUSH_TYPE_FIND_DEVICE = "FIND_DEVICE"
}
