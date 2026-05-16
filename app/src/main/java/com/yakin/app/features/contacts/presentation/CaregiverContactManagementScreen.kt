package com.yakin.app.features.contacts.presentation

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.yakin.app.core.designsystem.YakinGreen40
import com.yakin.app.core.designsystem.YakinRed40
import com.yakin.app.core.designsystem.YakinTheme
import com.yakin.app.core.designsystem.components.YakinLoadingOverlay
import com.yakin.app.data.local.entity.ContactEntity

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CaregiverContactManagementScreen(
    onBack: () -> Unit,
    viewModel: CaregiverContactViewModel = hiltViewModel(),
) {
    val contacts by viewModel.contacts.collectAsStateWithLifecycle()
    val formState by viewModel.formState.collectAsStateWithLifecycle()
    val spacing = YakinTheme.spacing
    var showAddSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    LaunchedEffect(formState.isSaved) {
        if (formState.isSaved) {
            viewModel.resetForm()
            showAddSheet = false
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Kişileri Yönet") },
                    navigationIcon = {
                        IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri")
                        }
                    },
                )
            },
            floatingActionButton = {
                ExtendedFloatingActionButton(
                    onClick = { showAddSheet = true },
                    icon = { Icon(Icons.Default.PersonAdd, contentDescription = null) },
                    text = { Text("Kişi Ekle") },
                )
            },
        ) { padding ->
            if (contacts.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize().padding(padding),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(spacing.md),
                        modifier = Modifier.padding(horizontal = spacing.xl),
                    ) {
                        Icon(
                            Icons.Default.Contacts,
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            "Henüz kişi yok",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            "Bakım alanınız için kişi eklemek üzere '+' butonuna dokunun",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(padding),
                    contentPadding = PaddingValues(horizontal = spacing.md, vertical = spacing.sm),
                    verticalArrangement = Arrangement.spacedBy(spacing.sm),
                ) {
                    items(contacts, key = { it.id }) { contact ->
                        CaregiverContactCard(
                            contact = contact,
                            onToggleApproval = { viewModel.toggleApproval(contact) },
                        )
                    }
                    item { Spacer(modifier = Modifier.height(80.dp)) }
                }
            }
        }

        if (showAddSheet) {
            ModalBottomSheet(
                onDismissRequest = {
                    viewModel.resetForm()
                    showAddSheet = false
                },
                sheetState = sheetState,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = spacing.md)
                        .padding(bottom = spacing.xl),
                    verticalArrangement = Arrangement.spacedBy(spacing.md),
                ) {
                    Text("Kişi Ekle", style = MaterialTheme.typography.titleLarge)

                    OutlinedTextField(
                        value = formState.name,
                        onValueChange = viewModel::onNameChange,
                        label = { Text("Ad Soyad *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        isError = formState.error != null,
                        supportingText = formState.error?.let { { Text(it) } },
                    )

                    OutlinedTextField(
                        value = formState.phone,
                        onValueChange = viewModel::onPhoneChange,
                        label = { Text("Telefon Numarası *") },
                        placeholder = { Text("+90 555 000 00 00") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Acil Durum Bypass", style = MaterialTheme.typography.bodyMedium)
                            Text(
                                "Bu kişi her zaman arayabilir",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Switch(
                            checked = formState.isEmergencyBypass,
                            onCheckedChange = viewModel::onEmergencyBypassChange,
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(spacing.md),
                    ) {
                        OutlinedButton(
                            onClick = {
                                viewModel.resetForm()
                                showAddSheet = false
                            },
                            modifier = Modifier.weight(1f),
                        ) { Text("İptal") }

                        Button(
                            onClick = viewModel::saveContactForRecipient,
                            enabled = !formState.isLoading,
                            modifier = Modifier.weight(1f),
                        ) { Text("Kaydet") }
                    }
                }
            }
        }

        if (formState.isLoading) YakinLoadingOverlay()
    }
}

@Composable
private fun CaregiverContactCard(
    contact: ContactEntity,
    onToggleApproval: () -> Unit,
) {
    val spacing = YakinTheme.spacing
    val approvalColor = if (contact.isApproved) YakinGreen40 else YakinRed40
    val approvalLabel = if (contact.isApproved) "Onaylı" else "Engelli"

    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(spacing.md),
            verticalArrangement = Arrangement.spacedBy(spacing.sm),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(spacing.md),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    Icons.Default.Person,
                    contentDescription = null,
                    modifier = Modifier.size(40.dp),
                    tint = MaterialTheme.colorScheme.primary,
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(contact.name, style = MaterialTheme.typography.titleMedium)
                    Text(
                        contact.phoneNumber,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (contact.caregiverUserId != null) {
                        Text(
                            "Bakıcı tarafından eklendi",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.tertiary,
                        )
                    }
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = if (contact.isApproved) Icons.Default.CheckCircle else Icons.Default.Block,
                        contentDescription = approvalLabel,
                        modifier = Modifier.size(16.dp),
                        tint = approvalColor,
                    )
                    Text(
                        approvalLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = approvalColor,
                    )
                }
            }

            if (contact.isEmergencyBypass) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        Icons.Default.Star,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = YakinGreen40,
                    )
                    Text(
                        "Acil durum bypass — her zaman izinli",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    if (contact.isApproved) "Bu kişiyi engelle" else "Bu kişiyi onayla",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Switch(
                    checked = contact.isApproved,
                    onCheckedChange = { onToggleApproval() },
                )
            }
        }
    }
}
