package com.mediremind.app.widget

import android.appwidget.AppWidgetManager
import android.content.Context
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.state.updateAppWidgetState
import com.mediremind.app.data.local.entity.DoseStatus
import com.mediremind.app.data.repository.MedicineRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject

@AndroidEntryPoint
class MediRemindWidgetReceiver : GlanceAppWidgetReceiver() {

    override val glanceAppWidget = MediRemindWidget()

    @Inject
    lateinit var repository: MedicineRepository

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        super.onUpdate(context, appWidgetManager, appWidgetIds)
        updateWidgetData(context)
    }

    private fun updateWidgetData(context: Context) {
        scope.launch {
            val nextDose = repository.getNextPendingDose()
            val medicine = nextDose?.let { repository.getMedicineById(it.medicineId) }

            val glanceIds = GlanceAppWidgetManager(context).getGlanceIds(MediRemindWidget::class.java)
            glanceIds.forEach { glanceId ->
                updateAppWidgetState(context, glanceId) { prefs ->
                    if (medicine != null && nextDose != null) {
                        val timeStr = SimpleDateFormat("hh:mm a", Locale.getDefault())
                            .format(Date(nextDose.scheduledTime))
                        prefs[stringPreferencesKey("widget_medicine_name")] = medicine.name
                        prefs[stringPreferencesKey("widget_dosage")] = medicine.dosage
                        prefs[stringPreferencesKey("widget_time")] = timeStr
                        prefs[intPreferencesKey("widget_medicine_id")] = medicine.id
                        prefs[longPreferencesKey("widget_scheduled_time")] = nextDose.scheduledTime
                    } else {
                        prefs[stringPreferencesKey("widget_medicine_name")] = "No upcoming doses 🎉"
                        prefs[stringPreferencesKey("widget_dosage")] = ""
                        prefs[stringPreferencesKey("widget_time")] = ""
                        prefs[intPreferencesKey("widget_medicine_id")] = -1
                        prefs[longPreferencesKey("widget_scheduled_time")] = 0L
                    }
                }
                glanceAppWidget.update(context, glanceId)
            }
        }
    }
}
