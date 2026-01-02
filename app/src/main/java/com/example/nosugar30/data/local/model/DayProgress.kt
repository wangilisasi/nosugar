package com.example.nosugar30.data.local.model


import androidx.room.Entity
import androidx.room.PrimaryKey

import androidx.room.ForeignKey


@Entity(
    tableName = "day_progress",
    foreignKeys = [ForeignKey(
        entity = Challenge::class,
        parentColumns = ["yearMonth"],
        childColumns = ["challengeId"],
        onDelete = ForeignKey.CASCADE
    )]
)
data class DayProgress(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val challengeId: String, // Foreign key to Challenge.yearMonth
    val date: Long, // Store as epoch millis
    val isSugarFree: Boolean? = null
)