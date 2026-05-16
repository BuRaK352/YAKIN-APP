package com.yakin.app.features.voicemessage.presentation

import android.Manifest
import android.content.pm.PackageManager
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.yakin.app.core.designsystem.YakinRed40
import com.yakin.app.core.designsystem.YakinTheme
import java.io.File

private enum class VoiceState { IDLE, RECORDING, RECORDED, PLAYING }

@Composable
fun VoiceMessageScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val spacing = YakinTheme.spacing

    var voiceState by remember { mutableStateOf(VoiceState.IDLE) }
    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                    PackageManager.PERMISSION_GRANTED
        )
    }

    val recorder = remember<MediaRecorder?> { null }.let { _ ->
        remember { mutableStateOf<MediaRecorder?>(null) }
    }
    val player = remember { mutableStateOf<MediaPlayer?>(null) }
    val outputFile = remember {
        File(context.cacheDir, "voice_message.m4a")
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> hasPermission = granted }

    DisposableEffect(Unit) {
        onDispose {
            recorder.value?.apply { stop(); release() }
            player.value?.apply { stop(); release() }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Sesli Mesaj") },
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
            if (!hasPermission) {
                PermissionPrompt(
                    spacing = spacing,
                    onRequest = { permissionLauncher.launch(Manifest.permission.RECORD_AUDIO) },
                )
                return@Column
            }

            // Status indicator
            val (statusLabel, statusColor) = when (voiceState) {
                VoiceState.IDLE -> "Ready to record" to MaterialTheme.colorScheme.onSurfaceVariant
                VoiceState.RECORDING -> "Recording…" to YakinRed40
                VoiceState.RECORDED -> "Recording saved" to MaterialTheme.colorScheme.primary
                VoiceState.PLAYING -> "Playing back…" to MaterialTheme.colorScheme.primary
            }

            Text(
                text = statusLabel,
                style = MaterialTheme.typography.titleMedium,
                color = statusColor,
                textAlign = TextAlign.Center,
            )

            // Record / Stop button
            FilledIconButton(
                onClick = {
                    when (voiceState) {
                        VoiceState.IDLE, VoiceState.RECORDED -> {
                            @Suppress("DEPRECATION")
                            val mr = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                MediaRecorder(context)
                            } else {
                                MediaRecorder()
                            }
                            mr.apply {
                                setAudioSource(MediaRecorder.AudioSource.MIC)
                                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                                setOutputFile(outputFile.absolutePath)
                                prepare()
                                start()
                            }
                            recorder.value = mr
                            voiceState = VoiceState.RECORDING
                        }
                        VoiceState.RECORDING -> {
                            recorder.value?.apply { stop(); release() }
                            recorder.value = null
                            voiceState = VoiceState.RECORDED
                        }
                        VoiceState.PLAYING -> { /* no-op while playing */ }
                    }
                },
                modifier = Modifier.size(96.dp),
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = if (voiceState == VoiceState.RECORDING) YakinRed40
                    else MaterialTheme.colorScheme.primary,
                ),
            ) {
                Icon(
                    imageVector = if (voiceState == VoiceState.RECORDING) Icons.Default.Stop else Icons.Default.Mic,
                    contentDescription = if (voiceState == VoiceState.RECORDING) "Stop recording" else "Start recording",
                    modifier = Modifier.size(48.dp),
                )
            }

            // Playback button (only when recorded)
            if (voiceState == VoiceState.RECORDED || voiceState == VoiceState.PLAYING) {
                OutlinedButton(
                    onClick = {
                        if (voiceState == VoiceState.PLAYING) {
                            player.value?.apply { stop(); release() }
                            player.value = null
                            voiceState = VoiceState.RECORDED
                        } else {
                            val mp = MediaPlayer().apply {
                                setDataSource(outputFile.absolutePath)
                                prepare()
                                setOnCompletionListener {
                                    voiceState = VoiceState.RECORDED
                                    it.release()
                                    player.value = null
                                }
                                start()
                            }
                            player.value = mp
                            voiceState = VoiceState.PLAYING
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                ) {
                    Icon(
                        imageVector = if (voiceState == VoiceState.PLAYING) Icons.Default.Stop else Icons.Default.PlayArrow,
                        contentDescription = null,
                    )
                    Spacer(modifier = Modifier.width(spacing.sm))
                    Text(if (voiceState == VoiceState.PLAYING) "Stop Playback" else "Play Recording")
                }

                // Firebase note
                ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(spacing.md),
                        horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            Icons.Default.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            "Sending voice messages to your caregiver requires an active connection. This feature will be fully enabled in a future update.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PermissionPrompt(
    spacing: com.yakin.app.core.designsystem.YakinSpacing,
    onRequest: () -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(spacing.md),
    ) {
        Icon(
            Icons.Default.MicOff,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            "Microphone permission required",
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
        )
        Text(
            "Allow access to your microphone to record and send voice messages to your caregiver.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Button(onClick = onRequest, modifier = Modifier.fillMaxWidth().height(56.dp)) {
            Text("Grant Permission")
        }
    }
}
