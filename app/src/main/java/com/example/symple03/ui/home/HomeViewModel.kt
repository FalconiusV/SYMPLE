package com.example.symple03.ui.home

import androidx.lifecycle.*
import com.example.symple03.data.local.PreferencesManager
import com.example.symple03.data.local.entity.MenstrualDay
import com.example.symple03.data.repository.MenstrualRepository
import com.example.symple03.domain.usecase.GetPredictionUseCase
import com.example.symple03.domain.usecase.SignInDayUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val signInDayUseCase: SignInDayUseCase,
    private val getPredictionUseCase: GetPredictionUseCase,
    private val repository: MenstrualRepository,
    private val preferencesManager: PreferencesManager
) : ViewModel() {

    private val _currentMonth = MutableLiveData(YearMonth.now())
    val currentMonth: LiveData<YearMonth> = _currentMonth

    private val _monthDays = MutableLiveData<List<MenstrualDay>>()
    val monthDays: LiveData<List<MenstrualDay>> = _monthDays

    private val _predictedDates = MutableLiveData<List<LocalDate>>()
    val predictedDates: LiveData<List<LocalDate>> = _predictedDates

    private val _signInResult = MutableLiveData<MenstrualRepository.SignInResult>()
    val signInResult: LiveData<MenstrualRepository.SignInResult> = _signInResult

    private val _cycleSummary = MutableLiveData<CycleSummary>()
    val cycleSummary: LiveData<CycleSummary> = _cycleSummary

    private val _username = MutableLiveData<String>()
    val username: LiveData<String> = _username

    private val _todaySignedIn = MutableLiveData<Boolean>()
    val todaySignedIn: LiveData<Boolean> = _todaySignedIn

    init {
        loadCurrentMonth()
        loadUsername()
        checkTodaySignIn()
    }

    private fun loadUsername() {
        viewModelScope.launch {
            preferencesManager.username.collect { name ->
                _username.value = name
            }
        }
    }

    fun loadCurrentMonth() {
        val ym = _currentMonth.value ?: YearMonth.now()
        val yearMonth = ym.format(DateTimeFormatter.ofPattern("yyyy-MM"))
        viewModelScope.launch {
            repository.getDaysByMonth(yearMonth).collect { days ->
                _monthDays.value = days
            }
        }
        loadPredictions()
        loadCycleSummary()
    }

    fun previousMonth() {
        _currentMonth.value = _currentMonth.value?.minusMonths(1)
        loadCurrentMonth()
    }

    fun nextMonth() {
        _currentMonth.value = _currentMonth.value?.plusMonths(1)
        loadCurrentMonth()
    }

    fun signInDay(date: LocalDate) {
        viewModelScope.launch {
            val result = signInDayUseCase(date)
            _signInResult.value = result
            loadCurrentMonth()
            checkTodaySignIn()
        }
    }

    fun signInToday() {
        signInDay(LocalDate.now())
    }

    private fun checkTodaySignIn() {
        viewModelScope.launch {
            val today = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))
            val day = repository.getDayByDate(today)
            _todaySignedIn.value = day != null
        }
    }

    private fun loadPredictions() {
        viewModelScope.launch {
            val predictions = getPredictionUseCase()
            _predictedDates.value = predictions
        }
    }

    private fun loadCycleSummary() {
        viewModelScope.launch {
            val latestCycle = repository.getLatestCycle()
            val daysSince = repository.getDaysSinceLastPeriod()
            val consecutiveDays = repository.getConsecutiveSignInDays()

            _cycleSummary.value = CycleSummary(
                currentCycleDay = if (consecutiveDays > 0) consecutiveDays else null,
                daysSinceLastPeriod = if (daysSince > 0) daysSince.toInt() else null,
                hasData = latestCycle != null
            )
        }
    }

    data class CycleSummary(
        val currentCycleDay: Int?,
        val daysSinceLastPeriod: Int?,
        val hasData: Boolean
    )
}
