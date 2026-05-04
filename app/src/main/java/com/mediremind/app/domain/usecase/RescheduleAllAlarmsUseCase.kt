package com.mediremind.app.domain.usecase

import com.mediremind.app.alarm.AlarmScheduler
import com.mediremind.app.data.repository.MedicineRepository
import javax.inject.Inject

class RescheduleAllAlarmsUseCase @Inject constructor(
    private val repository: MedicineRepository,
    private val alarmScheduler: AlarmScheduler
) {
    suspend operator fun invoke() {
        val medicines = repository.getAllActiveMedicinesList()
        medicines.forEach { medicine ->
            alarmScheduler.cancelAlarmsForMedicine(medicine.id)
            alarmScheduler.scheduleAlarmsForMedicine(medicine)
        }
    }
}
