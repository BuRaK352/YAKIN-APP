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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yakin.app.core.designsystem.YakinGreen40
import com.yakin.app.core.designsystem.YakinRed40
import com.yakin.app.core.designsystem.YakinSpacing
import com.yakin.app.core.designsystem.YakinTheme
import com.yakin.app.core.designsystem.components.*
import com.yakin.app.features.auth.presentation.AuthViewModel

@Composable
fun CaregiverDashboardScreen(
    onActivityTimelineClick: () -> Unit,
    onMedicationHistoryClick: () -> Unit,
    onContactManagementClick: () -> Unit,
    onMedicationManagementClick: () -> Unit,
    onSosAlertsClick: () -> Unit,
    onSettingsClick: () -> Unit,
    authViewModel: AuthViewModel = hiltViewModel(),
    dashboardViewModel: CaregiverDashboardViewModel = hiltViewModel(),
) {
    val currentUser by authViewModel.currentUser.collectAsStateWithLifecycle()
    val uiState by dashboardViewModel.uiState.collectAsStateWithLifecycle()
    val spacing = YakinTheme.spacing

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "YAKIN",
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
            // ── Greeting ──────────────────────────────────────────────────────
            Text(
                text = "Merhaba, ${currentUser?.displayName?.split(" ")?.firstOrNull() ?: ""}",
                style = MaterialTheme.typography.headlineMedium,
            )

            // ── Paired user status card ───────────────────────────────────────
            val hasPaired = currentUser?.pairedUserId != null
            if (hasPaired) {
                CareRecipientStatusCard(uiState = uiState, spacing = spacing)
            } else {
                NoPairCard()
            }

            // ── Today's overview ──────────────────────────────────────────────
            Text("Bugünün Özeti", style = MaterialTheme.typography.titleLarge)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.md),
            ) {
                OverviewStatCard(
                    label = "İlaçlar",
                    value = if (hasPaired) "${uiState.todayMedicationTaken}/${uiState.todayMedicationCount}" else "—",
                    icon = Icons.Default.Medication,
                    modifier = Modifier.weight(1f),
                )
                OverviewStatCard(
                    label = "Kontroller",
                    value = if (hasPaired) "${uiState.todayCheckInCount}" else "—",
                    icon = Icons.Default.CheckCircle,
                    modifier = Modifier.weight(1f),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.md),
            ) {
                OverviewStatCard(
                    label = "SOS Uyarıları",
                    value = if (hasPaired) "${uiState.activeSosCount}" else "0",
                    icon = Icons.Default.Warning,
                    tint = if (uiState.activeSosCount > 0) YakinRed40 else null,
                    onClick = if (hasPaired && uiState.activeSosCount > 0) onSosAlertsClick else null,
                    modifier = Modifier.weight(1f),
                )
                OverviewStatCard(
                    label = "Cevapsız Aramalar",
                    value = "—",
                    icon = Icons.Default.PhoneMissed,
                    modifier = Modifier.weight(1f),
                )
            }

            // ── Quick access ──────────────────────────────────────────────────
            Text("Hızlı Erişim", style = MaterialTheme.typography.titleLarge)

            CaregiverActionCard(
                icon = Icons.Default.Medication,
                title = "İlaç Yönetimi",
                subtitle = "Bakım alanınızın ilaçlarını yönetin ve fotoğraf ekleyin",
                onClick = onMedicationManagementClick,
            )

            CaregiverActionCard(
                icon = Icons.Default.Timeline,
                title = "Aktivite Geçmişi",
                subtitle = "Bakım alanınızın son aktivitelerini görüntüleyin",
                onClick = onActivityTimelineClick,
            )

            CaregiverActionCard(
                icon = Icons.Default.Medication,
                title = "İlaç Geçmişi",
                subtitle = "İlaç kullanım uyumunu ve yaklaşan dozları inceleyin",
                onClick = onMedicationHistoryClick,
            )

            CaregiverActionCard(
                icon = Icons.Default.Contacts,
                title = "Kişileri Yönet",
                subtitle = "Gelen kişileri onaylayın veya engelleyin",
                onClick = onContactManagementClick,
            )

            // Launcher toggle — only when paired
            if (hasPaired) {
                LauncherToggleCard(
                    onEnable = { dashboardViewModel.setLauncherEnabled(true) },
                    onDisable = { dashboardViewModel.setLauncherEnabled(false) },
                )
            }

            Spacer(modifier = Modifier.height(spacing.md))
        }
    }
}

@Composable
private fun CareRecipientStatusCard(uiState: CaregiverDashboardUiState, spacing: YakinSpacing) {
    val onlineColor = when (uiState.isOnline) {
        true -> YakinGreen40
        false -> MaterialTheme.colorScheme.error
        null -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val onlineLabel = when (uiState.isOnline) {
        true -> "Çevrimiçi"
        false -> "Çevrimdışı"
        null -> "Bilinmiyor"
    }
    YakinElevatedCard {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(spacing.sm),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(uiState.recipientName, style = MaterialTheme.typography.titleMedium)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Default.Circle,
                        contentDescription = null,
                        modifier = Modifier.size(10.dp),
                        tint = onlineColor,
                    )
                    Text(
                        text = onlineLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = onlineColor,
                    )
                }
            }

            HorizontalDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.md),
            ) {
                StatusTile(
                    icon = Icons.Default.LocationOn,
                    label = "Konum",
                    value = if (uiState.hasLocation) "Aktif" else "—",
                    modifier = Modifier.weight(1f),
                )
                StatusTile(
                    icon = Icons.Default.BatteryFull,
                    label = "Pil",
                    value = uiState.batteryLevel?.let { "$it%" } ?: "—",
                    modifier = Modifier.weight(1f),
                )
                StatusTile(
                    icon = Icons.Default.Wifi,
                    label = "Ağ",
                    value = when (uiState.isOnline) { true -> "Çevrimiçi"; false -> "Çevrimdışı"; null -> "—" },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun NoPairCard() {
    YakinAlertCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(YakinTheme.spacing.md),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Default.LinkOff,
                contentDescription = null,
                modifier = Modifier.size(36.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Column(modifier = Modifier.weight(1f)) {
                Text("Bakım alan kişi eşleştirilmedi", style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "Bakım alanınızdan eşleşme kodu oluşturmasını isteyin",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun StatusTile(
    icon: ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    val spacing = YakinTheme.spacing
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(spacing.xs),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(24.dp),
            tint = MaterialTheme.colorScheme.primary,
        )
        Text(text = value, style = MaterialTheme.typography.titleSmall)
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun OverviewStatCard(
    label: String,
    value: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    tint: androidx.compose.ui.graphics.Color? = null,
    onClick: (() -> Unit)? = null,
) {
    val spacing = YakinTheme.spacing
    val iconTint = tint ?: MaterialTheme.colorScheme.primary
    if (onClick != null) {
        ElevatedCard(onClick = onClick, modifier = modifier) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(spacing.md),
                horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(28.dp), tint = iconTint)
                Column {
                    Text(text = value, style = MaterialTheme.typography.titleLarge, color = iconTint)
                    Text(text = label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        return
    }
    ElevatedCard(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(spacing.md),
            horizontalArrangement = Arrangement.spacedBy(spacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(28.dp),
                tint = iconTint,
            )
            Column {
                Text(text = value, style = MaterialTheme.typography.titleLarge, color = iconTint)
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun LauncherToggleCard(
    onEnable: () -> Unit,
    onDisable: () -> Unit,
) {
    val spacing = YakinTheme.spacing
    var enabled by remember { mutableStateOf(false) }

    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(spacing.md),
            horizontalArrangement = Arrangement.spacedBy(spacing.md),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                Icons.Default.Home,
                contentDescription = null,
                modifier = Modifier.size(36.dp),
                tint = MaterialTheme.colorScheme.primary,
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
                Text("Kolay Ev Ekranı", style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "Bakım alanınız için büyük yazılı basit ekran",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(
                checked = enabled,
                onCheckedChange = { newValue ->
                    enabled = newValue
                    if (newValue) onEnable() else onDisable()
                },
            )
        }
    }
}

@Composable
private fun CaregiverActionCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    val spacing = YakinTheme.spacing
    ElevatedCard(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(spacing.md),
            horizontalArrangement = Arrangement.spacedBy(spacing.md),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(36.dp),
                tint = MaterialTheme.colorScheme.primary,
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
                Text(text = title, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
