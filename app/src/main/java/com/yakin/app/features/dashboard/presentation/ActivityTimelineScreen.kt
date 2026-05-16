package com.yakin.app.features.dashboard.presentation

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yakin.app.core.designsystem.YakinGreen40
import com.yakin.app.core.designsystem.YakinRed40
import com.yakin.app.core.designsystem.YakinTheme
import com.yakin.app.core.utils.DateUtils
import com.yakin.app.data.local.entity.ActivityEntity
import com.yakin.app.data.local.entity.ActivityType

@Composable
fun ActivityTimelineScreen(
    onBack: () -> Unit,
    viewModel: ActivityViewModel = hiltViewModel(),
) {
    val activities by viewModel.activities.collectAsStateWithLifecycle()
    val spacing = YakinTheme.spacing

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Aktivite Geçmişi") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri")
                    }
                },
            )
        },
    ) { padding ->
        if (activities.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(spacing.md),
                ) {
                    Icon(
                        Icons.Default.Timeline,
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        "Henüz aktivite kaydedilmedi",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(horizontal = spacing.md, vertical = spacing.sm),
                verticalArrangement = Arrangement.spacedBy(spacing.sm),
            ) {
                items(activities, key = { it.id }) { activity ->
                    ActivityCard(activity = activity)
                }
                item { Spacer(modifier = Modifier.height(spacing.md)) }
            }
        }
    }
}

@Composable
private fun ActivityCard(activity: ActivityEntity) {
    val spacing = YakinTheme.spacing
    val (icon, tint) = activity.type.iconAndTint()
    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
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
                tint = tint,
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
                Text(
                    text = activity.type.displayName(),
                    style = MaterialTheme.typography.titleSmall,
                )
                Text(
                    text = DateUtils.relativeTimeLabel(activity.timestamp),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun ActivityType.iconAndTint(): Pair<ImageVector, androidx.compose.ui.graphics.Color> {
    val primary = MaterialTheme.colorScheme.primary
    return when (this) {
        ActivityType.SOS_TRIGGERED -> Icons.Default.Warning to YakinRed40
        ActivityType.SOS_RESOLVED, ActivityType.SOS_CANCELLED -> Icons.Default.CheckCircle to YakinGreen40
        ActivityType.MEDICATION_TAKEN -> Icons.Default.Medication to YakinGreen40
        ActivityType.MEDICATION_MISSED, ActivityType.MEDICATION_SKIPPED -> Icons.Default.Medication to YakinRed40
        ActivityType.CALL_RECEIVED -> Icons.Default.Phone to primary
        ActivityType.CALL_BLOCKED -> Icons.Default.PhoneDisabled to YakinRed40
        ActivityType.CHECK_IN_COMPLETED -> Icons.Default.CheckCircle to YakinGreen40
        ActivityType.FALL_DETECTED -> Icons.Default.Warning to YakinRed40
        ActivityType.FALL_DISMISSED -> Icons.Default.CheckCircle to primary
        ActivityType.CAREGIVER_PAIRED -> Icons.Default.Link to YakinGreen40
        ActivityType.GEOFENCE_ENTERED, ActivityType.GEOFENCE_EXITED -> Icons.Default.LocationOn to primary
        else -> Icons.Default.Info to primary
    }
}

private fun ActivityType.displayName(): String = when (this) {
    ActivityType.SOS_TRIGGERED -> "SOS Tetiklendi"
    ActivityType.SOS_RESOLVED -> "SOS Çözüldü"
    ActivityType.SOS_CANCELLED -> "SOS İptal Edildi"
    ActivityType.MEDICATION_TAKEN -> "İlaç Alındı"
    ActivityType.MEDICATION_MISSED -> "İlaç Atlandı"
    ActivityType.MEDICATION_SKIPPED -> "İlaç Geçildi"
    ActivityType.GEOFENCE_ENTERED -> "Güvenli Bölgeye Girildi"
    ActivityType.GEOFENCE_EXITED -> "Güvenli Bölgeden Çıkıldı"
    ActivityType.CALL_RECEIVED -> "Arama Alındı"
    ActivityType.CALL_BLOCKED -> "Arama Engellendi"
    ActivityType.CHECK_IN_COMPLETED -> "Günlük Kontrol Yapıldı"
    ActivityType.APP_OPENED -> "Uygulama Açıldı"
    ActivityType.CAREGIVER_PAIRED -> "Bakıcı Eşleştirildi"
    ActivityType.CONSENT_GRANTED -> "İzin Verildi"
    ActivityType.CONSENT_REVOKED -> "İzin İptal Edildi"
    ActivityType.DEVICE_BOOT -> "Cihaz Yeniden Başlatıldı"
    ActivityType.FALL_DETECTED -> "Düşme Algılandı"
    ActivityType.FALL_DISMISSED -> "Düşme Uyarısı Kapatıldı"
    ActivityType.INACTIVITY_ALERT -> "Hareketsizlik Uyarısı"
}
