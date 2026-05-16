package com.yakin.app.features.auth.presentation

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yakin.app.core.designsystem.YakinTheme
import com.yakin.app.data.local.entity.UserRole

@Composable
fun SplashScreen(
    onNavigateToLogin: () -> Unit,
    onNavigateToCareRecipientHome: () -> Unit,
    onNavigateToCaregiverDashboard: () -> Unit,
    onNavigateToRoleSelection: () -> Unit,
    onNavigateToPermissions: () -> Unit,
    authViewModel: AuthViewModel = hiltViewModel(),
) {
    val currentUser by authViewModel.currentUser.collectAsStateWithLifecycle()
    val isAuthLoading by authViewModel.isLoading.collectAsStateWithLifecycle()
    val spacing = YakinTheme.spacing

    // Once auth state is resolved, route to the appropriate screen.
    LaunchedEffect(currentUser, isAuthLoading) {
        if (isAuthLoading) return@LaunchedEffect

        val user = currentUser
        when {
            user == null -> onNavigateToLogin()

            user.role == null -> onNavigateToRoleSelection()

            !user.isOnboarded -> onNavigateToPermissions()

            user.role == UserRole.CARE_RECIPIENT -> onNavigateToCareRecipientHome()

            else -> onNavigateToCaregiverDashboard()
        }
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(spacing.lg),
        ) {
            Text(
                text = "YAKIN",
                style = MaterialTheme.typography.displayLarge,
                color = MaterialTheme.colorScheme.primary,
            )
            CircularProgressIndicator(modifier = Modifier.size(40.dp))
        }
    }
}
