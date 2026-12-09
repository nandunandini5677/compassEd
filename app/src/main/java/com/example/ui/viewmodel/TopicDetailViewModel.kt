package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ai.CompassAiService
import com.example.data.repository.CompassRepository
import com.example.data.repository.TopicDetail
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val TAG = "TopicDetailViewModel"

sealed interface CoachUiState {
    data object Idle : CoachUiState
    data object Loading : CoachUiState
    data class Streaming(val text: String) : CoachUiState
    data class Success(val text: String) : CoachUiState
    data class Error(val message: String) : CoachUiState
}

data class TopicDetailUiState(
    val isLoading: Boolean = true,
    val detail: TopicDetail? = null,
    val notesText: String = "",
    val coachQuestion: String = "",
    val coachState: CoachUiState = CoachUiState.Idle,
    val lastAskedPrompt: String? = null
)

class TopicDetailViewModel(
    private val topicId: String,
    private val repository: CompassRepository,
    private val aiService: CompassAiService
) : ViewModel() {

    private val localNotesOverride = MutableStateFlow<String?>(null)
    private val coachQuestion = MutableStateFlow("")
    private val coachState = MutableStateFlow<CoachUiState>(CoachUiState.Idle)
    private val lastAskedPrompt = MutableStateFlow<String?>(null)
    private var coachJob: Job? = null

    val uiState: StateFlow<TopicDetailUiState> = combine(
        repository.observeTopicDetail(topicId),
        localNotesOverride,
        coachQuestion,
        coachState,
        lastAskedPrompt
    ) { detail, draft, question, coach, lastPrompt ->
        TopicDetailUiState(
            isLoading = false,
            detail = detail,
            notesText = draft ?: detail?.topic?.userNotes.orEmpty(),
            coachQuestion = question,
            coachState = coach,
            lastAskedPrompt = lastPrompt
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = TopicDetailUiState()
    )

    fun onToggleBookmark() {
        viewModelScope.launch {
            repository.toggleTopicBookmark(topicId)
        }
    }

    fun onToggleSubtopic(subtopicId: String, currentlyCompleted: Boolean) {
        viewModelScope.launch {
            repository.toggleSubtopicCompletion(subtopicId, currentlyCompleted)
        }
    }

    fun onNotesChanged(newNotes: String) {
        localNotesOverride.value = newNotes
        viewModelScope.launch {
            repository.updateTopicNotes(topicId, newNotes)
        }
    }

    fun onToggleTopicComplete() {
        viewModelScope.launch {
            repository.toggleTopicCompletion(topicId)
        }
    }

    fun onCoachQuestionChanged(value: String) {
        coachQuestion.value = value
    }

    fun onAskStudyCoach(promptOverride: String? = null) {
        val currentDetail = uiState.value.detail ?: return
        val prompt = (promptOverride ?: coachQuestion.value).trim()
        if (prompt.isEmpty()) return

        if (promptOverride == null) {
            coachQuestion.value = ""
        }
        lastAskedPrompt.value = prompt

        coachJob?.cancel()
        coachJob = viewModelScope.launch {
            coachState.value = CoachUiState.Loading
            try {
                val fullReply = aiService.streamTopicCoach(
                    topicTitle = currentDetail.topic.title,
                    stageTitle = currentDetail.stageTitle,
                    topicDescription = currentDetail.topic.description,
                    subtopics = currentDetail.subtopics.map { "${it.title} (${it.subtitle})" },
                    userQuestion = prompt,
                    onReset = {
                        coachState.value = CoachUiState.Loading
                    },
                    onChunk = { accumulated ->
                        coachState.value = CoachUiState.Streaming(accumulated)
                    }
                )
                coachState.value = CoachUiState.Success(fullReply)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI Study Coach timed out after fallback attempt", e)
                coachState.value = CoachUiState.Error(
                    "Study coach timed out. Please try again."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI Study Coach failed", e)
                coachState.value = CoachUiState.Error(
                    e.localizedMessage ?: "Study coach could not respond right now."
                )
            }
        }
    }

    fun onRetryStudyCoach() {
        val prompt = lastAskedPrompt.value ?: return
        onAskStudyCoach(promptOverride = prompt)
    }
}

class TopicDetailViewModelFactory(
    private val topicId: String,
    private val repository: CompassRepository,
    private val aiService: CompassAiService
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return TopicDetailViewModel(topicId, repository, aiService) as T
    }
}
