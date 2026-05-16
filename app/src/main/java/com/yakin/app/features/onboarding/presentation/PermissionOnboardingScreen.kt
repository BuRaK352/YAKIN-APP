package com.yakin.app.features.onboarding.presentation

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.yakin.app.core.designsystem.YakinGreen40
import com.yakin.app.core.designsystem.YakinTheme
import com.yakin.app.core.designsystem.components.YakinPrimaryButton
import com.yakin.app.core.designsystem.components.YakinSecondaryButton
import com.yakin.app.core.utils.PermissionUtils

@Composable
fun PermissionOnboardingScreen(
    onPermissionsHandled: () -> Unit,
) {
    val context = LocalContext.current
    val spacing = YakinTheme.spacing

    var locationGranted by remember { mutableStateOf(PermissionUtils.isFineLocationGranted(context)) }
    var notificationsGranted by remember { mutableStateOf(PermissionUtils.isNotificationsGranted(context)) }
    var phoneGranted by remember { mutableStateOf(PermissionUtils.isCallPhoneGranted(context) && PermissionUtils.isReadPhoneStateGranted(context)) }

    val locationLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { results ->
        locationGranted = results[Manifest.permission.ACCESS_FINE_LOCATION] == true
    }

    val notificationsLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        notificationsGranted = granted
    }

    val phoneLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { results ->
        phoneGranted = results[Manifest.permission.CALL_PHONE] == true && results[Manifest.permission.READ_PHONE_STATE] == true
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = spacing.lg, vertical = spacing.xl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(spacing.lg),
    ) {
        Text(
            text = "İzinlere İzin Ver",
            style = MaterialTheme.typography.headlineLarge,
            textAlign = TextAlign.Center,
        )
        Text(
            text = "YAKIN sizi güvende tutmak için bu izinlere ihtiyaç duyar. Bunları istediğiniz zaman Ayarlar'dan değiştirebilirsiniz.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(spacing.md))

        PermissionItem(
            icon = Icons.Default.LocationOn,
            title = "Konum",
            description = "SOS uyarıları için ve bakıcınıza güvende olduğunuzu bildirmek için gereklidir",
            granted = locationGranted,
            onRequest = {
                locationLauncher.launch(arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION,
                ))
            },
        )

        PermissionItem(
            icon = Icons.Default.Notifications,
            title = "Bildirimler",
            description = "İlaç hatırlatmaları ve bakıcı mesajları almak için gereklidir",
            granted = notificationsGranted,
            onRequest = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    notificationsLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    notificationsGranted = true
                }
            },
        )

        PermissionItem(
            icon = Icons.Default.Phone,
            title = "Telefon",
            description = "Dolandırıcı arama koruması özelliği için gereklidir",
            granted = phoneGranted,
            onRequest = {
                phoneLauncher.launch(arrayOf(
                    Manifest.permission.CALL_PHONE,
                    Manifest.permission.READ_PHONE_STATE,
                ))
            },
        )

        Spacer(modifier = Modifier.weight(1f))

        YakinPrimaryButton(
            text = if (locationGranted && notificationsGranted) "Devam Et" else "Yine de Devam Et",
            onClick = onPermissionsHandled,
        )

        if (!locationGranted || !notificationsGranted) {
            Text(
                text = "Tüm izinler olmadan bazı özellikler çalışmayabilir",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun PermissionItem(
    icon: ImageVector,
    title: String,
    description: String,
    granted: Boolean,
    onRequest: () -> Unit,
) {
    val spacing = YakinTheme.spacing
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (granted) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
            else MaterialTheme.colorScheme.surfaceVariant,
        ),
    ) {
        Row(
            modifier = Modifier.padding(spacing.md),
            horizontalArrangement = Arrangement.spacedBy(spacing.md),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(40.dp),
                tint = if (granted) YakinGreen40 else MaterialTheme.colorScheme.primary,
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
                Text(text = title, style = MaterialTheme.typography.titleMedium)
                Text(text = description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (granted) {
                Icon(Icons.Default.Check, contentDescription = "Verildi", tint = YakinGreen40, modifier = Modifier.size(28.dp))
            } else {
                TextButton(onClick = onRequest, modifier = Modifier.height(48.dp)) {
                    Text("İzin Ver", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}
