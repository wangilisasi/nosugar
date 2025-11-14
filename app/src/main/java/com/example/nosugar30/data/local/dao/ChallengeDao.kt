package com.example.nosugar30.data.local.dao


import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.example.nosugar30.data.local.model.DayProgress
import com.example.nosugar30.data.local.model.Motivation
import kotlinx.coroutines.flow.Flow

@Dao
interface ChallengeDao {

    @Upsert
    suspend fun upsertDayProgress(dayProgress: DayProgress)

    @Query("SELECT * FROM day_progress ORDER BY dayNumber ASC")
    fun getAllDays(): Flow<List<DayProgress>>

    @Query("SELECT * FROM day_progress WHERE dayNumber = :dayNumber LIMIT 1")
    suspend fun getDayByNumber(dayNumber: Int): DayProgress?

    @Upsert
    suspend fun upsertMotivation(motivation: Motivation)

    @Query("SELECT * FROM motivation WHERE id = 1")
    fun getMotivation(): Flow<Motivation?>
}
