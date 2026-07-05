package com.example.examprojectdenisivanets.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "plants")
data class Plant(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val type: PlantType,
    val name: String,
    val species: String,
    val location: String,
    val wateringIntervalDays: Int,
    val lastWateredAt: Long,
    val needsMisting: Boolean?,
    val needsWinterDormancy: Boolean?,
    val note: String
) {
    val daysSinceWatering: Int
        get() = ((System.currentTimeMillis() - lastWateredAt) / MILLIS_PER_DAY).toInt()

    val daysUntilWatering: Int
        get() = wateringIntervalDays - daysSinceWatering

    val isWateringDue: Boolean
        get() = daysUntilWatering <= 0

    private companion object {
        const val MILLIS_PER_DAY = 86_400_000L
    }
}
