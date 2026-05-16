package com.yakin.app.features.settings.presentation

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.yakin.app.core.designsystem.YakinTheme

@Composable
fun PrivacyScreen(onBack: () -> Unit) {
    val spacing = YakinTheme.spacing

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Gizlilik ve Veri") },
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
            verticalArrangement = Arrangement.spacedBy(spacing.md),
        ) {
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(spacing.md),
                    verticalArrangement = Arrangement.spacedBy(spacing.sm),
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Default.Storage, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text("Bu cihazda depolanan veriler", style = MaterialTheme.typography.titleMedium)
                    }
                    Text(
                        "İlaçlar, kişiler, konum geçmişi ve aktivite kayıtları dahil tüm verileriniz yalnızca bu cihazda yerel olarak saklanır. Çevrimdışı senkronizasyon devre dışıyken hiçbir veri harici sunuculara gönderilmez.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            PrivacySection(
                icon = Icons.Default.LocationOn,
                title = "Konum",
                body = "GPS konumunuz, uygulama ön planda çalışırken takip edilir ve bakıcınızla gerçek zamanlı olarak paylaşılır. Konum verileri yalnızca bakım amaçlı kullanılmak üzere yerel olarak saklanır.",
            )

            PrivacySection(
                icon = Icons.Default.Medication,
                title = "İlaçlar",
                body = "İlaç adları, kullanım saatleri ve alım kayıtları yerel olarak saklanır. Bakıcınız uyum geçmişinizi görüntüleyebilir ancak ilaçlarınızı değiştiremez.",
            )

            PrivacySection(
                icon = Icons.Default.Contacts,
                title = "Kişiler",
                body = "Eklediğiniz kişi adları ve telefon numaraları bu cihazda saklanır. Bakıcınız gelen kişileri onaylayabilir veya engelleyebilir.",
            )

            PrivacySection(
                icon = Icons.Default.Mic,
                title = "Sesli Mesajlar",
                body = "Ses kayıtları cihazınızda yerel olarak saklanır. Kayıtların bakıcınıza gönderilmesi internet bağlantısı gerektirir ve ileride etkinleştirilecektir.",
            )

            PrivacySection(
                icon = Icons.Default.Warning,
                title = "SOS Uyarıları",
                body = "SOS uyarısı tetiklediğinizde mevcut konumunuz ve uyarı yerel olarak saklanır; bağlantı sağlandığında bakıcınızla senkronize edilir.",
            )

            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(spacing.md),
                    verticalArrangement = Arrangement.spacedBy(spacing.sm),
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Default.DeleteForever, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                        Text("Veri haklarınız", style = MaterialTheme.typography.titleMedium)
                    }
                    Text(
                        "Tüm verilerinizi istediğiniz zaman Ayarlar → Hesabı Sil bölümünden silebilirsiniz. Bu işlem kalıcıdır ve geri alınamaz.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Spacer(modifier = Modifier.height(spacing.md))
        }
    }
}

@Composable
private fun PrivacySection(icon: ImageVector, title: String, body: String) {
    val spacing = YakinTheme.spacing
    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(spacing.md),
            verticalArrangement = Arrangement.spacedBy(spacing.sm),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
            ) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                Text(title, style = MaterialTheme.typography.titleSmall)
            }
            Text(body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
