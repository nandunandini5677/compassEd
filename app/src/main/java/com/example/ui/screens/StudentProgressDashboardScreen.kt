package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.AddCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.DailyFocusTaskEntity
import com.example.data.repository.CompassRepository
import com.example.data.repository.RoadmapSummary
import com.example.ui.components.CompassBottomNavBar
import com.example.ui.components.CompassDesktopSidebar
import com.example.ui.components.CompassProgressBar
import com.example.ui.components.CompassSharedHeader
import com.example.ui.components.RootTab
import com.example.ui.components.SectorBadge
import com.example.ui.components.StitchCheckboxBox
import com.example.ui.theme.MonoSmallStyle
import com.example.ui.viewmodel.DashboardUiState

@Composable
fun StudentProgressDashboardScreen(
    uiState: DashboardUiState,
    onToggleDailyTask: (DailyFocusTaskEntity) -> Unit,
    onOpenRoadmapDetail: (String) -> Unit,
    onNavigateExplore: () -> Unit,
    onNavigateRoadmaps: () -> Unit,
    onNavigateBuild: () -> Unit,
    onNavigateProfile: () -> Unit
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWide = maxWidth >= 760.dp

        if (isWide) {
            Row(modifier = Modifier.fillMaxSize()) {
                CompassDesktopSidebar(
                    selectedTab = RootTab.DASHBOARD,
                    streakDays = uiState.preferences.streakDays,
                    onDashboardClick = {},
                    onExploreClick = onNavigateExplore,
                    onRoadmapsClick = onNavigateRoadmaps,
                    onBuildClick = onNavigateBuild,
                    onProfileClick = onNavigateProfile
                )
                DashboardDesktopWorkspace(
                    uiState = uiState,
                    onToggleDailyTask = onToggleDailyTask,
                    onOpenRoadmapDetail = onOpenRoadmapDetail,
                    onNavigateBuild = onNavigateBuild,
                    modifier = Modifier.weight(1f)
                )
            }
        } else {
            Scaffold(
                containerColor = MaterialTheme.colorScheme.surface,
                topBar = {
                    CompassSharedHeader(
                        streakDays = uiState.preferences.streakDays,
                        onProfileClick = onNavigateProfile
                    )
                },
                bottomBar = {
                    CompassBottomNavBar(
                        selectedTab = RootTab.DASHBOARD,
                        onDashboardClick = {},
                        onExploreClick = onNavigateExplore,
                        onRoadmapsClick = onNavigateRoadmaps,
                        onBuildClick = onNavigateBuild
                    )
                }
            ) { innerPadding ->
                DashboardMobileBody(
                    uiState = uiState,
                    onToggleDailyTask = onToggleDailyTask,
                    onOpenRoadmapDetail = onOpenRoadmapDetail,
                    onNavigateBuild = onNavigateBuild,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                )
            }
        }
    }
}

@Composable
private fun DashboardMobileBody(
    uiState: DashboardUiState,
    onToggleDailyTask: (DailyFocusTaskEntity) -> Unit,
    onOpenRoadmapDetail: (String) -> Unit,
    onNavigateBuild: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        // Page Heading
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(R.string.dashboard_title),
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = stringResource(R.string.dashboard_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Primary Hero Card
        uiState.primaryRoadmap?.let { primary ->
            item {
                PrimaryGoalHeroCard(
                    summary = primary,
                    ctaLabel = stringResource(R.string.dashboard_continue),
                    onContinueClick = { onOpenRoadmapDetail(primary.entity.id) }
                )
            }
        }

        // Weekly Study Pace Metrics (2-Column Grid)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MetricTile(
                    label = stringResource(R.string.dashboard_study_this_week),
                    value = CompassRepository.formatHours(uiState.preferences.weeklyStudyHours),
                    caption = "+1.5 hrs vs last week",
                    captionColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                MetricTile(
                    label = stringResource(R.string.dashboard_active_roadmaps),
                    value = "${uiState.activeRoadmapCount}",
                    caption = "${uiState.activeGovtCount} Govt • ${uiState.activePrivateCount} Private",
                    captionColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Today's Study Focus Checklist
        item {
            DailyFocusSection(
                tasks = uiState.dailyTasks,
                remainingCount = uiState.tasksRemainingCount,
                showRightDuration = false,
                onToggleTask = onToggleDailyTask
            )
        }

        // Other Active Track(s)
        item {
            OtherTracksSection(
                secondaryRoadmaps = uiState.secondaryRoadmaps,
                onOpenRoadmapDetail = onOpenRoadmapDetail,
                onNewGoalClick = onNavigateBuild
            )
        }
    }
}

@Composable
private fun DashboardDesktopWorkspace(
    uiState: DashboardUiState,
    onToggleDailyTask: (DailyFocusTaskEntity) -> Unit,
    onOpenRoadmapDetail: (String) -> Unit,
    onNavigateBuild: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxHeight(),
        contentPadding = PaddingValues(24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 1152.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = stringResource(R.string.dashboard_title),
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = stringResource(R.string.dashboard_subtitle),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Button(
                    onClick = onNavigateBuild,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                    modifier = Modifier.testTag("desktop_create_roadmap_button")
                ) {
                    androidx.compose.material3.Icon(
                        imageVector = Icons.Outlined.AddCircle,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.size(8.dp))
                    Text(
                        text = stringResource(R.string.dashboard_create_roadmap),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 1152.dp),
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                verticalAlignment = Alignment.Top
            ) {
                // Left 8 columns
                Column(
                    modifier = Modifier.weight(8f),
                    verticalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    uiState.primaryRoadmap?.let { primary ->
                        PrimaryGoalHeroCard(
                            summary = primary,
                            ctaLabel = "Continue Stage 2",
                            onContinueClick = { onOpenRoadmapDetail(primary.entity.id) }
                        )
                    }
                    DailyFocusSection(
                        tasks = uiState.dailyTasks,
                        remainingCount = uiState.tasksRemainingCount,
                        showRightDuration = true,
                        onToggleTask = onToggleDailyTask
                    )
                }

                // Right 4 columns
                Column(
                    modifier = Modifier.weight(4f),
                    verticalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        MetricTile(
                            label = stringResource(R.string.dashboard_study_this_week),
                            value = CompassRepository.formatHours(uiState.preferences.weeklyStudyHours),
                            caption = "+1.5 hrs vs last week",
                            captionColor = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.fillMaxWidth()
                        )
                        MetricTile(
                            label = stringResource(R.string.dashboard_active_roadmaps),
                            value = "${uiState.activeRoadmapCount}",
                            caption = "${uiState.activeGovtCount} Government • ${uiState.activePrivateCount} Private Sector",
                            captionColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    OtherTracksSection(
                        secondaryRoadmaps = uiState.secondaryRoadmaps,
                        onOpenRoadmapDetail = onOpenRoadmapDetail,
                        onNewGoalClick = onNavigateBuild
                    )
                }
            }
        }
    }
}

@Composable
private fun PrimaryGoalHeroCard(
    summary: RoadmapSummary,
    ctaLabel: String,
    onContinueClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SectorBadge(
                        sector = summary.entity.sector,
                        label = summary.entity.sectorFullLabel,
                        onHeroCard = true
                    )
                    Text(
                        text = summary.entity.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
                Text(
                    text = "${summary.progressPercent}%",
                    style = MonoSmallStyle,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                CompassProgressBar(
                    progress = summary.progressPercent / 100f,
                    trackColor = MaterialTheme.colorScheme.primaryContainer,
                    fillColor = MaterialTheme.colorScheme.secondaryContainer,
                    height = 8.dp
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${summary.completedTopics} of ${summary.totalTopics} topics mastered",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = "~${summary.entity.weeksLeft} wks left",
                        style = MonoSmallStyle,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Next: ${summary.nextTopicTitle}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 12.dp)
                )
                Surface(
                    onClick = onContinueClick,
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    contentColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.testTag("hero_continue_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = ctaLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        androidx.compose.material3.Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricTile(
    label: String,
    value: String,
    caption: String,
    captionColor: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.displayLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = caption,
                style = MaterialTheme.typography.bodySmall,
                color = captionColor
            )
        }
    }
}

@Composable
private fun DailyFocusSection(
    tasks: List<DailyFocusTaskEntity>,
    remainingCount: Int,
    showRightDuration: Boolean,
    onToggleTask: (DailyFocusTaskEntity) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.dashboard_today_focus),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "$remainingCount / ${tasks.size} left",
                style = MonoSmallStyle,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            tasks.forEach { task ->
                Surface(
                    onClick = { onToggleTask(task) },
                    shape = RoundedCornerShape(16.dp),
                    color = if (task.isCompleted) {
                        MaterialTheme.colorScheme.surfaceContainerLow
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerLowest
                    },
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("daily_task_${task.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        StitchCheckboxBox(checked = task.isCompleted)
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = task.title,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                                ),
                                color = if (task.isCompleted) {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                }
                            )
                            Text(
                                text = if (task.isCompleted) "Completed today" else task.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (showRightDuration) {
                            Text(
                                text = if (task.isCompleted) "Done" else task.durationLabel,
                                style = MonoSmallStyle,
                                color = if (task.isCompleted) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OtherTracksSection(
    secondaryRoadmaps: List<RoadmapSummary>,
    onOpenRoadmapDetail: (String) -> Unit,
    onNewGoalClick: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.dashboard_other_track),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            TextButton(
                onClick = onNewGoalClick,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                modifier = Modifier.testTag("dashboard_new_goal_button")
            ) {
                Text(
                    text = stringResource(R.string.dashboard_new_goal),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        if (secondaryRoadmaps.isEmpty()) {
            Surface(
                onClick = onNewGoalClick,
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier.padding(16.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Text(
                        text = "Tap + New Goal to add another career track.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                secondaryRoadmaps.forEach { roadmap ->
                    Surface(
                        onClick = { onOpenRoadmapDetail(roadmap.entity.id) },
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("secondary_track_${roadmap.entity.id}")
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = "${roadmap.entity.sectorFullLabel} • ${roadmap.entity.timelineShort}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                    Text(
                                        text = roadmap.entity.title,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Text(
                                    text = "${roadmap.progressPercent}%",
                                    style = MonoSmallStyle,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            CompassProgressBar(
                                progress = roadmap.progressPercent / 100f,
                                trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                fillColor = MaterialTheme.colorScheme.primary,
                                height = 8.dp
                            )
                            Text(
                                text = "${roadmap.completedTopics} of ${roadmap.totalTopics} topics mastered • Next: ${roadmap.nextTopicTitle}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}
