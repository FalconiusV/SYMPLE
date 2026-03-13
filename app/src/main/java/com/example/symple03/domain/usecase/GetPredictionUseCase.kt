package com.example.symple03.domain.usecase

import com.example.symple03.data.repository.MenstrualRepository
import java.time.LocalDate
import javax.inject.Inject

class GetPredictionUseCase @Inject constructor(
    private val repository: MenstrualRepository
) {
    suspend operator fun invoke(): List<LocalDate> {
        return repository.getPredictedDates()
    }
}
