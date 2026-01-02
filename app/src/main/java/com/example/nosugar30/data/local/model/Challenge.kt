package com.example.nosugar30.data.local.model


import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "challenges")
data class Challenge(
    @PrimaryKey val yearMonth: String, // e.g., "2025-11"
    val startDate: Long, // Store as epoch millis for Room
    val endDate: Long,
    val totalDays: Int
)