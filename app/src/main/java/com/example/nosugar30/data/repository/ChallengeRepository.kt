package com.example.nosugar30.data.repository



import android.os.Build
import androidx.annotation.RequiresApi
import com.example.nosugar30.data.local.dao.ChallengeDao
import com.example.nosugar30.data.local.model.Challenge
import com.example.nosugar30.data.local.model.DayProgress
import com.example.nosugar30.data.local.model.Motivation
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

class ChallengeRepository(private val challengeDao: ChallengeDao) {

    fun getDaysForChallenge(yearMonth: String): Flow<List<DayProgress>> =
        challengeDao.getDaysForChallenge(yearMonth)

    val motivation: Flow<Motivation?> = challengeDao.getMotivation()

    @RequiresApi(Build.VERSION_CODES.O)
    suspend fun updateDayStatus(date: LocalDate, isSugarFree: Boolean) {
        val yearMonth = YearMonth.from(date).toString()
        val day = challengeDao.getDayByDate(
            date.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        )

        day?.let {
            challengeDao.upsertDayProgress(it.copy(isSugarFree = isSugarFree))
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    suspend fun ensureChallengeForCurrentMonthExists(): String {
        val currentYearMonth = YearMonth.now().toString()
        val challenge = challengeDao.getChallenge(currentYearMonth)

        if (challenge == null) {
            val yearMonth = YearMonth.now()
            val newChallenge = Challenge(
                yearMonth = yearMonth.toString(),
                startDate = yearMonth.atDay(1).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli(),
                endDate = yearMonth.atEndOfMonth().atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli(),
                totalDays = yearMonth.lengthOfMonth()
            )
            challengeDao.upsertChallenge(newChallenge)

            // Populate days for the new challenge
            for (i in 1..newChallenge.totalDays) {
                val date = yearMonth.atDay(i)
                val dayProgress = DayProgress(
                    challengeId = newChallenge.yearMonth,
                    date = date.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli(),
                    isSugarFree = null
                )
                challengeDao.upsertDayProgress(dayProgress)
            }
        }
        return currentYearMonth
    }

    suspend fun updateMotivation(text: String) {
        challengeDao.upsertMotivation(Motivation(text = text))
    }
}