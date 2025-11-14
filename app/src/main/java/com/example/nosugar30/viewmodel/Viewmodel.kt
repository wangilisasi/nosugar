package com.example.nosugar30.viewmodel


import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.nosugar30.data.local.database.ChallengeDatabase
import com.example.nosugar30.data.local.model.DayProgress
import com.example.nosugar30.data.repository.ChallengeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ChallengeUiState(
    val days: List<DayProgress> = emptyList(),
    val motivation: String = "",
    val currentDayToMark: Int? = null,
    val currentDayStatus: Boolean? = null,
    val totalSugarFreeDays: Int = 0,
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val challengeComplete: Boolean = false
)

class ChallengeViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ChallengeRepository
    private val _confettiTrigger = MutableStateFlow(false)
    val confettiTrigger: StateFlow<Boolean> = _confettiTrigger

    init {
        val challengeDao = ChallengeDatabase.getDatabase(application).challengeDao()
        repository = ChallengeRepository(challengeDao)
    }

    val uiState: StateFlow<ChallengeUiState> =
        combine(repository.allDays, repository.motivation) { days, motivation ->
            val markedDays = days.filter { it.isSugarFree != null }
            val totalSugarFreeDays = days.count { it.isSugarFree == true }
            val currentStreak = calculateCurrentStreak(days)
            val longestStreak = calculateLongestStreak(days)
            val currentDayToMark = days.firstOrNull { it.isSugarFree == null }
            val challengeComplete = totalSugarFreeDays == 30

            // Trigger confetti once when challenge is completed
            if (challengeComplete && !_confettiTrigger.value) {
                _confettiTrigger.value = true
            }

            ChallengeUiState(
                days = days,
                motivation = motivation?.text ?: "Set your motivation!",
                currentDayToMark = currentDayToMark?.dayNumber,
                currentDayStatus = currentDayToMark?.let {
                    days.find { d -> d.dayNumber == it.dayNumber }?.isSugarFree
                },
                totalSugarFreeDays = totalSugarFreeDays,
                currentStreak = currentStreak,
                longestStreak = longestStreak,
                challengeComplete = challengeComplete
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = ChallengeUiState()
        )

    fun updateDayStatus(dayNumber: Int, isSugarFree: Boolean) {
        viewModelScope.launch {
            repository.updateDayStatus(dayNumber, isSugarFree)
        }
    }

    fun saveMotivation(text: String) {
        viewModelScope.launch {
            repository.updateMotivation(text)
        }
    }

    fun consumeConfettiTrigger() {
        _confettiTrigger.value = false
    }

    private fun calculateCurrentStreak(days: List<DayProgress>): Int {
        val lastMarkedDayIndex = days.indexOfLast { it.isSugarFree != null }
        if (lastMarkedDayIndex == -1) return 0

        var currentStreak = 0
        for (i in lastMarkedDayIndex downTo 0) {
            if (days[i].isSugarFree == true) {
                currentStreak++
            } else {
                break
            }
        }
        return currentStreak
    }

    private fun calculateLongestStreak(days: List<DayProgress>): Int {
        var longestStreak = 0
        var currentStreak = 0
        for (day in days) {
            if (day.isSugarFree == true) {
                currentStreak++
            } else {
                if (currentStreak > longestStreak) {
                    longestStreak = currentStreak
                }
                currentStreak = 0
            }
        }
        if (currentStreak > longestStreak) {
            longestStreak = currentStreak
        }
        return longestStreak
    }
}