package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.DailyFocusTaskEntity
import com.example.data.local.MilestoneEntity
import com.example.data.preferences.UserPreferences
import com.example.data.repository.CompassRepository
import com.example.data.repository.RoadmapSummary
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class ExplorerSectorFilter {
    ALL,
    GOVERNMENT,
    PRIVATE
}

data class DashboardUiState(
    val isLoading: Boolean = true,
    val preferences: UserPreferences = UserPreferences(),
    val primaryRoadmap: RoadmapSummary? = null,
    val secondaryRoadmaps: List<RoadmapSummary> = emptyList(),
    val activeRoadmapCount: Int = 0,
    val activeGovtCount: Int = 0,
    val activePrivateCount: Int = 0,
    val dailyTasks: List<DailyFocusTaskEntity> = emptyList(),
    val tasksRemainingCount: Int = 0
)

data class ExplorerUiState(
    val searchQuery: String = "",
    val sectorFilter: ExplorerSectorFilter = ExplorerSectorFilter.ALL,
    val allRoadmaps: List<RoadmapSummary> = emptyList(),
    val filteredRoadmaps: List<RoadmapSummary> = emptyList()
)

data class ProfileUiState(
    val preferences: UserPreferences = UserPreferences(),
    val totalTopicsCompleted: Int = 0,
    val activeRoadmaps: List<RoadmapSummary> = emptyList(),
    val milestones: List<MilestoneEntity> = emptyList()
)

class CompassAppViewModel(
    private val repository: CompassRepository
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val sectorFilter = MutableStateFlow(ExplorerSectorFilter.ALL)

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    val dashboardUiState: StateFlow<DashboardUiState> = combine(
        repository.userPreferences,
        repository.roadmapSummaries,
        repository.dailyFocusTasks
    ) { prefs, roadmaps, tasks ->
        val activeRoadmaps = roadmaps.filter { it.entity.isActive }
        val primary = activeRoadmaps.firstOrNull { it.entity.isPrimary } ?: activeRoadmaps.firstOrNull()
        val secondary = activeRoadmaps.filter { it.entity.id != primary?.entity?.id }
        val govtCount = activeRoadmaps.count { it.entity.sector == "GOVERNMENT" || it.entity.sector == "HYBRID" }
        val privateCount = activeRoadmaps.count { it.entity.sector == "PRIVATE" || it.entity.sector == "HYBRID" }
        DashboardUiState(
            isLoading = roadmaps.isEmpty(),
            preferences = prefs,
            primaryRoadmap = primary,
            secondaryRoadmaps = secondary,
            activeRoadmapCount = activeRoadmaps.size,
            activeGovtCount = govtCount,
            activePrivateCount = privateCount,
            dailyTasks = tasks,
            tasksRemainingCount = tasks.count { !it.isCompleted }
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DashboardUiState()
    )

    val explorerUiState: StateFlow<ExplorerUiState> = combine(
        searchQuery,
        sectorFilter,
        repository.roadmapSummaries
    ) { query, filter, roadmaps ->
        val normalized = query.trim().lowercase()
        val filtered = roadmaps.filter { summary ->
            val matchesSector = when (filter) {
                ExplorerSectorFilter.ALL -> true
                ExplorerSectorFilter.GOVERNMENT -> summary.entity.sector == "GOVERNMENT" || summary.entity.sector == "HYBRID"
                ExplorerSectorFilter.PRIVATE -> summary.entity.sector == "PRIVATE" || summary.entity.sector == "HYBRID"
            }
            val matchesQuery = normalized.isEmpty() ||
                summary.entity.title.lowercase().contains(normalized) ||
                summary.entity.description.lowercase().contains(normalized) ||
                summary.entity.sectorBadgeLabel.lowercase().contains(normalized)
            matchesSector && matchesQuery
        }
        ExplorerUiState(
            searchQuery = query,
            sectorFilter = filter,
            allRoadmaps = roadmaps,
            filteredRoadmaps = filtered
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ExplorerUiState()
    )

    val profileUiState: StateFlow<ProfileUiState> = combine(
        repository.userPreferences,
        repository.roadmapSummaries,
        repository.milestones
    ) { prefs, roadmaps, milestones ->
        val activeRoadmaps = roadmaps.filter { it.entity.isActive }
        val totalDone = activeRoadmaps.sumOf { it.completedTopics }
        ProfileUiState(
            preferences = prefs,
            totalTopicsCompleted = totalDone,
            activeRoadmaps = activeRoadmaps,
            milestones = milestones
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ProfileUiState()
    )

    fun onToggleDailyTask(task: DailyFocusTaskEntity) {
        viewModelScope.launch {
            repository.toggleDailyTask(task)
        }
    }

    fun onSearchQueryChanged(query: String) {
        searchQuery.value = query
    }

    fun onSectorFilterSelected(filter: ExplorerSectorFilter) {
        sectorFilter.value = filter
    }

    fun onRoadmapOpened(roadmapId: String) {
        viewModelScope.launch {
            repository.activateAndSelectRoadmap(roadmapId)
        }
    }

    fun onToggleDailyFocusReminder(enabled: Boolean) {
        viewModelScope.launch {
            repository.setDailyFocusReminder(enabled)
        }
    }

    fun onToggleWeeklyMentorDigest(enabled: Boolean) {
        viewModelScope.launch {
            repository.setWeeklyMentorDigest(enabled)
        }
    }
}

class CompassAppViewModelFactory(
    private val repository: CompassRepository,
    private val aiService: com.example.ai.CompassAiService
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(CompassAppViewModel::class.java) -> CompassAppViewModel(repository) as T
            modelClass.isAssignableFrom(GoalBuilderViewModel::class.java) -> GoalBuilderViewModel(repository, aiService) as T
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
