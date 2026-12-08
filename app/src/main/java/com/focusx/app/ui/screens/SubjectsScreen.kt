package com.focusx.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.focusx.app.data.local.entity.StudySessionEntity
import com.focusx.app.data.local.entity.SubjectEntity
import com.focusx.app.data.model.SubjectSummary
import com.focusx.app.ui.components.FocusXCard
import com.focusx.app.ui.theme.FocusXThemeColors
import com.focusx.app.ui.theme.SubjectSwatchColors
import com.focusx.app.ui.viewmodel.SubjectsUiState
import com.focusx.app.util.DateTimeUtils

@Composable
fun SubjectsScreen(
    state: SubjectsUiState,
    onCreateSubject: (String, Long, Int) -> Unit,
    onUpdateSubject: (SubjectEntity) -> Unit,
    onDeleteSubject: (SubjectEntity) -> Unit
) {
    val colors = FocusXThemeColors.current
    var showEditorDialog by remember { mutableStateOf(false) }
    var editingSubject by remember { mutableStateOf<SubjectEntity?>(null) }
    var inspectingSubjectId by remember { mutableStateOf<Long?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 20.dp,
            end = 20.dp,
            top = 16.dp,
            bottom = 104.dp
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Subjects",
                        style = MaterialTheme.typography.headlineLarge,
                        color = colors.textPrimary
                    )
                    Text(
                        text = "${state.summaries.size} active subjects",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary
                    )
                }

                Button(
                    onClick = {
                        editingSubject = null
                        showEditorDialog = true
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.mint,
                        contentColor = Color(0xFF0E1013)
                    )
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Add", fontWeight = FontWeight.Bold)
                }
            }
        }

        if (state.summaries.isEmpty()) {
            item {
                FocusXCard {
                    Text(
                        text = "No subjects yet",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Tap Add to create your first study subject with a custom color and weekly target.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary
                    )
                }
            }
        } else {
            items(state.summaries, key = { it.id }) { summary ->
                val rawEntity = state.rawSubjects.firstOrNull { it.id == summary.id }
                SubjectItemCard(
                    summary = summary,
                    onClick = { inspectingSubjectId = summary.id },
                    onEdit = {
                        if (rawEntity != null) {
                            editingSubject = rawEntity
                            showEditorDialog = true
                        }
                    },
                    onDelete = {
                        if (rawEntity != null) onDeleteSubject(rawEntity)
                    }
                )
            }
        }
    }

    if (showEditorDialog) {
        SubjectEditorDialog(
            existing = editingSubject,
            onDismiss = { showEditorDialog = false },
            onConfirm = { name, colorHex, targetMins ->
                val existing = editingSubject
                if (existing == null) {
                    onCreateSubject(name, colorHex, targetMins)
                } else {
                    onUpdateSubject(
                        existing.copy(
                            name = name,
                            colorHex = colorHex,
                            weeklyTargetMinutes = targetMins
                        )
                    )
                }
                showEditorDialog = false
            }
        )
    }

    val inspectedSummary = state.summaries.firstOrNull { it.id == inspectingSubjectId }
    if (inspectedSummary != null) {
        val sessions = state.sessionsBySubject[inspectedSummary.id].orEmpty()
        SubjectSessionsDialog(
            summary = inspectedSummary,
            sessions = sessions,
            onDismiss = { inspectingSubjectId = null }
        )
    }
}

@Composable
private fun SubjectItemCard(
    summary: SubjectSummary,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val colors = FocusXThemeColors.current
    val accent = Color(summary.colorHex)
    val progress = if (summary.weeklyTargetMinutes > 0) {
        (summary.weeklyMinutes.toFloat() / summary.weeklyTargetMinutes.toFloat()).coerceIn(0f, 1f)
    } else 0f

    FocusXCard(
        borderColor = accent.copy(alpha = 0.25f),
        onClick = onClick
    ) {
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
                        .size(14.dp)
                        .clip(CircleShape)
                        .background(accent)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = summary.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary
                    )
                    Text(
                        text = "${summary.sessionCount} sessions • Total ${DateTimeUtils.formatDurationMinutes(summary.totalMinutes)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary
                    )
                }
            }

            Row {
                IconButton(onClick = onEdit) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = "Edit",
                        tint = colors.textSecondary,
                        modifier = Modifier.size(19.dp)
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Rounded.Delete,
                        contentDescription = "Delete",
                        tint = colors.coral,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Weekly Target",
                style = MaterialTheme.typography.labelSmall,
                color = colors.textMuted
            )
            Text(
                text = "${DateTimeUtils.formatDurationMinutes(summary.weeklyMinutes)} / ${DateTimeUtils.formatDurationMinutes(summary.weeklyTargetMinutes)}",
                style = MaterialTheme.typography.labelSmall,
                color = accent
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .clip(RoundedCornerShape(50)),
            color = accent,
            trackColor = colors.cardElevated
        )
    }
}

@Composable
private fun SubjectEditorDialog(
    existing: SubjectEntity?,
    onDismiss: () -> Unit,
    onConfirm: (String, Long, Int) -> Unit
) {
    val colors = FocusXThemeColors.current
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var selectedColor by remember { mutableLongStateOf(existing?.colorHex ?: SubjectSwatchColors.first()) }
    var targetHours by remember { mutableFloatStateOf(((existing?.weeklyTargetMinutes ?: 300) / 60f).coerceIn(1f, 30f)) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.cardSurface,
        title = {
            Text(
                text = if (existing == null) "New Subject" else "Edit Subject",
                color = colors.textPrimary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Subject Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = "Accent Color",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.textSecondary
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    SubjectSwatchColors.forEach { swatch ->
                        val isSelected = selectedColor == swatch
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(Color(swatch))
                                .then(
                                    if (isSelected) {
                                        Modifier.border(2.5.dp, Color.White, CircleShape)
                                    } else Modifier
                                )
                                .clickable { selectedColor = swatch }
                        )
                    }
                }

                Column {
                    Text(
                        text = "Weekly Target: ${targetHours.toInt()} hours (${targetHours.toInt() * 60}m)",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.textSecondary
                    )
                    Slider(
                        value = targetHours,
                        onValueChange = { targetHours = it },
                        valueRange = 1f..30f,
                        steps = 28,
                        colors = SliderDefaults.colors(
                            thumbColor = Color(selectedColor),
                            activeTrackColor = Color(selectedColor)
                        )
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(name, selectedColor, targetHours.toInt() * 60) },
                enabled = name.isNotBlank(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(selectedColor),
                    contentColor = Color(0xFF0E1013)
                )
            ) {
                Text(if (existing == null) "Create" else "Save", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = colors.textSecondary)
            }
        }
    )
}

@Composable
private fun SubjectSessionsDialog(
    summary: SubjectSummary,
    sessions: List<StudySessionEntity>,
    onDismiss: () -> Unit
) {
    val colors = FocusXThemeColors.current
    val accent = Color(summary.colorHex)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.cardSurface,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(accent)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(summary.name, color = colors.textPrimary)
            }
        },
        text = {
            if (sessions.isEmpty()) {
                Text(
                    text = "No completed focus sessions recorded for ${summary.name} yet.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
            } else {
                LazyColumn(
                    modifier = Modifier.height(260.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(sessions, key = { it.id }) { session ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = colors.cardElevated,
                            border = BorderStroke(1.dp, colors.cardBorder)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = DateTimeUtils.formatDateKeyReadable(session.dateKey),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = colors.textPrimary
                                    )
                                    Text(
                                        text = DateTimeUtils.formatEpochTime(session.completedAt),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.textMuted
                                    )
                                }
                                Text(
                                    text = DateTimeUtils.formatDurationSeconds(session.actualDurationSeconds),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = accent
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = accent)
            }
        }
    )
}
