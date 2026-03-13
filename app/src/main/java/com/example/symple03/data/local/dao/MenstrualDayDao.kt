package com.example.symple03.data.local.dao

import androidx.room.*
import com.example.symple03.data.local.entity.MenstrualDay
import kotlinx.coroutines.flow.Flow

@Dao
interface MenstrualDayDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(day: MenstrualDay): Long

    @Delete
    suspend fun delete(day: MenstrualDay)

    @Query("DELETE FROM menstrual_days WHERE date = :date")
    suspend fun deleteByDate(date: String)

    @Query("SELECT * FROM menstrual_days WHERE date = :date LIMIT 1")
    suspend fun getByDate(date: String): MenstrualDay?

    @Query("SELECT * FROM menstrual_days WHERE date LIKE :yearMonth || '%' ORDER BY date ASC")
    fun getByMonth(yearMonth: String): Flow<List<MenstrualDay>>

    @Query("SELECT * FROM menstrual_days ORDER BY date DESC")
    fun getAll(): Flow<List<MenstrualDay>>

    @Query("SELECT * FROM menstrual_days WHERE cycleId = :cycleId ORDER BY date ASC")
    suspend fun getByCycleId(cycleId: Long): List<MenstrualDay>

    @Query("SELECT * FROM menstrual_days ORDER BY date DESC LIMIT 1")
    suspend fun getLastSignedDay(): MenstrualDay?

    @Query("SELECT * FROM menstrual_days WHERE isActive = 1 ORDER BY date DESC")
    suspend fun getAllActiveDays(): List<MenstrualDay>

    @Query("SELECT COUNT(*) FROM menstrual_days")
    suspend fun getTotalCount(): Int

    @Query("DELETE FROM menstrual_days")
    suspend fun deleteAll()

    @Query("UPDATE menstrual_days SET cycleId = :cycleId WHERE date = :date")
    suspend fun updateCycleId(date: String, cycleId: Long)
}
