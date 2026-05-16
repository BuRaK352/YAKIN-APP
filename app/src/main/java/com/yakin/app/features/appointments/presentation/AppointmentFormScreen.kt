package com.yakin.app.features.appointments.presentation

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
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yakin.app.core.designsystem.YakinTheme
import com.yakin.app.core.designsystem.components.YakinLoadingOverlay
import com.yakin.app.core.designsystem.components.YakinPrimaryButton
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppointmentFormScreen(
    existingAppointmentId: String? = null,
    onBack: () -> Unit,
    onSaved: () -> Unit,
    viewModel: AppointmentViewModel = hiltViewModel(),
) {
    val formState by viewModel.formState.collectAsStateWithLifecycle()
    val spacing = YakinTheme.spacing
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var selectedDateMillis by remember { mutableStateOf<Long?>(null) }
    var selectedHour by remember { mutableIntStateOf(9) }
    var selectedMinute by remember { mutableIntStateOf(0) }

    val dateFormat = remember { SimpleDateFormat("dd MMMM yyyy", Locale.getDefault()) }
    val timeFormat = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }

    LaunchedEffect(existingAppointmentId) {
        existingAppointmentId?.let { viewModel.loadForEdit(it) }
    }

    LaunchedEffect(formState.dateMillis) {
        formState.dateMillis?.let { millis ->
            if (selectedDateMillis == null) {
                selectedDateMillis = millis
                val date = Date(millis)
                val cal = java.util.Calendar.getInstance().apply { time = date }
                selectedHour = cal.get(java.util.Calendar.HOUR_OF_DAY)
                selectedMinute = cal.get(java.util.Calendar.MINUTE)
            }
        }
    }

    LaunchedEffect(formState.isSaved) {
        if (formState.isSaved) {
            viewModel.resetForm()
            onSaved()
        }
    }

    fun computeAndSetDateTime() {
        val date = selectedDateMillis ?: return
        val cal = java.util.Calendar.getInstance()
        cal.timeInMillis = date
        cal.set(java.util.Calendar.HOUR_OF_DAY, selectedHour)
        cal.set(java.util.Calendar.MINUTE, selectedMinute)
        cal.set(java.util.Calendar.SECOND, 0)
        viewModel.onDateChange(cal.timeInMillis)
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = formState.dateMillis ?: System.currentTimeMillis(),
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    selectedDateMillis = datePickerState.selectedDateMillis
                    showDatePicker = false
                    showTimePicker = true
                }) { Text("Tamam") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("İptal") }
            },
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showTimePicker) {
        val timePickerState = rememberTimePickerState(
            initialHour = selectedHour,
            initialMinute = selectedMinute,
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text("Saat Seç") },
            text = {
                TimePicker(state = timePickerState, modifier = Modifier.fillMaxWidth())
            },
            confirmButton = {
                TextButton(onClick = {
                    selectedHour = timePickerState.hour
                    selectedMinute = timePickerState.minute
                    showTimePicker = false
                    computeAndSetDateTime()
                }) { Text("Tamam") }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) { Text("İptal") }
            },
        )
    }

    val title = if (existingAppointmentId == null) "Randevu Ekle" else "Randevuyu Düzenle"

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
                OutlinedTextField(
                    value = formState.doctorName,
                    onValueChange = viewModel::onDoctorNameChange,
                    label = { Text("Doktor Adı *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = { Icon(Icons.Default.MedicalServices, contentDescription = null) },
                    isError = formState.error != null,
                    supportingText = formState.error?.let { { Text(it) } },
                )

                OutlinedTextField(
                    value = formState.clinicName,
                    onValueChange = viewModel::onClinicNameChange,
                    label = { Text("Klinik / Hastane") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = { Icon(Icons.Default.LocalHospital, contentDescription = null) },
                )

                // Date & time picker button
                OutlinedCard(
                    onClick = { showDatePicker = true },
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
                            Icons.Default.CalendarToday,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Tarih ve Saat *",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = formState.dateMillis?.let {
                                    "${dateFormat.format(Date(it))}, ${timeFormat.format(Date(it))}"
                                } ?: "Seçmek için dokunun",
                                style = MaterialTheme.typography.bodyLarge,
                                color = if (formState.dateMillis == null)
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                else
                                    MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        Icon(
                            Icons.Default.Edit,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                OutlinedTextField(
                    value = formState.notes,
                    onValueChange = viewModel::onNotesChange,
                    label = { Text("Notlar") },
                    placeholder = { Text("Randevuyla ilgili notlar...") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    maxLines = 4,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Hatırlatıcı", style = MaterialTheme.typography.bodyMedium)
                        Text(
                            "24 saat öncesinde bildirim gönder",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(
                        checked = formState.reminderEnabled,
                        onCheckedChange = viewModel::onReminderChange,
                    )
                }

                Spacer(modifier = Modifier.height(spacing.md))

                YakinPrimaryButton(
                    text = if (existingAppointmentId == null) "Randevu Ekle" else "Değişiklikleri Kaydet",
                    onClick = { viewModel.saveAppointment(existingAppointmentId) },
                    enabled = !formState.isLoading,
                )
            }
        }

        if (formState.isLoading) YakinLoadingOverlay()
    }
}
