package com.yakin.app.features.settings.presentation

import android.content.Intent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import com.yakin.app.core.utils.LauncherUtils
import com.yakin.app.core.utils.PermissionUtils
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yakin.app.core.designsystem.YakinTheme
import com.yakin.app.core.designsystem.components.YakinConfirmDialog
import com.yakin.app.data.local.entity.UserRole
import com.yakin.app.features.auth.presentation.AuthViewModel
import com.yakin.app.features.fall_detection.FallDetectionService

@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onSignedOut: () -> Unit,
    onPrivacyClick: () -> Unit = {},
    onDeleteAccountClick: () -> Unit = {},
    onPairClick: () -> Unit = {},
    authViewModel: AuthViewModel = hiltViewModel(),
    settingsViewModel: SettingsViewModel = hiltViewModel(),
) {
    val currentUser by authViewModel.currentUser.collectAsStateWithLifecycle()
    val fallDetectionEnabled by settingsViewModel.fallDetectionEnabled.collectAsStateWithLifecycle()
    val geofenceEnabled by settingsViewModel.geofenceEnabled.collectAsStateWithLifecycle()
    val hydrationEnabled by settingsViewModel.hydrationEnabled.collectAsStateWithLifecycle()
    val launcherEnabled by settingsViewModel.launcherEnabled.collectAsStateWithLifecycle()
    val launcherIconSize by settingsViewModel.launcherIconSize.collectAsStateWithLifecycle()
    val launcherGridColumns by settingsViewModel.launcherGridColumns.collectAsStateWithLifecycle()
    val spacing = YakinTheme.spacing
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var showSignOutConfirm by remember { mutableStateOf(false) }

    if (showSignOutConfirm) {
        YakinConfirmDialog(
            title = "Çıkış Yapılsın mı?",
            message = "YAKIN'ı kullanmak için tekrar giriş yapmanız gerekecek.",
            confirmText = "Çıkış Yap",
            dismissText = "İptal",
            onConfirm = {
                authViewModel.signOut()
                showSignOutConfirm = false
                onSignedOut()
            },
            onDismiss = { showSignOutConfirm = false },
            destructive = false,
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Ayarlar") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri")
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
            verticalArrangement = Arrangement.spacedBy(spacing.sm),
        ) {
            // Account section
            Text(
                "Hesap",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = spacing.sm, vertical = spacing.xs),
            )

            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column {
                    SettingRow(
                        icon = Icons.Default.Person,
                        title = currentUser?.displayName ?: "—",
                        subtitle = currentUser?.email ?: "—",
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = spacing.md))
                    SettingRow(
                        icon = Icons.Default.Badge,
                        title = "Rol",
                        subtitle = when (currentUser?.role) {
                            UserRole.CARE_RECIPIENT -> "Bakım Alan"
                            UserRole.CAREGIVER -> "Bakıcı"
                            null -> "Ayarlanmadı"
                        },
                    )
                    if (currentUser?.pairedUserId != null) {
                        HorizontalDivider(modifier = Modifier.padding(horizontal = spacing.md))
                        SettingRow(
                            icon = Icons.Default.Link,
                            title = "Eşleştirildi",
                            subtitle = "Bir ${if (currentUser?.role == UserRole.CAREGIVER) "bakım alan" else "bakıcı"} ile bağlantılı",
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(spacing.sm))

            // App section
            Text(
                "Uygulama",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = spacing.sm, vertical = spacing.xs),
            )

            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column {
                    SettingRow(
                        icon = Icons.Default.Info,
                        title = "Versiyon",
                        subtitle = "1.0.0-debug",
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = spacing.md))
                    SettingRow(
                        icon = Icons.Default.Security,
                        title = "Gizlilik ve Veriler",
                        subtitle = "Neleri topladığımız ve nasıl kullandığımız",
                        onClick = onPrivacyClick,
                    )
                }
            }

            // Pairing section — show when not yet paired
            if (currentUser?.pairedUserId == null) {
                Spacer(modifier = Modifier.height(spacing.sm))
                Text(
                    "Eşleştirme",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = spacing.sm, vertical = spacing.xs),
                )
                ElevatedCard(
                    onClick = onPairClick,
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
                            Icons.Default.Link,
                            contentDescription = null,
                            modifier = Modifier.size(24.dp),
                            tint = MaterialTheme.colorScheme.primary,
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                if (currentUser?.role == UserRole.CAREGIVER) "Bakım Alanıyla Eşleştir" else "Bakıcıyla Eşleştir",
                                style = MaterialTheme.typography.bodyLarge,
                            )
                            Text(
                                "Henüz eşleştirilmedi. Bağlanmak için dokunun.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Icon(
                            Icons.Default.ChevronRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            // Safety section — Care Recipients only
            if (currentUser?.role == UserRole.CARE_RECIPIENT) {
                Spacer(modifier = Modifier.height(spacing.sm))

                Text(
                    "Güvenlik",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = spacing.sm, vertical = spacing.xs),
                )

                ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(spacing.md),
                            horizontalArrangement = Arrangement.spacedBy(spacing.md),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                Icons.Default.MonitorHeart,
                                contentDescription = null,
                                modifier = Modifier.size(24.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Düşme Algılama", style = MaterialTheme.typography.bodyLarge)
                                Text(
                                    "Düşmeleri otomatik olarak algıla ve bakıcını uyar",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Switch(
                                checked = fallDetectionEnabled,
                                onCheckedChange = { enabled ->
                                    settingsViewModel.setFallDetectionEnabled(enabled)
                                    if (enabled) {
                                        ContextCompat.startForegroundService(
                                            context,
                                            Intent(context, FallDetectionService::class.java),
                                        )
                                    } else {
                                        context.stopService(Intent(context, FallDetectionService::class.java))
                                    }
                                },
                            )
                        }

                        HorizontalDivider(modifier = Modifier.padding(horizontal = spacing.md))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(spacing.md),
                            horizontalArrangement = Arrangement.spacedBy(spacing.md),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                Icons.Default.LocationOn,
                                contentDescription = null,
                                modifier = Modifier.size(24.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Güvenli Bölge Uyarısı", style = MaterialTheme.typography.bodyLarge)
                                Text(
                                    "Evden çıktığınızda bakıcınızı uyar (mevcut konum ev olarak ayarlanır)",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Switch(
                                checked = geofenceEnabled,
                                onCheckedChange = { enabled ->
                                    coroutineScope.launch {
                                        settingsViewModel.setGeofenceEnabled(enabled)
                                        context.stopService(
                                            Intent(context, com.yakin.app.features.tracking.LocationForegroundService::class.java)
                                        )
                                        if (PermissionUtils.isFineLocationGranted(context)) {
                                            ContextCompat.startForegroundService(
                                                context,
                                                Intent(context, com.yakin.app.features.tracking.LocationForegroundService::class.java),
                                            )
                                        }
                                    }
                                },
                            )
                        }

                        HorizontalDivider(modifier = Modifier.padding(horizontal = spacing.md))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(spacing.md),
                            horizontalArrangement = Arrangement.spacedBy(spacing.md),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                Icons.Default.WaterDrop,
                                contentDescription = null,
                                modifier = Modifier.size(24.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Su İçme Hatırlatıcısı", style = MaterialTheme.typography.bodyLarge)
                                Text(
                                    "Her 2 saatte bir su içme bildirimi gönder",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Switch(
                                checked = hydrationEnabled,
                                onCheckedChange = settingsViewModel::setHydrationEnabled,
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(spacing.sm))

                // Launcher section
                Text(
                    "Basit Ana Ekran",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = spacing.sm, vertical = spacing.xs),
                )

                ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                    Column {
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
                                modifier = Modifier.size(24.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Basit Ana Ekran", style = MaterialTheme.typography.bodyLarge)
                                Text(
                                    "Büyük butonlarla sadeleştirilmiş ana ekran",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Switch(
                                checked = launcherEnabled,
                                onCheckedChange = { enabled ->
                                    val uid = currentUser?.uid ?: return@Switch
                                    settingsViewModel.setLauncherEnabled(uid, enabled)
                                    LauncherUtils.setLauncherEnabled(context, enabled)
                                },
                            )
                        }
                        if (launcherEnabled) {
                            HorizontalDivider(modifier = Modifier.padding(horizontal = spacing.md))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { LauncherUtils.openHomeSettings(context) }
                                    .padding(spacing.md),
                                horizontalArrangement = Arrangement.spacedBy(spacing.md),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    Icons.Default.Settings,
                                    contentDescription = null,
                                    modifier = Modifier.size(24.dp),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Varsayılan Başlatıcı Olarak Ayarla", style = MaterialTheme.typography.bodyLarge)
                                    Text(
                                        "Telefon varsayılan ana ekranını YAKIN olarak seç",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Icon(
                                    Icons.Default.ChevronRight,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            HorizontalDivider(modifier = Modifier.padding(horizontal = spacing.md))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(spacing.md),
                                horizontalArrangement = Arrangement.spacedBy(spacing.md),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    Icons.Default.FormatSize,
                                    contentDescription = null,
                                    modifier = Modifier.size(24.dp),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Simge Boyutu", style = MaterialTheme.typography.bodyLarge)
                                    Row(horizontalArrangement = Arrangement.spacedBy(spacing.xs)) {
                                        listOf("Küçük" to "small", "Orta" to "medium", "Büyük" to "large").forEach { (label, value) ->
                                            FilterChip(
                                                selected = launcherIconSize == value,
                                                onClick = { settingsViewModel.setLauncherIconSize(value) },
                                                label = { Text(label) },
                                            )
                                        }
                                    }
                                }
                            }
                            HorizontalDivider(modifier = Modifier.padding(horizontal = spacing.md))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(spacing.md),
                                horizontalArrangement = Arrangement.spacedBy(spacing.md),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    Icons.Default.GridView,
                                    contentDescription = null,
                                    modifier = Modifier.size(24.dp),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Izgara Düzeni", style = MaterialTheme.typography.bodyLarge)
                                    Row(horizontalArrangement = Arrangement.spacedBy(spacing.xs)) {
                                        listOf("2 Sütun" to 2, "3 Sütun" to 3).forEach { (label, value) ->
                                            FilterChip(
                                                selected = launcherGridColumns == value,
                                                onClick = { settingsViewModel.setLauncherGridColumns(value) },
                                                label = { Text(label) },
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(spacing.lg))

            // Sign out
            ElevatedCard(
                onClick = onDeleteAccountClick,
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
                        Icons.Default.DeleteForever,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(24.dp),
                    )
                    Text(
                        "Hesabı Sil",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }

            Spacer(modifier = Modifier.height(spacing.sm))

            ElevatedCard(
                onClick = { showSignOutConfirm = true },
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
                        Icons.AutoMirrored.Filled.Logout,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(24.dp),
                    )
                    Text(
                        "Çıkış Yap",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: (() -> Unit)? = null,
) {
    val spacing = YakinTheme.spacing
    val modifier = if (onClick != null) Modifier else Modifier
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(spacing.md),
        horizontalArrangement = Arrangement.spacedBy(spacing.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            icon,
            contentDescription = null,
            modifier = Modifier.size(24.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (onClick != null) {
            Icon(
                Icons.Default.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
