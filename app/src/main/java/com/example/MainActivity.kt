package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ai.CompassAiService
import com.example.ai.configureAppCheck
import com.example.data.local.CompassDatabase
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.repository.CompassRepository
import com.example.ui.navigation.CompassRoutes
import com.example.ui.screens.CareerSectorExplorerScreen
import com.example.ui.screens.GoalRoadmapBuilderScreen
import com.example.ui.screens.RoadmapDetailGuidanceScreen
import com.example.ui.screens.StudentProfileMilestonesScreen
import com.example.ui.screens.StudentProgressDashboardScreen
import com.example.ui.screens.TopicStudyGuidanceScreen
import com.example.ui.theme.CompassEdTheme
import com.example.ui.viewmodel.CompassAppViewModel
import com.example.ui.viewmodel.CompassAppViewModelFactory
import com.example.ui.viewmodel.GoalBuilderViewModel
import com.example.ui.viewmodel.RoadmapDetailViewModel
import com.example.ui.viewmodel.RoadmapDetailViewModelFactory
import com.example.ui.viewmodel.TopicDetailViewModel
import com.example.ui.viewmodel.TopicDetailViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Must run before setContent, ViewModels, or any Firebase call.
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        setContent {
            CompassEdTheme {
                CompassEdApp()
            }
        }
    }
}

@Composable
fun CompassEdApp(
    repositoryOverride: CompassRepository? = null,
    aiServiceOverride: CompassAiService? = null
) {
    val context = LocalContext.current
    val repository = remember(context, repositoryOverride) {
        repositoryOverride ?: run {
            val db = CompassDatabase.getInstance(context)
            val prefs = UserPreferencesRepository(context)
            CompassRepository(db.compassDao(), prefs)
        }
    }
    val aiService = remember(aiServiceOverride) {
        aiServiceOverride ?: CompassAiService()
    }

    val appFactory = remember(repository, aiService) {
        CompassAppViewModelFactory(repository, aiService)
    }
    val appViewModel: CompassAppViewModel = viewModel(factory = appFactory)

    val dashboardState by appViewModel.dashboardUiState.collectAsStateWithLifecycle()
    val explorerState by appViewModel.explorerUiState.collectAsStateWithLifecycle()
    val profileState by appViewModel.profileUiState.collectAsStateWithLifecycle()

    val navController = rememberNavController()
    val activeRoadmapId = dashboardState.preferences.selectedRoadmapId.ifEmpty { "sas-2027" }

    val navigateToDashboard: () -> Unit = {
        navController.navigate(CompassRoutes.ROUTE_DASHBOARD) {
            popUpTo(CompassRoutes.ROUTE_DASHBOARD) { inclusive = false }
            launchSingleTop = true
        }
    }
    val navigateToExplore: () -> Unit = {
        navController.navigate(CompassRoutes.ROUTE_EXPLORER) {
            popUpTo(CompassRoutes.ROUTE_DASHBOARD) { inclusive = false }
            launchSingleTop = true
        }
    }
    val navigateToRoadmaps: (String) -> Unit = { roadmapId ->
        appViewModel.onRoadmapOpened(roadmapId)
        navController.navigate(CompassRoutes.roadmapDetail(roadmapId)) {
            launchSingleTop = true
        }
    }
    val navigateToBuilder: () -> Unit = {
        navController.navigate(CompassRoutes.ROUTE_BUILDER) {
            launchSingleTop = true
        }
    }
    val navigateToProfile: () -> Unit = {
        navController.navigate(CompassRoutes.ROUTE_PROFILE) {
            launchSingleTop = true
        }
    }

    NavHost(
        navController = navController,
        startDestination = CompassRoutes.ROUTE_DASHBOARD
    ) {
        composable(CompassRoutes.ROUTE_DASHBOARD) {
            StudentProgressDashboardScreen(
                uiState = dashboardState,
                onToggleDailyTask = appViewModel::onToggleDailyTask,
                onOpenRoadmapDetail = navigateToRoadmaps,
                onNavigateExplore = navigateToExplore,
                onNavigateRoadmaps = { navigateToRoadmaps(activeRoadmapId) },
                onNavigateBuild = navigateToBuilder,
                onNavigateProfile = navigateToProfile
            )
        }

        composable(CompassRoutes.ROUTE_EXPLORER) {
            CareerSectorExplorerScreen(
                uiState = explorerState,
                streakDays = dashboardState.preferences.streakDays,
                onSearchQueryChanged = appViewModel::onSearchQueryChanged,
                onSectorFilterSelected = appViewModel::onSectorFilterSelected,
                onViewRoadmap = navigateToRoadmaps,
                onNavigateDashboard = navigateToDashboard,
                onNavigateRoadmaps = { navigateToRoadmaps(activeRoadmapId) },
                onNavigateBuild = navigateToBuilder,
                onNavigateProfile = navigateToProfile
            )
        }

        composable(
            route = CompassRoutes.ROUTE_ROADMAP_DETAIL,
            arguments = listOf(navArgument("roadmapId") { type = NavType.StringType })
        ) { backStackEntry ->
            val roadmapId = backStackEntry.arguments?.getString("roadmapId") ?: activeRoadmapId
            val detailViewModel: RoadmapDetailViewModel = viewModel(
                key = "roadmap_$roadmapId",
                factory = RoadmapDetailViewModelFactory(roadmapId, repository)
            )
            val detailState by detailViewModel.uiState.collectAsStateWithLifecycle()

            RoadmapDetailGuidanceScreen(
                uiState = detailState,
                streakDays = dashboardState.preferences.streakDays,
                onBackClick = { navController.popBackStack() },
                onTabSelected = detailViewModel::onTabSelected,
                onToggleStageExpanded = detailViewModel::onToggleStageExpanded,
                onToggleTopicCompletion = detailViewModel::onToggleTopicCompletion,
                onOpenTopicGuidance = { topicId ->
                    navController.navigate(CompassRoutes.topicGuidance(topicId))
                },
                onCustomizeClick = navigateToBuilder,
                onNavigateDashboard = navigateToDashboard,
                onNavigateExplore = navigateToExplore,
                onNavigateBuild = navigateToBuilder,
                onNavigateProfile = navigateToProfile
            )
        }

        composable(CompassRoutes.ROUTE_BUILDER) {
            val builderViewModel: GoalBuilderViewModel = viewModel(factory = appFactory)
            val builderState by builderViewModel.uiState.collectAsStateWithLifecycle()

            GoalRoadmapBuilderScreen(
                uiState = builderState,
                streakDays = dashboardState.preferences.streakDays,
                onBackClick = { navController.popBackStack() },
                onGoalTitleChanged = builderViewModel::onGoalTitleChanged,
                onSectorSelected = builderViewModel::onSectorSelected,
                onTimelineSelected = builderViewModel::onTimelineSelected,
                onWeeklyHoursChanged = builderViewModel::onWeeklyHoursChanged,
                onTopicInputChanged = builderViewModel::onTopicInputChanged,
                onAddTopic = builderViewModel::onAddTopic,
                onRemoveTopic = builderViewModel::onRemoveTopic,
                onToggleMentorGuidance = builderViewModel::onToggleMentorGuidance,
                onDismissGenerationError = builderViewModel::onDismissGenerationError,
                onGenerateRoadmap = {
                    builderViewModel.onGenerateRoadmap { createdId ->
                        navController.navigate(CompassRoutes.roadmapDetail(createdId)) {
                            popUpTo(CompassRoutes.ROUTE_BUILDER) { inclusive = true }
                        }
                    }
                },
                onNavigateDashboard = navigateToDashboard,
                onNavigateExplore = navigateToExplore,
                onNavigateRoadmaps = { navigateToRoadmaps(activeRoadmapId) },
                onNavigateProfile = navigateToProfile
            )
        }

        composable(
            route = CompassRoutes.ROUTE_TOPIC_GUIDANCE,
            arguments = listOf(navArgument("topicId") { type = NavType.StringType })
        ) { backStackEntry ->
            val topicId = backStackEntry.arguments?.getString("topicId") ?: "sas-2-4"
            val topicViewModel: TopicDetailViewModel = viewModel(
                key = "topic_$topicId",
                factory = TopicDetailViewModelFactory(topicId, repository, aiService)
            )
            val topicState by topicViewModel.uiState.collectAsStateWithLifecycle()

            TopicStudyGuidanceScreen(
                uiState = topicState,
                onBackClick = { navController.popBackStack() },
                onToggleBookmark = topicViewModel::onToggleBookmark,
                onToggleSubtopic = topicViewModel::onToggleSubtopic,
                onNotesChanged = topicViewModel::onNotesChanged,
                onToggleTopicComplete = topicViewModel::onToggleTopicComplete,
                onCoachQuestionChanged = topicViewModel::onCoachQuestionChanged,
                onAskStudyCoach = topicViewModel::onAskStudyCoach,
                onRetryStudyCoach = topicViewModel::onRetryStudyCoach
            )
        }

        composable(CompassRoutes.ROUTE_PROFILE) {
            StudentProfileMilestonesScreen(
                uiState = profileState,
                onBackClick = { navController.popBackStack() },
                onToggleDailyFocusReminder = appViewModel::onToggleDailyFocusReminder,
                onToggleWeeklyMentorDigest = appViewModel::onToggleWeeklyMentorDigest,
                onNavigateDashboard = navigateToDashboard,
                onNavigateExplore = navigateToExplore,
                onNavigateRoadmaps = { navigateToRoadmaps(activeRoadmapId) },
                onNavigateBuild = navigateToBuilder
            )
        }
    }
}
