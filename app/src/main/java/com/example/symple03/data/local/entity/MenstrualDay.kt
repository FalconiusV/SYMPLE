package com.example.symple03.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "menstrual_days",
    foreignKeys = [
        ForeignKey(
            entity = MenstrualCycle::class,
            parentColumns = ["id"],
            childColumns = ["cycleId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["date"], unique = true),
        Index(value = ["cycleId"])
    ]
)
data class MenstrualDay(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val date: String, // yyyy-MM-dd
    val cycleId: Long? = null,
    val isActive: Boolean = true
)
