package com.yakin.app.features.medication.presentation

import android.app.AlarmManager
import android.content.ActivityNotFoundException
import android.content.Intent
import android.provider.AlarmClock
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yakin.app.core.designsystem.YakinTheme
import com.yakin.app.core.designsystem.components.YakinLoadingOverlay
import com.yakin.app.core.designsystem.components.YakinPrimaryButton
import java.util.Locale

@Composable
fun MedicationFormScreen(
    existingMedicationId: String? = null,
    onBack: () -> Unit,
    onSaved: () -> Unit,
    viewModel: MedicationViewModel = hiltViewModel(),
) {
    val formState by viewModel.formState.collectAsStateWithLifecycle()
    val spacing = YakinTheme.spacing
    val context = LocalContext.current
    var hour by remember { mutableStateOf(8) }
    var minute by remember { mutableStateOf(0) }
    var voiceError by remember { mutableStateOf<String?>(null) }

    // Speech recognizer launcher
    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val matches = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
        if (!matches.isNullOrEmpty()) {
            val parsed = parseTurkishTime(matches[0])
            if (parsed != null) {
                val parts = parsed.split(":")
                hour = parts[0].toInt()
                minute = parts[1].toInt()
                voiceError = null
            } else {
                voiceError = "\"${matches[0]}\" anlaşılamadı. Örnek: sekiz otuz"
            }
        }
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

    val title = if (existingMedicationId == null) "İlaç Ekle" else "İlaç Düzenle"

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
                    value = formState.name,
                    onValueChange = viewModel::onNameChange,
                    label = { Text("İlaç adı *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    isError = formState.error != null,
                    supportingText = formState.error?.let { { Text(it) } },
                )

                OutlinedTextField(
                    value = formState.dosageInstructions,
                    onValueChange = viewModel::onDosageChange,
                    label = { Text("Kullanım talimatları") },
                    placeholder = { Text("Örn: 1 tablet su ile") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    maxLines = 4,
                )

                // Schedule times section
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

                // Senior-friendly time picker
                ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(spacing.md),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(spacing.sm),
                    ) {
                        Text("Saat Seç", style = MaterialTheme.typography.titleMedium)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Saat", style = MaterialTheme.typography.labelMedium)
                                FilledIconButton(
                                    onClick = { hour = (hour + 1) % 24 },
                                    modifier = Modifier.size(56.dp),
                                ) { Text("+", style = MaterialTheme.typography.headlineMedium) }
                                Text(
                                    text = "%02d".format(hour),
                                    style = MaterialTheme.typography.displayMedium,
                                    modifier = Modifier.padding(vertical = spacing.xs),
                                )
                                FilledIconButton(
                                    onClick = { hour = (hour - 1 + 24) % 24 },
                                    modifier = Modifier.size(56.dp),
                                ) { Text("-", style = MaterialTheme.typography.headlineMedium) }
                            }
                            Text(
                                ":",
                                style = MaterialTheme.typography.displayMedium,
                                modifier = Modifier.padding(horizontal = spacing.lg),
                            )
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Dakika", style = MaterialTheme.typography.labelMedium)
                                FilledIconButton(
                                    onClick = { minute = (minute + 5) % 60 },
                                    modifier = Modifier.size(56.dp),
                                ) { Text("+", style = MaterialTheme.typography.headlineMedium) }
                                Text(
                                    text = "%02d".format(minute),
                                    style = MaterialTheme.typography.displayMedium,
                                    modifier = Modifier.padding(vertical = spacing.xs),
                                )
                                FilledIconButton(
                                    onClick = { minute = (minute - 5 + 60) % 60 },
                                    modifier = Modifier.size(56.dp),
                                ) { Text("-", style = MaterialTheme.typography.headlineMedium) }
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            FilledIconButton(
                                onClick = {
                                    voiceError = null
                                    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                        putExtra(RecognizerIntent.EXTRA_LANGUAGE, "tr-TR")
                                        putExtra(RecognizerIntent.EXTRA_PROMPT, "Saati söyleyin (örn: sekiz otuz)")
                                        putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
                                    }
                                    try {
                                        speechLauncher.launch(intent)
                                    } catch (_: ActivityNotFoundException) {
                                        voiceError = "Sesli giriş bu cihazda desteklenmiyor"
                                    }
                                },
                                modifier = Modifier.size(56.dp),
                                colors = IconButtonDefaults.filledIconButtonColors(
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                ),
                            ) {
                                Icon(Icons.Default.Mic, contentDescription = "Sesli saat ekle")
                            }
                            Button(
                                onClick = {
                                    val timeStr = "%02d:%02d".format(hour, minute)
                                    viewModel.addScheduleTime(timeStr)
                                    scheduleAlarm(context, timeStr, formState.name)
                                    voiceError = null
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(56.dp),
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null)
                                Spacer(modifier = Modifier.width(spacing.sm))
                                Text("Ekle", style = MaterialTheme.typography.titleMedium)
                            }
                        }
                        voiceError?.let {
                            Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                        }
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

private fun scheduleAlarm(context: android.content.Context, timeStr: String, medicationName: String) {
    val parts = timeStr.split(":")
    if (parts.size != 2) return
    val hour = parts[0].toIntOrNull() ?: return
    val minute = parts[1].toIntOrNull() ?: return
    val intent = Intent(AlarmClock.ACTION_SET_ALARM).apply {
        putExtra(AlarmClock.EXTRA_HOUR, hour)
        putExtra(AlarmClock.EXTRA_MINUTES, minute)
        putExtra(AlarmClock.EXTRA_MESSAGE, "İlaç: $medicationName")
        putExtra(AlarmClock.EXTRA_SKIP_UI, false)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    try {
        context.startActivity(intent)
    } catch (_: ActivityNotFoundException) {
        // Alarm uygulaması bulunamadı — sessizce geç
    }
}

private fun parseTurkishTime(text: String): String? {
    val lower = text.lowercase(Locale("tr")).trim()

    val numberWords = mapOf(
        "sıfır" to 0, "bir" to 1, "iki" to 2, "üç" to 3, "dört" to 4,
        "beş" to 5, "altı" to 6, "yedi" to 7, "sekiz" to 8, "dokuz" to 9,
        "on" to 10, "onbir" to 11, "oniki" to 12, "onüç" to 13, "ondört" to 14,
        "onbeş" to 15, "onaltı" to 16, "onyedi" to 17, "onsekiz" to 18, "ondokuz" to 19,
        "yirmi" to 20, "otuz" to 30, "kırk" to 40, "elli" to 50,
        "on bir" to 11, "on iki" to 12, "on üç" to 13, "on dört" to 14,
        "on beş" to 15, "on altı" to 16, "on yedi" to 17, "on sekiz" to 18, "on dokuz" to 19,
        "yirmi bir" to 21, "yirmi iki" to 22, "yirmi üç" to 23, "yirmi dört" to 24,
        "yirmi beş" to 25, "yirmi altı" to 26, "yirmi yedi" to 27, "yirmi sekiz" to 28,
        "yirmi dokuz" to 29, "otuz bir" to 31, "otuz iki" to 32, "otuz üç" to 33,
        "otuz dört" to 34, "otuz beş" to 35, "otuz altı" to 36, "otuz yedi" to 37,
        "otuz sekiz" to 38, "otuz dokuz" to 39, "kırk beş" to 45, "elli beş" to 55,
    )

    // Try direct HH:mm or H:mm pattern first
    Regex("^(\\d{1,2}):(\\d{2})$").find(lower)?.let { m ->
        val h = m.groupValues[1].toInt()
        val min = m.groupValues[2].toInt()
        if (h in 0..23 && min in 0..59) return "%02d:%02d".format(h, min)
    }

    // Try "X saat Y dakika" or "X Y"
    val cleaned = lower
        .replace("saat", "").replace("dakika", "").replace("buçuk", "30")
        .replace("  ", " ").trim()

    val tokens = cleaned.split(" ").filter { it.isNotBlank() }
    if (tokens.size >= 2) {
        val hourStr = tokens.dropLast(1).joinToString(" ")
        val minuteStr = tokens.last()
        val hourVal = numberWords[hourStr] ?: tokens.dropLast(1).lastOrNull()?.toIntOrNull()
        val minVal = numberWords[minuteStr] ?: minuteStr.toIntOrNull()
        if (hourVal != null && minVal != null && hourVal in 0..23 && minVal in 0..59) {
            return "%02d:%02d".format(hourVal, minVal)
        }
    }
    if (tokens.size == 1) {
        val hourVal = numberWords[tokens[0]] ?: tokens[0].toIntOrNull()
        if (hourVal != null && hourVal in 0..23) return "%02d:00".format(hourVal)
    }
    return null
}
