package com.yakin.app.features.widget

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.LocalContext
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.actionSendBroadcast
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.wrapContentHeight
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.yakin.app.MainActivity
import com.yakin.app.data.local.dao.MedicationDao
import com.yakin.app.data.local.entity.MedicationEntity
import com.yakin.app.features.medication.MedicationActionReceiver
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@EntryPoint
@InstallIn(SingletonComponent::class)
interface MedicationWidgetEntryPoint {
    fun medicationDao(): MedicationDao
    fun sharedPreferences(): SharedPreferences
}

class MedicationWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val entryPoint = EntryPointAccessors.fromApplication(
            context.applicationContext,
            MedicationWidgetEntryPoint::class.java,
        )
        val prefs = entryPoint.sharedPreferences()
        val medicationDao = entryPoint.medicationDao()

        val userId = prefs.getString("current_user_id", null)
        val medications = if (userId != null) medicationDao.getActiveForUser(userId) else emptyList()
        val count = if (userId != null) medications.size else -1
        val next = if (userId != null) findNextDueMedication(medications) else null

        provideContent { Content(count, next) }
    }

    @Composable
    private fun Content(medicationCount: Int, nextDue: Pair<MedicationEntity, String>?) {
        val context = LocalContext.current
        val mainIntent = Intent(context, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        }
        Box(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(Color(0xFF1B5E20))
                .clickable(actionStartActivity(mainIntent))
                .padding(12.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = GlanceModifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = "İlaçlarım",
                    style = TextStyle(fontSize = 12.sp),
                )
                Spacer(modifier = GlanceModifier.height(4.dp))
                Text(
                    text = when (medicationCount) {
                        -1 -> "Giriş yapın"
                        0 -> "İlaç eklenmedi"
                        else -> "$medicationCount aktif ilaç"
                    },
                    style = TextStyle(
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                )
                if (nextDue != null) {
                    Spacer(modifier = GlanceModifier.height(4.dp))
                    Text(
                        text = "Sonraki: ${nextDue.second}",
                        style = TextStyle(fontSize = 11.sp),
                    )
                    Text(
                        text = nextDue.first.name,
                        style = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                    )
                    Spacer(modifier = GlanceModifier.height(6.dp))
                    val markTakenIntent = Intent(context, MedicationActionReceiver::class.java).apply {
                        action = MedicationActionReceiver.ACTION_MARK_TAKEN
                        putExtra(MedicationActionReceiver.EXTRA_MEDICATION_ID, nextDue.first.id)
                        putExtra(MedicationActionReceiver.EXTRA_MEDICATION_NAME, nextDue.first.name)
                        putExtra(MedicationActionReceiver.EXTRA_NOTIFICATION_ID, -1)
                    }
                    Box(
                        modifier = GlanceModifier
                            .fillMaxWidth()
                            .background(Color(0xFF4CAF50))
                            .clickable(actionSendBroadcast(markTakenIntent))
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "✓ Aldım",
                            style = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Bold),
                        )
                    }
                } else if (medicationCount > 0) {
                    Spacer(modifier = GlanceModifier.height(4.dp))
                    Text(
                        text = "Bugünlük tamam",
                        style = TextStyle(fontSize = 11.sp),
                    )
                } else {
                    Spacer(modifier = GlanceModifier.height(4.dp))
                    Text(
                        text = "Açmak için dokunun",
                        style = TextStyle(fontSize = 11.sp),
                    )
                }
            }
        }
    }

    private fun findNextDueMedication(medications: List<MedicationEntity>): Pair<MedicationEntity, String>? {
        val now = Calendar.getInstance()
        val currentHour = now.get(Calendar.HOUR_OF_DAY)
        val currentMinute = now.get(Calendar.MINUTE)
        val currentMinutes = currentHour * 60 + currentMinute

        var bestMinutes = Int.MAX_VALUE
        var bestMed: MedicationEntity? = null
        var bestTime: String? = null

        for (med in medications) {
            for (timeStr in med.scheduleTimes) {
                val parts = timeStr.split(":")
                if (parts.size != 2) continue
                val h = parts[0].toIntOrNull() ?: continue
                val m = parts[1].toIntOrNull() ?: continue
                val schedMinutes = h * 60 + m
                if (schedMinutes >= currentMinutes && schedMinutes < bestMinutes) {
                    bestMinutes = schedMinutes
                    bestMed = med
                    bestTime = timeStr
                }
            }
        }
        return if (bestMed != null && bestTime != null) Pair(bestMed, bestTime) else null
    }
}

class MedicationWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = MedicationWidget()
}
