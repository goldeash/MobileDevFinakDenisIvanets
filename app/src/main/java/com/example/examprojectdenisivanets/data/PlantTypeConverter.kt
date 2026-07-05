package com.example.examprojectdenisivanets.data

import androidx.room.TypeConverter

class PlantTypeConverter {

    @TypeConverter
    fun fromPlantType(type: PlantType): String = type.name

    @TypeConverter
    fun toPlantType(value: String): PlantType = PlantType.valueOf(value)
}
