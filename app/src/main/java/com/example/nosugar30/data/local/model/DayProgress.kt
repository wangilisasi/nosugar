package com.example.nosugar30.data.local.model


import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "day_progress")
data class DayProgress(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val dayNumber: Int,
    val isSugarFree: Boolean? = null
)