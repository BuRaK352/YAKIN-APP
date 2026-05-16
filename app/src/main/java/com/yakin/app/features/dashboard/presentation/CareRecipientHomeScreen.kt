package com.yakin.app.features.dashboard.presentation

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import android.content.Intent
import androidx.compose.ui.platform.LocalContext
import com.yakin.app.core.utils.LauncherUtils
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.yakin.app.core.utils.PermissionUtils
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yakin.app.core.designsystem.YakinTheme
import com.yakin.app.core.designsystem.components.*
import com.yakin.app.core.utils.BatteryUtils
import com.yakin.app.core.utils.NetworkUtils
import com.yakin.app.features.auth.presentation.AuthViewModel
import com.yakin.app.features.fall_detection.FallDetectionService
import com.yakin.app.features.tracking.LocationForegroundService

@Composable
fun CareRecipientHomeScreen(
    onSosClick: () -> Unit,
    onMedicationClick: () -> Unit,
    onContactsClick: () -> Unit,
    onVoiceMessageClick: () -> Unit,
    onCheckInClick: () -> Unit,
    onAppointmentsClick: () -> Unit,
    onSettingsClick: () -> Unit,
    authViewModel: AuthViewModel = hiltViewModel(),
    homeViewModel: CareRecipientHomeViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val spacing = YakinTheme.spacing
    val currentUser by authViewModel.currentUser.collectAsStateWithLifecycle()
    val hasCheckedInToday by homeViewModel.hasCheckedInToday.collectAsStateWithLifecycle()
    val isLauncherSetupNeeded by homeViewModel.isLauncherSetupNeeded.collectAsStateWithLifecycle()

    val batteryLevel = remember { BatteryUtils.getBatteryLevel(context) }
    val isCharging = remember { BatteryUtils.isCharging(context) }
    val isOnline by NetworkUtils.observeConnectivity(context).collectAsState(initial = true)

    LaunchedEffect(Unit) {
        if (PermissionUtils.isFineLocationGranted(context)) {
            ContextCompat.startForegroundService(context, Intent(context, LocationForegroundService::class.java))
        }
        ContextCompat.startForegroundService(context, Intent(context, FallDetectionService::class.java))
    }

    LaunchedEffect(isLauncherSetupNeeded) {
        LauncherUtils.setLauncherEnabled(context, isLauncherSetupNeeded)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Merhaba, ${currentUser?.displayName?.split(" ")?.firstOrNull() ?: ""}",
                        style = MaterialTheme.typography.titleLarge,
                    )
                },
                actions = {
                    IconButton(onClick = onSettingsClick, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Default.Settings, contentDescription = "Ayarlar")
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(padding)
                .padding(horizontal = spacing.md, vertical = spacing.sm),
            verticalArrangement = Arrangement.spacedBy(spacing.md),
        ) {
            // ── Status bar ────────────────────────────────────────────────────
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.sm),
            ) {
                YakinStatusIndicator(
                    label = if (isOnline) "Çevrimiçi" else "Çevrimdışı",
                    status = if (isOnline) StatusLevel.OK else StatusLevel.ERROR,
                    modifier = Modifier.weight(1f),
                )
                YakinStatusIndicator(
                    label = if (batteryLevel < 0) "Pil" else "$batteryLevel%${if (isCharging) " ⚡" else ""}",
                    status = when {
                        batteryLevel < 0 -> StatusLevel.INACTIVE
                        batteryLevel <= 10 -> StatusLevel.ERROR
                        batteryLevel <= 20 -> StatusLevel.WARNING
                        else -> StatusLevel.OK
                    },
                    modifier = Modifier.weight(1f),
                )
                YakinStatusIndicator(
                    label = "Konum Açık",
                    status = StatusLevel.OK,
                    modifier = Modifier.weight(1f),
                )
            }

            // ── SOS button ────────────────────────────────────────────────────
            YakinElevatedCard {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(spacing.sm),
                ) {
                    Text(
                        text = "Acil Durum",
                        style = MaterialTheme.typography.titleLarge,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = "Bakıcınızı uyarmak için SOS butonuna basın",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(spacing.sm))
                    YakinSosButton(
                        onClick = onSosClick,
                        modifier = Modifier.align(Alignment.CenterHorizontally),
                    )
                    Spacer(modifier = Modifier.height(spacing.sm))
                }
            }

            // ── Daily check-in ────────────────────────────────────────────────
            if (!hasCheckedInToday) {
                YakinAlertCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Günlük Kontrol", style = MaterialTheme.typography.titleMedium)
                            Text("Bakıcınıza iyi olduğunuzu bildirin", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Button(
                            onClick = { homeViewModel.confirmCheckIn() },
                            modifier = Modifier.height(48.dp),
                        ) {
                            Text("İyiyim", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            } else {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                    Row(
                        modifier = Modifier.padding(spacing.md).fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text("Kontrol gönderildi! Bakıcınız bilgilendirildi.", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    }
                }
            }

            // ── Launcher setup prompt ─────────────────────────────────────────
            if (isLauncherSetupNeeded && !LauncherUtils.isYakinDefaultHome(context)) {
                ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(spacing.md),
                        verticalArrangement = Arrangement.spacedBy(spacing.sm),
                    ) {
                        Text("Kolay Mod Hazır", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Bakıcınız kolay modu etkinleştirdi. YAKIN\'ı ev ekranı olarak ayarlamak ister misiniz?",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Button(
                            onClick = { LauncherUtils.openHomeSettings(context) },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text("Ev Ekranı Olarak Ayarla")
                        }
                    }
                }
            }

            // ── Quick action grid ─────────────────────────────────────────────
            Text("Hızlı Erişim", style = MaterialTheme.typography.titleLarge)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.md),
            ) {
                QuickActionCard(
                    icon = Icons.Default.Medication,
                    label = "İlaçlarım",
                    onClick = onMedicationClick,
                    modifier = Modifier.weight(1f),
                )
                QuickActionCard(
                    icon = Icons.Default.Mic,
                    label = "Sesli Mesaj",
                    onClick = onVoiceMessageClick,
                    modifier = Modifier.weight(1f),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.md),
            ) {
                QuickActionCard(
                    icon = Icons.Default.Contacts,
                    label = "Kişilerim",
                    onClick = onContactsClick,
                    modifier = Modifier.weight(1f),
                )
                QuickActionCard(
                    icon = Icons.Default.CheckCircle,
                    label = "İyiyim",
                    onClick = onCheckInClick,
                    modifier = Modifier.weight(1f),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.md),
            ) {
                QuickActionCard(
                    icon = Icons.Default.CalendarToday,
                    label = "Randevularım",
                    onClick = onAppointmentsClick,
                    modifier = Modifier.weight(1f),
                )
                Spacer(modifier = Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(spacing.md))
        }
    }
}

@Composable
private fun QuickActionCard(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = YakinTheme.spacing
    ElevatedCard(
        onClick = onClick,
        modifier = modifier.defaultMinSize(minHeight = 96.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(spacing.md),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(spacing.sm),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(36.dp),
                tint = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                textAlign = TextAlign.Center,
            )
        }
    }
}
