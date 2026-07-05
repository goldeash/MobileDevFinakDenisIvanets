package com.example.examprojectdenisivanets.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.examprojectdenisivanets.data.Plant
import com.example.examprojectdenisivanets.data.PlantRepository
import com.example.examprojectdenisivanets.data.PlantType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class PlantEditViewModel(
    private val repository: PlantRepository,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val plantId: Long = savedStateHandle[ARG_PLANT_ID] ?: -1L

    val isEditing: Boolean = plantId >= 0L

    val selectedType: StateFlow<PlantType> =
        savedStateHandle.getStateFlow(KEY_TYPE, PlantType.REGULAR)

    val lastWateredAt: StateFlow<Long> =
        savedStateHandle.getStateFlow(KEY_LAST_WATERED, todayUtc())

    private val _originalPlant = MutableStateFlow<Plant?>(null)
    val originalPlant: StateFlow<Plant?> = _originalPlant

    val shouldPopulateForm: Boolean
        get() = savedStateHandle.get<Boolean>(KEY_FORM_POPULATED) != true

    init {
        if (isEditing) {
            viewModelScope.launch {
                val plant = repository.getById(plantId) ?: return@launch
                if (shouldPopulateForm) {
                    savedStateHandle[KEY_TYPE] = plant.type
                    savedStateHandle[KEY_LAST_WATERED] = plant.lastWateredAt
                }
                _originalPlant.value = plant
            }
        }
    }

    fun onFormPopulated() {
        savedStateHandle[KEY_FORM_POPULATED] = true
    }

    fun selectType(type: PlantType) {
        if (!isEditing) {
            savedStateHandle[KEY_TYPE] = type
        }
    }

    fun setLastWatered(millis: Long) {
        savedStateHandle[KEY_LAST_WATERED] = millis
    }

    fun savePlant(
        name: String,
        species: String,
        location: String,
        wateringIntervalDays: Int,
        needsMisting: Boolean,
        needsWinterDormancy: Boolean,
        note: String
    ) {
        val type = selectedType.value
        val plant = Plant(
            id = _originalPlant.value?.id ?: 0L,
            type = type,
            name = name,
            species = species,
            location = location,
            wateringIntervalDays = wateringIntervalDays,
            lastWateredAt = lastWateredAt.value,
            needsMisting = needsMisting.takeIf { type == PlantType.REGULAR },
            needsWinterDormancy = needsWinterDormancy.takeIf { type == PlantType.SUCCULENT },
            note = note
        )
        viewModelScope.launch { repository.save(plant) }
    }

    private companion object {
        const val KEY_TYPE = "selectedType"
        const val KEY_LAST_WATERED = "lastWateredAt"
        const val KEY_FORM_POPULATED = "formPopulated"

        fun todayUtc(): Long {
            val now = System.currentTimeMillis()
            return now - now % 86_400_000L
        }
    }
}
