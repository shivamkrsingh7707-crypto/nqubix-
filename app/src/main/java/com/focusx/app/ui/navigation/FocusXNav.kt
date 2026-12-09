package com.focusx.app.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.ui.graphics.vector.ImageVector

sealed class FocusXRoute(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    data object Home : FocusXRoute("home", "Home", Icons.Rounded.Home)
    data object Subjects : FocusXRoute("subjects", "Subjects", Icons.Rounded.Book)
    data object Hub : FocusXRoute("hub", "Hub", Icons.Rounded.AutoStories)
    data object Statistics : FocusXRoute("statistics", "Stats", Icons.Rounded.BarChart)
    data object History : FocusXRoute("history", "History", Icons.Rounded.BarChart)
    data object Settings : FocusXRoute("settings", "Settings", Icons.Rounded.Settings)

    companion object {
        val bottomTabs: List<FocusXRoute>
            get() = listOf(Home, Subjects, Hub, Statistics, Settings)
    }
}
