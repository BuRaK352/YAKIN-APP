package com.yakin.app.features.onboarding.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yakin.app.core.designsystem.YakinTheme
import com.yakin.app.core.designsystem.components.YakinLoadingOverlay
import com.yakin.app.core.designsystem.components.YakinPrimaryButton
import com.yakin.app.core.designsystem.components.YakinSecondaryButton
import com.yakin.app.data.local.entity.UserRole
import com.yakin.app.features.auth.presentation.AuthViewModel

@Composable
fun PairingScreen(
    role: UserRole,
    onPairingComplete: () -> Unit,
    onSkip: () -> Unit,
    viewModel: OnboardingViewModel = hiltViewModel(),
    authViewModel: AuthViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val spacing = YakinTheme.spacing
    var pairingCode by remember { mutableStateOf("") }
    var showCodeInput by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.pairingSuccess) {
        if (uiState.pairingSuccess) onPairingComplete()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = spacing.lg, vertical = spacing.xl),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(spacing.lg),
        ) {
            Icon(
                imageVector = Icons.Default.QrCode,
                contentDescription = null,
                modifier = Modifier.size(72.dp),
                tint = MaterialTheme.colorScheme.primary,
            )

            Text(
                text = if (role == UserRole.CAREGIVER) "Bakım Alanıyla Eşleştir" else "Bakıcıyla Eşleştir",
                style = MaterialTheme.typography.headlineLarge,
                textAlign = TextAlign.Center,
            )

            Text(
                text = if (role == UserRole.CAREGIVER)
                    "Bakım alanınızın telefonundaki 6 haneli kodu girin"
                else
                    "Bakıcınız bu kodu telefonuna girecek ve sizi bağlayacak",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(spacing.md))

            if (role == UserRole.CARE_RECIPIENT) {
                // Show generated pairing code
                val code = uiState.generatedPairingCode
                if (code != null) {
                    Box(
                        modifier = Modifier
                            .background(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = MaterialTheme.shapes.large,
                            )
                            .padding(horizontal = spacing.xxl, vertical = spacing.lg),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = code,
                            style = MaterialTheme.typography.displayMedium,
                            color = MaterialTheme.colorScheme.primary,
                            letterSpacing = 8.dp.value.let { androidx.compose.ui.unit.TextUnit(8f, androidx.compose.ui.unit.TextUnitType.Sp) },
                        )
                    }
                    Text(
                        text = "Bu kod 15 dakika içinde geçersiz olur",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    YakinPrimaryButton(
                        text = "Eşleştirme Kodu Oluştur",
                        onClick = { viewModel.generatePairingCode() },
                    )
                }
            } else {
                // Caregiver enters the code
                OutlinedTextField(
                    value = pairingCode,
                    onValueChange = { if (it.length <= 6) pairingCode = it },
                    label = { Text("6 haneli eşleştirme kodu") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = MaterialTheme.typography.headlineMedium.copy(textAlign = TextAlign.Center),
                )

                uiState.errorMessage?.let {
                    Text(text = it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
                }

                YakinPrimaryButton(
                    text = "Bağlan",
                    onClick = { viewModel.submitPairingCode(pairingCode) },
                    enabled = pairingCode.length == 6 && !uiState.isLoading,
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            YakinSecondaryButton(text = "Şimdilik eşleştirmeyi atla", onClick = onSkip)
        }

        if (uiState.isLoading) YakinLoadingOverlay()
    }
}
