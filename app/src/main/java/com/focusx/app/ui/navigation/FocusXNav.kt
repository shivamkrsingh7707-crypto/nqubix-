package com.focusx.app.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Navigation destinations.
 *
 * This used to be a sealed class whose companion object built the tab list eagerly while
 * the class itself was still initializing. That left null entries in the list, so reading
 * `tab.route` during the first composition threw a NullPointerException and Android closed
 * the app immediately after launch. An enum initializes every entry in one well-defined
 * static initializer, so entries are always fully constructed and non-null.
 */
enum class FocusXRoute(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    Home("home", "Home", Icons.Rounded.Home),
    Subjects("subjects", "Subjects", Icons.Rounded.Book),
    Hub("hub", "Hub", Icons.Rounded.AutoStories),
    Statistics("statistics", "Stats", Icons.Rounded.BarChart),
    History("history", "History", Icons.Rounded.BarChart),
    Settings("settings", "Settings", Icons.Rounded.Settings);

    companion object {
        /** Tabs shown in the bottom bar (History is opened from the Home screen). */
        val bottomTabs: List<FocusXRoute>
            get() = listOf(Home, Subjects, Hub, Statistics, Settings)
    }
}
