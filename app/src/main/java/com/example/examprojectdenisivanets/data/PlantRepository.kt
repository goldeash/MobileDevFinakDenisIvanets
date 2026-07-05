package com.example.examprojectdenisivanets.data

import kotlinx.coroutines.flow.Flow

class PlantRepository(private val dao: PlantDao) {

    fun observeAll(): Flow<List<Plant>> = dao.observeAll()

    fun observeById(id: Long): Flow<Plant?> = dao.observeById(id)

    suspend fun getById(id: Long): Plant? = dao.getById(id)

    suspend fun save(plant: Plant) = dao.upsert(plant)

    suspend fun delete(plant: Plant) = dao.delete(plant)
}
