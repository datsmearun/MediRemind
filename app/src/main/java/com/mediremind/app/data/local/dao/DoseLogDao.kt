package com.mediremind.app.data.local.dao

import androidx.room.*
import com.mediremind.app.data.local.entity.DoseLog
import kotlinx.coroutines.flow.Flow

@Dao
interface DoseLogDao {

    @Query("SELECT * FROM dose_logs WHERE medicineId = :medicineId ORDER BY scheduledTime DESC")
    fun getDoseLogsForMedicine(medicineId: Int): Flow<List<DoseLog>>

    @Query("""
        SELECT * FROM dose_logs
        WHERE scheduledTime >= :startOfDay AND scheduledTime < :endOfDay
        ORDER BY scheduledTime ASC
    """)
    fun getDoseLogsForDay(startOfDay: Long, endOfDay: Long): Flow<List<DoseLog>>

    @Query("""
        SELECT * FROM dose_logs
        WHERE scheduledTime >= :from AND scheduledTime <= :to
        ORDER BY scheduledTime DESC
    """)
    fun getDoseLogsBetween(from: Long, to: Long): Flow<List<DoseLog>>

    @Query("""
        SELECT * FROM dose_logs
        WHERE medicineId = :medicineId
          AND scheduledTime >= :from
          AND scheduledTime <= :to
        ORDER BY scheduledTime DESC
    """)
    fun getDoseLogsForMedicineBetween(medicineId: Int, from: Long, to: Long): Flow<List<DoseLog>>

    @Query("SELECT * FROM dose_logs WHERE id = :id")
    suspend fun getDoseLogById(id: Int): DoseLog?

    @Query("""
        SELECT * FROM dose_logs
        WHERE medicineId = :medicineId AND scheduledTime = :scheduledTime
        LIMIT 1
    """)
    suspend fun getDoseLogByMedicineAndTime(medicineId: Int, scheduledTime: Long): DoseLog?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDoseLog(doseLog: DoseLog): Long

    @Update
    suspend fun updateDoseLog(doseLog: DoseLog)

    @Delete
    suspend fun deleteDoseLog(doseLog: DoseLog)

    @Query("DELETE FROM dose_logs WHERE medicineId = :medicineId")
    suspend fun deleteAllLogsForMedicine(medicineId: Int)

    @Query("""
        SELECT * FROM dose_logs
        WHERE status = 'PENDING' AND scheduledTime < :now
        ORDER BY scheduledTime ASC
    """)
    suspend fun getMissedDoses(now: Long): List<DoseLog>

    @Query("""
        SELECT * FROM dose_logs
        WHERE status = 'PENDING'
        ORDER BY scheduledTime ASC
        LIMIT 1
    """)
    suspend fun getNextPendingDose(): DoseLog?
}
