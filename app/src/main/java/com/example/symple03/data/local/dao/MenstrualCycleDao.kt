package com.example.symple03.data.local.dao

import androidx.room.*
import com.example.symple03.data.local.entity.MenstrualCycle
import kotlinx.coroutines.flow.Flow

@Dao
interface MenstrualCycleDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(cycle: MenstrualCycle): Long

    @Update
    suspend fun update(cycle: MenstrualCycle)

    @Query("SELECT * FROM menstrual_cycles ORDER BY startDate DESC")
    fun getAll(): Flow<List<MenstrualCycle>>

    @Query("SELECT * FROM menstrual_cycles ORDER BY startDate DESC LIMIT 1")
    suspend fun getLatest(): MenstrualCycle?

    @Query("SELECT * FROM menstrual_cycles WHERE id = :id")
    suspend fun getById(id: Long): MenstrualCycle?

    @Query("SELECT COUNT(*) FROM menstrual_cycles")
    suspend fun getCount(): Int

    @Query("SELECT AVG(duration) FROM menstrual_cycles WHERE duration IS NOT NULL")
    suspend fun getAverageDuration(): Double?

    @Query("DELETE FROM menstrual_cycles")
    suspend fun deleteAll()

    @Query("SELECT * FROM menstrual_cycles WHERE duration IS NOT NULL ORDER BY startDate DESC")
    suspend fun getCompletedCycles(): List<MenstrualCycle>
}
