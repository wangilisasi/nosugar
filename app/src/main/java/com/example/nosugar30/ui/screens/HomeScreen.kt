package com.example.nosugar30.ui.screens


import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.nosugar30.ui.components.CalendarView
import com.example.nosugar30.ui.components.ProgressStats
import com.example.nosugar30.viewmodel.ChallengeViewModel
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun HomeScreen(viewModel: ChallengeViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    val today = uiState.today
    val todaysStatus = uiState.todaysStatus
    val daysByDate = uiState.days.associateBy {
        Instant.ofEpochMilli(it.date).atZone(ZoneId.systemDefault()).toLocalDate()
    }

    // Make the entire screen scrollable
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()), // Add this
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        // --- Today's Status Section (Top) ---
        Card(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = uiState.motivation,
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(16.dp)
            )
        }
        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = today.format(DateTimeFormatter.ofPattern("MMMM d")),
            style = MaterialTheme.typography.displaySmall,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Did you stay sugar-free today?",
            style = MaterialTheme.typography.headlineSmall
        )
        Spacer(modifier = Modifier.height(24.dp))

        if (todaysStatus != null) {
            StatusIndicator(isSuccess = todaysStatus)
        } else {
            ActionButtons(onYes = { viewModel.updateTodayStatus(true) },
                onNo = { viewModel.updateTodayStatus(false) })
        }

        // --- Divider ---
        Divider(modifier = Modifier.padding(vertical = 32.dp))

        // --- Monthly Progress Section (Bottom) ---

        Spacer(modifier = Modifier.height(24.dp))
        CalendarView(
            yearMonth = uiState.currentMonth,
            daysData = daysByDate
        )
        ProgressStats(uiState = uiState)
    }
}

@Composable
private fun StatusIndicator(isSuccess: Boolean) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(
            imageVector = if (isSuccess) Icons.Default.Check else Icons.Default.Close,
            contentDescription = "Status",
            modifier = Modifier.size(64.dp),
            tint = if (isSuccess) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
        )
        Text(
            text = if (isSuccess) "Great job!" else "Tomorrow is a new day.",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}

@Composable
private fun ActionButtons(onYes: () -> Unit, onNo: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Button(
            onClick = onYes,
            modifier = Modifier
                .height(50.dp)
                .weight(1f)
        ) {
            Text("Yes")
        }
        Spacer(modifier = Modifier.width(16.dp))
        OutlinedButton(
            onClick = onNo,
            modifier = Modifier
                .height(50.dp)
                .weight(1f)
        ) {
            Text("No")
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    HomeScreen()
}