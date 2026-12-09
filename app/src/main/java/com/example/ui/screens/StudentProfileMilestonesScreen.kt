package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.repository.CompassRepository
import com.example.ui.components.CompassBottomNavBar
import com.example.ui.components.CompassContextualHeader
import com.example.ui.components.CompassDesktopSidebar
import com.example.ui.components.CompassProgressBar
import com.example.ui.components.RootTab
import com.example.ui.components.StitchCheckboxBox
import com.example.ui.components.StreakPill
import com.example.ui.theme.MonoSmallStyle
import com.example.ui.viewmodel.ProfileUiState

@Composable
fun StudentProfileMilestonesScreen(
    uiState: ProfileUiState,
    onBackClick: () -> Unit,
    onToggleDailyFocusReminder: (Boolean) -> Unit,
    onToggleWeeklyMentorDigest: (Boolean) -> Unit,
    onNavigateDashboard: () -> Unit,
    onNavigateExplore: () -> Unit,
    onNavigateRoadmaps: () -> Unit,
    onNavigateBuild: () -> Unit
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWide = maxWidth >= 760.dp

        if (isWide) {
            Row(modifier = Modifier.fillMaxSize()) {
                CompassDesktopSidebar(
                    selectedTab = null,
                    streakDays = uiState.preferences.streakDays,
                    onDashboardClick = onNavigateDashboard,
                    onExploreClick = onNavigateExplore,
                    onRoadmapsClick = onNavigateRoadmaps,
                    onBuildClick = onNavigateBuild,
                    onProfileClick = {}
                )
                ProfileBody(
                    uiState = uiState,
                    isWide = true,
                    onToggleDailyFocusReminder = onToggleDailyFocusReminder,
                    onToggleWeeklyMentorDigest = onToggleWeeklyMentorDigest,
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
                        title = stringResource(R.string.profile_title),
                        subtitle = stringResource(R.string.profile_subtitle),
                        onBackClick = onBackClick,
                        trailingContent = {
                            StreakPill(streakDays = uiState.preferences.streakDays)
                        }
                    )
                },
                bottomBar = {
                    CompassBottomNavBar(
                        selectedTab = null,
                        onDashboardClick = onNavigateDashboard,
                        onExploreClick = onNavigateExplore,
                        onRoadmapsClick = onNavigateRoadmaps,
                        onBuildClick = onNavigateBuild
                    )
                }
            ) { innerPadding ->
                ProfileBody(
                    uiState = uiState,
                    isWide = false,
                    onToggleDailyFocusReminder = onToggleDailyFocusReminder,
                    onToggleWeeklyMentorDigest = onToggleWeeklyMentorDigest,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                )
            }
        }
    }
}

@Composable
private fun ProfileBody(
    uiState: ProfileUiState,
    isWide: Boolean,
    onToggleDailyFocusReminder: (Boolean) -> Unit,
    onToggleWeeklyMentorDigest: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val hoursLogged = CompassRepository.formatHours(uiState.preferences.totalStudyHours)
        .replace(" hrs", "h")
        .replace(" hr", "h")

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(if (isWide) 24.dp else 16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        if (isWide) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 900.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = stringResource(R.string.profile_title),
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = stringResource(R.string.profile_subtitle),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Student Identity Card
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                shadowElevation = 1.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 900.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stringResource(R.string.student_initials),
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = stringResource(R.string.student_name),
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = stringResource(R.string.student_profile_bio),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ProfileStatCol(
                            value = "${uiState.totalTopicsCompleted}",
                            label = "Topics done",
                            modifier = Modifier.weight(1f)
                        )
                        ProfileStatCol(
                            value = hoursLogged,
                            label = "Study logged",
                            modifier = Modifier.weight(1f)
                        )
                        ProfileStatCol(
                            value = "${uiState.activeRoadmaps.size}",
                            label = "Active goals",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Sector Progress Breakdown
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 900.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = stringResource(R.string.profile_sector_progress),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    uiState.activeRoadmaps.forEachIndexed { idx, summary ->
                        val isGovt = summary.entity.sector == "GOVERNMENT"
                        val shortSector = when (summary.entity.sector) {
                            "GOVERNMENT" -> "Government"
                            "PRIVATE" -> "Private"
                            else -> "Hybrid"
                        }
                        val shortName = summary.entity.title.split(" ").take(2).joinToString(" ")
                        val accentColor = if (idx % 2 == 0 || isGovt) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.secondary
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "$shortSector • $shortName",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${summary.progressPercent}%",
                                    style = MonoSmallStyle,
                                    color = accentColor
                                )
                            }
                            CompassProgressBar(
                                progress = summary.progressPercent / 100f,
                                trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                fillColor = accentColor,
                                height = 8.dp
                            )
                        }
                    }
                }
            }
        }

        // Milestone History
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 900.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.profile_milestone_history),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${uiState.milestones.size} recent",
                        style = MonoSmallStyle,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    uiState.milestones.take(8).forEach { milestone ->
                        val isAward = milestone.iconType == "workspace_premium"
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLowest,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(end = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isAward) Icons.Filled.WorkspacePremium else Icons.Filled.Verified,
                                        contentDescription = null,
                                        tint = if (isAward) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = milestone.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = milestone.subtitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Text(
                                    text = milestone.dateLabel,
                                    style = MonoSmallStyle,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // Study Preferences
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 900.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = stringResource(R.string.profile_study_reminders),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )

                ReminderToggleCard(
                    title = stringResource(R.string.profile_daily_reminder),
                    subtitle = stringResource(R.string.profile_daily_reminder_sub),
                    checked = uiState.preferences.dailyFocusReminder,
                    onClick = { onToggleDailyFocusReminder(!uiState.preferences.dailyFocusReminder) },
                    testTag = "toggle_daily_reminder"
                )
                ReminderToggleCard(
                    title = stringResource(R.string.profile_weekly_digest),
                    subtitle = stringResource(R.string.profile_weekly_digest_sub),
                    checked = uiState.preferences.weeklyMentorDigest,
                    onClick = { onToggleWeeklyMentorDigest(!uiState.preferences.weeklyMentorDigest) },
                    testTag = "toggle_weekly_digest"
                )
            }
        }
    }
}

@Composable
private fun ProfileStatCol(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ReminderToggleCard(
    title: String,
    subtitle: String,
    checked: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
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
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            StitchCheckboxBox(checked = checked)
        }
    }
}
