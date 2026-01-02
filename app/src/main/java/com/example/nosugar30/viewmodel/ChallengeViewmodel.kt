package com.example.nosugar30.viewmodel



import android.app.Application
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.nosugar30.data.local.database.ChallengeDatabase
import com.example.nosugar30.data.local.model.DayProgress
import com.example.nosugar30.data.repository.ChallengeRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

data class ChallengeUiState @RequiresApi(Build.VERSION_CODES.O) constructor(
    val days: List<DayProgress> = emptyList(),
    val motivation: String = "",
    val currentMonth: YearMonth = YearMonth.now(),
    val today: LocalDate = LocalDate.now(),
    val todaysStatus: Boolean? = null,
    val totalSugarFreeDays: Int = 0,
    val currentStreak: Int = 0,
    val longestStreak: Int = 0
)

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalCoroutinesApi::class)
class ChallengeViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ChallengeRepository
    private val currentChallengeId = MutableStateFlow(YearMonth.now().toString())

    init {
        val challengeDao = ChallengeDatabase.getDatabase(application).challengeDao()
        repository = ChallengeRepository(challengeDao)
        viewModelScope.launch {
            val challengeId = repository.ensureChallengeForCurrentMonthExists()
            currentChallengeId.value = challengeId
        }
    }

    private val daysFlow = currentChallengeId.flatMapLatest { id ->
        repository.getDaysForChallenge(id)
    }

    val uiState: StateFlow<ChallengeUiState> =
        combine(daysFlow, repository.motivation) { days, motivation ->
            val todayEpochMilli = LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
            val todaysStatus = days.find { it.date == todayEpochMilli }?.isSugarFree

            ChallengeUiState(
                days = days,
                motivation = motivation?.text ?: "Set your motivation!",
                currentMonth = YearMonth.parse(currentChallengeId.value),
                today = LocalDate.now(),
                todaysStatus = todaysStatus,
                totalSugarFreeDays = days.count { it.isSugarFree == true },
                currentStreak = calculateCurrentStreak(days),
                longestStreak = calculateLongestStreak(days)
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = ChallengeUiState()
        )

    fun updateTodayStatus(isSugarFree: Boolean) {
        viewModelScope.launch {
            repository.updateDayStatus(LocalDate.now(), isSugarFree)
        }
    }

    fun saveMotivation(text: String) {
        viewModelScope.launch { repository.updateMotivation(text) }
    }

    // Streak logic remains similar but operates on the new DayProgress model
    private fun calculateCurrentStreak(days: List<DayProgress>): Int {
        val sortedDays = days.sortedByDescending { it.date }
        var streak = 0
        var todayOrYesterday = true
        var currentDate = LocalDate.now()

        for (day in sortedDays) {
            val dayDate = Instant.ofEpochMilli(day.date).atZone(ZoneId.systemDefault()).toLocalDate()
            if (day.isSugarFree == true && (dayDate.isEqual(currentDate) || dayDate.isEqual(currentDate.minusDays(1)))) {
                streak++
                currentDate = dayDate
            } else if (day.isSugarFree == null && dayDate.isBefore(LocalDate.now())) {
                // Stop if we hit an unmarked past day
                break
            } else if (day.isSugarFree == false) {
                break // Streak is broken
            }
        }
        return streak
    }

    private fun calculateLongestStreak(days: List<DayProgress>): Int {
        var longest = 0
        var current = 0
        val sortedDays = days.filter{ it.isSugarFree != null }.sortedBy { it.date }
        for (day in sortedDays) {
            if (day.isSugarFree == true) {
                current++
            } else {
                if (current > longest) longest = current
                current = 0
            }
        }
        if (current > longest) longest = current
        return longest
    }
}