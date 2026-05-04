package com.mediremind.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "dose_logs",
    foreignKeys = [
        ForeignKey(
            entity = Medicine::class,
            parentColumns = ["id"],
            childColumns = ["medicineId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("medicineId")]
)
data class DoseLog(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val medicineId: Int,
    val scheduledTime: Long,
    val takenTime: Long? = null,
    val status: String = DoseStatus.PENDING
)

object DoseStatus {
    const val TAKEN = "TAKEN"
    const val MISSED = "MISSED"
    const val SKIPPED = "SKIPPED"
    const val PENDING = "PENDING"
}
