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
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.StickyNote2
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.focusx.app.data.local.entity.ChapterEntity
import com.focusx.app.data.local.entity.DoubtMessageEntity
import com.focusx.app.data.local.entity.ExamEntity
import com.focusx.app.data.local.entity.NoteEntity
import com.focusx.app.data.local.entity.SubjectEntity
import com.focusx.app.data.model.ChapterStage
import com.focusx.app.ui.components.FocusXCard
import com.focusx.app.ui.theme.FocusXThemeColors
import com.focusx.app.ui.viewmodel.StudyHubUiState
import com.focusx.app.util.DateTimeUtils
import java.time.LocalDate
import java.time.temporal.ChronoUnit

enum class HubSection(val label: String) {
    CHAPTERS("Chapters"),
    EXAMS("Exams"),
    NOTES("Notes"),
    DOUBTS("Doubt Chat")
}

@Composable
fun StudyHubScreen(
    state: StudyHubUiState,
    onAddChapter: (Long, String, Boolean) -> Unit,
    onAdvanceChapterStage: (ChapterEntity) -> Unit,
    onDeleteChapter: (ChapterEntity) -> Unit,
    onAddExam: (String, SubjectEntity?, String, Int) -> Unit,
    onUpdateExamScore: (ExamEntity, Int) -> Unit,
    onDeleteExam: (ExamEntity) -> Unit,
    onSaveNote: (NoteEntity?, SubjectEntity?, String, String, String) -> Unit,
    onDeleteNote: (NoteEntity) -> Unit,
    onSendDoubt: (String, String, String) -> Unit,
    onToggleDoubtSolved: (DoubtMessageEntity) -> Unit,
    onDeleteDoubt: (DoubtMessageEntity) -> Unit
) {
    val colors = FocusXThemeColors.current
    var activeSection by remember { mutableStateOf(HubSection.CHAPTERS) }
    var selectedSubjectId by remember(state.subjects) {
        mutableStateOf(state.subjects.firstOrNull()?.id)
    }

    var showAddChapter by remember { mutableStateOf(false) }
    var showAddExam by remember { mutableStateOf(false) }
    var editingNote by remember { mutableStateOf<NoteEntity?>(null) }
    var showNoteEditor by remember { mutableStateOf(false) }

    var chatChannel by remember { mutableStateOf("Mathematics") }
    var chatInput by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 16.dp)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Study Hub",
                    style = MaterialTheme.typography.headlineLarge,
                    color = colors.textPrimary
                )
                Text(
                    text = "Chapters, exams, private notes & doubt chat",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
            }

            if (activeSection != HubSection.DOUBTS) {
                Button(
                    onClick = {
                        when (activeSection) {
                            HubSection.CHAPTERS -> showAddChapter = true
                            HubSection.EXAMS -> showAddExam = true
                            HubSection.NOTES -> {
                                editingNote = null
                                showNoteEditor = true
                            }
                            HubSection.DOUBTS -> Unit
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.mint,
                        contentColor = Color(0xFF0E1013)
                    )
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add", fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Section Tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            HubSection.entries.forEach { section ->
                val selected = activeSection == section
                val accent = when (section) {
                    HubSection.CHAPTERS -> colors.mint
                    HubSection.EXAMS -> colors.yellow
                    HubSection.NOTES -> colors.cyan
                    HubSection.DOUBTS -> colors.coral
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (selected) accent.copy(alpha = 0.16f) else colors.cardSurface,
                    border = BorderStroke(1.dp, if (selected) accent else colors.cardBorder),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable { activeSection = section }
                ) {
                    Text(
                        text = section.label,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (selected) accent else colors.textSecondary,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        when (activeSection) {
            HubSection.CHAPTERS -> {
                val filteredChapters = state.chapters.filter {
                    selectedSubjectId == null || it.subjectId == selectedSubjectId
                }
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 104.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            state.subjects.forEach { subj ->
                                val sel = selectedSubjectId == subj.id
                                val col = Color(subj.colorHex)
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (sel) col.copy(alpha = 0.16f) else colors.cardElevated,
                                    border = BorderStroke(1.dp, if (sel) col else colors.cardBorder),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .clickable { selectedSubjectId = subj.id }
                                ) {
                                    Text(
                                        text = subj.name,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (sel) colors.textPrimary else colors.textSecondary,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Funnel summary
                    item {
                        val avgMastery = if (filteredChapters.isEmpty()) 0f else {
                            filteredChapters.map {
                                runCatching { ChapterStage.valueOf(it.stage).weight }.getOrDefault(0.2f)
                            }.average().toFloat()
                        }
                        FocusXCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Chapter Mastery", style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
                                Text("${(avgMastery * 100).toInt()}%", style = MaterialTheme.typography.labelLarge, color = colors.mint)
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = { avgMastery },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(50)),
                                color = colors.mint,
                                trackColor = colors.cardElevated
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Tap a stage badge to advance: Read → Note → Practice → Revise → Done",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.textMuted
                            )
                        }
                    }

                    items(filteredChapters, key = { it.id }) { chapter ->
                        val stage = runCatching { ChapterStage.valueOf(chapter.stage) }.getOrDefault(ChapterStage.READ)
                        val stageColor = when (stage) {
                            ChapterStage.READ -> colors.textSecondary
                            ChapterStage.NOTE -> colors.cyan
                            ChapterStage.PRACTICE -> colors.yellow
                            ChapterStage.REVISE -> colors.coral
                            ChapterStage.DONE -> colors.mint
                        }
                        FocusXCard(borderColor = stageColor.copy(alpha = 0.28f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.MenuBook,
                                        contentDescription = null,
                                        tint = stageColor,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = chapter.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = colors.textPrimary
                                        )
                                        if (chapter.isHighPriority) {
                                            Text(
                                                text = "High Priority",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = colors.coral
                                            )
                                        }
                                    }
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = stageColor.copy(alpha = 0.16f),
                                        border = BorderStroke(1.dp, stageColor.copy(alpha = 0.5f)),
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .clickable { onAdvanceChapterStage(chapter) }
                                    ) {
                                        Text(
                                            text = stage.label,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = stageColor,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                        )
                                    }
                                    IconButton(onClick = { onDeleteChapter(chapter) }) {
                                        Icon(
                                            imageVector = Icons.Rounded.DeleteOutline,
                                            contentDescription = "Delete",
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

            HubSection.EXAMS -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 104.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (state.exams.isEmpty()) {
                        item {
                            FocusXCard {
                                Text("No exams added", style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    "Tap Add to schedule an upcoming exam and track readiness & mock scores.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.textSecondary
                                )
                            }
                        }
                    } else {
                        items(state.exams, key = { it.id }) { exam ->
                            val daysLeft = runCatching {
                                ChronoUnit.DAYS.between(LocalDate.now(), LocalDate.parse(exam.examDateKey))
                            }.getOrDefault(0L)
                            val accent = Color(exam.subjectColorSnapshot)
                            val linkedChapters = state.chapters.filter { it.subjectId == exam.subjectId }
                            val readiness = if (linkedChapters.isEmpty()) 0f else {
                                linkedChapters.map {
                                    runCatching { ChapterStage.valueOf(it.stage).weight }.getOrDefault(0.2f)
                                }.average().toFloat()
                            }

                            FocusXCard(borderColor = accent.copy(alpha = 0.28f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                        Icon(Icons.Rounded.Event, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            Text(exam.title, style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
                                            Text(
                                                "${exam.subjectNameSnapshot} • ${exam.examDateKey}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = colors.textSecondary
                                            )
                                        }
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = colors.yellow.copy(alpha = 0.16f)
                                        ) {
                                            Text(
                                                text = if (daysLeft >= 0) "${daysLeft}d left" else "Past",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = colors.yellow,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                        IconButton(onClick = { onDeleteExam(exam) }) {
                                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete", tint = colors.textMuted, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Syllabus Readiness", style = MaterialTheme.typography.labelSmall, color = colors.textMuted)
                                    Text("${(readiness * 100).toInt()}% • Target ${exam.targetScore}%", style = MaterialTheme.typography.labelSmall, color = accent)
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                LinearProgressIndicator(
                                    progress = { readiness },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(7.dp)
                                        .clip(RoundedCornerShape(50)),
                                    color = accent,
                                    trackColor = colors.cardElevated
                                )
                            }
                        }
                    }
                }
            }

            HubSection.NOTES -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 104.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (state.notes.isEmpty()) {
                        item {
                            FocusXCard {
                                Text("No private notes yet", style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    "Save formulas, summaries, or mistake logs privately on your device.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.textSecondary
                                )
                            }
                        }
                    } else {
                        items(state.notes, key = { it.id }) { note ->
                            val accent = Color(note.subjectColorSnapshot)
                            FocusXCard(
                                borderColor = accent.copy(alpha = 0.25f),
                                onClick = {
                                    editingNote = note
                                    showNoteEditor = true
                                }
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                        Icon(Icons.Rounded.StickyNote2, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(note.title, style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Surface(shape = RoundedCornerShape(50), color = accent.copy(alpha = 0.14f)) {
                                            Text(
                                                text = note.tag,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = accent,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                        IconButton(onClick = { onDeleteNote(note) }) {
                                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete", tint = colors.textMuted, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                                if (note.content.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = note.content,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = colors.textSecondary,
                                        maxLines = 3
                                    )
                                }
                            }
                        }
                    }
                }
            }

            HubSection.DOUBTS -> {
                val channels = listOf("Mathematics", "Computer Science", "Physics", "General")
                val channelMsgs = state.messages.filter { it.channel == chatChannel }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = 88.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        channels.forEach { ch ->
                            val sel = chatChannel == ch
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (sel) colors.coral.copy(alpha = 0.16f) else colors.cardElevated,
                                border = BorderStroke(1.dp, if (sel) colors.coral else colors.cardBorder),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable { chatChannel = ch }
                            ) {
                                Text(
                                    text = "#$ch",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (sel) colors.coral else colors.textSecondary,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(channelMsgs, key = { it.id }) { msg ->
                            FocusXCard(
                                borderColor = if (msg.isSolved) colors.mint.copy(alpha = 0.4f) else colors.cardBorder
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Rounded.Forum, contentDescription = null, tint = colors.cyan, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = msg.authorName,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (msg.isMe) colors.mint else colors.cyan
                                        )
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = if (msg.isSolved) colors.mint.copy(alpha = 0.16f) else colors.cardElevated,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(50))
                                                .clickable { onToggleDoubtSolved(msg) }
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.CheckCircle,
                                                    contentDescription = null,
                                                    tint = if (msg.isSolved) colors.mint else colors.textMuted,
                                                    modifier = Modifier.size(13.dp)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    text = if (msg.isSolved) "Solved" else "Open",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = if (msg.isSolved) colors.mint else colors.textMuted
                                                )
                                            }
                                        }
                                        if (msg.isMe) {
                                            IconButton(onClick = { onDeleteDoubt(msg) }, modifier = Modifier.size(28.dp)) {
                                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete", tint = colors.textMuted, modifier = Modifier.size(16.dp))
                                            }
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(msg.message, style = MaterialTheme.typography.bodyLarge, color = colors.textPrimary)
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = chatInput,
                            onValueChange = { chatInput = it },
                            placeholder = { Text("Ask a doubt or share a tip...") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = CircleShape,
                            color = colors.mint,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable {
                                    if (chatInput.isNotBlank()) {
                                        onSendDoubt(chatChannel, state.userName, chatInput)
                                        chatInput = ""
                                    }
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send", tint = Color(0xFF0E1013))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddChapter) {
        var title by remember { mutableStateOf("") }
        var highPriority by remember { mutableStateOf(false) }
        val targetSubjId = selectedSubjectId ?: state.subjects.firstOrNull()?.id ?: 1L
        AlertDialog(
            onDismissRequest = { showAddChapter = false },
            containerColor = colors.cardSurface,
            title = { Text("Add Chapter", color = colors.textPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Chapter Title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (highPriority) colors.coral.copy(alpha = 0.16f) else colors.cardElevated,
                        border = BorderStroke(1.dp, if (highPriority) colors.coral else colors.cardBorder),
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { highPriority = !highPriority }
                    ) {
                        Text(
                            text = if (highPriority) "Priority: High (Exam Focus)" else "Priority: Normal (Tap to toggle)",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (highPriority) colors.coral else colors.textSecondary,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onAddChapter(targetSubjId, title, highPriority)
                        showAddChapter = false
                    },
                    enabled = title.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = colors.mint, contentColor = Color(0xFF0E1013))
                ) { Text("Add", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showAddChapter = false }) { Text("Cancel", color = colors.textSecondary) }
            }
        )
    }

    if (showAddExam) {
        var title by remember { mutableStateOf("") }
        var daysOut by remember { mutableIntStateOf(14) }
        var targetScore by remember { mutableIntStateOf(90) }
        val subj = state.subjects.firstOrNull { it.id == selectedSubjectId } ?: state.subjects.firstOrNull()

        AlertDialog(
            onDismissRequest = { showAddExam = false },
            containerColor = colors.cardSurface,
            title = { Text("Add Exam", color = colors.textPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Exam Name (e.g., Mid-Term)") },
                        singleLine = true
                    )
                    Text("Exam in $daysOut days (${DateTimeUtils.dateKeyFor(LocalDate.now().plusDays(daysOut.toLong()))})", color = colors.textSecondary)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(7, 14, 30, 60).forEach { d ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (daysOut == d) colors.yellow.copy(alpha = 0.2f) else colors.cardElevated,
                                modifier = Modifier.clickable { daysOut = d }
                            ) {
                                Text("${d}d", color = if (daysOut == d) colors.yellow else colors.textSecondary, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val dateKey = DateTimeUtils.dateKeyFor(LocalDate.now().plusDays(daysOut.toLong()))
                        onAddExam(title, subj, dateKey, targetScore)
                        showAddExam = false
                    },
                    enabled = title.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = colors.yellow, contentColor = Color(0xFF0E1013))
                ) { Text("Save", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showAddExam = false }) { Text("Cancel", color = colors.textSecondary) }
            }
        )
    }

    if (showNoteEditor) {
        var title by remember { mutableStateOf(editingNote?.title ?: "") }
        var content by remember { mutableStateOf(editingNote?.content ?: "") }
        var tag by remember { mutableStateOf(editingNote?.tag ?: "Summary") }
        val subj = state.subjects.firstOrNull { it.id == selectedSubjectId } ?: state.subjects.firstOrNull()

        AlertDialog(
            onDismissRequest = { showNoteEditor = false },
            containerColor = colors.cardSurface,
            title = { Text(if (editingNote == null) "New Private Note" else "Edit Note", color = colors.textPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, singleLine = true)
                    OutlinedTextField(value = content, onValueChange = { content = it }, label = { Text("Notes / Formulas") }, minLines = 3)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Summary", "Formula", "Mistake").forEach { t ->
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (tag == t) colors.cyan.copy(alpha = 0.2f) else colors.cardElevated,
                                modifier = Modifier.clickable { tag = t }
                            ) {
                                Text(t, style = MaterialTheme.typography.labelSmall, color = if (tag == t) colors.cyan else colors.textSecondary, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveNote(editingNote, subj, title, content, tag)
                        showNoteEditor = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.cyan, contentColor = Color(0xFF0E1013))
                ) { Text("Save", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showNoteEditor = false }) { Text("Cancel", color = colors.textSecondary) }
            }
        )
    }
}
