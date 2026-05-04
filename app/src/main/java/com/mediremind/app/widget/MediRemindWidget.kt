package com.mediremind.app.widget

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.glance.*
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.action.clickable
import androidx.glance.appwidget.*
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.layout.*
import androidx.glance.text.*

class MediRemindWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent {
            WidgetContent()
        }
    }
}

private val medicineIdKey = ActionParameters.Key<Int>("medicine_id")
private val scheduledTimeKey = ActionParameters.Key<Long>("scheduled_time")

@Composable
fun WidgetContent() {
    val prefs = currentState<androidx.datastore.preferences.core.Preferences>()

    val medicineName = prefs[stringPreferencesKey("widget_medicine_name")] ?: "No upcoming doses"
    val dosage = prefs[stringPreferencesKey("widget_dosage")] ?: ""
    val timeStr = prefs[stringPreferencesKey("widget_time")] ?: ""
    val medicineId = prefs[intPreferencesKey("widget_medicine_id")] ?: -1
    val scheduledTime = prefs[longPreferencesKey("widget_scheduled_time")] ?: 0L

    Box(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(day = Color.White, night = Color(0xFF1C1B1F))
            .cornerRadius(16.dp)
            .padding(12.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = GlanceModifier.defaultWeight()) {
                Text(
                    text = "💊 Next Dose",
                    style = TextStyle(
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
                Spacer(GlanceModifier.height(2.dp))
                Text(
                    text = medicineName,
                    style = TextStyle(
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    maxLines = 1
                )
                if (dosage.isNotEmpty()) {
                    Text(
                        text = dosage,
                        style = TextStyle(fontSize = 12.sp)
                    )
                }
                if (timeStr.isNotEmpty()) {
                    Spacer(GlanceModifier.height(4.dp))
                    Text(
                        text = "⏰ $timeStr",
                        style = TextStyle(
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    )
                }
            }

            if (medicineId != -1 && scheduledTime != 0L) {
                Box(
                    modifier = GlanceModifier
                        .cornerRadius(8.dp)
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .clickable(
                            actionRunCallback<TakeDoseWidgetAction>(
                                actionParametersOf(
                                    medicineIdKey to medicineId,
                                    scheduledTimeKey to scheduledTime
                                )
                            )
                        )
                ) {
                    Text(
                        "✅ Take",
                        style = TextStyle(
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
        }
    }
}

class TakeDoseWidgetAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val medicineId = parameters[medicineIdKey] ?: return
        val scheduledTime = parameters[scheduledTimeKey] ?: return

        val intent = Intent(context, com.mediremind.app.alarm.NotificationActionReceiver::class.java).apply {
            action = com.mediremind.app.alarm.NotificationActionReceiver.ACTION_TAKE
            putExtra(com.mediremind.app.alarm.NotificationActionReceiver.EXTRA_MEDICINE_ID, medicineId)
            putExtra(com.mediremind.app.alarm.NotificationActionReceiver.EXTRA_SCHEDULED_TIME, scheduledTime)
            putExtra(com.mediremind.app.alarm.NotificationActionReceiver.EXTRA_NOTIF_ID, -1)
        }
        context.sendBroadcast(intent)

        MediRemindWidget().update(context, glanceId)
    }
}
