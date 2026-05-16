package com.yakin.app.features.onboarding.presentation

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryAlert
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.yakin.app.core.designsystem.YakinTheme
import com.yakin.app.core.designsystem.components.YakinPrimaryButton
import com.yakin.app.core.designsystem.components.YakinSecondaryButton
import com.yakin.app.core.utils.BatteryUtils
import com.yakin.app.core.utils.DeviceUtils

@Composable
fun BatteryOptimizationScreen(
    onContinue: () -> Unit,
) {
    val context = LocalContext.current
    val spacing = YakinTheme.spacing
    val isIgnoring = remember { BatteryUtils.isIgnoringBatteryOptimizations(context) }
    val isAggressiveOem = remember { DeviceUtils.isAggressiveBatteryOem() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = spacing.lg, vertical = spacing.xl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(spacing.lg),
    ) {
        Icon(
            imageVector = Icons.Default.BatteryAlert,
            contentDescription = null,
            modifier = Modifier.size(72.dp),
            tint = MaterialTheme.colorScheme.primary,
        )

        Text(
            text = "YAKIN'ı Çalışır Tutun",
            style = MaterialTheme.typography.headlineLarge,
            textAlign = TextAlign.Center,
        )

        Text(
            text = "Bazı telefonlar arka planda çalışan uygulamaları durdurur. YAKIN'ın acil durumlarda her zaman size ulaşabilmesi için arka planda çalışmasına izin verin.",
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        if (isAggressiveOem && !isIgnoring) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
            ) {
                Row(
                    modifier = Modifier.padding(spacing.md),
                    horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                    verticalAlignment = Alignment.Top,
                ) {
                    Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                    Text(
                        text = "Telefon üreticiniz arka plan uygulamalarını kısıtlıyor olabilir. Lütfen telefonunuzun pil ayarlarını kontrol ederek YAKIN'ı beyaz listeye ekleyin.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(spacing.md))

        if (!isIgnoring) {
            YakinPrimaryButton(
                text = "Pil Kısıtlamasını Kaldır",
                onClick = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                            data = Uri.parse("package:${context.packageName}")
                        }
                        context.startActivity(intent)
                    }
                },
            )
        } else {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            ) {
                Text(
                    text = "Pil kısıtlaması zaten devre dışı. YAKIN arka planda çalışabilir.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(spacing.md),
                    textAlign = TextAlign.Center,
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        YakinPrimaryButton(text = "Devam Et", onClick = onContinue)
        YakinSecondaryButton(text = "Şimdilik atla", onClick = onContinue)
    }
}
