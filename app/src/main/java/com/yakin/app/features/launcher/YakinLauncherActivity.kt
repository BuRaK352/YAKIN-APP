package com.yakin.app.features.launcher

import android.content.Intent
import android.content.SharedPreferences
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yakin.app.MainActivity
import com.yakin.app.core.designsystem.YakinTheme
import com.yakin.app.data.local.dao.UserDao
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.runBlocking
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

@AndroidEntryPoint
class YakinLauncherActivity : ComponentActivity() {

    @Inject lateinit var prefs: SharedPreferences
    @Inject lateinit var userDao: UserDao

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val uid = prefs.getString("current_user_id", null)
        if (uid == null || !prefs.getBoolean("launcher_enabled_$uid", false)) {
            finish()
            return
        }

        val caregiverPhone = runBlocking {
            val user = userDao.getUser(uid)
            val pairedId = user?.pairedUserId ?: return@runBlocking null
            userDao.getUser(pairedId)?.let { getCaregiverPhone(it.email) }
        }

        val iconSize = prefs.getString("launcher_icon_size", "medium") ?: "medium"
        val gridColumns = prefs.getInt("launcher_grid_columns", 2)

        enableEdgeToEdge()
        setContent {
            YakinTheme {
                LauncherScreen(
                    caregiverPhone = caregiverPhone,
                    iconSize = iconSize,
                    gridColumns = gridColumns,
                    onSosClick = { navigateTo("sos") },
                    onMedicationsClick = { navigateTo("medications") },
                    onCheckInClick = { navigateTo("check_in") },
                    onAppointmentsClick = { navigateTo("appointments") },
                    onCaregiverCallClick = {
                        caregiverPhone?.let { phone ->
                            startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone")))
                        }
                    },
                    onSettingsClick = { navigateTo("settings") },
                )
            }
        }
    }

    override fun onBackPressed() {
        // Intentionally do nothing — launcher should not be dismissed with back
    }

    private fun navigateTo(destination: String) {
        val intent = Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            putExtra("deep_link", destination)
        }
        startActivity(intent)
    }

    private fun getCaregiverPhone(email: String?): String? = null
}

private data class ActionItem(
    val emoji: String,
    val label: String,
    val onClick: () -> Unit,
    val enabled: Boolean = true,
)

@Composable
private fun LauncherScreen(
    caregiverPhone: String?,
    iconSize: String,
    gridColumns: Int,
    onSosClick: () -> Unit,
    onMedicationsClick: () -> Unit,
    onCheckInClick: () -> Unit,
    onAppointmentsClick: () -> Unit,
    onCaregiverCallClick: () -> Unit,
    onSettingsClick: () -> Unit,
) {
    val spacing = YakinTheme.spacing
    val dateFormat = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }
    val dayFormat = remember { SimpleDateFormat("EEEE, dd MMMM", Locale("tr")) }
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(Unit) {
        while (true) {
            kotlinx.coroutines.delay(30_000)
            now = System.currentTimeMillis()
        }
    }

    val actions = listOf(
        ActionItem("💊", "İlaçlarım", onMedicationsClick),
        ActionItem("✅", "İyiyim", onCheckInClick),
        ActionItem("📅", "Randevular", onAppointmentsClick),
        ActionItem("📞", "Bakıcı Ara", onCaregiverCallClick, caregiverPhone != null),
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .padding(spacing.md),
        verticalArrangement = Arrangement.spacedBy(spacing.md),
    ) {
        // Clock
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = dateFormat.format(Date(now)),
                fontSize = 56.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = dayFormat.format(Date(now)),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }

        // SOS — prominent
        Button(
            onClick = onSosClick,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
            shape = MaterialTheme.shapes.large,
        ) {
            Text(
                "🆘  YARDIM ÇAĞIR",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
            )
        }

        // Dynamic action grid
        actions.chunked(gridColumns).forEach { rowActions ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.md),
            ) {
                rowActions.forEach { item ->
                    LauncherActionButton(
                        emoji = item.emoji,
                        label = item.label,
                        onClick = item.onClick,
                        enabled = item.enabled,
                        iconSize = iconSize,
                        modifier = Modifier.weight(1f),
                    )
                }
                repeat(gridColumns - rowActions.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }

        // Utility row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
        ) {
            TextButton(onClick = onSettingsClick) {
                Text("⚙ Ayarlar", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun LauncherActionButton(
    emoji: String,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    iconSize: String = "medium",
) {
    val emojiFontSize = when (iconSize) {
        "small" -> 24.sp
        "large" -> 40.sp
        else -> 32.sp
    }
    val minHeight = when (iconSize) {
        "small" -> 80.dp
        "large" -> 120.dp
        else -> 100.dp
    }
    val labelStyle = when (iconSize) {
        "small" -> MaterialTheme.typography.bodyMedium
        "large" -> MaterialTheme.typography.titleLarge
        else -> MaterialTheme.typography.titleMedium
    }
    ElevatedCard(
        onClick = onClick,
        modifier = modifier.defaultMinSize(minHeight = minHeight),
        enabled = enabled,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(text = emoji, fontSize = emojiFontSize)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = label,
                style = labelStyle,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}
