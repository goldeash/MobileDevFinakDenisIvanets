package com.example.examprojectdenisivanets.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.examprojectdenisivanets.data.Plant
import com.example.examprojectdenisivanets.data.PlantRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PlantListViewModel(private val repository: PlantRepository) : ViewModel() {

    val plants: StateFlow<List<Plant>?> = repository.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun deletePlant(plant: Plant) {
        viewModelScope.launch { repository.delete(plant) }
    }
}
