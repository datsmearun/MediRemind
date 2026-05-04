package com.mediremind.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "medicines")
data class Medicine(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val dosage: String,
    val frequency: String,
    val mealTiming: String,
    val reminderTimes: String, // comma-separated HH:mm, e.g. "08:00,14:00"
    val stockCount: Int,
    val refillAlertAt: Int,
    val startDate: Long,
    val endDate: Long? = null,
    val isActive: Boolean = true,
    val color: String = "#1D9E75"
)
