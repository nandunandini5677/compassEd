package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "roadmaps")
data class RoadmapEntity(
    @PrimaryKey val id: String,
    val code: String,
    val title: String,
    val sector: String, // "GOVERNMENT", "PRIVATE", "HYBRID"
    val sectorBadgeLabel: String, // "Government", "Private Sector", "Both / Hybrid"
    val sectorFullLabel: String, // "Government Sector", "Private Sector", "Both / Hybrid"
    val description: String,
    val timelineShort: String, // "24 wks"
    val timelineFull: String, // "24 weeks"
    val weeklyHours: Int,
    val totalStages: Int,
    val declaredTotalTopics: Int,
    val baselineCompletedOffset: Int,
    val weeksLeft: Int,
    val isActive: Boolean,
    val isPrimary: Boolean,
    val createdAt: Long
)

@Entity(tableName = "stages")
data class StageEntity(
    @PrimaryKey val id: String,
    val roadmapId: String,
    val stageNumber: Int,
    val orderIndex: Int,
    val title: String,
    val estimatedWeeks: Int,
    val declaredTopicCount: Int
)

@Entity(tableName = "topics")
data class TopicEntity(
    @PrimaryKey val id: String,
    val roadmapId: String,
    val stageId: String,
    val orderIndex: Int,
    val code: String,
    val title: String,
    val subtitle: String,
    val description: String,
    val estimatedHours: Float,
    val isCompleted: Boolean,
    val isBookmarked: Boolean,
    val userNotes: String,
    val studyMaterialTitle: String,
    val studyMaterialSubtitle: String
)

@Entity(tableName = "subtopics")
data class SubtopicEntity(
    @PrimaryKey val id: String,
    val topicId: String,
    val orderIndex: Int,
    val title: String,
    val subtitle: String,
    val isCompleted: Boolean
)

@Entity(tableName = "guidance_steps")
data class GuidanceStepEntity(
    @PrimaryKey val id: String,
    val topicId: String,
    val stepNumber: Int,
    val title: String,
    val description: String
)

@Entity(tableName = "roadmap_guidance")
data class RoadmapGuidanceEntity(
    @PrimaryKey val id: String,
    val roadmapId: String,
    val title: String,
    val body: String,
    val iconType: String
)

@Entity(tableName = "roadmap_resources")
data class RoadmapResourceEntity(
    @PrimaryKey val id: String,
    val roadmapId: String,
    val title: String,
    val subtitle: String,
    val iconType: String,
    val detailDescription: String
)

@Entity(tableName = "daily_focus_tasks")
data class DailyFocusTaskEntity(
    @PrimaryKey val id: String,
    val title: String,
    val subtitle: String,
    val durationLabel: String,
    val roadmapId: String?,
    val topicId: String?,
    val isCompleted: Boolean,
    val orderIndex: Int
)

@Entity(tableName = "milestones")
data class MilestoneEntity(
    @PrimaryKey val id: String,
    val title: String,
    val subtitle: String,
    val dateLabel: String,
    val iconType: String,
    val createdAt: Long
)
