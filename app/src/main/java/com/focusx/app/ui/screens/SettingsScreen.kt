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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.focusx.app.data.local.entity.ReminderEntity
import com.focusx.app.data.model.ThemeMode
import com.focusx.app.ui.components.FocusXCard
import com.focusx.app.ui.theme.FocusXThemeColors
import com.focusx.app.ui.viewmodel.SettingsUiState
import com.focusx.app.util.DateTimeUtils

@Composable
fun SettingsScreen(
    state: SettingsUiState,
    onUpdateUserName: (String) -> Unit,
    onUpdateThemeMode: (ThemeMode) -> Unit,
    onUpdateFocusDuration: (Int) -> Unit,
    onUpdateShortBreakDuration: (Int) -> Unit,
    onUpdateLongBreakDuration: (Int) -> Unit,
    onUpdateSessionsBeforeLongBreak: (Int) -> Unit,
    onUpdateDailyGoalMinutes: (Int) -> Unit,
    onUpdateSoundEnabled: (Boolean) -> Unit,
    onUpdateVibrationEnabled: (Boolean) -> Unit,
    onUpdateAutoStartBreaks: (Boolean) -> Unit,
    onUpdateAutoStartFocus: (Boolean) -> Unit,
    onAddReminder: (String, Int, Int, Int) -> Unit,
    onToggleReminder: (ReminderEntity, Boolean) -> Unit,
    onDeleteReminder: (ReminderEntity) -> Unit
) {
    val colors = FocusXThemeColors.current
    val prefs = state.preferences
    var showAddReminder by remember { mutableStateOf(false) }
    var showEditName by remember { mutableStateOf(false) }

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
                    text = "Settings",
                    style = MaterialTheme.typography.headlineLarge,
                    color = colors.textPrimary
                )
                Text(
                    text = "Customize timers, appearance, and study alarms",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
            }
        }

        // Profile & Theme
        item {
            FocusXCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Display Name", style = MaterialTheme.typography.labelLarge, color = colors.textSecondary)
                        Text(prefs.userName, style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
                    }
                    TextButton(onClick = { showEditName = true }) {
                        Text("Edit", color = colors.mint)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                Text("Theme", style = MaterialTheme.typography.labelLarge, color = colors.textSecondary)
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ThemeMode.entries.forEach { mode ->
                        val selected = prefs.themeMode == mode
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onUpdateThemeMode(mode) },
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) colors.mint.copy(alpha = 0.16f) else colors.cardElevated,
                            border = BorderStroke(1.dp, if (selected) colors.mint else colors.cardBorder)
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = mode.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) colors.mint else colors.textSecondary
                                )
                            }
                        }
                    }
                }
            }
        }

        // Timer Durations & Daily Goal
        item {
            FocusXCard {
                Text("Timer & Goals", style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
                Spacer(modifier = Modifier.height(14.dp))
                StepperSettingRow(
                    label = "Focus Duration",
                    valueText = "${prefs.focusDurationMinutes} min",
                    accent = colors.mint,
                    onDecrement = { onUpdateFocusDuration(prefs.focusDurationMinutes - 5) },
                    onIncrement = { onUpdateFocusDuration(prefs.focusDurationMinutes + 5) }
                )
                Spacer(modifier = Modifier.height(12.dp))
                StepperSettingRow(
                    label = "Short Break",
                    valueText = "${prefs.shortBreakMinutes} min",
                    accent = colors.yellow,
                    onDecrement = { onUpdateShortBreakDuration(prefs.shortBreakMinutes - 1) },
                    onIncrement = { onUpdateShortBreakDuration(prefs.shortBreakMinutes + 1) }
                )
                Spacer(modifier = Modifier.height(12.dp))
                StepperSettingRow(
                    label = "Long Break",
                    valueText = "${prefs.longBreakMinutes} min",
                    accent = colors.cyan,
                    onDecrement = { onUpdateLongBreakDuration(prefs.longBreakMinutes - 5) },
                    onIncrement = { onUpdateLongBreakDuration(prefs.longBreakMinutes + 5) }
                )
                Spacer(modifier = Modifier.height(12.dp))
                StepperSettingRow(
                    label = "Long Break After",
                    valueText = "${prefs.sessionsBeforeLongBreak} sessions",
                    accent = colors.textPrimary,
                    onDecrement = { onUpdateSessionsBeforeLongBreak(prefs.sessionsBeforeLongBreak - 1) },
                    onIncrement = { onUpdateSessionsBeforeLongBreak(prefs.sessionsBeforeLongBreak + 1) }
                )
                Spacer(modifier = Modifier.height(12.dp))
                StepperSettingRow(
                    label = "Daily Study Goal",
                    valueText = DateTimeUtils.formatDurationMinutes(prefs.dailyGoalMinutes),
                    accent = colors.mint,
                    onDecrement = { onUpdateDailyGoalMinutes(prefs.dailyGoalMinutes - 15) },
                    onIncrement = { onUpdateDailyGoalMinutes(prefs.dailyGoalMinutes + 15) }
                )
            }
        }

        // Automation & Feedback
        item {
            FocusXCard {
                Text("Behavior & Alerts", style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
                Spacer(modifier = Modifier.height(10.dp))
                ToggleSettingRow(
                    title = "Sound Alerts",
                    subtitle = "Play chime when a session ends",
                    checked = prefs.soundEnabled,
                    accent = colors.mint,
                    onCheckedChange = onUpdateSoundEnabled
                )
                ToggleSettingRow(
                    title = "Haptic Vibration",
                    subtitle = "Vibrate on timer actions and completion",
                    checked = prefs.vibrationEnabled,
                    accent = colors.cyan,
                    onCheckedChange = onUpdateVibrationEnabled
                )
                ToggleSettingRow(
                    title = "Auto-start Breaks",
                    subtitle = "Automatically begin break after focus",
                    checked = prefs.autoStartBreaks,
                    accent = colors.yellow,
                    onCheckedChange = onUpdateAutoStartBreaks
                )
                ToggleSettingRow(
                    title = "Auto-start Focus",
                    subtitle = "Automatically begin focus after break",
                    checked = prefs.autoStartFocus,
                    accent = colors.coral,
                    onCheckedChange = onUpdateAutoStartFocus
                )
            }
        }

        // Study Reminders & Alarms
        item {
            FocusXCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Alarm,
                            contentDescription = null,
                            tint = colors.coral,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Study Reminders",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.textPrimary
                        )
                    }
                    Button(
                        onClick = { showAddReminder = true },
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.coral.copy(alpha = 0.16f),
                            contentColor = colors.coral
                        )
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("New", style = MaterialTheme.typography.labelLarge)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (state.reminders.isEmpty()) {
                    Text(
                        text = "No reminders scheduled. Add a daily study alarm to stay consistent.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textMuted
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        state.reminders.forEach { reminder ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = colors.cardElevated,
                                border = BorderStroke(1.dp, colors.cardBorder)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = DateTimeUtils.formatReminderTime(reminder.hour, reminder.minute),
                                            style = MaterialTheme.typography.titleMedium,
                                            color = colors.textPrimary
                                        )
                                        Text(
                                            text = "${reminder.title} • ${formatDaysMask(reminder.daysOfWeekMask)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.textSecondary
                                        )
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Switch(
                                            checked = reminder.isEnabled,
                                            onCheckedChange = { onToggleReminder(reminder, it) },
                                            colors = SwitchDefaults.colors(
                                                checkedThumbColor = Color(0xFF0E1013),
                                                checkedTrackColor = colors.mint
                                            )
                                        )
                                        IconButton(onClick = { onDeleteReminder(reminder) }) {
                                            Icon(
                                                imageVector = Icons.Rounded.Delete,
                                                contentDescription = "Delete Reminder",
                                                tint = colors.coral,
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
    }

    if (showEditName) {
        var nameInput by remember { mutableStateOf(prefs.userName) }
        AlertDialog(
            onDismissRequest = { showEditName = false },
            containerColor = colors.cardSurface,
            title = { Text("Display Name", color = colors.textPrimary) },
            text = {
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { nameInput = it },
                    singleLine = true,
                    label = { Text("Your Name") }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateUserName(nameInput)
                        showEditName = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.mint,
                        contentColor = Color(0xFF0E1013)
                    )
                ) {
                    Text("Save", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditName = false }) {
                    Text("Cancel", color = colors.textSecondary)
                }
            }
        )
    }

    if (showAddReminder) {
        AddReminderDialog(
            onDismiss = { showAddReminder = false },
            onConfirm = { title, hour, minute, mask ->
                onAddReminder(title, hour, minute, mask)
                showAddReminder = false
            }
        )
    }
}

@Composable
private fun StepperSettingRow(
    label: String,
    valueText: String,
    accent: Color,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit
) {
    val colors = FocusXThemeColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = colors.textPrimary
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
                shape = CircleShape,
                color = colors.cardElevated,
                border = BorderStroke(1.dp, colors.cardBorder),
                modifier = Modifier.size(32.dp)
            ) {
                IconButton(onClick = onDecrement) {
                    Icon(
                        imageVector = Icons.Rounded.Remove,
                        contentDescription = "Decrease",
                        tint = colors.textSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Text(
                text = valueText,
                style = MaterialTheme.typography.labelLarge,
                color = accent,
                modifier = Modifier.padding(horizontal = 12.dp)
            )
            Surface(
                shape = CircleShape,
                color = colors.cardElevated,
                border = BorderStroke(1.dp, colors.cardBorder),
                modifier = Modifier.size(32.dp)
            ) {
                IconButton(onClick = onIncrement) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Increase",
                        tint = colors.textSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ToggleSettingRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    accent: Color,
    onCheckedChange: (Boolean) -> Unit
) {
    val colors = FocusXThemeColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.bodyLarge, color = colors.textPrimary)
            Text(text = subtitle, style = MaterialTheme.typography.labelSmall, color = colors.textMuted)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color(0xFF0E1013),
                checkedTrackColor = accent
            )
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddReminderDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, Int, Int, Int) -> Unit
) {
    val colors = FocusXThemeColors.current
    var title by remember { mutableStateOf("Deep Study Session") }
    val timeState = rememberTimePickerState(initialHour = 19, initialMinute = 0, is24Hour = false)
    var daysMask by remember { mutableIntStateOf(0b1111111) }
    val dayLabels = listOf("M", "T", "W", "T", "F", "S", "S")

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.cardSurface,
        title = { Text("New Study Reminder", color = colors.textPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Reminder Label") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                TimePicker(state = timeState)
                Text("Repeat Days", style = MaterialTheme.typography.labelLarge, color = colors.textSecondary)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    dayLabels.forEachIndexed { index, label ->
                        val bit = 1 shl index
                        val active = (daysMask and bit) != 0
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(if (active) colors.mint else colors.cardElevated)
                                .clickable {
                                    daysMask = if (active) (daysMask and bit.inv()) else (daysMask or bit)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (active) Color(0xFF0E1013) else colors.textSecondary
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val safeMask = if (daysMask == 0) 0b1111111 else daysMask
                    onConfirm(title, timeState.hour, timeState.minute, safeMask)
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.mint,
                    contentColor = Color(0xFF0E1013)
                )
            ) {
                Text("Schedule", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = colors.textSecondary)
            }
        }
    )
}

private fun formatDaysMask(mask: Int): String {
    if (mask == 0b1111111 || mask == 0) return "Every day"
    if (mask == 0b0011111) return "Weekdays"
    if (mask == 0b1100000) return "Weekends"
    val names = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    return names.filterIndexed { index, _ -> (mask and (1 shl index)) != 0 }.joinToString(", ")
}
