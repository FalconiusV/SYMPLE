package com.example.symple03.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "menstrual_cycles")
data class MenstrualCycle(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val startDate: String,      // yyyy-MM-dd
    val endDate: String? = null, // yyyy-MM-dd, null if ongoing
    val predictedEndDate: String? = null,
    val duration: Int? = null    // days
)
