package com.example.symple03.ui.history

import androidx.lifecycle.*
import com.example.symple03.data.local.entity.MenstrualCycle
import com.example.symple03.data.repository.MenstrualRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val repository: MenstrualRepository
) : ViewModel() {

    val cycles: LiveData<List<MenstrualCycle>> = repository.getAllCycles().asLiveData()
}
