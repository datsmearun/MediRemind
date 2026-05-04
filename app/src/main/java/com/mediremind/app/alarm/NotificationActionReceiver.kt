package com.mediremind.app.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.mediremind.app.domain.usecase.LogDoseUseCase
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class NotificationActionReceiver : BroadcastReceiver() {

    @Inject
    lateinit var logDoseUseCase: LogDoseUseCase

    @Inject
    lateinit var alarmScheduler: AlarmScheduler

    @Inject
    lateinit var notificationHelper: NotificationHelper

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    companion object {
        const val ACTION_TAKE = "com.mediremind.app.ACTION_TAKE"
        const val ACTION_SKIP = "com.mediremind.app.ACTION_SKIP"
        const val ACTION_SNOOZE = "com.mediremind.app.ACTION_SNOOZE"
        const val EXTRA_MEDICINE_ID = "medicine_id"
        const val EXTRA_MEDICINE_NAME = "medicine_name"
        const val EXTRA_DOSAGE = "dosage"
        const val EXTRA_SCHEDULED_TIME = "scheduled_time"
        const val EXTRA_NOTIF_ID = "notif_id"
        const val EXTRA_TIME_INDEX = "time_index"
    }

    override fun onReceive(context: Context, intent: Intent) {
        val medicineId = intent.getIntExtra(EXTRA_MEDICINE_ID, -1)
        val scheduledTime = intent.getLongExtra(EXTRA_SCHEDULED_TIME, 0L)
        val notifId = intent.getIntExtra(EXTRA_NOTIF_ID, -1)

        if (medicineId == -1) return

        notificationHelper.cancelNotification(notifId)

        when (intent.action) {
            ACTION_TAKE -> {
                scope.launch {
                    logDoseUseCase.takeDose(medicineId, scheduledTime)
                }
            }
            ACTION_SKIP -> {
                scope.launch {
                    logDoseUseCase.skipDose(medicineId, scheduledTime)
                }
            }
            ACTION_SNOOZE -> {
                val medicineName = intent.getStringExtra(EXTRA_MEDICINE_NAME) ?: ""
                val dosage = intent.getStringExtra(EXTRA_DOSAGE) ?: ""
                val timeIndex = intent.getIntExtra(EXTRA_TIME_INDEX, 0)
                alarmScheduler.scheduleSnooze(
                    medicineId = medicineId,
                    medicineName = medicineName,
                    dosage = dosage,
                    originalScheduledTime = scheduledTime,
                    timeIndex = timeIndex
                )
            }
        }
    }
}
