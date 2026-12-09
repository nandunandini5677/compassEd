package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.TravelExplore
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.repository.RoadmapSummary
import com.example.ui.components.CompassBottomNavBar
import com.example.ui.components.CompassDesktopSidebar
import com.example.ui.components.CompassSharedHeader
import com.example.ui.components.RootTab
import com.example.ui.components.SectorBadge
import com.example.ui.theme.MonoSmallStyle
import com.example.ui.viewmodel.ExplorerSectorFilter
import com.example.ui.viewmodel.ExplorerUiState

@Composable
fun CareerSectorExplorerScreen(
    uiState: ExplorerUiState,
    streakDays: Int,
    onSearchQueryChanged: (String) -> Unit,
    onSectorFilterSelected: (ExplorerSectorFilter) -> Unit,
    onViewRoadmap: (String) -> Unit,
    onNavigateDashboard: () -> Unit,
    onNavigateRoadmaps: () -> Unit,
    onNavigateBuild: () -> Unit,
    onNavigateProfile: () -> Unit
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWide = maxWidth >= 760.dp

        if (isWide) {
            Row(modifier = Modifier.fillMaxSize()) {
                CompassDesktopSidebar(
                    selectedTab = RootTab.EXPLORE,
                    streakDays = streakDays,
                    onDashboardClick = onNavigateDashboard,
                    onExploreClick = {},
                    onRoadmapsClick = onNavigateRoadmaps,
                    onBuildClick = onNavigateBuild,
                    onProfileClick = onNavigateProfile
                )
                ExplorerBody(
                    uiState = uiState,
                    isWide = true,
                    onSearchQueryChanged = onSearchQueryChanged,
                    onSectorFilterSelected = onSectorFilterSelected,
                    onViewRoadmap = onViewRoadmap,
                    onNavigateBuild = onNavigateBuild,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
            }
        } else {
            Scaffold(
                containerColor = MaterialTheme.colorScheme.surface,
                topBar = {
                    CompassSharedHeader(
                        streakDays = streakDays,
                        onProfileClick = onNavigateProfile
                    )
                },
                bottomBar = {
                    CompassBottomNavBar(
                        selectedTab = RootTab.EXPLORE,
                        onDashboardClick = onNavigateDashboard,
                        onExploreClick = {},
                        onRoadmapsClick = onNavigateRoadmaps,
                        onBuildClick = onNavigateBuild
                    )
                }
            ) { innerPadding ->
                ExplorerBody(
                    uiState = uiState,
                    isWide = false,
                    onSearchQueryChanged = onSearchQueryChanged,
                    onSectorFilterSelected = onSectorFilterSelected,
                    onViewRoadmap = onViewRoadmap,
                    onNavigateBuild = onNavigateBuild,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ExplorerBody(
    uiState: ExplorerUiState,
    isWide: Boolean,
    onSearchQueryChanged: (String) -> Unit,
    onSectorFilterSelected: (ExplorerSectorFilter) -> Unit,
    onViewRoadmap: (String) -> Unit,
    onNavigateBuild: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(
            horizontal = if (isWide) 24.dp else 16.dp,
            vertical = if (isWide) 24.dp else 16.dp
        ),
        verticalArrangement = Arrangement.spacedBy(if (isWide) 24.dp else 16.dp)
    ) {
        // Title + Search (Inline on Desktop, Stacked on Mobile)
        item {
            if (isWide) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 1152.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.explore_title),
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = stringResource(R.string.explore_subtitle),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    ExplorerSearchField(
                        query = uiState.searchQuery,
                        onQueryChanged = onSearchQueryChanged,
                        modifier = Modifier.width(320.dp)
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = stringResource(R.string.explore_title),
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = stringResource(R.string.explore_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    ExplorerSearchField(
                        query = uiState.searchQuery,
                        onQueryChanged = onSearchQueryChanged,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // Sector Filter Chips
        item {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SectorFilterChip(
                    label = stringResource(R.string.explore_all_sectors),
                    selected = uiState.sectorFilter == ExplorerSectorFilter.ALL,
                    onClick = { onSectorFilterSelected(ExplorerSectorFilter.ALL) },
                    testTag = "chip_sector_all"
                )
                SectorFilterChip(
                    label = stringResource(R.string.explore_government),
                    selected = uiState.sectorFilter == ExplorerSectorFilter.GOVERNMENT,
                    onClick = { onSectorFilterSelected(ExplorerSectorFilter.GOVERNMENT) },
                    testTag = "chip_sector_government"
                )
                SectorFilterChip(
                    label = stringResource(R.string.explore_private),
                    selected = uiState.sectorFilter == ExplorerSectorFilter.PRIVATE,
                    onClick = { onSectorFilterSelected(ExplorerSectorFilter.PRIVATE) },
                    testTag = "chip_sector_private"
                )
            }
        }

        // Career Track Cards (1 col mobile, 2 col wide)
        if (uiState.filteredRoadmaps.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.TravelExplore,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(36.dp)
                        )
                        Text(
                            text = "No matching career roadmaps found",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Try clearing your search or create a custom path for your goal.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(
                            onClick = {
                                onSearchQueryChanged("")
                                onSectorFilterSelected(ExplorerSectorFilter.ALL)
                            },
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("Reset Filters", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        } else if (isWide) {
            val rows = uiState.filteredRoadmaps.chunked(2)
            items(rows.size) { rowIndex ->
                val pair = rows[rowIndex]
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 1152.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    pair.forEach { summary ->
                        CareerTrackCard(
                            summary = summary,
                            onViewRoadmap = { onViewRoadmap(summary.entity.id) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (pair.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        } else {
            items(uiState.filteredRoadmaps.size) { index ->
                val summary = uiState.filteredRoadmaps[index]
                CareerTrackCard(
                    summary = summary,
                    onViewRoadmap = { onViewRoadmap(summary.entity.id) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Custom Goal Prompt Banner
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 1152.dp)
            ) {
                Row(
                    modifier = Modifier.padding(if (isWide) 24.dp else 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.explore_custom_prompt_title),
                            style = if (isWide) MaterialTheme.typography.titleLarge else MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = stringResource(R.string.explore_custom_prompt_subtitle),
                            style = if (isWide) MaterialTheme.typography.bodyMedium else MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        onClick = onNavigateBuild,
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("explore_build_own_button")
                    ) {
                        Text(
                            text = if (isWide) "Build Custom Roadmap" else stringResource(R.string.explore_build_own),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ExplorerSearchField(
    query: String,
    onQueryChanged: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChanged,
        singleLine = true,
        placeholder = {
            Text(
                text = stringResource(R.string.explore_search_placeholder),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Outlined.Search,
                contentDescription = "Search",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChanged("") }) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = "Clear search",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = modifier.testTag("explore_search_input")
    )
}

@Composable
private fun SectorFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerLow,
        border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag(testTag)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
        )
    }
}

@Composable
private fun CareerTrackCard(
    summary: RoadmapSummary,
    onViewRoadmap: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 1.dp,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SectorBadge(
                        sector = summary.entity.sector,
                        label = summary.entity.sectorBadgeLabel
                    )
                    Text(
                        text = summary.entity.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Text(
                    text = summary.entity.timelineShort,
                    style = MonoSmallStyle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = summary.entity.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${summary.totalTopics} topics • ${summary.entity.totalStages} stages",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Button(
                    onClick = onViewRoadmap,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    modifier = Modifier.testTag("view_roadmap_${summary.entity.id}")
                ) {
                    Text(
                        text = stringResource(R.string.explore_view_roadmap),
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }
    }
}
