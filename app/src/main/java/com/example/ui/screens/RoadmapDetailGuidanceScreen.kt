package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.outlined.EventNote
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.RoadmapGuidanceEntity
import com.example.data.local.RoadmapResourceEntity
import com.example.data.repository.RoadmapDetail
import com.example.data.repository.StageWithTopics
import com.example.ui.components.CompassBottomNavBar
import com.example.ui.components.CompassContextualHeader
import com.example.ui.components.CompassDesktopSidebar
import com.example.ui.components.CompassProgressBar
import com.example.ui.components.CustomizeIconButton
import com.example.ui.components.RootTab
import com.example.ui.components.SectorBadge
import com.example.ui.components.StitchCheckboxBox
import com.example.ui.theme.MonoSmallStyle
import com.example.ui.viewmodel.RoadmapDetailUiState
import com.example.ui.viewmodel.RoadmapSectionTab

@Composable
fun RoadmapDetailGuidanceScreen(
    uiState: RoadmapDetailUiState,
    streakDays: Int,
    onBackClick: () -> Unit,
    onTabSelected: (RoadmapSectionTab) -> Unit,
    onToggleStageExpanded: (String) -> Unit,
    onToggleTopicCompletion: (String) -> Unit,
    onOpenTopicGuidance: (String) -> Unit,
    onCustomizeClick: () -> Unit,
    onNavigateDashboard: () -> Unit,
    onNavigateExplore: () -> Unit,
    onNavigateBuild: () -> Unit,
    onNavigateProfile: () -> Unit
) {
    var selectedResource by remember { mutableStateOf<RoadmapResourceEntity?>(null) }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWide = maxWidth >= 760.dp
        val detail = uiState.detail

        if (isWide) {
            Row(modifier = Modifier.fillMaxSize()) {
                CompassDesktopSidebar(
                    selectedTab = RootTab.ROADMAPS,
                    streakDays = streakDays,
                    onDashboardClick = onNavigateDashboard,
                    onExploreClick = onNavigateExplore,
                    onRoadmapsClick = {},
                    onBuildClick = onNavigateBuild,
                    onProfileClick = onNavigateProfile
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    if (detail == null) {
                        LoadingOrEmptyState(uiState.isLoading)
                    } else {
                        RoadmapDesktopWorkspace(
                            detail = detail,
                            expandedStageIds = uiState.expandedStageIds,
                            onToggleStageExpanded = onToggleStageExpanded,
                            onToggleTopicCompletion = onToggleTopicCompletion,
                            onOpenTopicGuidance = onOpenTopicGuidance,
                            onCustomizeClick = onCustomizeClick,
                            onResourceClick = { selectedResource = it }
                        )
                    }
                }
            }
        } else {
            Scaffold(
                containerColor = MaterialTheme.colorScheme.surface,
                topBar = {
                    CompassContextualHeader(
                        title = stringResource(R.string.roadmap_detail_title),
                        subtitle = detail?.summary?.entity?.code?.let { "CODE: $it" } ?: "Loading...",
                        isMonoSubtitle = true,
                        onBackClick = onBackClick,
                        trailingContent = {
                            CustomizeIconButton(onClick = onCustomizeClick)
                        }
                    )
                },
                bottomBar = {
                    CompassBottomNavBar(
                        selectedTab = RootTab.ROADMAPS,
                        onDashboardClick = onNavigateDashboard,
                        onExploreClick = onNavigateExplore,
                        onRoadmapsClick = {},
                        onBuildClick = onNavigateBuild
                    )
                }
            ) { innerPadding ->
                if (detail == null) {
                    LoadingOrEmptyState(
                        isLoading = uiState.isLoading,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    )
                } else {
                    RoadmapMobileBody(
                        detail = detail,
                        selectedTab = uiState.selectedTab,
                        expandedStageIds = uiState.expandedStageIds,
                        onTabSelected = onTabSelected,
                        onToggleStageExpanded = onToggleStageExpanded,
                        onToggleTopicCompletion = onToggleTopicCompletion,
                        onOpenTopicGuidance = onOpenTopicGuidance,
                        onResourceClick = { selectedResource = it },
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    )
                }
            }
        }
    }

    selectedResource?.let { res ->
        AlertDialog(
            onDismissRequest = { selectedResource = null },
            title = { Text(res.title, style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = res.subtitle,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = res.detailDescription,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedResource = null }) {
                    Text("Close")
                }
            }
        )
    }
}

@Composable
private fun LoadingOrEmptyState(isLoading: Boolean, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        if (isLoading) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        } else {
            Text(
                text = "Roadmap not found.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun RoadmapMobileBody(
    detail: RoadmapDetail,
    selectedTab: RoadmapSectionTab,
    expandedStageIds: Set<String>,
    onTabSelected: (RoadmapSectionTab) -> Unit,
    onToggleStageExpanded: (String) -> Unit,
    onToggleTopicCompletion: (String) -> Unit,
    onOpenTopicGuidance: (String) -> Unit,
    onResourceClick: (RoadmapResourceEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val summary = detail.summary
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Roadmap Summary Card
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                shadowElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        SectorBadge(
                            sector = summary.entity.sector,
                            label = summary.entity.sectorFullLabel
                        )
                        Text(
                            text = summary.entity.title,
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${summary.completedTopics} of ${summary.totalTopics} topics completed",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${summary.progressPercent}%",
                                style = MonoSmallStyle,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        CompassProgressBar(
                            progress = summary.progressPercent / 100f,
                            trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            fillColor = MaterialTheme.colorScheme.primary,
                            height = 8.dp
                        )
                    }

                    HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SummaryMetaCol(
                            label = stringResource(R.string.roadmap_timeline),
                            value = summary.entity.timelineFull,
                            modifier = Modifier.weight(1f)
                        )
                        SummaryMetaCol(
                            label = stringResource(R.string.roadmap_pace),
                            value = "${summary.entity.weeklyHours} hrs/wk",
                            modifier = Modifier.weight(1f)
                        )
                        SummaryMetaCol(
                            label = stringResource(R.string.roadmap_stages),
                            value = "${summary.entity.totalStages} phases",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Segmented Tabs: Syllabus / Guidance / Resources
        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    SectionTabButton(
                        label = stringResource(R.string.roadmap_tab_syllabus),
                        selected = selectedTab == RoadmapSectionTab.SYLLABUS,
                        onClick = { onTabSelected(RoadmapSectionTab.SYLLABUS) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tab_syllabus")
                    )
                    SectionTabButton(
                        label = stringResource(R.string.roadmap_tab_guidance),
                        selected = selectedTab == RoadmapSectionTab.GUIDANCE,
                        onClick = { onTabSelected(RoadmapSectionTab.GUIDANCE) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tab_guidance")
                    )
                    SectionTabButton(
                        label = stringResource(R.string.roadmap_tab_resources),
                        selected = selectedTab == RoadmapSectionTab.RESOURCES,
                        onClick = { onTabSelected(RoadmapSectionTab.RESOURCES) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tab_resources")
                    )
                }
            }
        }

        when (selectedTab) {
            RoadmapSectionTab.SYLLABUS -> {
                items(detail.stages.size) { idx ->
                    val stageItem = detail.stages[idx]
                    StageAccordionCard(
                        stageItem = stageItem,
                        expanded = expandedStageIds.contains(stageItem.stage.id),
                        onToggleExpanded = { onToggleStageExpanded(stageItem.stage.id) },
                        onToggleTopicCompletion = onToggleTopicCompletion,
                        onOpenTopicGuidance = onOpenTopicGuidance
                    )
                }
            }
            RoadmapSectionTab.GUIDANCE -> {
                if (detail.guidance.isEmpty()) {
                    item {
                        EmptySectionNotice("No mentor guidance added for this roadmap.")
                    }
                } else {
                    items(detail.guidance.size) { idx ->
                        GuidanceCard(item = detail.guidance[idx])
                    }
                }
            }
            RoadmapSectionTab.RESOURCES -> {
                if (detail.resources.isEmpty()) {
                    item {
                        EmptySectionNotice("No resources attached yet.")
                    }
                } else {
                    items(detail.resources.size) { idx ->
                        ResourceCard(
                            item = detail.resources[idx],
                            onClick = { onResourceClick(detail.resources[idx]) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RoadmapDesktopWorkspace(
    detail: RoadmapDetail,
    expandedStageIds: Set<String>,
    onToggleStageExpanded: (String) -> Unit,
    onToggleTopicCompletion: (String) -> Unit,
    onOpenTopicGuidance: (String) -> Unit,
    onCustomizeClick: () -> Unit,
    onResourceClick: (RoadmapResourceEntity) -> Unit
) {
    val summary = detail.summary
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        // Summary Banner
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                shadowElevation = 1.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 1152.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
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
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                SectorBadge(
                                    sector = summary.entity.sector,
                                    label = summary.entity.sectorFullLabel
                                )
                                Text(
                                    text = "CODE: ${summary.entity.code}",
                                    style = MonoSmallStyle,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = summary.entity.title,
                                style = MaterialTheme.typography.headlineLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(20.dp)
                        ) {
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "Completion",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "${summary.progressPercent}% (${summary.completedTopics}/${summary.totalTopics})",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Surface(
                                onClick = onCustomizeClick,
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Tune,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = stringResource(R.string.roadmap_customize),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }

                    CompassProgressBar(
                        progress = summary.progressPercent / 100f,
                        trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        fillColor = MaterialTheme.colorScheme.primary,
                        height = 10.dp
                    )
                }
            }
        }

        // 12-Col Split: Syllabus (8 cols) + Guidance & Resources (4 cols)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 1152.dp),
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier.weight(8f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Syllabus & Stages",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    detail.stages.forEach { stageItem ->
                        StageAccordionCard(
                            stageItem = stageItem,
                            expanded = expandedStageIds.contains(stageItem.stage.id),
                            onToggleExpanded = { onToggleStageExpanded(stageItem.stage.id) },
                            onToggleTopicCompletion = onToggleTopicCompletion,
                            onOpenTopicGuidance = onOpenTopicGuidance
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(4f),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    detail.guidance.forEach { guidance ->
                        GuidanceCard(item = guidance, compactBackground = true)
                    }
                    if (detail.resources.isNotEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLowest,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "Core resources",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                detail.resources.forEach { res ->
                                    ResourceCard(
                                        item = res,
                                        compact = true,
                                        onClick = { onResourceClick(res) }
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

@Composable
private fun SummaryMetaCol(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun SectionTabButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = if (selected) MaterialTheme.colorScheme.surfaceContainerLowest else MaterialTheme.colorScheme.surfaceContainerLow,
        shadowElevation = if (selected) 1.dp else 0.dp,
        modifier = modifier.minimumInteractiveComponentSize()
    ) {
        Box(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun StageAccordionCard(
    stageItem: StageWithTopics,
    expanded: Boolean,
    onToggleExpanded: () -> Unit,
    onToggleTopicCompletion: (String) -> Unit,
    onOpenTopicGuidance: (String) -> Unit
) {
    val isDone = stageItem.isDone
    val isInProgress = stageItem.isInProgress
    val containerColor = if (expanded) {
        MaterialTheme.colorScheme.surfaceContainerLowest
    } else {
        MaterialTheme.colorScheme.surfaceContainerLow
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = containerColor,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = if (expanded) 1.dp else 0.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("stage_card_${stageItem.stage.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onToggleExpanded)
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (!expanded || isDone || !isInProgress) {
                        Icon(
                            imageVector = if (isDone) Icons.Filled.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                            contentDescription = if (isDone) "Stage completed" else "Stage status",
                            tint = if (isDone) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        if (isInProgress) {
                            Text(
                                text = "In Progress • Stage ${stageItem.stage.stageNumber}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                        Text(
                            text = stageItem.stage.title,
                            style = if (expanded) MaterialTheme.typography.titleLarge else MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (!expanded) {
                            val sub = when {
                                isDone -> "${stageItem.completedCount} / ${stageItem.totalCount} topics completed"
                                isInProgress -> "${stageItem.completedCount} / ${stageItem.totalCount} topics in progress"
                                else -> "0 / ${stageItem.totalCount} topics • Unlocks next"
                            }
                            Text(
                                text = sub,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                Text(
                    text = when {
                        isDone -> "Done"
                        expanded || isInProgress -> "${stageItem.completedCount} / ${stageItem.totalCount}"
                        else -> "~${stageItem.stage.estimatedWeeks} wks"
                    },
                    style = MonoSmallStyle,
                    color = if (isDone) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            AnimatedVisibility(visible = expanded && stageItem.topics.isNotEmpty()) {
                Column(
                    modifier = Modifier.padding(top = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    stageItem.topics.forEach { topic ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (topic.isCompleted) {
                                MaterialTheme.colorScheme.surfaceContainerLow
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerLowest
                            },
                            border = if (topic.isCompleted) {
                                null
                            } else {
                                BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clickable { onToggleTopicCompletion(topic.id) }
                                        .testTag("topic_checkbox_${topic.id}"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    StitchCheckboxBox(checked = topic.isCompleted)
                                }

                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { onOpenTopicGuidance(topic.id) }
                                        .padding(vertical = 4.dp)
                                        .testTag("topic_open_${topic.id}"),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(end = 8.dp),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = topic.title,
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                textDecoration = if (topic.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                                            ),
                                            color = if (topic.isCompleted) {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            } else {
                                                MaterialTheme.colorScheme.onSurface
                                            }
                                        )
                                        Text(
                                            text = topic.subtitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.Filled.ChevronRight,
                                        contentDescription = "Open ${topic.title}",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(20.dp)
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

@Composable
private fun GuidanceCard(
    item: RoadmapGuidanceEntity,
    compactBackground: Boolean = false
) {
    val isMilestoneNote = item.iconType == "event_note"
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = if (compactBackground) {
            MaterialTheme.colorScheme.surfaceContainerLow
        } else {
            MaterialTheme.colorScheme.surfaceContainerLowest
        },
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = if (isMilestoneNote) Icons.Outlined.EventNote else Icons.Outlined.Lightbulb,
                    contentDescription = null,
                    tint = if (isMilestoneNote) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Text(
                text = item.body,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ResourceCard(
    item: RoadmapResourceEntity,
    compact: Boolean = false,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = if (compact) {
            MaterialTheme.colorScheme.surfaceContainerLow
        } else {
            MaterialTheme.colorScheme.surfaceContainerLowest
        },
        border = if (compact) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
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
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = item.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = if (item.iconType == "open_in_new") {
                    Icons.AutoMirrored.Outlined.OpenInNew
                } else {
                    Icons.AutoMirrored.Outlined.MenuBook
                },
                contentDescription = "Open resource details",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun EmptySectionNotice(text: String) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(16.dp)
        )
    }
}
