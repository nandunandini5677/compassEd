package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.CompassContextualHeader
import com.example.ui.components.CompassDesktopSidebar
import com.example.ui.components.RootTab
import com.example.ui.components.StitchCheckboxBox
import com.example.ui.theme.MonoSmallStyle
import com.example.ui.viewmodel.GoalBuilderUiState

@Composable
fun GoalRoadmapBuilderScreen(
    uiState: GoalBuilderUiState,
    streakDays: Int,
    onBackClick: () -> Unit,
    onGoalTitleChanged: (String) -> Unit,
    onSectorSelected: (String) -> Unit,
    onTimelineSelected: (String) -> Unit,
    onWeeklyHoursChanged: (Int) -> Unit,
    onTopicInputChanged: (String) -> Unit,
    onAddTopic: () -> Unit,
    onRemoveTopic: (String) -> Unit,
    onToggleMentorGuidance: (Boolean) -> Unit,
    onDismissGenerationError: () -> Unit,
    onGenerateRoadmap: () -> Unit,
    onNavigateDashboard: () -> Unit,
    onNavigateExplore: () -> Unit,
    onNavigateRoadmaps: () -> Unit,
    onNavigateProfile: () -> Unit
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWide = maxWidth >= 760.dp

        if (isWide) {
            Row(modifier = Modifier.fillMaxSize()) {
                CompassDesktopSidebar(
                    selectedTab = RootTab.BUILD,
                    streakDays = streakDays,
                    onDashboardClick = onNavigateDashboard,
                    onExploreClick = onNavigateExplore,
                    onRoadmapsClick = onNavigateRoadmaps,
                    onBuildClick = {},
                    onProfileClick = onNavigateProfile
                )
                BuilderDesktopWorkspace(
                    uiState = uiState,
                    onGoalTitleChanged = onGoalTitleChanged,
                    onSectorSelected = onSectorSelected,
                    onTimelineSelected = onTimelineSelected,
                    onWeeklyHoursChanged = onWeeklyHoursChanged,
                    onTopicInputChanged = onTopicInputChanged,
                    onAddTopic = onAddTopic,
                    onRemoveTopic = onRemoveTopic,
                    onToggleMentorGuidance = onToggleMentorGuidance,
                    onDismissGenerationError = onDismissGenerationError,
                    onGenerateRoadmap = onGenerateRoadmap,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
            }
        } else {
            Scaffold(
                containerColor = MaterialTheme.colorScheme.surface,
                topBar = {
                    CompassContextualHeader(
                        title = stringResource(R.string.builder_title),
                        subtitle = stringResource(R.string.builder_subtitle),
                        useCloseIcon = true,
                        onBackClick = onBackClick,
                        trailingContent = {
                            Text(
                                text = stringResource(R.string.builder_step),
                                style = MonoSmallStyle,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    )
                },
                bottomBar = {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        modifier = Modifier
                            .fillMaxWidth()
                            .imePadding()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .windowInsetsPadding(WindowInsets.navigationBars)
                        ) {
                            HorizontalDivider(
                                thickness = 1.dp,
                                color = MaterialTheme.colorScheme.outlineVariant
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp)
                            ) {
                                GenerateRoadmapButton(
                                    isSubmitting = uiState.isSubmitting,
                                    onClick = onGenerateRoadmap
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                BuilderMobileBody(
                    uiState = uiState,
                    onGoalTitleChanged = onGoalTitleChanged,
                    onSectorSelected = onSectorSelected,
                    onTimelineSelected = onTimelineSelected,
                    onWeeklyHoursChanged = onWeeklyHoursChanged,
                    onTopicInputChanged = onTopicInputChanged,
                    onAddTopic = onAddTopic,
                    onRemoveTopic = onRemoveTopic,
                    onToggleMentorGuidance = onToggleMentorGuidance,
                    onDismissGenerationError = onDismissGenerationError,
                    onRetryGenerate = onGenerateRoadmap,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                )
            }
        }
    }
}

@Composable
private fun BuilderMobileBody(
    uiState: GoalBuilderUiState,
    onGoalTitleChanged: (String) -> Unit,
    onSectorSelected: (String) -> Unit,
    onTimelineSelected: (String) -> Unit,
    onWeeklyHoursChanged: (Int) -> Unit,
    onTopicInputChanged: (String) -> Unit,
    onAddTopic: () -> Unit,
    onRemoveTopic: (String) -> Unit,
    onToggleMentorGuidance: (Boolean) -> Unit,
    onDismissGenerationError: () -> Unit,
    onRetryGenerate: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        if (uiState.generationError != null) {
            item {
                GenerationErrorBanner(
                    message = uiState.generationError,
                    onRetry = onRetryGenerate,
                    onDismiss = onDismissGenerationError
                )
            }
        }
        // 1. Target Goal
        item {
            GoalInputSection(
                goalTitle = uiState.goalTitle,
                validationError = uiState.validationError,
                onGoalTitleChanged = onGoalTitleChanged
            )
        }

        // 2. Sector Choice
        item {
            SectorPickSection(
                selectedSector = uiState.selectedSector,
                onSectorSelected = onSectorSelected,
                inCard = false
            )
        }

        // 3. Timeline & Weekly Hours
        item {
            TimelineAndHoursCard(
                selectedTimeline = uiState.selectedTimeline,
                weeklyHours = uiState.weeklyHours,
                onTimelineSelected = onTimelineSelected,
                onWeeklyHoursChanged = onWeeklyHoursChanged
            )
        }

        // 4. What do you want to learn?
        item {
            TopicsBuilderSection(
                topicInput = uiState.topicInput,
                topics = uiState.topics,
                addLabel = stringResource(R.string.builder_add_topic),
                onTopicInputChanged = onTopicInputChanged,
                onAddTopic = onAddTopic,
                onRemoveTopic = onRemoveTopic
            )
        }

        // 5. Mentor Guidance Toggle
        item {
            Surface(
                onClick = { onToggleMentorGuidance(!uiState.includeMentorGuidance) },
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("builder_mentor_guidance_toggle")
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.builder_mentor_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = stringResource(R.string.builder_mentor_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    StitchCheckboxBox(checked = uiState.includeMentorGuidance)
                }
            }
        }
    }
}

@Composable
private fun BuilderDesktopWorkspace(
    uiState: GoalBuilderUiState,
    onGoalTitleChanged: (String) -> Unit,
    onSectorSelected: (String) -> Unit,
    onTimelineSelected: (String) -> Unit,
    onWeeklyHoursChanged: (Int) -> Unit,
    onTopicInputChanged: (String) -> Unit,
    onAddTopic: () -> Unit,
    onRemoveTopic: (String) -> Unit,
    onToggleMentorGuidance: (Boolean) -> Unit,
    onDismissGenerationError: () -> Unit,
    onGenerateRoadmap: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 1152.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = stringResource(R.string.builder_title),
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Define your future career goal, choose your sector, and list the topics you want to learn.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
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
                // Left Form Column (7 cols)
                Column(
                    modifier = Modifier.weight(7f),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            GoalInputSection(
                                goalTitle = uiState.goalTitle,
                                validationError = uiState.validationError,
                                onGoalTitleChanged = onGoalTitleChanged
                            )
                            SectorPickSection(
                                selectedSector = uiState.selectedSector,
                                onSectorSelected = onSectorSelected,
                                inCard = true
                            )
                        }
                    }

                    TimelineAndHoursCard(
                        selectedTimeline = uiState.selectedTimeline,
                        weeklyHours = uiState.weeklyHours,
                        onTimelineSelected = onTimelineSelected,
                        onWeeklyHoursChanged = onWeeklyHoursChanged
                    )

                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(modifier = Modifier.padding(20.dp)) {
                            TopicsBuilderSection(
                                topicInput = uiState.topicInput,
                                topics = uiState.topics,
                                addLabel = "Add Topic",
                                onTopicInputChanged = onTopicInputChanged,
                                onAddTopic = onAddTopic,
                                onRemoveTopic = onRemoveTopic
                            )
                        }
                    }
                }

                // Right Live Preview Column (5 cols)
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.weight(5f)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primary
                            ) {
                                Text(
                                    text = uiState.sectorDisplayLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Text(
                                text = uiState.goalTitle.trim().ifEmpty { "Your Custom Goal" },
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.roadmap_timeline),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = uiState.selectedTimeline,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Study pace",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "${uiState.weeklyHours} hrs/wk",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("desktop_mentor_guidance_toggle"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.builder_mentor_title),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Auto-generate stage tips & book lists",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(
                                onClick = { onToggleMentorGuidance(!uiState.includeMentorGuidance) },
                                color = MaterialTheme.colorScheme.surfaceContainerLow
                            ) {
                                StitchCheckboxBox(checked = uiState.includeMentorGuidance)
                            }
                        }

                        if (uiState.generationError != null) {
                            GenerationErrorBanner(
                                message = uiState.generationError,
                                onRetry = onGenerateRoadmap,
                                onDismiss = onDismissGenerationError
                            )
                        }

                        GenerateRoadmapButton(
                            isSubmitting = uiState.isSubmitting,
                            onClick = onGenerateRoadmap
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GoalInputSection(
    goalTitle: String,
    validationError: String?,
    onGoalTitleChanged: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = stringResource(R.string.builder_goal_label),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        OutlinedTextField(
            value = goalTitle,
            onValueChange = onGoalTitleChanged,
            singleLine = true,
            isError = validationError != null,
            placeholder = {
                Text(
                    text = stringResource(R.string.builder_goal_placeholder),
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("builder_goal_input")
        )
        Text(
            text = validationError ?: stringResource(R.string.builder_goal_hint),
            style = MaterialTheme.typography.bodySmall,
            color = if (validationError != null) {
                MaterialTheme.colorScheme.error
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            }
        )
    }
}

@Composable
private fun SectorPickSection(
    selectedSector: String,
    onSectorSelected: (String) -> Unit,
    inCard: Boolean
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = stringResource(R.string.builder_sector_label),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val options = listOf(
                "PRIVATE" to "Private",
                "GOVERNMENT" to "Government",
                "HYBRID" to "Both / Hybrid"
            )
            options.forEach { (key, label) ->
                val selected = selectedSector == key
                Surface(
                    onClick = { onSectorSelected(key) },
                    shape = RoundedCornerShape(14.dp),
                    color = when {
                        selected -> MaterialTheme.colorScheme.primary
                        inCard -> MaterialTheme.colorScheme.surfaceContainerLow
                        else -> MaterialTheme.colorScheme.surfaceContainerLowest
                    },
                    border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("sector_pick_$key")
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (selected) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun TimelineAndHoursCard(
    selectedTimeline: String,
    weeklyHours: Int,
    onTimelineSelected: (String) -> Unit,
    onWeeklyHoursChanged: (Int) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.builder_timeline_label),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = selectedTimeline,
                    style = MonoSmallStyle,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val timelines = listOf(
                    "3 Months" to "3 mo",
                    "6 Months" to "6 mo",
                    "1 Year" to "1 yr",
                    "2+ Years" to "2+ yr"
                )
                timelines.forEach { (full, short) ->
                    val selected = selectedTimeline == full
                    Surface(
                        onClick = { onTimelineSelected(full) },
                        shape = RoundedCornerShape(8.dp),
                        color = if (selected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerLow
                        },
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("timeline_pill_$short")
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = short,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) {
                                    MaterialTheme.colorScheme.onPrimary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }
                    }
                }
            }

            HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.builder_weekly_hours_label),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        onClick = { onWeeklyHoursChanged(-2) },
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .size(32.dp)
                            .minimumInteractiveComponentSize()
                            .testTag("hours_decrease")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Remove,
                                contentDescription = "Decrease weekly hours",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    Text(
                        text = "$weeklyHours hrs/wk",
                        style = MonoSmallStyle,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Surface(
                        onClick = { onWeeklyHoursChanged(2) },
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .size(32.dp)
                            .minimumInteractiveComponentSize()
                            .testTag("hours_increase")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = "Increase weekly hours",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TopicsBuilderSection(
    topicInput: String,
    topics: List<String>,
    addLabel: String,
    onTopicInputChanged: (String) -> Unit,
    onAddTopic: () -> Unit,
    onRemoveTopic: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = stringResource(R.string.builder_topics_label),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = stringResource(R.string.builder_topics_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = topicInput,
                onValueChange = onTopicInputChanged,
                singleLine = true,
                placeholder = {
                    Text(
                        text = stringResource(R.string.builder_topic_placeholder),
                        style = MaterialTheme.typography.bodyMedium
                    )
                },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { onAddTopic() }),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("builder_topic_input")
            )
            Surface(
                onClick = onAddTopic,
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("builder_add_topic_button")
            ) {
                Text(
                    text = addLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
                )
            }
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            topics.forEach { topic ->
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Row(
                        modifier = Modifier.padding(start = 12.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = topic,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Surface(
                            onClick = { onRemoveTopic(topic) },
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .size(24.dp)
                                .testTag("remove_topic_$topic")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "Remove $topic",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GenerationErrorBanner(
    message: String,
    onRetry: () -> Unit,
    onDismiss: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.errorContainer,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("builder_generation_error")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.ErrorOutline,
                    contentDescription = "Generation error",
                    tint = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("builder_error_dismiss")
                ) {
                    Text(
                        text = "Dismiss",
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
                TextButton(
                    onClick = onRetry,
                    modifier = Modifier.testTag("builder_error_retry")
                ) {
                    Text(
                        text = stringResource(R.string.builder_retry),
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }
        }
    }
}

@Composable
private fun GenerateRoadmapButton(
    isSubmitting: Boolean,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = !isSubmitting,
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        ),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .testTag("builder_generate_button")
    ) {
        if (isSubmitting) {
            CircularProgressIndicator(
                strokeWidth = 2.dp,
                color = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = stringResource(R.string.builder_generating_ai),
                style = MaterialTheme.typography.labelLarge
            )
        } else {
            Text(
                text = stringResource(R.string.builder_generate_cta),
                style = MaterialTheme.typography.labelLarge
            )
            Spacer(Modifier.width(8.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
