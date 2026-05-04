package com.mediremind.app.domain.usecase

import com.mediremind.app.data.local.entity.DoseLog
import com.mediremind.app.data.local.entity.DoseStatus
import com.mediremind.app.data.repository.MedicineRepository
import javax.inject.Inject

class LogDoseUseCase @Inject constructor(
    private val repository: MedicineRepository
) {
    suspend fun takeDose(medicineId: Int, scheduledTime: Long): Result<Unit> {
        return try {
            val existing = repository.getDoseLogByMedicineAndTime(medicineId, scheduledTime)
            val now = System.currentTimeMillis()
            if (existing != null) {
                repository.updateDoseLog(existing.copy(status = DoseStatus.TAKEN, takenTime = now))
            } else {
                repository.insertDoseLog(
                    DoseLog(
                        medicineId = medicineId,
                        scheduledTime = scheduledTime,
                        takenTime = now,
                        status = DoseStatus.TAKEN
                    )
                )
            }
            repository.decrementStock(medicineId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun skipDose(medicineId: Int, scheduledTime: Long): Result<Unit> {
        return try {
            val existing = repository.getDoseLogByMedicineAndTime(medicineId, scheduledTime)
            if (existing != null) {
                repository.updateDoseLog(existing.copy(status = DoseStatus.SKIPPED))
            } else {
                repository.insertDoseLog(
                    DoseLog(
                        medicineId = medicineId,
                        scheduledTime = scheduledTime,
                        status = DoseStatus.SKIPPED
                    )
                )
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun missDose(medicineId: Int, scheduledTime: Long): Result<Unit> {
        return try {
            val existing = repository.getDoseLogByMedicineAndTime(medicineId, scheduledTime)
            if (existing != null) {
                repository.updateDoseLog(existing.copy(status = DoseStatus.MISSED))
            } else {
                repository.insertDoseLog(
                    DoseLog(
                        medicineId = medicineId,
                        scheduledTime = scheduledTime,
                        status = DoseStatus.MISSED
                    )
                )
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
