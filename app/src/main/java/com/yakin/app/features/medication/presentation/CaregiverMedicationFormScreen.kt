package com.yakin.app.features.medication.presentation

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.yakin.app.core.designsystem.YakinTheme
import com.yakin.app.core.designsystem.components.YakinLoadingOverlay
import com.yakin.app.core.designsystem.components.YakinPrimaryButton

@Composable
fun CaregiverMedicationFormScreen(
    existingMedicationId: String? = null,
    onBack: () -> Unit,
    onSaved: () -> Unit,
    viewModel: CaregiverMedicationViewModel = hiltViewModel(),
) {
    val formState by viewModel.formState.collectAsStateWithLifecycle()
    val spacing = YakinTheme.spacing
    var newTimeInput by remember { mutableStateOf("") }

    val photoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        viewModel.onPhotoUriChange(uri?.toString())
    }

    LaunchedEffect(existingMedicationId) {
        existingMedicationId?.let { viewModel.loadForEdit(it) }
    }

    LaunchedEffect(formState.isSaved) {
        if (formState.isSaved) {
            viewModel.resetForm()
            onSaved()
        }
    }

    val title = if (existingMedicationId == null) "İlaç Ekle" else "İlacı Düzenle"

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(title) },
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
                // Photo section
                Text("İlaç Fotoğrafı", style = MaterialTheme.typography.titleMedium)

                ElevatedCard(
                    onClick = {
                        photoPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp),
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (!formState.photoUri.isNullOrBlank()) {
                            AsyncImage(
                                model = formState.photoUri,
                                contentDescription = "İlaç fotoğrafı",
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(MaterialTheme.shapes.medium),
                                contentScale = ContentScale.Crop,
                            )
                            // Overlay edit button
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.BottomEnd,
                            ) {
                                FilledIconButton(
                                    onClick = {
                                        photoPicker.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    },
                                    modifier = Modifier.padding(spacing.sm),
                                ) {
                                    Icon(Icons.Default.Edit, contentDescription = "Fotoğrafı değiştir")
                                }
                            }
                        } else {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(spacing.sm),
                            ) {
                                Icon(
                                    Icons.Default.AddAPhoto,
                                    contentDescription = null,
                                    modifier = Modifier.size(40.dp),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    "Fotoğraf seç",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }

                if (!formState.photoUri.isNullOrBlank()) {
                    TextButton(
                        onClick = { viewModel.onPhotoUriChange(null) },
                        modifier = Modifier.align(Alignment.End),
                    ) {
                        Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(spacing.xs))
                        Text("Fotoğrafı kaldır")
                    }
                }

                HorizontalDivider()

                // Name field
                OutlinedTextField(
                    value = formState.name,
                    onValueChange = viewModel::onNameChange,
                    label = { Text("İlaç adı *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    isError = formState.error != null,
                    supportingText = formState.error?.let { { Text(it) } },
                )

                // Dosage field
                OutlinedTextField(
                    value = formState.dosageInstructions,
                    onValueChange = viewModel::onDosageChange,
                    label = { Text("Kullanım talimatları") },
                    placeholder = { Text("örn. 1 tablet suyla") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    maxLines = 4,
                )

                // Schedule times
                Text("Kullanım Saatleri", style = MaterialTheme.typography.titleMedium)

                formState.scheduleTimes.forEach { time ->
                    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = spacing.md, vertical = spacing.sm),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    Icons.Default.Schedule,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                                Text(time, style = MaterialTheme.typography.bodyLarge)
                            }
                            IconButton(onClick = { viewModel.removeScheduleTime(time) }) {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = "Kaldır",
                                    tint = MaterialTheme.colorScheme.error,
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedTextField(
                        value = newTimeInput,
                        onValueChange = { newTimeInput = it },
                        label = { Text("Saat ekle (SS:DD)") },
                        placeholder = { Text("08:00") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    FilledIconButton(
                        onClick = {
                            val trimmed = newTimeInput.trim()
                            if (trimmed.matches(Regex("^([01]\\d|2[0-3]):[0-5]\\d$"))) {
                                viewModel.addScheduleTime(trimmed)
                                newTimeInput = ""
                            }
                        },
                        modifier = Modifier.size(56.dp),
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Saat ekle")
                    }
                }

                Spacer(modifier = Modifier.height(spacing.md))

                YakinPrimaryButton(
                    text = if (existingMedicationId == null) "İlaç Ekle" else "Değişiklikleri Kaydet",
                    onClick = { viewModel.saveMedication(existingMedicationId) },
                    enabled = !formState.isLoading,
                )
            }
        }

        if (formState.isLoading) YakinLoadingOverlay()
    }
}
