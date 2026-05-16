package com.yakin.app.core.navigation

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.navArgument
import com.yakin.app.data.local.entity.UserRole
import com.yakin.app.features.auth.presentation.AuthViewModel
import com.yakin.app.features.auth.presentation.ForgotPasswordScreen
import com.yakin.app.features.auth.presentation.LoginScreen
import com.yakin.app.features.auth.presentation.RegisterScreen
import com.yakin.app.features.auth.presentation.SplashScreen
import com.yakin.app.features.contacts.presentation.CaregiverContactManagementScreen
import com.yakin.app.features.contacts.presentation.ContactListScreen
import com.yakin.app.features.dashboard.presentation.ActivityTimelineScreen
import com.yakin.app.features.dashboard.presentation.CareRecipientHomeScreen
import com.yakin.app.features.dashboard.presentation.CaregiverDashboardScreen
import com.yakin.app.features.appointments.presentation.AppointmentFormScreen
import com.yakin.app.features.appointments.presentation.AppointmentListScreen
import com.yakin.app.features.medication.presentation.CaregiverMedicationFormScreen
import com.yakin.app.features.medication.presentation.CaregiverMedicationListScreen
import com.yakin.app.features.medication.presentation.MedicationFormScreen
import com.yakin.app.features.medication.presentation.MedicationHistoryScreen
import com.yakin.app.features.medication.presentation.MedicationListScreen
import com.yakin.app.features.sos.presentation.CaregiverSosScreen
import com.yakin.app.features.checkin.presentation.CheckInScreen
import com.yakin.app.features.voicemessage.presentation.VoiceMessageScreen
import com.yakin.app.features.onboarding.presentation.BatteryOptimizationScreen
import com.yakin.app.features.onboarding.presentation.OnboardingCompleteScreen
import com.yakin.app.features.onboarding.presentation.PairingScreen
import com.yakin.app.features.onboarding.presentation.PermissionOnboardingScreen
import com.yakin.app.features.onboarding.presentation.RoleSelectionScreen
import com.yakin.app.features.settings.presentation.DeleteAccountScreen
import com.yakin.app.features.settings.presentation.PrivacyScreen
import com.yakin.app.features.settings.presentation.SettingsScreen
import com.yakin.app.features.sos.presentation.SosScreen

@Composable
fun YakinNavGraph(
    navController: NavHostController,
    startDestination: String = NavDestinations.Splash.route,
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
    ) {

        // ── Splash ──────────────────────────────────────────────────────────
        composable(NavDestinations.Splash.route) {
            SplashScreen(
                onNavigateToLogin = {
                    navController.navigate("auth") {
                        popUpTo(NavDestinations.Splash.route) { inclusive = true }
                    }
                },
                onNavigateToRoleSelection = {
                    navController.navigate(NavDestinations.RoleSelection.route) {
                        popUpTo(NavDestinations.Splash.route) { inclusive = true }
                    }
                },
                onNavigateToPermissions = {
                    navController.navigate(NavDestinations.PermissionOnboarding.route) {
                        popUpTo(NavDestinations.Splash.route) { inclusive = true }
                    }
                },
                onNavigateToCareRecipientHome = {
                    navController.navigate("care_recipient") {
                        popUpTo(NavDestinations.Splash.route) { inclusive = true }
                    }
                },
                onNavigateToCaregiverDashboard = {
                    navController.navigate("caregiver") {
                        popUpTo(NavDestinations.Splash.route) { inclusive = true }
                    }
                },
            )
        }

        // ── Auth graph ──────────────────────────────────────────────────────
        navigation(
            startDestination = NavDestinations.Login.route,
            route = "auth",
        ) {
            composable(NavDestinations.Login.route) {
                LoginScreen(
                    onLoginSuccess = {
                        navController.navigate(NavDestinations.Splash.route) {
                            popUpTo("auth") { inclusive = true }
                        }
                    },
                    onNavigateToRegister = { navController.navigate(NavDestinations.Register.route) },
                    onNavigateToForgotPassword = { navController.navigate(NavDestinations.ForgotPassword.route) },
                )
            }
            composable(NavDestinations.Register.route) {
                RegisterScreen(
                    onRegisterSuccess = {
                        navController.navigate(NavDestinations.RoleSelection.route) {
                            popUpTo("auth") { inclusive = true }
                        }
                    },
                    onNavigateToLogin = { navController.popBackStack() },
                )
            }
            composable(NavDestinations.ForgotPassword.route) {
                ForgotPasswordScreen(onBack = { navController.popBackStack() })
            }
        }

        // ── Onboarding graph ────────────────────────────────────────────────
        navigation(
            startDestination = NavDestinations.RoleSelection.route,
            route = "onboarding",
        ) {
            composable(NavDestinations.RoleSelection.route) {
                RoleSelectionScreen(onRoleSelected = { _ ->
                    navController.navigate(NavDestinations.PermissionOnboarding.route)
                })
            }
            composable(NavDestinations.PermissionOnboarding.route) {
                PermissionOnboardingScreen(onPermissionsHandled = {
                    navController.navigate(NavDestinations.BatteryOptimization.route)
                })
            }
            composable(NavDestinations.BatteryOptimization.route) {
                BatteryOptimizationScreen(onContinue = {
                    navController.navigate(NavDestinations.PairingCode.route)
                })
            }
            composable(NavDestinations.PairingQr.route) {
                val authViewModel: AuthViewModel = hiltViewModel()
                val currentUser by authViewModel.currentUser.collectAsStateWithLifecycle()
                PairingScreen(
                    role = currentUser?.role ?: UserRole.CARE_RECIPIENT,
                    onPairingComplete = {
                        navController.navigate(NavDestinations.OnboardingComplete.route) {
                            popUpTo(NavDestinations.RoleSelection.route) { inclusive = true }
                        }
                    },
                    onSkip = {
                        navController.navigate(NavDestinations.OnboardingComplete.route) {
                            popUpTo(NavDestinations.RoleSelection.route) { inclusive = true }
                        }
                    },
                )
            }
            composable(NavDestinations.PairingCode.route) {
                val authViewModel: AuthViewModel = hiltViewModel()
                val currentUser by authViewModel.currentUser.collectAsStateWithLifecycle()
                PairingScreen(
                    role = currentUser?.role ?: UserRole.CAREGIVER,
                    onPairingComplete = {
                        navController.navigate(NavDestinations.OnboardingComplete.route) {
                            popUpTo(NavDestinations.RoleSelection.route) { inclusive = true }
                        }
                    },
                    onSkip = {
                        navController.navigate(NavDestinations.OnboardingComplete.route) {
                            popUpTo(NavDestinations.RoleSelection.route) { inclusive = true }
                        }
                    },
                )
            }
            composable(NavDestinations.OnboardingComplete.route) {
                val authViewModel: AuthViewModel = hiltViewModel()
                val currentUser by authViewModel.currentUser.collectAsStateWithLifecycle()
                OnboardingCompleteScreen(
                    isReady = currentUser != null,
                    onGetStarted = {
                        val role = currentUser?.role ?: return@OnboardingCompleteScreen
                        authViewModel.markOnboardingComplete()
                        val dest = if (role == UserRole.CAREGIVER) "caregiver" else "care_recipient"
                        navController.navigate(dest) {
                            popUpTo("onboarding") { inclusive = true }
                        }
                    },
                )
            }
        }

        // ── Care Recipient graph ─────────────────────────────────────────────
        navigation(
            startDestination = NavDestinations.CareRecipientHome.route,
            route = "care_recipient",
        ) {
            composable(NavDestinations.CareRecipientHome.route) {
                CareRecipientHomeScreen(
                    onSosClick = { navController.navigate(NavDestinations.SosScreen.route) },
                    onMedicationClick = { navController.navigate(NavDestinations.MedicationList.route) },
                    onContactsClick = { navController.navigate(NavDestinations.ContactList.route) },
                    onVoiceMessageClick = { navController.navigate(NavDestinations.VoiceMessage.route) },
                    onCheckInClick = { navController.navigate(NavDestinations.CheckIn.route) },
                    onAppointmentsClick = { navController.navigate(NavDestinations.AppointmentList.route) },
                    onSettingsClick = { navController.navigate(NavDestinations.CareRecipientSettings.route) },
                )
            }
            composable(NavDestinations.SosScreen.route) {
                SosScreen(onBack = { navController.popBackStack() })
            }
            composable(NavDestinations.MedicationList.route) {
                MedicationListScreen(
                    onBack = { navController.popBackStack() },
                    onAddMedication = { navController.navigate(NavDestinations.MedicationDetail.createRoute("new")) },
                    onEditMedication = { id -> navController.navigate(NavDestinations.MedicationDetail.createRoute(id)) },
                )
            }
            composable(
                route = NavDestinations.MedicationDetail.route,
                arguments = listOf(navArgument(NavArgs.MEDICATION_ID) { type = NavType.StringType }),
            ) { backStackEntry ->
                val medicationId = backStackEntry.arguments?.getString(NavArgs.MEDICATION_ID)
                MedicationFormScreen(
                    existingMedicationId = medicationId?.takeIf { it != "new" },
                    onBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() },
                )
            }
            composable(NavDestinations.ContactList.route) {
                ContactListScreen(onBack = { navController.popBackStack() })
            }
            composable(NavDestinations.VoiceMessage.route) {
                VoiceMessageScreen(onBack = { navController.popBackStack() })
            }
            composable(NavDestinations.CheckIn.route) {
                CheckInScreen(onBack = { navController.popBackStack() })
            }
            composable(NavDestinations.CareRecipientSettings.route) {
                SettingsScreen(
                    onBack = { navController.popBackStack() },
                    onSignedOut = {
                        navController.navigate("auth") { popUpTo(0) { inclusive = true } }
                    },
                    onPrivacyClick = { navController.navigate(NavDestinations.PrivacyInfo.route) },
                    onDeleteAccountClick = { navController.navigate(NavDestinations.DeleteAccount.route) },
                    onPairClick = { navController.navigate("care_recipient/pair") },
                )
            }
            composable("care_recipient/pair") {
                val authViewModel: AuthViewModel = hiltViewModel()
                val currentUser by authViewModel.currentUser.collectAsStateWithLifecycle()
                PairingScreen(
                    role = currentUser?.role ?: UserRole.CARE_RECIPIENT,
                    onPairingComplete = { navController.popBackStack() },
                    onSkip = { navController.popBackStack() },
                )
            }
            composable(NavDestinations.PrivacyInfo.route) {
                PrivacyScreen(onBack = { navController.popBackStack() })
            }
            composable(NavDestinations.AppointmentList.route) {
                AppointmentListScreen(
                    onBack = { navController.popBackStack() },
                    onAddAppointment = { navController.navigate(NavDestinations.AppointmentDetail.createRoute("new")) },
                    onEditAppointment = { id -> navController.navigate(NavDestinations.AppointmentDetail.createRoute(id)) },
                )
            }
            composable(
                route = NavDestinations.AppointmentDetail.route,
                arguments = listOf(navArgument(NavArgs.APPOINTMENT_ID) { type = NavType.StringType }),
            ) { backStackEntry ->
                val appointmentId = backStackEntry.arguments?.getString(NavArgs.APPOINTMENT_ID)
                AppointmentFormScreen(
                    existingAppointmentId = appointmentId?.takeIf { it != "new" },
                    onBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() },
                )
            }
        }

        // ── Caregiver graph ──────────────────────────────────────────────────
        navigation(
            startDestination = NavDestinations.CaregiverDashboard.route,
            route = "caregiver",
        ) {
            composable(NavDestinations.CaregiverDashboard.route) {
                CaregiverDashboardScreen(
                    onActivityTimelineClick = { navController.navigate(NavDestinations.ActivityTimeline.route) },
                    onMedicationHistoryClick = { navController.navigate(NavDestinations.MedicationHistory.route) },
                    onContactManagementClick = { navController.navigate(NavDestinations.CaregiverContactManagement.route) },
                    onMedicationManagementClick = { navController.navigate(NavDestinations.CaregiverMedicationList.route) },
                    onSosAlertsClick = { navController.navigate(NavDestinations.CaregiverSos.route) },
                    onSettingsClick = { navController.navigate(NavDestinations.CaregiverSettings.route) },
                )
            }
            composable(NavDestinations.ActivityTimeline.route) {
                ActivityTimelineScreen(onBack = { navController.popBackStack() })
            }
            composable(NavDestinations.MedicationHistory.route) {
                MedicationHistoryScreen(onBack = { navController.popBackStack() })
            }
            composable(NavDestinations.CaregiverContactManagement.route) {
                CaregiverContactManagementScreen(onBack = { navController.popBackStack() })
            }
            composable(NavDestinations.CaregiverSettings.route) {
                SettingsScreen(
                    onBack = { navController.popBackStack() },
                    onSignedOut = {
                        navController.navigate("auth") { popUpTo(0) { inclusive = true } }
                    },
                    onPrivacyClick = { navController.navigate(NavDestinations.PrivacyInfo.route) },
                    onDeleteAccountClick = { navController.navigate(NavDestinations.DeleteAccount.route) },
                    onPairClick = { navController.navigate("caregiver/pair") },
                )
            }
            composable("caregiver/pair") {
                val authViewModel: AuthViewModel = hiltViewModel()
                val currentUser by authViewModel.currentUser.collectAsStateWithLifecycle()
                PairingScreen(
                    role = currentUser?.role ?: UserRole.CAREGIVER,
                    onPairingComplete = { navController.popBackStack() },
                    onSkip = { navController.popBackStack() },
                )
            }
            composable(NavDestinations.RemoteConfig.route) {
                PlaceholderScreen("Remote Config — coming soon")
            }
            composable(NavDestinations.CaregiverMedicationList.route) {
                CaregiverMedicationListScreen(
                    onBack = { navController.popBackStack() },
                    onAddMedication = { navController.navigate(NavDestinations.CaregiverMedicationDetail.createRoute("new")) },
                    onEditMedication = { id -> navController.navigate(NavDestinations.CaregiverMedicationDetail.createRoute(id)) },
                )
            }
            composable(
                route = NavDestinations.CaregiverMedicationDetail.route,
                arguments = listOf(navArgument(NavArgs.MEDICATION_ID) { type = NavType.StringType }),
            ) { backStackEntry ->
                val medicationId = backStackEntry.arguments?.getString(NavArgs.MEDICATION_ID)
                CaregiverMedicationFormScreen(
                    existingMedicationId = medicationId?.takeIf { it != "new" },
                    onBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() },
                )
            }
            composable(NavDestinations.CaregiverSos.route) {
                CaregiverSosScreen(onBack = { navController.popBackStack() })
            }
        }

        // ── Shared ───────────────────────────────────────────────────────────
        composable(NavDestinations.AccountSettings.route) {
            val authViewModel: AuthViewModel = hiltViewModel()
            val currentUser by authViewModel.currentUser.collectAsStateWithLifecycle()
            SettingsScreen(
                onBack = { navController.popBackStack() },
                onSignedOut = {
                    navController.navigate("auth") { popUpTo(0) { inclusive = true } }
                },
                onPrivacyClick = { navController.navigate(NavDestinations.PrivacyInfo.route) },
                onDeleteAccountClick = { navController.navigate(NavDestinations.DeleteAccount.route) },
                onPairClick = {
                    val route = if (currentUser?.role == UserRole.CAREGIVER) "caregiver/pair" else "care_recipient/pair"
                    navController.navigate(route)
                },
            )
        }
        composable(NavDestinations.DeleteAccount.route) {
            DeleteAccountScreen(
                onBack = { navController.popBackStack() },
                onAccountDeleted = {
                    navController.navigate("auth") { popUpTo(0) { inclusive = true } }
                },
            )
        }
    }
}

@Composable
private fun PlaceholderScreen(label: String) {
    Text(text = label, style = androidx.compose.material3.MaterialTheme.typography.bodyLarge)
}
