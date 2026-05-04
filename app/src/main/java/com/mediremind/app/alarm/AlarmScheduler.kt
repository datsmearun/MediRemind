package com.mediremind.app.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.mediremind.app.data.local.entity.Medicine
import dagger.hilt.android.qualifiers.ApplicationContext
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AlarmScheduler @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    fun scheduleAlarmsForMedicine(medicine: Medicine) {
        if (!medicine.isActive) return

        val times = medicine.reminderTimes.split(",").map { it.trim() }
        val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())

        times.forEachIndexed { index, timeStr ->
            try {
                val parsed = sdf.parse(timeStr) ?: return@forEachIndexed
                val timeCal = Calendar.getInstance().apply { time = parsed }

                val triggerCal = Calendar.getInstance().apply {
                    set(Calendar.HOUR_OF_DAY, timeCal.get(Calendar.HOUR_OF_DAY))
                    set(Calendar.MINUTE, timeCal.get(Calendar.MINUTE))
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                    if (before(Calendar.getInstance())) {
                        add(Calendar.DAY_OF_YEAR, 1)
                    }
                }

                val endDate = medicine.endDate
                if (endDate != null && triggerCal.timeInMillis > endDate) return@forEachIndexed

                scheduleExactAlarm(
                    medicineId = medicine.id,
                    medicineName = medicine.name,
                    dosage = medicine.dosage,
                    scheduledTime = triggerCal.timeInMillis,
                    timeIndex = index
                )
            } catch (e: Exception) {
                // skip invalid
            }
        }
    }

    fun scheduleExactAlarm(
        medicineId: Int,
        medicineName: String,
        dosage: String,
        scheduledTime: Long,
        timeIndex: Int = 0
    ) {
        val requestCode = buildRequestCode(medicineId, timeIndex)
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            action = AlarmReceiver.ACTION_ALARM
            putExtra(AlarmReceiver.EXTRA_MEDICINE_ID, medicineId)
            putExtra(AlarmReceiver.EXTRA_MEDICINE_NAME, medicineName)
            putExtra(AlarmReceiver.EXTRA_DOSAGE, dosage)
            putExtra(AlarmReceiver.EXTRA_SCHEDULED_TIME, scheduledTime)
            putExtra(AlarmReceiver.EXTRA_TIME_INDEX, timeIndex)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (alarmManager.canScheduleExactAlarms()) {
                alarmManager.setAlarmClock(
                    AlarmManager.AlarmClockInfo(scheduledTime, pendingIntent),
                    pendingIntent
                )
            }
        } else {
            alarmManager.setAlarmClock(
                AlarmManager.AlarmClockInfo(scheduledTime, pendingIntent),
                pendingIntent
            )
        }
    }

    fun cancelAlarmsForMedicine(medicineId: Int) {
        for (index in 0..9) {
            val requestCode = buildRequestCode(medicineId, index)
            val intent = Intent(context, AlarmReceiver::class.java).apply {
                action = AlarmReceiver.ACTION_ALARM
            }
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            pendingIntent?.let { alarmManager.cancel(it) }
        }
    }

    fun scheduleSnooze(
        medicineId: Int,
        medicineName: String,
        dosage: String,
        originalScheduledTime: Long,
        timeIndex: Int
    ) {
        val snoozeTime = System.currentTimeMillis() + (10 * 60 * 1000L)
        scheduleExactAlarm(
            medicineId = medicineId,
            medicineName = medicineName,
            dosage = dosage,
            scheduledTime = snoozeTime,
            timeIndex = timeIndex + 100 // offset to not conflict
        )
    }

    private fun buildRequestCode(medicineId: Int, timeIndex: Int): Int =
        medicineId * 1000 + timeIndex
}
