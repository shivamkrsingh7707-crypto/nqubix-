package com.focusx.app.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Bottom-navigation destinations.
 *
 * This used to be a sealed class with nested `data object` instances exposed through a
 * companion-object list. On some devices that pattern produced a list containing null
 * entries (see the startup NullPointerException in FocusXBottomBar), which caused the
 * app to close immediately after launch. An enum keeps the route entries in a single
 * well-defined static initializer, so every entry is guaranteed to be non-null.
 */
enum class FocusXRoute(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    Home("home", "Home", Icons.Rounded.Home),
    Subjects("subjects", "Subjects", Icons.Rounded.Book),
    Statistics("statistics", "Stats", Icons.Rounded.BarChart),
    History("history", "History", Icons.Rounded.History),
    Settings("settings", "Settings", Icons.Rounded.Settings);

    companion object {
        val bottomTabs: List<FocusXRoute> get() = FocusXRoute.entries
    }
}
