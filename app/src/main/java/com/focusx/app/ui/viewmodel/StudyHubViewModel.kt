package com.focusx.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.focusx.app.data.local.entity.ChapterEntity
import com.focusx.app.data.local.entity.ExamEntity
import com.focusx.app.data.local.entity.NoteEntity
import com.focusx.app.data.local.entity.SubjectEntity
import com.focusx.app.data.model.ChapterStage
import com.focusx.app.data.repository.FirebaseDoubtRepository
import com.focusx.app.data.repository.FocusXRepository
import com.focusx.app.data.repository.LiveDoubtMessage
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class StudyHubUiState(
    val subjects: List<SubjectEntity> = emptyList(),
    val chapters: List<ChapterEntity> = emptyList(),
    val exams: List<ExamEntity> = emptyList(),
    val notes: List<NoteEntity> = emptyList(),
    val messages: List<LiveDoubtMessage> = emptyList(),
    val selectedChannel: String = "Mathematics",
    val userName: String = "Scholar"
)

@OptIn(ExperimentalCoroutinesApi::class)
class StudyHubViewModel(
    private val repository: FocusXRepository
) : ViewModel() {

    private val doubtRepo = FirebaseDoubtRepository()
    private val selectedChannel = MutableStateFlow("Mathematics")

    private val liveMessagesFlow = selectedChannel.flatMapLatest { channel ->
        doubtRepo.observeChannelMessages(channel)
    }

    val uiState: StateFlow<StudyHubUiState> = combine(
        combine(
            repository.allSubjects,
            repository.allChapters,
            repository.allExams
        ) { subjects, chapters, exams -> Triple(subjects, chapters, exams) },
        combine(
            repository.allNotes,
            liveMessagesFlow,
            selectedChannel,
            repository.userPreferences
        ) { notes, messages, channel, prefs ->
            StudyHubExtras(notes, messages, channel, prefs.userName)
        }
    ) { (subjects, chapters, exams), extras ->
        StudyHubUiState(
            subjects = subjects,
            chapters = chapters,
            exams = exams,
            notes = extras.notes,
            messages = extras.messages,
            selectedChannel = extras.channel,
            userName = extras.userName
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = StudyHubUiState()
    )

    private data class StudyHubExtras(
        val notes: List<NoteEntity>,
        val messages: List<LiveDoubtMessage>,
        val channel: String,
        val userName: String
    )

    fun selectChatChannel(channel: String) {
        selectedChannel.value = channel
    }

    fun addChapter(subjectId: Long, title: String, highPriority: Boolean) {
        if (title.isBlank()) return
        viewModelScope.launch {
            repository.insertChapter(
                ChapterEntity(
                    subjectId = subjectId,
                    title = title.trim(),
                    stage = ChapterStage.READ.name,
                    isHighPriority = highPriority
                )
            )
        }
    }

    fun advanceChapterStage(chapter: ChapterEntity) {
        val current = runCatching { ChapterStage.valueOf(chapter.stage) }.getOrDefault(ChapterStage.READ)
        viewModelScope.launch {
            repository.updateChapter(
                chapter.copy(
                    stage = current.next().name,
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }

    fun deleteChapter(chapter: ChapterEntity) {
        viewModelScope.launch { repository.deleteChapter(chapter) }
    }

    fun addExam(title: String, subject: SubjectEntity?, dateKey: String, targetScore: Int) {
        if (title.isBlank()) return
        viewModelScope.launch {
            repository.insertExam(
                ExamEntity(
                    title = title.trim(),
                    subjectId = subject?.id,
                    subjectNameSnapshot = subject?.name ?: "All Subjects",
                    subjectColorSnapshot = subject?.colorHex ?: 0xFF22D3EE,
                    examDateKey = dateKey,
                    targetScore = targetScore.coerceIn(1, 100)
                )
            )
        }
    }

    fun updateExamScore(exam: ExamEntity, mockScore: Int) {
        viewModelScope.launch {
            repository.updateExam(exam.copy(latestMockScore = mockScore.coerceIn(0, 100)))
        }
    }

    fun deleteExam(exam: ExamEntity) {
        viewModelScope.launch { repository.deleteExam(exam) }
    }

    fun saveNote(existing: NoteEntity?, subject: SubjectEntity?, title: String, content: String, tag: String) {
        if (title.isBlank() && content.isBlank()) return
        viewModelScope.launch {
            val cleanTitle = title.trim().ifEmpty { "Untitled Note" }
            val entity = NoteEntity(
                id = existing?.id ?: 0L,
                subjectId = subject?.id,
                subjectNameSnapshot = subject?.name ?: "General",
                subjectColorSnapshot = subject?.colorHex ?: 0xFF4ADE80,
                title = cleanTitle,
                content = content.trim(),
                tag = tag,
                updatedAt = System.currentTimeMillis()
            )
            if (existing == null) repository.insertNote(entity) else repository.updateNote(entity)
        }
    }

    fun deleteNote(note: NoteEntity) {
        viewModelScope.launch { repository.deleteNote(note) }
    }

    fun sendDoubtMessage(channel: String, authorName: String, text: String) {
        if (text.isBlank()) return
        viewModelScope.launch {
            doubtRepo.sendMessage(channel, authorName, text)
        }
    }

    fun toggleDoubtSolved(msg: LiveDoubtMessage) {
        viewModelScope.launch {
            doubtRepo.toggleSolved(msg.channel, msg.docId, msg.isSolved)
        }
    }

    fun deleteDoubtMessage(msg: LiveDoubtMessage) {
        viewModelScope.launch {
            doubtRepo.deleteMessage(msg.channel, msg.docId)
        }
    }
}
