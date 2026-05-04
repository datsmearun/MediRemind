package com.mediremind.app.data.local.dao

import androidx.room.*
import com.mediremind.app.data.local.entity.Medicine
import kotlinx.coroutines.flow.Flow

@Dao
interface MedicineDao {

    @Query("SELECT * FROM medicines WHERE isActive = 1 ORDER BY name ASC")
    fun getAllActiveMedicines(): Flow<List<Medicine>>

    @Query("SELECT * FROM medicines ORDER BY name ASC")
    fun getAllMedicines(): Flow<List<Medicine>>

    @Query("SELECT * FROM medicines WHERE id = :id")
    suspend fun getMedicineById(id: Int): Medicine?

    @Query("SELECT * FROM medicines WHERE id = :id")
    fun getMedicineByIdFlow(id: Int): Flow<Medicine?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedicine(medicine: Medicine): Long

    @Update
    suspend fun updateMedicine(medicine: Medicine)

    @Delete
    suspend fun deleteMedicine(medicine: Medicine)

    @Query("UPDATE medicines SET stockCount = stockCount - 1 WHERE id = :id AND stockCount > 0")
    suspend fun decrementStock(id: Int)

    @Query("UPDATE medicines SET stockCount = :count WHERE id = :id")
    suspend fun updateStockCount(id: Int, count: Int)

    @Query("UPDATE medicines SET isActive = :isActive WHERE id = :id")
    suspend fun setMedicineActive(id: Int, isActive: Boolean)

    @Query("SELECT * FROM medicines WHERE isActive = 1")
    suspend fun getAllActiveMedicinesList(): List<Medicine>
}
