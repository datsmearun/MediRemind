package com.mediremind.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.mediremind.app.data.local.dao.DoseLogDao
import com.mediremind.app.data.local.dao.MedicineDao
import com.mediremind.app.data.local.entity.DoseLog
import com.mediremind.app.data.local.entity.Medicine

@Database(
    entities = [Medicine::class, DoseLog::class],
    version = 1,
    exportSchema = false
)
abstract class MediRemindDatabase : RoomDatabase() {
    abstract fun medicineDao(): MedicineDao
    abstract fun doseLogDao(): DoseLogDao
}
