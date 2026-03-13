package com.example.symple03.domain.usecase

import com.example.symple03.data.repository.MenstrualRepository
import javax.inject.Inject

data class InsightData(
    val averagePeriodDuration: Double,
    val averageCycleLength: Double,
    val totalCycles: Int,
    val cycleLengths: List<Int>,
    val periodDurations: List<Int>
)

class GetInsightsUseCase @Inject constructor(
    private val repository: MenstrualRepository
) {
    suspend operator fun invoke(): InsightData {
        val avgDuration = repository.getAverageDuration()
        val avgCycleLength = repository.getAverageCycleLength()
        val completedCycles = repository.getCompletedCycles()

        val cycleLengths = mutableListOf<Int>()
        for (i in 0 until completedCycles.size - 1) {
            val current = java.time.LocalDate.parse(completedCycles[i].startDate)
            val previous = java.time.LocalDate.parse(completedCycles[i + 1].startDate)
            val gap = java.time.temporal.ChronoUnit.DAYS.between(previous, current).toInt()
            if (gap > 0) cycleLengths.add(gap)
        }

        val durations = completedCycles.mapNotNull { it.duration }

        return InsightData(
            averagePeriodDuration = avgDuration,
            averageCycleLength = avgCycleLength,
            totalCycles = completedCycles.size,
            cycleLengths = cycleLengths,
            periodDurations = durations
        )
    }
}
