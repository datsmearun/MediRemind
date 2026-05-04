package com.mediremind.app.domain.usecase

import com.mediremind.app.alarm.AlarmScheduler
import com.mediremind.app.data.local.entity.Medicine
import com.mediremind.app.data.repository.MedicineRepository
import javax.inject.Inject

class UpdateMedicineUseCase @Inject constructor(
    private val repository: MedicineRepository,
    private val alarmScheduler: AlarmScheduler
) {
    suspend operator fun invoke(medicine: Medicine): Result<Unit> {
        return try {
            repository.updateMedicine(medicine)
            alarmScheduler.cancelAlarmsForMedicine(medicine.id)
            repository.deleteAllLogsForMedicine(medicine.id)
            if (medicine.isActive) {
                alarmScheduler.scheduleAlarmsForMedicine(medicine)
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
