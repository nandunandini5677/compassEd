package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.CompassAiService
import com.example.data.repository.CompassRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val TAG = "GoalBuilderViewModel"

data class GoalBuilderUiState(
    val goalTitle: String = "Aerospace Propulsion Engineer",
    val selectedSector: String = "HYBRID", // "PRIVATE", "GOVERNMENT", "HYBRID"
    val selectedTimeline: String = "6 Months",
    val weeklyHours: Int = 12,
    val topicInput: String = "",
    val topics: List<String> = listOf(
        "Thermodynamics",
        "CAD & Fluid Simulation",
        "ISRO / GATE Prep"
    ),
    val includeMentorGuidance: Boolean = true,
    val isSubmitting: Boolean = false,
    val validationError: String? = null,
    val generationError: String? = null
) {
    val sectorDisplayLabel: String
        get() = when (selectedSector) {
            "PRIVATE" -> "Private Sector"
            "GOVERNMENT" -> "Government"
            else -> "Both / Hybrid"
        }
}

class GoalBuilderViewModel(
    private val repository: CompassRepository,
    private val aiService: CompassAiService
) : ViewModel() {

    private val _uiState = MutableStateFlow(GoalBuilderUiState())
    val uiState: StateFlow<GoalBuilderUiState> = _uiState.asStateFlow()

    fun onGoalTitleChanged(value: String) {
        _uiState.update { it.copy(goalTitle = value, validationError = null, generationError = null) }
    }

    fun onSectorSelected(sector: String) {
        _uiState.update { it.copy(selectedSector = sector, generationError = null) }
    }

    fun onTimelineSelected(timeline: String) {
        _uiState.update { it.copy(selectedTimeline = timeline, generationError = null) }
    }

    fun onWeeklyHoursChanged(delta: Int) {
        _uiState.update { state ->
            state.copy(weeklyHours = (state.weeklyHours + delta).coerceIn(2, 40))
        }
    }

    fun onTopicInputChanged(value: String) {
        _uiState.update { it.copy(topicInput = value) }
    }

    fun onAddTopic() {
        val current = _uiState.value
        val candidate = current.topicInput.trim()
        if (candidate.isEmpty()) return
        if (current.topics.any { it.equals(candidate, ignoreCase = true) }) {
            _uiState.update { it.copy(topicInput = "") }
            return
        }
        _uiState.update {
            it.copy(
                topics = it.topics + candidate,
                topicInput = "",
                generationError = null
            )
        }
    }

    fun onRemoveTopic(topic: String) {
        _uiState.update { state ->
            state.copy(topics = state.topics.filterNot { it == topic })
        }
    }

    fun onToggleMentorGuidance(enabled: Boolean) {
        _uiState.update { it.copy(includeMentorGuidance = enabled) }
    }

    fun onDismissGenerationError() {
        _uiState.update { it.copy(generationError = null) }
    }

    fun onGenerateRoadmap(onGenerated: (String) -> Unit) {
        val state = _uiState.value
        if (state.goalTitle.isBlank()) {
            _uiState.update { it.copy(validationError = "Please enter your future goal title.") }
            return
        }
        if (state.isSubmitting) return

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, generationError = null) }
            try {
                val generatedPlan = aiService.generateRoadmapPlan(
                    goalTitle = state.goalTitle.trim(),
                    sectorLabel = state.sectorDisplayLabel,
                    timelineLabel = state.selectedTimeline,
                    weeklyHours = state.weeklyHours,
                    topicsInput = state.topics,
                    includeMentorGuidance = state.includeMentorGuidance
                )
                val createdId = repository.saveGeneratedRoadmap(
                    goalTitle = state.goalTitle,
                    sector = state.selectedSector,
                    timelineLabel = state.selectedTimeline,
                    weeklyHours = state.weeklyHours,
                    plan = generatedPlan,
                    includeMentorGuidance = state.includeMentorGuidance
                )
                _uiState.update { it.copy(isSubmitting = false) }
                onGenerated(createdId)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI roadmap generation timed out after fallback attempt", e)
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        generationError = "Roadmap generation timed out. Please try again."
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI roadmap generation failed", e)
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        generationError = e.localizedMessage
                            ?: "Could not generate roadmap right now. Please try again."
                    )
                }
            }
        }
    }
}
