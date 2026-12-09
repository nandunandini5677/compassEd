package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.repository.CompassRepository
import com.example.data.repository.RoadmapDetail
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class RoadmapSectionTab {
    SYLLABUS,
    GUIDANCE,
    RESOURCES
}

data class RoadmapDetailUiState(
    val isLoading: Boolean = true,
    val detail: RoadmapDetail? = null,
    val selectedTab: RoadmapSectionTab = RoadmapSectionTab.SYLLABUS,
    val expandedStageIds: Set<String> = emptySet()
)

class RoadmapDetailViewModel(
    private val roadmapId: String,
    private val repository: CompassRepository
) : ViewModel() {

    private val selectedTab = MutableStateFlow(RoadmapSectionTab.SYLLABUS)
    private val userExpandedOverride = MutableStateFlow<Map<String, Boolean>>(emptyMap())

    val uiState: StateFlow<RoadmapDetailUiState> = combine(
        repository.observeRoadmapDetail(roadmapId),
        selectedTab,
        userExpandedOverride
    ) { detail, tab, overrides ->
        if (detail == null) {
            RoadmapDetailUiState(isLoading = false, detail = null, selectedTab = tab)
        } else {
            val defaultInProgress = detail.stages.firstOrNull { it.isInProgress }?.stage?.id
                ?: detail.stages.firstOrNull { !it.isDone }?.stage?.id
                ?: detail.stages.firstOrNull()?.stage?.id
            val expandedSet = detail.stages.mapNotNull { stageWithTopics ->
                val id = stageWithTopics.stage.id
                val expanded = overrides[id] ?: (id == defaultInProgress)
                if (expanded) id else null
            }.toSet()
            RoadmapDetailUiState(
                isLoading = false,
                detail = detail,
                selectedTab = tab,
                expandedStageIds = expandedSet
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = RoadmapDetailUiState()
    )

    fun onTabSelected(tab: RoadmapSectionTab) {
        selectedTab.value = tab
    }

    fun onToggleStageExpanded(stageId: String) {
        val currentlyExpanded = uiState.value.expandedStageIds.contains(stageId)
        userExpandedOverride.value = userExpandedOverride.value + (stageId to !currentlyExpanded)
    }

    fun onToggleTopicCompletion(topicId: String) {
        viewModelScope.launch {
            repository.toggleTopicCompletion(topicId)
        }
    }
}

class RoadmapDetailViewModelFactory(
    private val roadmapId: String,
    private val repository: CompassRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return RoadmapDetailViewModel(roadmapId, repository) as T
    }
}
