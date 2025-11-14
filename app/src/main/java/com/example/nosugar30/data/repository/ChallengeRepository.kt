package com.example.nosugar30.data.repository



import com.example.nosugar30.data.local.dao.ChallengeDao
import com.example.nosugar30.data.local.model.DayProgress
import com.example.nosugar30.data.local.model.Motivation
import kotlinx.coroutines.flow.Flow

class ChallengeRepository(private val challengeDao: ChallengeDao) {

    val allDays: Flow<List<DayProgress>> = challengeDao.getAllDays()
    val motivation: Flow<Motivation?> = challengeDao.getMotivation()

    suspend fun updateDayStatus(dayNumber: Int, isSugarFree: Boolean) {
        val day = challengeDao.getDayByNumber(dayNumber)
        day?.let {
            challengeDao.upsertDayProgress(it.copy(isSugarFree = isSugarFree))
        }
    }

    suspend fun updateMotivation(text: String) {
        challengeDao.upsertMotivation(Motivation(text = text))
    }
}