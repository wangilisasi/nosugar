package com.example.nosugar30.data.local.dao




import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.example.nosugar30.data.local.model.Challenge
import com.example.nosugar30.data.local.model.DayProgress
import com.example.nosugar30.data.local.model.Motivation
import kotlinx.coroutines.flow.Flow

@Dao
interface ChallengeDao {
    // Challenge queries
    @Upsert
    suspend fun upsertChallenge(challenge: Challenge)

    @Query("SELECT * FROM challenges WHERE yearMonth = :yearMonth LIMIT 1")
    suspend fun getChallenge(yearMonth: String): Challenge?

    // DayProgress queries
    @Upsert
    suspend fun upsertDayProgress(dayProgress: DayProgress)

    @Query("SELECT * FROM day_progress WHERE challengeId = :yearMonth ORDER BY date ASC")
    fun getDaysForChallenge(yearMonth: String): Flow<List<DayProgress>>

    @Query("SELECT * FROM day_progress WHERE date = :date LIMIT 1")
    suspend fun getDayByDate(date: Long): DayProgress?

    // Motivation queries
    @Upsert
    suspend fun upsertMotivation(motivation: Motivation)

    @Query("SELECT * FROM motivation WHERE id = 1")
    fun getMotivation(): Flow<Motivation?>
}