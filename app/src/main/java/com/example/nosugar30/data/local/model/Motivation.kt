package com.example.nosugar30.data.local.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "motivation")
data class Motivation(
    @PrimaryKey val id: Int = 1, // Only one motivation entry
    val text: String
)