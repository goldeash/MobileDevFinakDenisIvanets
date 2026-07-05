package com.example.examprojectdenisivanets

import android.app.Application
import androidx.room.Room
import com.example.examprojectdenisivanets.data.PlantDatabase
import com.example.examprojectdenisivanets.data.PlantRepository

class PlantsApplication : Application() {

    val repository: PlantRepository by lazy {
        val database = Room.databaseBuilder(this, PlantDatabase::class.java, "plants.db").build()
        PlantRepository(database.plantDao())
    }
}
