package com.example.symple03.ui.insight

import androidx.lifecycle.*
import com.example.symple03.domain.usecase.GetInsightsUseCase
import com.example.symple03.domain.usecase.InsightData
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class InsightViewModel @Inject constructor(
    private val getInsightsUseCase: GetInsightsUseCase
) : ViewModel() {

    private val _insights = MutableLiveData<InsightData>()
    val insights: LiveData<InsightData> = _insights

    init {
        loadInsights()
    }

    fun loadInsights() {
        viewModelScope.launch {
            val data = getInsightsUseCase()
            _insights.value = data
        }
    }
}
