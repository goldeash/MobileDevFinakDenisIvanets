package com.example.examprojectdenisivanets.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import com.example.examprojectdenisivanets.data.PlantRepository

const val ARG_PLANT_ID = "plantId"

class PlantViewModelFactory(private val repository: PlantRepository) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T = when {
        modelClass.isAssignableFrom(PlantListViewModel::class.java) ->
            PlantListViewModel(repository)

        modelClass.isAssignableFrom(PlantDetailViewModel::class.java) ->
            PlantDetailViewModel(repository, extras.createSavedStateHandle())

        modelClass.isAssignableFrom(PlantEditViewModel::class.java) ->
            PlantEditViewModel(repository, extras.createSavedStateHandle())

        else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    } as T
}
