package com.focusx.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.focusx.app.ui.components.DottedBackground
import com.focusx.app.ui.navigation.FocusXRoute
import com.focusx.app.ui.screens.HistoryScreen
import com.focusx.app.ui.screens.HomeScreen
import com.focusx.app.ui.screens.SettingsScreen
import com.focusx.app.ui.screens.StatisticsScreen
import com.focusx.app.ui.screens.StudyHubScreen
import com.focusx.app.ui.screens.SubjectsScreen
import com.focusx.app.ui.theme.FocusXTheme
import com.focusx.app.ui.theme.FocusXThemeColors
import com.focusx.app.ui.viewmodel.FocusXViewModelFactory
import com.focusx.app.ui.viewmodel.HistoryViewModel
import com.focusx.app.ui.viewmodel.HomeViewModel
import com.focusx.app.ui.viewmodel.SettingsViewModel
import com.focusx.app.ui.viewmodel.StatisticsViewModel
import com.focusx.app.ui.viewmodel.StudyHubViewModel
import com.focusx.app.ui.viewmodel.SubjectsViewModel

class MainActivity : ComponentActivity() {

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* Permission handled gracefully */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as FocusXApplication
        val factory = FocusXViewModelFactory(app)

        setContent {
            val settingsVm: SettingsViewModel = viewModel(factory = factory)
            val settingsState by settingsVm.uiState.collectAsStateWithLifecycle()

            FocusXTheme(themeMode = settingsState.preferences.themeMode) {
                FocusXAppShell(factory = factory, settingsVm = settingsVm)
            }
        }
        requestNotificationPermissionIfNeeded()

    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
}

@Composable
private fun FocusXAppShell(
    factory: FocusXViewModelFactory,
    settingsVm: SettingsViewModel
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: FocusXRoute.Home.route

    val navigateToTab: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    DottedBackground {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                FocusXBottomBar(
                    currentRoute = currentRoute,
                    onSelectRoute = navigateToTab
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(innerPadding)
            ) {
                NavHost(
                    navController = navController,
                    startDestination = FocusXRoute.Home.route
                ) {
                    composable(FocusXRoute.Home.route) {
                        val homeVm: HomeViewModel = viewModel(factory = factory)
                        val state by homeVm.uiState.collectAsStateWithLifecycle()
                        HomeScreen(
                            state = state,
                            onSelectSubject = homeVm::selectSubject,
                            onSwitchMode = homeVm::switchMode,
                            onStartOrResume = homeVm::startOrResume,
                            onPause = homeVm::pause,
                            onReset = homeVm::reset,
                            onSkip = homeVm::skipToNextMode,
                            onNavigateToStats = { navigateToTab(FocusXRoute.Statistics.route) },
                            onNavigateToHistory = { navigateToTab(FocusXRoute.History.route) },
                            onNavigateToSubjects = { navigateToTab(FocusXRoute.Subjects.route) },
                            onNavigateToReminders = { navigateToTab(FocusXRoute.Settings.route) }
                        )
                    }
                    composable(FocusXRoute.Subjects.route) {
                        val subjectsVm: SubjectsViewModel = viewModel(factory = factory)
                        val state by subjectsVm.uiState.collectAsStateWithLifecycle()
                        SubjectsScreen(
                            state = state,
                            onCreateSubject = subjectsVm::createSubject,
                            onUpdateSubject = subjectsVm::updateSubject,
                            onDeleteSubject = subjectsVm::deleteSubject
                        )
                    }
                    composable(FocusXRoute.Hub.route) {
                        val hubVm: StudyHubViewModel = viewModel(factory = factory)
                        val state by hubVm.uiState.collectAsStateWithLifecycle()
                        StudyHubScreen(
                            state = state,
                            onAddChapter = hubVm::addChapter,
                            onAdvanceChapterStage = hubVm::advanceChapterStage,
                            onDeleteChapter = hubVm::deleteChapter,
                            onAddExam = hubVm::addExam,
                            onUpdateExamScore = hubVm::updateExamScore,
                            onDeleteExam = hubVm::deleteExam,
                            onSaveNote = hubVm::saveNote,
                            onDeleteNote = hubVm::deleteNote,
                            onSelectChatChannel = hubVm::selectChatChannel,
                            onSendDoubt = hubVm::sendDoubtMessage,
                            onToggleDoubtSolved = hubVm::toggleDoubtSolved,
                            onDeleteDoubt = hubVm::deleteDoubtMessage
                        )
                    }
                    composable(FocusXRoute.Statistics.route) {
                        val statsVm: StatisticsViewModel = viewModel(factory = factory)
                        val state by statsVm.uiState.collectAsStateWithLifecycle()
                        StatisticsScreen(
                            state = state,
                            onSelectPeriod = statsVm::selectPeriod
                        )
                    }
                    composable(FocusXRoute.History.route) {
                        val historyVm: HistoryViewModel = viewModel(factory = factory)
                        val state by historyVm.uiState.collectAsStateWithLifecycle()
                        HistoryScreen(
                            state = state,
                            onSelectDateFilter = historyVm::setDateFilter,
                            onSelectSubjectFilter = historyVm::setSubjectFilter,
                            onDeleteSession = historyVm::deleteSession
                        )
                    }
                    composable(FocusXRoute.Settings.route) {
                        val state by settingsVm.uiState.collectAsStateWithLifecycle()
                        SettingsScreen(
                            state = state,
                            onUpdateUserName = settingsVm::updateUserName,
                            onUpdateThemeMode = settingsVm::updateThemeMode,
                            onUpdateFocusDuration = settingsVm::updateFocusDuration,
                            onUpdateShortBreakDuration = settingsVm::updateShortBreakDuration,
                            onUpdateLongBreakDuration = settingsVm::updateLongBreakDuration,
                            onUpdateSessionsBeforeLongBreak = settingsVm::updateSessionsBeforeLongBreak,
                            onUpdateDailyGoalMinutes = settingsVm::updateDailyGoalMinutes,
                            onUpdateSoundEnabled = settingsVm::updateSoundEnabled,
                            onUpdateVibrationEnabled = settingsVm::updateVibrationEnabled,
                            onUpdateAutoStartBreaks = settingsVm::updateAutoStartBreaks,
                            onUpdateAutoStartFocus = settingsVm::updateAutoStartFocus,
                            onAddReminder = settingsVm::addReminder,
                            onToggleReminder = settingsVm::toggleReminder,
                            onDeleteReminder = settingsVm::deleteReminder
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FocusXBottomBar(
    currentRoute: String,
    onSelectRoute: (String) -> Unit
) {
    val colors = FocusXThemeColors.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = colors.cardSurface.copy(alpha = 0.96f),
            border = BorderStroke(1.dp, colors.cardBorder),
            shadowElevation = 12.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                FocusXRoute.bottomTabs.forEach { tab ->
                    val selected = currentRoute == tab.route
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                if (selected) colors.mint.copy(alpha = 0.14f) else Color.Transparent
                            )
                            .clickable { onSelectRoute(tab.route) }
                            .padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = tab.label,
                            tint = if (selected) colors.mint else colors.textMuted,
                            modifier = Modifier.size(21.dp)
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected) colors.mint else colors.textMuted
                        )
                    }
                }
            }
        }
    }
}
