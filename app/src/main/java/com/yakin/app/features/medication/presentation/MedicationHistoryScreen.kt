package com.yakin.app.features.medication.presentation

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
import com.yakin.app.core.designsystem.YakinTheme
import com.yakin.app.core.designsystem.YakinRed40

@Composable
fun MedicationHistoryScreen(
    onBack: () -> Unit,
    viewModel: MedicationHistoryViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val spacing = YakinTheme.spacing

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("İlaç Geçmişi") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri")
                    }
                },
            )
        },
    ) { padding ->
        if (!uiState.isPaired) {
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
                        Icons.Default.LinkOff,
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        "No care recipient paired",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            }
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(horizontal = spacing.md, vertical = spacing.sm),
            verticalArrangement = Arrangement.spacedBy(spacing.sm),
        ) {
            // Today's summary card
            item {
                ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(spacing.md),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text("Today's Adherence", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "${uiState.todayTaken} of ${uiState.todayTotal} taken",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Text(
                            text = if (uiState.todayTotal == 0) "—"
                            else "${uiState.todayTaken}/${uiState.todayTotal}",
                            style = MaterialTheme.typography.headlineMedium,
                            color = when {
                                uiState.todayTotal == 0 -> MaterialTheme.colorScheme.onSurfaceVariant
                                uiState.todayTaken == uiState.todayTotal -> YakinGreen40
                                uiState.todayTaken == 0 -> YakinRed40
                                else -> MaterialTheme.colorScheme.primary
                            },
                        )
                    }
                }
            }

            if (uiState.items.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(vertical = spacing.xl),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            "No medications scheduled",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            } else {
                item {
                    Text(
                        "Medications",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = spacing.xs, vertical = spacing.xs),
                    )
                }
                items(uiState.items, key = { it.medication.id }) { item ->
                    MedicationAdherenceCard(item = item, spacing = spacing)
                }
            }
        }
    }
}

@Composable
private fun MedicationAdherenceCard(
    item: MedicationAdherenceItem,
    spacing: com.yakin.app.core.designsystem.YakinSpacing,
) {
    val statusColor = when {
        item.takenToday -> YakinGreen40
        item.pendingToday -> MaterialTheme.colorScheme.onSurfaceVariant
        else -> YakinRed40
    }
    val statusLabel = when {
        item.takenToday -> "Taken"
        item.pendingToday -> "Pending"
        else -> "Missed"
    }
    val statusIcon = when {
        item.takenToday -> Icons.Default.CheckCircle
        item.pendingToday -> Icons.Default.Schedule
        else -> Icons.Default.Cancel
    }

    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(spacing.md),
            horizontalArrangement = Arrangement.spacedBy(spacing.md),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                Icons.Default.Medication,
                contentDescription = null,
                modifier = Modifier.size(40.dp),
                tint = MaterialTheme.colorScheme.primary,
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
                Text(item.medication.name, style = MaterialTheme.typography.titleMedium)
                if (!item.medication.dosageInstructions.isNullOrBlank()) {
                    Text(
                        item.medication.dosageInstructions,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (item.medication.scheduleTimes.isNotEmpty()) {
                    Text(
                        item.medication.scheduleTimes.joinToString(" · "),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(spacing.xs),
            ) {
                Icon(
                    statusIcon,
                    contentDescription = statusLabel,
                    modifier = Modifier.size(24.dp),
                    tint = statusColor,
                )
                Text(statusLabel, style = MaterialTheme.typography.labelSmall, color = statusColor)
            }
        }
    }
}
