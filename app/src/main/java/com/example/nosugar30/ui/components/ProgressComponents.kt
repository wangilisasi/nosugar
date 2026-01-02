package com.example.nosugar30.ui.components


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.times
import com.example.nosugar30.data.local.model.DayProgress
import com.example.nosugar30.viewmodel.ChallengeUiState
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.TextStyle
import java.util.*

@Composable
fun ProgressStats(uiState: ChallengeUiState) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            StatItem("Sugar-Free Days", "${uiState.totalSugarFreeDays}")
            val percentage = if (uiState.currentMonth.lengthOfMonth() > 0)
                (uiState.totalSugarFreeDays * 100 / uiState.currentMonth.lengthOfMonth()) else 0
            StatItem("Complete", "$percentage%")
            StatItem("Longest Streak", "${uiState.longestStreak}")
        }
    }
}

@Composable
fun StatItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(text = label, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
fun CalendarView(
    yearMonth: java.time.YearMonth,
    daysData: Map<LocalDate, DayProgress>
) {
    val firstDayOfMonth = yearMonth.atDay(1)
    val firstDayOfWeek = firstDayOfMonth.dayOfWeek.value % 7
    val daysInMonth = yearMonth.lengthOfMonth()

    Column {
        Text(
            text = yearMonth.format(java.time.format.DateTimeFormatter.ofPattern("MMMM yyyy")),
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        Row(modifier = Modifier.fillMaxWidth()) {
            for (day in DayOfWeek.values()) {
                Text(
                    text = day.getDisplayName(TextStyle.SHORT, Locale.getDefault()),
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(7),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            // Important: Disable scrolling for the grid itself
            // as it will be inside a larger scrollable column.
            //isNestedScrollingEnabled = false,
            // Calculate height dynamically to prevent scroll issues
            modifier = Modifier.height(((daysInMonth + firstDayOfWeek) / 7 + 1) * 50.dp)
        ) {
            items(firstDayOfWeek) { }
            items(daysInMonth) { dayIndex ->
                val date = yearMonth.atDay(dayIndex + 1)
                CalendarDay(date = date, progress = daysData[date])
            }
        }
    }
}

@Composable
fun CalendarDay(date: LocalDate, progress: DayProgress?) {
    val isToday = date.isEqual(LocalDate.now())
    val backgroundColor = when (progress?.isSugarFree) {
        true -> Color(0xFF4CAF50)
        false -> Color(0xFFF44336)
        else -> if (isToday) MaterialTheme.colorScheme.surfaceVariant else Color.Transparent
    }
    val contentColor = when (progress?.isSugarFree) {
        null -> MaterialTheme.colorScheme.onSurface
        else -> Color.White
    }

    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .clip(CircleShape)
            .background(backgroundColor),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = date.dayOfMonth.toString(),
            fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
            color = contentColor
        )
    }
}