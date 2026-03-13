package com.example.symple03.data.repository

import com.example.symple03.data.local.PreferencesManager
import com.example.symple03.data.local.dao.MenstrualCycleDao
import com.example.symple03.data.local.dao.MenstrualDayDao
import com.example.symple03.data.local.dao.UserProfileDao
import com.example.symple03.data.local.entity.MenstrualCycle
import com.example.symple03.data.local.entity.MenstrualDay
import com.example.symple03.data.local.entity.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MenstrualRepository @Inject constructor(
    private val dayDao: MenstrualDayDao,
    private val cycleDao: MenstrualCycleDao,
    private val userProfileDao: UserProfileDao,
    val preferencesManager: PreferencesManager
) {
    private val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")

    // ── Day Operations ──

    suspend fun signInDay(date: LocalDate): SignInResult {
        val dateStr = date.format(dateFormatter)
        val existing = dayDao.getByDate(dateStr)

        if (existing != null) {
            // Toggle off
            dayDao.deleteByDate(dateStr)
            return SignInResult.REMOVED
        }

        // Determine cycle
        val lastDay = dayDao.getLastSignedDay()
        var cycleId: Long? = null

        if (lastDay != null) {
            val lastDate = LocalDate.parse(lastDay.date, dateFormatter)
            val gap = ChronoUnit.DAYS.between(lastDate, date)

            if (gap <= 2 && gap > 0) {
                // Same cycle
                cycleId = lastDay.cycleId
                // Update cycle end date
                cycleId?.let { id ->
                    val cycle = cycleDao.getById(id)
                    cycle?.let {
                        val startDate = LocalDate.parse(it.startDate, dateFormatter)
                        val duration = ChronoUnit.DAYS.between(startDate, date).toInt() + 1
                        cycleDao.update(it.copy(endDate = dateStr, duration = duration))
                    }
                }
            } else if (gap > 2 || gap < 0) {
                // New cycle — finalize old one if needed
                if (lastDay.cycleId != null) {
                    val oldCycle = cycleDao.getById(lastDay.cycleId)
                    if (oldCycle != null && oldCycle.endDate == null) {
                        cycleDao.update(oldCycle.copy(endDate = lastDay.date,
                            duration = calculateDuration(oldCycle.startDate, lastDay.date)))
                    }
                }
                // Create new cycle
                val newCycle = MenstrualCycle(startDate = dateStr, endDate = dateStr, duration = 1)
                cycleId = cycleDao.insert(newCycle)
            }
        } else {
            // Very first sign-in ever
            val newCycle = MenstrualCycle(startDate = dateStr, endDate = dateStr, duration = 1)
            cycleId = cycleDao.insert(newCycle)
        }

        val newDay = MenstrualDay(date = dateStr, cycleId = cycleId, isActive = true)
        dayDao.insert(newDay)

        // Update last sign-in timestamp
        updateLastSignIn()

        return SignInResult.ADDED
    }

    private fun calculateDuration(startStr: String, endStr: String): Int {
        val start = LocalDate.parse(startStr, dateFormatter)
        val end = LocalDate.parse(endStr, dateFormatter)
        return ChronoUnit.DAYS.between(start, end).toInt() + 1
    }

    private suspend fun updateLastSignIn() {
        val profile = userProfileDao.get() ?: UserProfile()
        userProfileDao.insert(profile.copy(lastSignInTimestamp = System.currentTimeMillis()))
    }

    fun getDaysByMonth(yearMonth: String): Flow<List<MenstrualDay>> {
        return dayDao.getByMonth(yearMonth)
    }

    suspend fun getDayByDate(date: String): MenstrualDay? {
        return dayDao.getByDate(date)
    }

    fun getAllDays(): Flow<List<MenstrualDay>> {
        return dayDao.getAll()
    }

    suspend fun getLastSignedDay(): MenstrualDay? {
        return dayDao.getLastSignedDay()
    }

    // ── Cycle Operations ──

    fun getAllCycles(): Flow<List<MenstrualCycle>> {
        return cycleDao.getAll()
    }

    suspend fun getLatestCycle(): MenstrualCycle? {
        return cycleDao.getLatest()
    }

    suspend fun getCompletedCycles(): List<MenstrualCycle> {
        return cycleDao.getCompletedCycles()
    }

    suspend fun getAverageDuration(): Double {
        return cycleDao.getAverageDuration() ?: 0.0
    }

    suspend fun getAverageCycleLength(): Double {
        val cycles = cycleDao.getCompletedCycles()
        if (cycles.size < 2) return preferencesManager.averageCycleLength.first().toDouble()

        val gaps = mutableListOf<Long>()
        for (i in 0 until cycles.size - 1) {
            val current = LocalDate.parse(cycles[i].startDate, dateFormatter)
            val previous = LocalDate.parse(cycles[i + 1].startDate, dateFormatter)
            val gap = ChronoUnit.DAYS.between(previous, current)
            if (gap > 0) gaps.add(gap)
        }

        return if (gaps.isNotEmpty()) gaps.average()
        else preferencesManager.averageCycleLength.first().toDouble()
    }

    // ── Prediction ──

    suspend fun getPredictedDates(): List<LocalDate> {
        val latestCycle = cycleDao.getLatest() ?: return emptyList()
        val cycleDays = dayDao.getByCycleId(latestCycle.id)

        // Only show prediction after 7 days from cycle start
        if (cycleDays.size < 7) return emptyList()

        val avgCycleLength = getAverageCycleLength().toInt()
        val cycleStart = LocalDate.parse(latestCycle.startDate, dateFormatter)
        val nextCycleStart = cycleStart.plusDays(avgCycleLength.toLong())

        // Predict next period: show 5 days starting from predicted next cycle start
        val avgDuration = getAverageDuration().toInt().coerceAtLeast(5)
        return (0 until avgDuration).map { nextCycleStart.plusDays(it.toLong()) }
    }

    // ── User Profile ──

    suspend fun getUserProfile(): UserProfile {
        return userProfileDao.get() ?: UserProfile()
    }

    suspend fun updateUserProfile(profile: UserProfile) {
        userProfileDao.insert(profile)
    }

    // ── Consecutive days check (for notifications) ──

    suspend fun getConsecutiveSignInDays(): Int {
        val allDays = dayDao.getAllActiveDays()
        if (allDays.isEmpty()) return 0

        var count = 1
        for (i in 0 until allDays.size - 1) {
            val current = LocalDate.parse(allDays[i].date, dateFormatter)
            val prev = LocalDate.parse(allDays[i + 1].date, dateFormatter)
            if (ChronoUnit.DAYS.between(prev, current) == 1L) {
                count++
            } else {
                break
            }
        }
        return count
    }

    suspend fun getDaysSinceLastPeriod(): Long {
        val latestCycle = cycleDao.getLatest() ?: return -1
        val endDate = latestCycle.endDate ?: latestCycle.startDate
        val end = LocalDate.parse(endDate, dateFormatter)
        return ChronoUnit.DAYS.between(end, LocalDate.now())
    }

    // ── Reset ──

    suspend fun resetAllData() {
        dayDao.deleteAll()
        cycleDao.deleteAll()
        userProfileDao.deleteAll()
        preferencesManager.clearAll()
    }

    enum class SignInResult {
        ADDED, REMOVED
    }
}
