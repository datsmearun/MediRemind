package com.mediremind.app.domain.usecase

import com.mediremind.app.alarm.AlarmScheduler
import com.mediremind.app.data.local.entity.DoseLog
import com.mediremind.app.data.local.entity.DoseStatus
import com.mediremind.app.data.local.entity.Medicine
import com.mediremind.app.data.repository.MedicineRepository
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject

class AddMedicineUseCase @Inject constructor(
    private val repository: MedicineRepository,
    private val alarmScheduler: AlarmScheduler
) {
    suspend operator fun invoke(medicine: Medicine): Result<Long> {
        return try {
            val id = repository.insertMedicine(medicine)
            val savedMedicine = medicine.copy(id = id.toInt())
            scheduleDoseLogs(savedMedicine)
            alarmScheduler.scheduleAlarmsForMedicine(savedMedicine)
            Result.success(id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun scheduleDoseLogs(medicine: Medicine) {
        val times = medicine.reminderTimes.split(",").map { it.trim() }
        val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
        val calendar = Calendar.getInstance()

        val startCal = Calendar.getInstance().apply { timeInMillis = medicine.startDate }
        val endCal = if (medicine.endDate != null) {
            Calendar.getInstance().apply { timeInMillis = medicine.endDate }
        } else {
            Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, 30) }
        }

        var current = startCal.clone() as Calendar
        while (!current.after(endCal)) {
            for (timeStr in times) {
                try {
                    val parsed = sdf.parse(timeStr) ?: continue
                    calendar.time = parsed
                    val doseTime = (current.clone() as Calendar).apply {
                        set(Calendar.HOUR_OF_DAY, calendar.get(Calendar.HOUR_OF_DAY))
                        set(Calendar.MINUTE, calendar.get(Calendar.MINUTE))
                        set(Calendar.SECOND, 0)
                        set(Calendar.MILLISECOND, 0)
                    }
                    repository.insertDoseLog(
                        DoseLog(
                            medicineId = medicine.id,
                            scheduledTime = doseTime.timeInMillis,
                            status = DoseStatus.PENDING
                        )
                    )
                } catch (e: Exception) {
                    // skip invalid time
                }
            }
            current.add(Calendar.DAY_OF_YEAR, 1)
        }
    }
}
