package com.yakin.app.core.navigation

sealed class NavDestinations(val route: String) {

    // ── Auth ──────────────────────────────────────────────────────────────────
    data object Splash : NavDestinations("splash")
    data object Login : NavDestinations("auth/login")
    data object Register : NavDestinations("auth/register")
    data object ForgotPassword : NavDestinations("auth/forgot_password")

    // ── Onboarding ────────────────────────────────────────────────────────────
    data object RoleSelection : NavDestinations("onboarding/role_selection")
    data object PermissionOnboarding : NavDestinations("onboarding/permissions")
    data object BatteryOptimization : NavDestinations("onboarding/battery_optimization")
    data object PairingQr : NavDestinations("onboarding/pairing_qr")
    data object PairingCode : NavDestinations("onboarding/pairing_code")
    data object OnboardingComplete : NavDestinations("onboarding/complete")

    // ── Care Recipient ────────────────────────────────────────────────────────
    data object CareRecipientHome : NavDestinations("care_recipient/home")
    data object SosScreen : NavDestinations("care_recipient/sos")
    data object AppointmentList : NavDestinations("care_recipient/appointments")
    data object AppointmentDetail : NavDestinations("care_recipient/appointments/{${NavArgs.APPOINTMENT_ID}}") {
        fun createRoute(id: String) = "care_recipient/appointments/$id"
    }
    data object MedicationList : NavDestinations("care_recipient/medication/list")
    data object MedicationDetail : NavDestinations("care_recipient/medication/detail/{${NavArgs.MEDICATION_ID}}") {
        fun createRoute(medicationId: String) = "care_recipient/medication/detail/$medicationId"
    }
    data object ContactList : NavDestinations("care_recipient/contacts")
    data object VoiceMessage : NavDestinations("care_recipient/voice_message")
    data object CheckIn : NavDestinations("care_recipient/check_in")
    data object CareRecipientSettings : NavDestinations("care_recipient/settings")
    data object PrivacyInfo : NavDestinations("care_recipient/privacy")

    // ── Caregiver ─────────────────────────────────────────────────────────────
    data object CaregiverDashboard : NavDestinations("caregiver/dashboard")
    data object ActivityTimeline : NavDestinations("caregiver/activity")
    data object MedicationHistory : NavDestinations("caregiver/medication_history")
    data object CaregiverContactManagement : NavDestinations("caregiver/contacts")
    data object CaregiverSettings : NavDestinations("caregiver/settings")
    data object RemoteConfig : NavDestinations("caregiver/remote_config")
    data object CaregiverMedicationList : NavDestinations("caregiver/medications")
    data object CaregiverMedicationDetail : NavDestinations("caregiver/medications/{${NavArgs.MEDICATION_ID}}") {
        fun createRoute(medicationId: String) = "caregiver/medications/$medicationId"
    }
    data object CaregiverSos : NavDestinations("caregiver/sos")

    // ── Shared ────────────────────────────────────────────────────────────────
    data object AccountSettings : NavDestinations("shared/account")
    data object DeleteAccount : NavDestinations("shared/delete_account")
}
