package com.yakin.app.features.settings.presentation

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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yakin.app.core.designsystem.YakinRed40
import com.yakin.app.core.designsystem.YakinTheme
import com.yakin.app.core.designsystem.components.YakinLoadingOverlay

@Composable
fun DeleteAccountScreen(
    onBack: () -> Unit,
    onAccountDeleted: () -> Unit,
    viewModel: DeleteAccountViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val spacing = YakinTheme.spacing
    var showConfirmDialog by remember { mutableStateOf(false) }
    var confirmText by remember { mutableStateOf("") }

    LaunchedEffect(uiState.isDeleted) {
        if (uiState.isDeleted) onAccountDeleted()
    }

    if (showConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showConfirmDialog = false; confirmText = "" },
            title = { Text("Hesap Silinsin mi?") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.md)) {
                    Text(
                        "İlaçlar, kişiler, aktivite geçmişi ve SOS kayıtları dahil tüm verileriniz kalıcı olarak silinecek. Bu işlem geri alınamaz.",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Text(
                        "Onaylamak için SİL yazın:",
                        style = MaterialTheme.typography.labelMedium,
                    )
                    OutlinedTextField(
                        value = confirmText,
                        onValueChange = { confirmText = it },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("SİL") },
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showConfirmDialog = false
                        confirmText = ""
                        viewModel.deleteAccount()
                    },
                    enabled = confirmText.trim() == "SİL",
                    colors = ButtonDefaults.buttonColors(containerColor = YakinRed40),
                ) {
                    Text("Kalıcı olarak sil")
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmDialog = false; confirmText = "" }) {
                    Text("İptal")
                }
            },
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Hesabı Sil") },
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
                Card(
                    colors = CardDefaults.cardColors(containerColor = YakinRed40.copy(alpha = 0.1f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(spacing.md),
                        verticalArrangement = Arrangement.spacedBy(spacing.sm),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Icon(
                            Icons.Default.Warning,
                            contentDescription = null,
                            tint = YakinRed40,
                            modifier = Modifier.size(48.dp),
                        )
                        Text(
                            "Bu işlem geri alınamaz",
                            style = MaterialTheme.typography.titleLarge,
                            color = YakinRed40,
                            textAlign = TextAlign.Center,
                        )
                    }
                }

                Text(
                    "Hesabınızı silmek şunları kalıcı olarak kaldıracak:",
                    style = MaterialTheme.typography.bodyLarge,
                )

                DeletionItem("Profiliniz ve giriş bilgileriniz")
                DeletionItem("Tüm ilaç kayıtları ve alım geçmişi")
                DeletionItem("Tüm kişiler")
                DeletionItem("Tüm SOS olayları ve aktivite geçmişi")
                DeletionItem("Konum ve cihaz durum verileri")
                DeletionItem("Tüm eşleştirme bilgileri")

                uiState.error?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
                }

                Spacer(modifier = Modifier.height(spacing.lg))

                Button(
                    onClick = { showConfirmDialog = true },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = YakinRed40),
                    enabled = !uiState.isDeleting,
                ) {
                    Icon(Icons.Default.DeleteForever, contentDescription = null)
                    Spacer(modifier = Modifier.width(spacing.sm))
                    Text("Hesabımı Sil")
                }
            }
        }

        if (uiState.isDeleting) YakinLoadingOverlay()
    }
}

@Composable
private fun DeletionItem(text: String) {
    val spacing = YakinTheme.spacing
    Row(
        horizontalArrangement = Arrangement.spacedBy(spacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            Icons.Default.Remove,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.error,
            modifier = Modifier.size(16.dp),
        )
        Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
