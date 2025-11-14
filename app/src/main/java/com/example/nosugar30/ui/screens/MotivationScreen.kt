package com.example.nosugar30.ui.screens


import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.nosugar30.viewmodel.ChallengeViewModel

@Composable
fun MotivationScreen(viewModel: ChallengeViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    var text by remember(uiState.motivation) { mutableStateOf(uiState.motivation) }

    Column(modifier = Modifier.padding(16.dp)) {
        Text(text = "Your Motivation")
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "What's your 'why'? Write a short message to yourself. It will appear on your home screen."
        )
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(
            value = text,
            onValueChange = { text = it },
            label = { Text("Motivation quote") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = { viewModel.saveMotivation(text) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Save Motivation")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MotivationScreenPreview() {
    MotivationScreen()
}