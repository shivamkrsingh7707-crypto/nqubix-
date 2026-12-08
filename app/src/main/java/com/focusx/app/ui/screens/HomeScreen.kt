package com.focusx.app.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.focusx.app.data.model.TimerMode
import com.focusx.app.data.model.TimerStatus
import com.focusx.app.ui.components.CircularTimerRing
import com.focusx.app.ui.components.FocusXCard
import com.focusx.app.ui.components.StatMetricCard
import com.focusx.app.ui.theme.FocusXThemeColors
import com.focusx.app.ui.viewmodel.HomeUiState
import com.focusx.app.util.DateTimeUtils
import java.time.LocalTime

@Composable
fun HomeScreen(
    state: HomeUiState,
    onSelectSubject: (com.focusx.app.data.local.entity.SubjectEntity?) -> Unit,
    onSwitchMode: (TimerMode) -> Unit,
    onStartOrResume: () -> Unit,
    onPause: () -> Unit,
    onReset: () -> Unit,
    onSkip: () -> Unit,
    onNavigateToStats: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onNavigateToSubjects: () -> Unit,
    onNavigateToReminders: () -> Unit
) {
    val colors = FocusXThemeColors.current
    val timer = state.timerState
    val prefs = state.preferences

    val modeAccent by animateColorAsState(
        targetValue = when (timer.mode) {
            TimerMode.FOCUS -> colors.mint
            TimerMode.SHORT_BREAK -> colors.yellow
            TimerMode.LONG_BREAK -> colors.cyan
        },
        label = "mode_accent"
    )

    val greeting = when (LocalTime.now().hour) {
        in 5..11 -> "Good morning"
        in 12..16 -> "Good afternoon"
        else -> "Good evening"
    }

    val selectedSubject = state.subjects.firstOrNull { it.id == timer.selectedSubjectId }
    val goalProgress = if (prefs.dailyGoalMinutes > 0) {
        (state.todayFocusMinutes.toFloat() / prefs.dailyGoalMinutes.toFloat()).coerceIn(0f, 1f)
    } else 0f

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 16.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header: Welcome + Date + Streak pill
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = DateTimeUtils.todayDisplayDate(),
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.textMuted
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "$greeting, ${prefs.userName}",
                    style = MaterialTheme.typography.headlineLarge,
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Surface(
                shape = RoundedCornerShape(50),
                color = colors.yellow.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, colors.yellow.copy(alpha = 0.35f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocalFireDepartment,
                        contentDescription = "Streak",
                        tint = colors.yellow,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "${state.currentStreak}d streak",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.yellow
                    )
                }
            }
        }

        // Mode Switcher Pill
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = colors.cardSurface,
            border = BorderStroke(1.dp, colors.cardBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                TimerMode.entries.forEach { mode ->
                    val selected = timer.mode == mode
                    val pillColor = when (mode) {
                        TimerMode.FOCUS -> colors.mint
                        TimerMode.SHORT_BREAK -> colors.yellow
                        TimerMode.LONG_BREAK -> colors.cyan
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (selected) pillColor.copy(alpha = 0.16f) else Color.Transparent
                            )
                            .clickable(enabled = timer.status != TimerStatus.RUNNING) {
                                onSwitchMode(mode)
                            }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = mode.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) pillColor else colors.textSecondary
                        )
                    }
                }
            }
        }

        // Hero Pomodoro Timer Card
        FocusXCard(
            borderColor = modeAccent.copy(alpha = if (timer.status == TimerStatus.RUNNING) 0.45f else 0.18f)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Subject Chips Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val isGeneral = timer.selectedSubjectId == null
                    SubjectChip(
                        label = "General",
                        dotColor = colors.mint,
                        selected = isGeneral,
                        onClick = { onSelectSubject(null) }
                    )
                    state.subjects.forEach { subject ->
                        SubjectChip(
                            label = subject.name,
                            dotColor = Color(subject.colorHex),
                            selected = timer.selectedSubjectId == subject.id,
                            onClick = { onSelectSubject(subject) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                CircularTimerRing(
                    progress = timer.progress,
                    accentColor = modeAccent,
                    timeText = DateTimeUtils.formatCountdown(timer.remainingSeconds),
                    subtitleText = when {
                        timer.status == TimerStatus.RUNNING ->
                            if (timer.mode == TimerMode.FOCUS) {
                                selectedSubject?.name ?: "Deep Focus"
                            } else "Recharge"
                        timer.status == TimerStatus.PAUSED -> "Paused"
                        else -> "Ready • ${timer.mode.label}"
                    },
                    isRunning = timer.status == TimerStatus.RUNNING
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Cycle indicator dots
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val totalCycles = prefs.sessionsBeforeLongBreak
                    for (i in 0 until totalCycles) {
                        val filled = i < timer.completedCyclesInRound
                        Box(
                            modifier = Modifier
                                .size(if (filled) 9.dp else 7.dp)
                                .clip(CircleShape)
                                .background(
                                    if (filled) modeAccent else colors.cardBorder
                                )
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Round ${timer.completedCyclesInRound}/${prefs.sessionsBeforeLongBreak}",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textMuted
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Controls: Reset, Start/Pause/Resume, Skip
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = colors.cardElevated,
                        border = BorderStroke(1.dp, colors.cardBorder)
                    ) {
                        IconButton(onClick = onReset) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = "Reset Timer",
                                tint = colors.textSecondary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(18.dp))

                    Button(
                        onClick = {
                            if (timer.status == TimerStatus.RUNNING) onPause() else onStartOrResume()
                        },
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = modeAccent,
                            contentColor = Color(0xFF0E1013)
                        ),
                        contentPadding = PaddingValues(horizontal = 32.dp, vertical = 14.dp)
                    ) {
                        Icon(
                            imageVector = if (timer.status == TimerStatus.RUNNING) {
                                Icons.Rounded.Pause
                            } else {
                                Icons.Rounded.PlayArrow
                            },
                            contentDescription = null,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = when (timer.status) {
                                TimerStatus.IDLE -> "Start"
                                TimerStatus.RUNNING -> "Pause"
                                TimerStatus.PAUSED -> "Resume"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.width(18.dp))

                    Surface(
                        shape = CircleShape,
                        color = colors.cardElevated,
                        border = BorderStroke(1.dp, colors.cardBorder)
                    ) {
                        IconButton(onClick = onSkip) {
                            Icon(
                                imageVector = Icons.Rounded.SkipNext,
                                contentDescription = "Skip Mode",
                                tint = colors.textSecondary
                            )
                        }
                    }
                }
            }
        }

        // Daily Goal Progress Card
        FocusXCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Bolt,
                        contentDescription = null,
                        tint = colors.mint,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Daily Focus Goal",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary
                    )
                }
                Text(
                    text = "${(goalProgress * 100).toInt()}%",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.mint
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { goalProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(50)),
                color = colors.mint,
                trackColor = colors.cardElevated
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "${DateTimeUtils.formatDurationMinutes(state.todayFocusMinutes)} of ${DateTimeUtils.formatDurationMinutes(prefs.dailyGoalMinutes)} completed today",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary
            )
        }

        // Today's Metrics Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatMetricCard(
                title = "Today's Focus",
                value = DateTimeUtils.formatDurationMinutes(state.todayFocusMinutes),
                subtitle = "Active study time",
                icon = Icons.Rounded.Timer,
                accentColor = colors.mint,
                modifier = Modifier.weight(1f),
                onClick = onNavigateToStats
            )
            StatMetricCard(
                title = "Sessions",
                value = "${state.todayCompletedSessions}",
                subtitle = "Completed today",
                icon = Icons.Rounded.CheckCircle,
                accentColor = colors.cyan,
                modifier = Modifier.weight(1f),
                onClick = onNavigateToHistory
            )
        }

        // Quick Navigation Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            QuickNavChip(
                label = "Subjects",
                icon = Icons.Rounded.Bolt,
                accent = colors.mint,
                modifier = Modifier.weight(1f),
                onClick = onNavigateToSubjects
            )
            QuickNavChip(
                label = "Analytics",
                icon = Icons.Rounded.BarChart,
                accent = colors.cyan,
                modifier = Modifier.weight(1f),
                onClick = onNavigateToStats
            )
            QuickNavChip(
                label = "History",
                icon = Icons.Rounded.History,
                accent = colors.yellow,
                modifier = Modifier.weight(1f),
                onClick = onNavigateToHistory
            )
            QuickNavChip(
                label = "Alarms",
                icon = Icons.Rounded.Alarm,
                accent = colors.coral,
                modifier = Modifier.weight(1f),
                onClick = onNavigateToReminders
            )
        }
    }
}

@Composable
private fun SubjectChip(
    label: String,
    dotColor: Color,
    selected: Boolean,
    onClick: () -> Unit
) {
    val colors = FocusXThemeColors.current
    Surface(
        shape = RoundedCornerShape(50),
        color = if (selected) dotColor.copy(alpha = 0.16f) else colors.cardElevated,
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) dotColor.copy(alpha = 0.65f) else colors.cardBorder
        ),
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) colors.textPrimary else colors.textSecondary,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun QuickNavChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val colors = FocusXThemeColors.current
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(14.dp),
        color = colors.cardSurface,
        border = BorderStroke(1.dp, colors.cardBorder)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = accent,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = colors.textSecondary,
                maxLines = 1
            )
        }
    }
}
