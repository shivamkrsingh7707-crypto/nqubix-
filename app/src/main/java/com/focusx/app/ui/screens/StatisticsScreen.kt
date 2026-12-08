package com.focusx.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.focusx.app.data.model.StatsPeriod
import com.focusx.app.ui.components.FocusXCard
import com.focusx.app.ui.components.StatMetricCard
import com.focusx.app.ui.components.SubjectDonutChart
import com.focusx.app.ui.components.WeeklyBarChart
import com.focusx.app.ui.theme.FocusXThemeColors
import com.focusx.app.ui.viewmodel.StatisticsUiState
import com.focusx.app.util.DateTimeUtils

@Composable
fun StatisticsScreen(
    state: StatisticsUiState,
    onSelectPeriod: (StatsPeriod) -> Unit
) {
    val colors = FocusXThemeColors.current
    val goalProgress = if (state.dailyGoalMinutes > 0) {
        (state.todayMinutes.toFloat() / state.dailyGoalMinutes.toFloat()).coerceIn(0f, 1f)
    } else 0f

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 20.dp,
            end = 20.dp,
            top = 16.dp,
            bottom = 104.dp
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Statistics",
                    style = MaterialTheme.typography.headlineLarge,
                    color = colors.textPrimary
                )
                Text(
                    text = "Track your focus consistency and subject balance",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
            }
        }

        // Period Selector
        item {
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
                    StatsPeriod.entries.forEach { period ->
                        val selected = state.selectedPeriod == period
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (selected) colors.cyan.copy(alpha = 0.18f) else Color.Transparent
                                )
                                .clickable { onSelectPeriod(period) }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = period.label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) colors.cyan else colors.textSecondary
                            )
                        }
                    }
                }
            }
        }

        // 2x2 KPI Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatMetricCard(
                        title = "Focus Time",
                        value = DateTimeUtils.formatDurationMinutes(state.totalFocusMinutes),
                        subtitle = "${state.selectedPeriod.label} total",
                        icon = Icons.Rounded.Timer,
                        accentColor = colors.mint,
                        modifier = Modifier.weight(1f)
                    )
                    StatMetricCard(
                        title = "Sessions",
                        value = "${state.completedSessions}",
                        subtitle = "Avg ${state.averageSessionMinutes}m/session",
                        icon = Icons.Rounded.CheckCircle,
                        accentColor = colors.cyan,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatMetricCard(
                        title = "Current Streak",
                        value = "${state.currentStreak} days",
                        subtitle = "Consecutive study days",
                        icon = Icons.Rounded.LocalFireDepartment,
                        accentColor = colors.yellow,
                        modifier = Modifier.weight(1f)
                    )
                    StatMetricCard(
                        title = "Best Streak",
                        value = "${state.bestStreak} days",
                        subtitle = "All-time record",
                        icon = Icons.Rounded.EmojiEvents,
                        accentColor = colors.coral,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Daily Goal Progress
        item {
            FocusXCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Today's Goal Progress",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary
                    )
                    Text(
                        text = "${DateTimeUtils.formatDurationMinutes(state.todayMinutes)} / ${DateTimeUtils.formatDurationMinutes(state.dailyGoalMinutes)}",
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
            }
        }

        // Weekly Bar Chart
        item {
            FocusXCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Last 7 Days",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary
                    )
                    Text(
                        text = "Dashed = Daily Goal",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.yellow
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                WeeklyBarChart(
                    points = state.weeklyPoints,
                    dailyGoalMinutes = state.dailyGoalMinutes,
                    accentColor = colors.cyan
                )
            }
        }

        // Subject Distribution
        item {
            FocusXCard {
                Text(
                    text = "Subject Distribution (${state.selectedPeriod.label})",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary
                )
                Spacer(modifier = Modifier.height(14.dp))
                SubjectDonutChart(
                    items = state.subjectDistribution,
                    totalMinutes = state.totalFocusMinutes
                )
            }
        }
    }
}
