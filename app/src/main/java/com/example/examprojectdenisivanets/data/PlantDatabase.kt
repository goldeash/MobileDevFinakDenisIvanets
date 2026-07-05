package com.example.examprojectdenisivanets.data

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(entities = [Plant::class], version = 1, exportSchema = false)
@TypeConverters(PlantTypeConverter::class)
abstract class PlantDatabase : RoomDatabase() {
    abstract fun plantDao(): PlantDao
}
