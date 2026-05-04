package com.mediremind.app.data.repository

import com.mediremind.app.data.local.dao.DoseLogDao
import com.mediremind.app.data.local.dao.MedicineDao
import com.mediremind.app.data.local.entity.DoseLog
import com.mediremind.app.data.local.entity.Medicine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MedicineRepository @Inject constructor(
    private val medicineDao: MedicineDao,
    private val doseLogDao: DoseLogDao
) {

    // ─── Medicine ───────────────────────────────────────────────────────────────

    fun getAllActiveMedicines(): Flow<List<Medicine>> =
        medicineDao.getAllActiveMedicines()

    fun getAllMedicines(): Flow<List<Medicine>> =
        medicineDao.getAllMedicines()

    suspend fun getMedicineById(id: Int): Medicine? =
        withContext(Dispatchers.IO) { medicineDao.getMedicineById(id) }

    fun getMedicineByIdFlow(id: Int): Flow<Medicine?> =
        medicineDao.getMedicineByIdFlow(id)

    suspend fun insertMedicine(medicine: Medicine): Long =
        withContext(Dispatchers.IO) { medicineDao.insertMedicine(medicine) }

    suspend fun updateMedicine(medicine: Medicine) =
        withContext(Dispatchers.IO) { medicineDao.updateMedicine(medicine) }

    suspend fun deleteMedicine(medicine: Medicine) =
        withContext(Dispatchers.IO) { medicineDao.deleteMedicine(medicine) }

    suspend fun decrementStock(id: Int) =
        withContext(Dispatchers.IO) { medicineDao.decrementStock(id) }

    suspend fun updateStockCount(id: Int, count: Int) =
        withContext(Dispatchers.IO) { medicineDao.updateStockCount(id, count) }

    suspend fun setMedicineActive(id: Int, isActive: Boolean) =
        withContext(Dispatchers.IO) { medicineDao.setMedicineActive(id, isActive) }

    suspend fun getAllActiveMedicinesList(): List<Medicine> =
        withContext(Dispatchers.IO) { medicineDao.getAllActiveMedicinesList() }

    // ─── DoseLog ─────────────────────────────────────────────────────────────────

    fun getDoseLogsForMedicine(medicineId: Int): Flow<List<DoseLog>> =
        doseLogDao.getDoseLogsForMedicine(medicineId)

    fun getDoseLogsForDay(startOfDay: Long, endOfDay: Long): Flow<List<DoseLog>> =
        doseLogDao.getDoseLogsForDay(startOfDay, endOfDay)

    fun getDoseLogsBetween(from: Long, to: Long): Flow<List<DoseLog>> =
        doseLogDao.getDoseLogsBetween(from, to)

    fun getDoseLogsForMedicineBetween(medicineId: Int, from: Long, to: Long): Flow<List<DoseLog>> =
        doseLogDao.getDoseLogsForMedicineBetween(medicineId, from, to)

    suspend fun getDoseLogById(id: Int): DoseLog? =
        withContext(Dispatchers.IO) { doseLogDao.getDoseLogById(id) }

    suspend fun getDoseLogByMedicineAndTime(medicineId: Int, scheduledTime: Long): DoseLog? =
        withContext(Dispatchers.IO) {
            doseLogDao.getDoseLogByMedicineAndTime(medicineId, scheduledTime)
        }

    suspend fun insertDoseLog(doseLog: DoseLog): Long =
        withContext(Dispatchers.IO) { doseLogDao.insertDoseLog(doseLog) }

    suspend fun updateDoseLog(doseLog: DoseLog) =
        withContext(Dispatchers.IO) { doseLogDao.updateDoseLog(doseLog) }

    suspend fun deleteDoseLog(doseLog: DoseLog) =
        withContext(Dispatchers.IO) { doseLogDao.deleteDoseLog(doseLog) }

    suspend fun deleteAllLogsForMedicine(medicineId: Int) =
        withContext(Dispatchers.IO) { doseLogDao.deleteAllLogsForMedicine(medicineId) }

    suspend fun getMissedDoses(now: Long): List<DoseLog> =
        withContext(Dispatchers.IO) { doseLogDao.getMissedDoses(now) }

    suspend fun getNextPendingDose(): DoseLog? =
        withContext(Dispatchers.IO) { doseLogDao.getNextPendingDose() }
}
