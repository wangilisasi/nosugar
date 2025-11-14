package com.example.nosugar30.ui.navigation


import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String, val label: String, val icon: ImageVector) {
    object Home : Screen("home", "Home", Icons.Default.CheckCircle)
    object Progress : Screen("progress", "Progress", Icons.Default.DateRange)
    object Motivation : Screen("motivation", "Motivation", Icons.Default.Favorite)
}

val bottomNavItems = listOf(
    Screen.Home,
    Screen.Progress,
    Screen.Motivation
)