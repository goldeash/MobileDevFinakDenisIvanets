package com.example.examprojectdenisivanets.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.examprojectdenisivanets.data.Plant
import com.example.examprojectdenisivanets.data.PlantRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PlantDetailViewModel(
    private val repository: PlantRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    val plant: StateFlow<Plant?> = repository.observeById(savedStateHandle[ARG_PLANT_ID] ?: -1L)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun deletePlant() {
        val current = plant.value ?: return
        viewModelScope.launch { repository.delete(current) }
    }
}
