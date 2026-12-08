package com.focusx.app.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.focusx.app.data.local.entity.StudySessionEntity
import com.focusx.app.ui.components.FocusXCard
import com.focusx.app.ui.theme.FocusXThemeColors
import com.focusx.app.ui.viewmodel.HistoryDateFilter
import com.focusx.app.ui.viewmodel.HistoryUiState
import com.focusx.app.util.DateTimeUtils

@Composable
fun HistoryScreen(
    state: HistoryUiState,
    onSelectDateFilter: (HistoryDateFilter) -> Unit,
    onSelectSubjectFilter: (Long?) -> Unit,
    onDeleteSession: (StudySessionEntity) -> Unit
) {
    val colors = FocusXThemeColors.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 20.dp,
            end = 20.dp,
            top = 16.dp,
            bottom = 104.dp
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Study History",
                    style = MaterialTheme.typography.headlineLarge,
                    color = colors.textPrimary
                )
                Text(
                    text = "${state.filteredCount} recorded focus sessions",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
            }
        }

        // Daily & Weekly Summaries
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FocusXCard(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Today",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.textSecondary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = DateTimeUtils.formatDurationMinutes(state.todaySummaryMinutes),
                        style = MaterialTheme.typography.headlineMedium,
                        color = colors.mint
                    )
                }
                FocusXCard(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "This Week",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.textSecondary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = DateTimeUtils.formatDurationMinutes(state.weekSummaryMinutes),
                        style = MaterialTheme.typography.headlineMedium,
                        color = colors.cyan
                    )
                }
            }
        }

        // Date Filters
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HistoryDateFilter.entries.forEach { filter ->
                    val selected = state.dateFilter == filter
                    FilterPill(
                        label = filter.label,
                        selected = selected,
                        accent = colors.mint,
                        onClick = { onSelectDateFilter(filter) }
                    )
                }
            }
        }

        // Subject Filters
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterPill(
                    label = "All Subjects",
                    selected = state.selectedSubjectId == null,
                    accent = colors.cyan,
                    onClick = { onSelectSubjectFilter(null) }
                )
                state.subjects.forEach { subject ->
                    FilterPill(
                        label = subject.name,
                        selected = state.selectedSubjectId == subject.id,
                        accent = Color(subject.colorHex),
                        onClick = { onSelectSubjectFilter(subject.id) }
                    )
                }
            }
        }

        if (state.groupedSessions.isEmpty()) {
            item {
                FocusXCard {
                    Text(
                        text = "No sessions found",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Complete a focus session on the Home dashboard or adjust your filters.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary
                    )
                }
            }
        } else {
            state.groupedSessions.forEach { (dateKey, sessions) ->
                item(key = "header_$dateKey") {
                    val dayTotalMins = sessions.sumOf { it.actualDurationSeconds } / 60
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = DateTimeUtils.formatDateKeyReadable(dateKey),
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.textPrimary
                        )
                        Text(
                            text = DateTimeUtils.formatDurationMinutes(dayTotalMins),
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.textMuted
                        )
                    }
                }

                items(sessions, key = { it.id }) { session ->
                    val accent = Color(session.subjectColorSnapshot)
                    FocusXCard(borderColor = accent.copy(alpha = 0.22f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(11.dp)
                                        .clip(CircleShape)
                                        .background(accent)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = session.subjectNameSnapshot,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = colors.textPrimary
                                    )
                                    Text(
                                        text = "${DateTimeUtils.formatEpochTime(session.startedAt)} – ${DateTimeUtils.formatEpochTime(session.completedAt)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.textMuted
                                    )
                                }
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = accent.copy(alpha = 0.14f)
                                ) {
                                    Text(
                                        text = DateTimeUtils.formatDurationSeconds(session.actualDurationSeconds),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = accent,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                IconButton(onClick = { onDeleteSession(session) }) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = "Delete Session",
                                        tint = colors.textMuted,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterPill(
    label: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit
) {
    val colors = FocusXThemeColors.current
    Surface(
        shape = RoundedCornerShape(50),
        color = if (selected) accent.copy(alpha = 0.16f) else colors.cardSurface,
        border = BorderStroke(1.dp, if (selected) accent else colors.cardBorder),
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .clickable { onClick() }
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) accent else colors.textSecondary,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
        )
    }
}
