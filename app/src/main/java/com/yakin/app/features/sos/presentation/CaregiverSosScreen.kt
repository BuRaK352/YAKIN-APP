package com.yakin.app.features.sos.presentation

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
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.yakin.app.core.designsystem.YakinTheme
import com.yakin.app.core.services.FirestoreSyncManager
import com.yakin.app.data.local.dao.SosEventDao
import com.yakin.app.data.local.entity.SosEventEntity
import com.yakin.app.data.local.entity.SosStatus
import com.yakin.app.features.auth.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class CaregiverSosViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val sosEventDao: SosEventDao,
    private val syncManager: FirestoreSyncManager,
) : ViewModel() {

    val sosEvents: StateFlow<List<SosEventEntity>> = authRepository.observeCurrentUser()
        .map { it?.pairedUserId }
        .flatMapLatest { recipientId ->
            if (recipientId == null) flowOf(emptyList())
            else sosEventDao.observeSosEvents(recipientId)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun resolveAlert(id: String) {
        viewModelScope.launch {
            sosEventDao.updateStatus(
                id = id,
                status = SosStatus.RESOLVED,
                resolvedAt = System.currentTimeMillis(),
            )
            sosEventDao.getSosEvent(id)?.let { syncManager.pushSosEvent(it) }
        }
    }
}

@Composable
fun CaregiverSosScreen(
    onBack: () -> Unit,
    viewModel: CaregiverSosViewModel = hiltViewModel(),
) {
    val events by viewModel.sosEvents.collectAsStateWithLifecycle()
    val spacing = YakinTheme.spacing
    val activeEvents = events.filter { it.status == SosStatus.ACTIVE }
    val pastEvents = events.filter { it.status != SosStatus.ACTIVE }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("SOS Uyarıları") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri")
                    }
                },
            )
        },
    ) { padding ->
        if (events.isEmpty()) {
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
                        Icons.Default.CheckCircle,
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = "Aktif SOS uyarısı yok",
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
                if (activeEvents.isNotEmpty()) {
                    item {
                        Text(
                            "Aktif Uyarılar",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(vertical = spacing.xs),
                        )
                    }
                    items(activeEvents, key = { it.id }) { event ->
                        SosEventCard(
                            event = event,
                            onResolve = { viewModel.resolveAlert(event.id) },
                        )
                    }
                }
                if (pastEvents.isNotEmpty()) {
                    item {
                        Text(
                            "Geçmiş Uyarılar",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = spacing.md, bottom = spacing.xs),
                        )
                    }
                    items(pastEvents, key = { it.id }) { event ->
                        SosEventCard(event = event, onResolve = null)
                    }
                }
            }
        }
    }
}

@Composable
private fun SosEventCard(
    event: SosEventEntity,
    onResolve: (() -> Unit)?,
) {
    val spacing = YakinTheme.spacing
    val isActive = event.status == SosStatus.ACTIVE
    val dateFormat = remember { SimpleDateFormat("dd MMM HH:mm", Locale.getDefault()) }

    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        colors = if (isActive) CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer,
        ) else CardDefaults.elevatedCardColors(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(spacing.md),
            verticalArrangement = Arrangement.spacedBy(spacing.sm),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        Icons.Default.Warning,
                        contentDescription = null,
                        tint = if (isActive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(24.dp),
                    )
                    Text(
                        text = if (isActive) "AKTİF SOS" else when (event.status) {
                            SosStatus.RESOLVED -> "Çözüldü"
                            SosStatus.CANCELLED -> "İptal Edildi"
                            else -> "Aktif"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = if (isActive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Text(
                    text = dateFormat.format(Date(event.timestamp)),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Text(
                text = "Konum: %.4f, %.4f".format(event.lat, event.lng),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            if (onResolve != null) {
                Button(
                    onClick = onResolve,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                    ),
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(spacing.sm))
                    Text("Çözüldü")
                }
            }
        }
    }
}
