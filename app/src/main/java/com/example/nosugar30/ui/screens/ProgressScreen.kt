package com.example.nosugar30.ui.screens

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.nosugar30.data.local.model.DayProgress
import com.example.nosugar30.viewmodel.ChallengeViewModel
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.TextStyle
import java.util.*

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun ProgressScreen(viewModel: ChallengeViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsState()

    val daysByDate = uiState.days.associateBy {
        Instant.ofEpochMilli(it.date).atZone(ZoneId.systemDefault()).toLocalDate()
    }

    Column(modifier = Modifier.padding(16.dp)) {
        CalendarView(
            yearMonth = uiState.currentMonth,
            daysData = daysByDate
        )
        Spacer(modifier = Modifier.height(16.dp))
        ProgressStats(uiState)
    }
}

@Composable
fun CalendarView(
    yearMonth: java.time.YearMonth,
    daysData: Map<LocalDate, DayProgress>
) {
    val firstDayOfMonth = yearMonth.atDay(1)
    val firstDayOfWeek = firstDayOfMonth.dayOfWeek.value % 7 // Sunday as 0
    val daysInMonth = yearMonth.lengthOfMonth()

    Column {
        // Header: Month Year
        Text(
            text = yearMonth.format(java.time.format.DateTimeFormatter.ofPattern("MMMM yyyy")),
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // Day of Week labels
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

        // Calendar Grid
        LazyVerticalGrid(
            columns = GridCells.Fixed(7),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Empty cells for padding at the start of the month
            items(firstDayOfWeek) { }

            items(daysInMonth) { dayIndex ->
                val day = dayIndex + 1
                val date = yearMonth.atDay(day)
                val dayProgress = daysData[date]
                CalendarDay(date = date, progress = dayProgress)
            }
        }
    }
}

@Composable
fun CalendarDay(date: LocalDate, progress: DayProgress?) {
    val isToday = date.isEqual(LocalDate.now())
    val backgroundColor = when (progress?.isSugarFree) {
        true -> Color(0xFF4CAF50).copy(alpha = 0.3f)
        false -> Color(0xFFF44336).copy(alpha = 0.3f)
        else -> if (isToday) MaterialTheme.colorScheme.surfaceVariant else Color.Transparent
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
            color = if (progress?.isSugarFree != null) Color.White else MaterialTheme.colorScheme.onSurface
        )
        when (progress?.isSugarFree) {
            true -> Icon(Icons.Default.Check, "Success", tint = Color.White)
            false -> Icon(Icons.Default.Close, "Failure", tint = Color.White)
            else -> {}
        }
    }
}

// ProgressStats and StatItem Composables remain the same as before
@Composable
fun ProgressStats(uiState: com.example.nosugar30.viewmodel.ChallengeUiState) { /* ... */ }
@Composable
fun StatItem(label: String, value: String) { /* ... */ }

@RequiresApi(Build.VERSION_CODES.O)
@Preview(showBackground = true)
@Composable
fun ProgressScreenPreview() {
    ProgressScreen()
}