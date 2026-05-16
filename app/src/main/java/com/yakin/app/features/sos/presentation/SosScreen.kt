package com.yakin.app.features.sos.presentation

import android.content.Context
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yakin.app.core.designsystem.YakinGreen40
import com.yakin.app.core.designsystem.YakinRed40
import com.yakin.app.core.designsystem.YakinTheme
import com.yakin.app.core.designsystem.components.YakinSosButton

@Composable
fun SosScreen(
    onBack: () -> Unit,
    viewModel: SosViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val sosActive = uiState.activeSosEvent != null
    val countdown = uiState.countdownSeconds
    val spacing = YakinTheme.spacing
    var showConfirm by remember { mutableStateOf(false) }
    val context = LocalContext.current

    // Vibrate once per countdown tick
    LaunchedEffect(countdown) {
        if (countdown != null) {
            @Suppress("DEPRECATION")
            val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            vibrator.vibrate(VibrationEffect.createOneShot(100L, VibrationEffect.DEFAULT_AMPLITUDE))
        }
    }

    if (showConfirm) {
        AlertDialog(
            onDismissRequest = { showConfirm = false },
            title = { Text("SOS Uyarısı Gönderilsin mi?") },
            text = {
                Text("Bakıcınız hemen bilgilendirilecek. Bunu yalnızca gerçek bir acil durumda kullanın.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.startCountdown()
                        showConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = YakinRed40),
                ) {
                    Text("SOS'u Başlat")
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirm = false }) { Text("İptal") }
            },
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Acil SOS") },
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
                .padding(horizontal = spacing.lg, vertical = spacing.xl),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(spacing.lg),
        ) {
            if (countdown != null) {
                // Countdown state
                Text(
                    text = "SOS gönderiliyor…",
                    style = MaterialTheme.typography.headlineMedium,
                    textAlign = TextAlign.Center,
                    color = YakinRed40,
                )

                Spacer(modifier = Modifier.height(spacing.xl))

                Text(
                    text = countdown.toString(),
                    fontSize = 96.sp,
                    color = YakinRed40,
                    textAlign = TextAlign.Center,
                )

                Spacer(modifier = Modifier.height(spacing.xl))

                Button(
                    onClick = { viewModel.cancelCountdown() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = YakinRed40),
                ) {
                    Icon(Icons.Default.Close, contentDescription = null)
                    Spacer(modifier = Modifier.width(spacing.sm))
                    Text("İptal", style = MaterialTheme.typography.titleLarge)
                }
            } else if (sosActive) {
                // SOS active state
                Card(
                    colors = CardDefaults.cardColors(containerColor = YakinRed40.copy(alpha = 0.1f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(spacing.lg),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(spacing.md),
                    ) {
                        Icon(
                            Icons.Default.Warning,
                            contentDescription = null,
                            modifier = Modifier.size(48.dp),
                            tint = YakinRed40,
                        )
                        Text(
                            "SOS Uyarısı Gönderildi",
                            style = MaterialTheme.typography.headlineMedium,
                            color = YakinRed40,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            "Bakıcınız bilgilendirildi. Sakin olun — yardım yolda.",
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(spacing.lg))

                OutlinedButton(
                    onClick = { viewModel.cancelSos(uiState.activeSosEvent!!.id) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                ) {
                    Icon(Icons.Default.Close, contentDescription = null)
                    Spacer(modifier = Modifier.width(spacing.sm))
                    Text("SOS Uyarısını İptal Et")
                }

                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(spacing.md),
                        horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = YakinGreen40)
                        Text(
                            "Bakıcınıza uyarı gönderildi",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                }
            } else {
                // SOS idle state
                Text(
                    text = "Acil SOS",
                    style = MaterialTheme.typography.headlineLarge,
                    textAlign = TextAlign.Center,
                )

                Text(
                    text = "Konumunuzla birlikte bakıcınızı hemen uyarmak için aşağıdaki SOS butonuna basın.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )

                Spacer(modifier = Modifier.height(spacing.xl))

                YakinSosButton(
                    onClick = { showConfirm = true },
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                )

                Spacer(modifier = Modifier.height(spacing.xl))

                // Emergency tips
                ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(spacing.md),
                        verticalArrangement = Arrangement.spacedBy(spacing.sm),
                    ) {
                        Text("Acil durumda:", style = MaterialTheme.typography.titleMedium)
                        EmergencyTip(Icons.Default.Phone, "Acil servisleri arayın: 112")
                        EmergencyTip(Icons.Default.LocationOn, "Güvenliyse olduğunuz yerde kalın")
                        EmergencyTip(Icons.Default.Mic, "Telefonunuzu yanınızda bulundurun")
                    }
                }
            }
        }
    }
}

@Composable
private fun EmergencyTip(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
    val spacing = YakinTheme.spacing
    Row(
        horizontalArrangement = Arrangement.spacedBy(spacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp), tint = MaterialTheme.colorScheme.primary)
        Text(text, style = MaterialTheme.typography.bodyMedium)
    }
}
