package com.example.data.repository

import com.example.ai.GeneratedRoadmapPlan
import com.example.data.local.CompassDao
import com.example.data.local.DailyFocusTaskEntity
import com.example.data.local.GuidanceStepEntity
import com.example.data.local.MilestoneEntity
import com.example.data.local.RoadmapEntity
import com.example.data.local.RoadmapGuidanceEntity
import com.example.data.local.RoadmapResourceEntity
import com.example.data.local.StageEntity
import com.example.data.local.SubtopicEntity
import com.example.data.local.TopicEntity
import com.example.data.preferences.UserPreferences
import com.example.data.preferences.UserPreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.util.Locale
import java.util.UUID
import kotlin.math.roundToInt

data class RoadmapSummary(
    val entity: RoadmapEntity,
    val completedTopics: Int,
    val totalTopics: Int,
    val progressPercent: Int,
    val nextTopicTitle: String,
    val nextTopicId: String?
)

data class StageWithTopics(
    val stage: StageEntity,
    val topics: List<TopicEntity>,
    val completedCount: Int,
    val totalCount: Int
) {
    val isDone: Boolean get() = totalCount > 0 && completedCount >= totalCount
    val isInProgress: Boolean get() = !isDone && completedCount > 0
}

data class RoadmapDetail(
    val summary: RoadmapSummary,
    val stages: List<StageWithTopics>,
    val guidance: List<RoadmapGuidanceEntity>,
    val resources: List<RoadmapResourceEntity>
)

data class TopicDetail(
    val topic: TopicEntity,
    val stageTitle: String,
    val subtopics: List<SubtopicEntity>,
    val guidanceSteps: List<GuidanceStepEntity>
)

class CompassRepository(
    private val dao: CompassDao,
    private val prefsRepo: UserPreferencesRepository
) {
    val userPreferences: Flow<UserPreferences> = prefsRepo.preferences
    val dailyFocusTasks: Flow<List<DailyFocusTaskEntity>> = dao.observeDailyFocusTasks()
    val milestones: Flow<List<MilestoneEntity>> = dao.observeMilestones()

    suspend fun ensureSeeded() {
        CurriculumSeeder.seedIfEmpty(dao)
    }

    val roadmapSummaries: Flow<List<RoadmapSummary>> = combine(
        dao.observeAllRoadmaps(),
        dao.observeAllTopics()
    ) { roadmaps, allTopics ->
        val topicsByRoadmap = allTopics.groupBy { it.roadmapId }
        roadmaps.map { roadmap ->
            computeSummary(roadmap, topicsByRoadmap[roadmap.id].orEmpty())
        }
    }

    fun observeRoadmapDetail(roadmapId: String): Flow<RoadmapDetail?> = combine(
        dao.observeRoadmap(roadmapId),
        dao.observeStagesForRoadmap(roadmapId),
        dao.observeTopicsForRoadmap(roadmapId),
        dao.observeRoadmapGuidance(roadmapId),
        dao.observeRoadmapResources(roadmapId)
    ) { roadmap, stages, topics, guidance, resources ->
        if (roadmap == null) return@combine null
        val summary = computeSummary(roadmap, topics)
        val topicsByStage = topics.groupBy { it.stageId }
        val stagesWithTopics = stages.map { stage ->
            val stageTopics = topicsByStage[stage.id].orEmpty()
            val completedInStage = stageTopics.count { it.isCompleted }
            val totalInStage = maxOf(stage.declaredTopicCount, stageTopics.size)
            StageWithTopics(
                stage = stage,
                topics = stageTopics,
                completedCount = completedInStage,
                totalCount = totalInStage
            )
        }
        RoadmapDetail(
            summary = summary,
            stages = stagesWithTopics,
            guidance = guidance,
            resources = resources
        )
    }

    fun observeTopicDetail(topicId: String): Flow<TopicDetail?> = combine(
        dao.observeTopic(topicId),
        dao.observeAllStages(),
        dao.observeSubtopicsForTopic(topicId),
        dao.observeGuidanceStepsForTopic(topicId)
    ) { topic, stages, subtopics, steps ->
        if (topic == null) return@combine null
        val stage = stages.firstOrNull { it.id == topic.stageId }
        val stageTitle = stage?.let {
            val cleanTitle = it.title.removePrefix("Stage ${it.stageNumber}: ").trim()
            "Stage ${it.stageNumber} • $cleanTitle"
        } ?: "Stage"
        TopicDetail(
            topic = topic,
            stageTitle = stageTitle,
            subtopics = subtopics,
            guidanceSteps = steps
        )
    }

    suspend fun toggleDailyTask(task: DailyFocusTaskEntity) {
        val next = !task.isCompleted
        dao.updateDailyTaskCompleted(task.id, next)
        prefsRepo.adjustStudyHours(if (next) 0.75f else -0.75f)
        if (next && task.topicId != null) {
            val topic = dao.getTopic(task.topicId)
            if (topic != null && !topic.isCompleted) {
                dao.updateTopicCompleted(topic.id, true)
                recordMilestoneIfNeeded(topic)
            }
        }
    }

    suspend fun toggleTopicCompletion(topicId: String) {
        val topic = dao.getTopic(topicId) ?: return
        val next = !topic.isCompleted
        dao.updateTopicCompleted(topicId, next)
        prefsRepo.adjustStudyHours(if (next) topic.estimatedHours else -topic.estimatedHours)
        if (next) {
            recordMilestoneIfNeeded(topic)
        }
    }

    suspend fun toggleTopicBookmark(topicId: String) {
        val topic = dao.getTopic(topicId) ?: return
        dao.updateTopicBookmarked(topicId, !topic.isBookmarked)
    }

    suspend fun updateTopicNotes(topicId: String, notes: String) {
        dao.updateTopicNotes(topicId, notes)
    }

    suspend fun toggleSubtopicCompletion(subtopicId: String, currentlyCompleted: Boolean) {
        dao.updateSubtopicCompleted(subtopicId, !currentlyCompleted)
    }

    suspend fun activateAndSelectRoadmap(roadmapId: String) {
        dao.updateRoadmapActive(roadmapId, true)
        prefsRepo.setSelectedRoadmapId(roadmapId)
    }

    suspend fun selectRoadmap(roadmapId: String) {
        prefsRepo.setSelectedRoadmapId(roadmapId)
    }

    suspend fun setDailyFocusReminder(enabled: Boolean) {
        prefsRepo.setDailyFocusReminder(enabled)
    }

    suspend fun setWeeklyMentorDigest(enabled: Boolean) {
        prefsRepo.setWeeklyMentorDigest(enabled)
    }

    suspend fun createCustomRoadmap(
        goalTitle: String,
        sector: String,
        timelineLabel: String,
        weeklyHours: Int,
        topicsInput: List<String>,
        includeMentorGuidance: Boolean
    ): String {
        val cleanGoal = goalTitle.trim().ifEmpty { "Custom Career Track" }
        val cleanTopics = topicsInput.map { it.trim() }.filter { it.isNotEmpty() }.distinct()
            .ifEmpty { listOf("Foundational Theory", "Applied Practice", "Portfolio Project") }

        val id = "custom-${UUID.randomUUID().toString().take(8)}"
        val prefix = cleanGoal.split(" ")
            .filter { it.isNotBlank() }
            .take(3)
            .joinToString("") { it.first().uppercaseChar().toString() }
            .ifEmpty { "CUS" }
        val code = "$prefix-2027"

        val (sectorCode, badgeLabel, fullLabel) = when (sector) {
            "PRIVATE" -> Triple("PRIVATE", "Private Sector", "Private Sector")
            "GOVERNMENT" -> Triple("GOVERNMENT", "Government", "Government Sector")
            else -> Triple("HYBRID", "Both / Hybrid", "Both / Hybrid")
        }

        val weeks = when (timelineLabel) {
            "3 Months" -> 12
            "6 Months" -> 24
            "1 Year" -> 52
            else -> 104
        }

        val stageCount = 3
        val roadmap = RoadmapEntity(
            id = id,
            code = code,
            title = cleanGoal,
            sector = sectorCode,
            sectorBadgeLabel = badgeLabel,
            sectorFullLabel = fullLabel,
            description = "Custom $timelineLabel roadmap for $cleanGoal covering ${cleanTopics.joinToString(", ")}.",
            timelineShort = "$weeks wks",
            timelineFull = "$weeks weeks",
            weeklyHours = weeklyHours,
            totalStages = stageCount,
            declaredTotalTopics = cleanTopics.size + 3,
            baselineCompletedOffset = 0,
            weeksLeft = weeks,
            isActive = true,
            isPrimary = false,
            createdAt = System.currentTimeMillis()
        )

        val stage1Id = "$id-stage-1"
        val stage2Id = "$id-stage-2"
        val stage3Id = "$id-stage-3"

        val stage1Topics = mutableListOf<String>()
        val stage2Topics = mutableListOf<String>()
        val stage3Topics = mutableListOf<String>()

        cleanTopics.forEachIndexed { idx, topicName ->
            when (idx % 3) {
                0 -> stage1Topics += topicName
                1 -> stage2Topics += topicName
                else -> stage3Topics += topicName
            }
        }
        if (stage1Topics.isEmpty()) stage1Topics += "Core Foundations"
        if (stage2Topics.isEmpty()) stage2Topics += "Applied Systems & Practice"
        if (stage3Topics.isEmpty()) stage3Topics += "Capstone & Exam Readiness"
        stage2Topics += "$cleanGoal Case Study"
        stage3Topics += "Mock Assessment & Interview Prep"
        stage3Topics += "Final Portfolio Review"

        val stages = listOf(
            StageEntity(stage1Id, id, 1, 1, "Stage 1: Core Foundations", (weeks / 3).coerceAtLeast(2), stage1Topics.size),
            StageEntity(stage2Id, id, 2, 2, "Applied Practice & Depth", (weeks / 3).coerceAtLeast(2), stage2Topics.size),
            StageEntity(stage3Id, id, 3, 3, "Stage 3: Mastery & Readiness", (weeks - 2 * (weeks / 3)).coerceAtLeast(2), stage3Topics.size)
        )

        val allTopicNames = listOf(
            Triple(stage1Id, 1, stage1Topics),
            Triple(stage2Id, 2, stage2Topics),
            Triple(stage3Id, 3, stage3Topics)
        )

        val topics = mutableListOf<TopicEntity>()
        val subtopics = mutableListOf<SubtopicEntity>()
        val guidanceSteps = mutableListOf<GuidanceStepEntity>()
        var globalOrder = 1

        allTopicNames.forEach { (stageId, stageNum, list) ->
            list.forEachIndexed { idx, topicTitle ->
                val topicId = "$id-t-${stageNum}-${idx + 1}"
                val topicCode = "$prefix-$stageNum.${idx + 1}"
                topics += TopicEntity(
                    id = topicId,
                    roadmapId = id,
                    stageId = stageId,
                    orderIndex = globalOrder++,
                    code = topicCode,
                    title = topicTitle,
                    subtitle = "$cleanGoal • 3 hrs",
                    description = "Build structured mastery of $topicTitle tailored to your $cleanGoal roadmap ($timelineLabel target).",
                    estimatedHours = 3f,
                    isCompleted = false,
                    isBookmarked = false,
                    userNotes = "",
                    studyMaterialTitle = "$topicTitle Study Guide",
                    studyMaterialSubtitle = "Curated Module • Practice Brief"
                )
                subtopics += listOf(
                    SubtopicEntity("sub-$topicId-1", topicId, 1, "Core concepts of $topicTitle", "Foundational definitions and principles", false),
                    SubtopicEntity("sub-$topicId-2", topicId, 2, "Applied problems & workflow", "Hands-on practice for $cleanGoal", false),
                    SubtopicEntity("sub-$topicId-3", topicId, 3, "Self-check & synthesis", "Timed review and summary notes", false)
                )
                guidanceSteps += listOf(
                    GuidanceStepEntity("step-$topicId-1", topicId, 1, "Map core principles", "Break $topicTitle into 3 concrete sub-skills before starting."),
                    GuidanceStepEntity("step-$topicId-2", topicId, 2, "Practice with real benchmarks", "Work through a practical problem set aligned with $sectorCode expectations."),
                    GuidanceStepEntity("step-$topicId-3", topicId, 3, "Record revision notes", "Summarize key formulas or policy takeaways in your personal notes below.")
                )
            }
        }

        val guidanceList = if (includeMentorGuidance) {
            listOf(
                RoadmapGuidanceEntity(
                    id = "guid-$id-1",
                    roadmapId = id,
                    title = "Weekly study strategy",
                    body = "Allocate your $weeklyHours hrs/wk into 60% deep concept study, 25% applied problem solving, and 15% weekly recall reviews.",
                    iconType = "lightbulb"
                ),
                RoadmapGuidanceEntity(
                    id = "guid-$id-2",
                    roadmapId = id,
                    title = "Target milestone checkpoint",
                    body = "Complete Stage 1 within ${(weeks / 3).coerceAtLeast(2)} weeks so you stay ahead of your $timelineLabel goal for $cleanGoal.",
                    iconType = "event_note"
                )
            )
        } else {
            emptyList()
        }

        val resourcesList = if (includeMentorGuidance) {
            listOf(
                RoadmapResourceEntity(
                    id = "res-$id-1",
                    roadmapId = id,
                    title = "$cleanGoal Foundations Handbook",
                    subtitle = "Core Syllabus • Structured Reading",
                    iconType = "menu_book",
                    detailDescription = "Primary reference covering ${cleanTopics.take(2).joinToString(" & ")}."
                ),
                RoadmapResourceEntity(
                    id = "res-$id-2",
                    roadmapId = id,
                    title = "${cleanTopics.first()} Practice Archive",
                    subtitle = "Exercises & Benchmarks • Weekly Set",
                    iconType = "open_in_new",
                    detailDescription = "Curated problems and case studies aligned to $fullLabel standards."
                )
            )
        } else {
            emptyList()
        }

        dao.insertRoadmaps(listOf(roadmap))
        dao.insertStages(stages)
        dao.insertTopics(topics)
        dao.insertSubtopics(subtopics)
        dao.insertGuidanceSteps(guidanceSteps)
        if (guidanceList.isNotEmpty()) dao.insertRoadmapGuidance(guidanceList)
        if (resourcesList.isNotEmpty()) dao.insertRoadmapResources(resourcesList)
        dao.insertMilestone(
            MilestoneEntity(
                id = "mile-create-$id",
                title = cleanGoal,
                subtitle = "$badgeLabel • Roadmap created",
                dateLabel = "Today",
                iconType = "workspace_premium",
                createdAt = System.currentTimeMillis()
            )
        )
        prefsRepo.setSelectedRoadmapId(id)
        return id
    }

    suspend fun saveGeneratedRoadmap(
        goalTitle: String,
        sector: String,
        timelineLabel: String,
        weeklyHours: Int,
        plan: GeneratedRoadmapPlan,
        includeMentorGuidance: Boolean
    ): String {
        val cleanGoal = goalTitle.trim().ifEmpty { "Custom Career Track" }
        val id = "ai-${UUID.randomUUID().toString().take(8)}"
        val prefix = cleanGoal.split(" ")
            .filter { it.isNotBlank() }
            .take(3)
            .joinToString("") { it.first().uppercaseChar().toString() }
            .ifEmpty { "AIM" }
        val code = "$prefix-2027"

        val (sectorCode, badgeLabel, fullLabel) = when (sector) {
            "PRIVATE" -> Triple("PRIVATE", "Private Sector", "Private Sector")
            "GOVERNMENT" -> Triple("GOVERNMENT", "Government", "Government Sector")
            else -> Triple("HYBRID", "Both / Hybrid", "Both / Hybrid")
        }

        val defaultWeeks = when (timelineLabel) {
            "3 Months" -> 12
            "6 Months" -> 24
            "1 Year" -> 52
            else -> 104
        }
        val totalWeeks = plan.stages.sumOf { it.estimatedWeeks }.takeIf { it > 0 } ?: defaultWeeks
        val totalTopicsCount = plan.stages.sumOf { it.topics.size }.coerceAtLeast(1)

        val roadmap = RoadmapEntity(
            id = id,
            code = code,
            title = cleanGoal,
            sector = sectorCode,
            sectorBadgeLabel = badgeLabel,
            sectorFullLabel = fullLabel,
            description = plan.description.ifBlank {
                "Personalized $timelineLabel roadmap for $cleanGoal."
            },
            timelineShort = "$totalWeeks wks",
            timelineFull = "$totalWeeks weeks",
            weeklyHours = weeklyHours,
            totalStages = plan.stages.size,
            declaredTotalTopics = totalTopicsCount,
            baselineCompletedOffset = 0,
            weeksLeft = totalWeeks,
            isActive = true,
            isPrimary = false,
            createdAt = System.currentTimeMillis()
        )

        val stages = mutableListOf<StageEntity>()
        val topics = mutableListOf<TopicEntity>()
        val subtopics = mutableListOf<SubtopicEntity>()
        val guidanceSteps = mutableListOf<GuidanceStepEntity>()
        var globalOrder = 1

        plan.stages.forEachIndexed { stageIdx, genStage ->
            val stageNum = stageIdx + 1
            val stageId = "$id-stage-$stageNum"
            val cleanStageTitle = genStage.title
                .removePrefix("Stage $stageNum:")
                .removePrefix("Stage $stageNum")
                .trim()
                .ifEmpty { "Stage $stageNum" }
            val formattedStageTitle = if (stageNum == 2) cleanStageTitle else "Stage $stageNum: $cleanStageTitle"

            stages += StageEntity(
                id = stageId,
                roadmapId = id,
                orderIndex = stageNum,
                stageNumber = stageNum,
                title = formattedStageTitle,
                estimatedWeeks = genStage.estimatedWeeks.coerceAtLeast(1),
                declaredTopicCount = genStage.topics.size
            )

            genStage.topics.forEachIndexed { topicIdx, genTopic ->
                val topicId = "$id-t-$stageNum-${topicIdx + 1}"
                val topicCode = "$prefix-$stageNum.${topicIdx + 1}"
                val hoursFormatted = formatHours(genTopic.estimatedHours)
                topics += TopicEntity(
                    id = topicId,
                    roadmapId = id,
                    stageId = stageId,
                    orderIndex = globalOrder++,
                    code = topicCode,
                    title = genTopic.title.ifBlank { "Topic $stageNum.${topicIdx + 1}" },
                    subtitle = genTopic.subtitle.ifBlank { "$cleanStageTitle • $hoursFormatted" },
                    description = genTopic.description.ifBlank {
                        "Master ${genTopic.title} as part of your $cleanGoal roadmap."
                    },
                    estimatedHours = genTopic.estimatedHours,
                    isCompleted = false,
                    isBookmarked = false,
                    userNotes = "",
                    studyMaterialTitle = genTopic.studyMaterialTitle.ifBlank { "${genTopic.title} Study Guide" },
                    studyMaterialSubtitle = genTopic.studyMaterialSubtitle.ifBlank { "Recommended Reading • Practice" }
                )

                genTopic.subtopics.forEachIndexed { subIdx, genSub ->
                    if (genSub.title.isNotBlank()) {
                        subtopics += SubtopicEntity(
                            id = "sub-$topicId-${subIdx + 1}",
                            topicId = topicId,
                            orderIndex = subIdx + 1,
                            title = genSub.title,
                            subtitle = genSub.subtitle.ifBlank { "Core concept checkpoint" },
                            isCompleted = false
                        )
                    }
                }

                genTopic.guidanceSteps.forEachIndexed { stepIdx, genStep ->
                    if (genStep.title.isNotBlank()) {
                        guidanceSteps += GuidanceStepEntity(
                            id = "step-$topicId-${stepIdx + 1}",
                            topicId = topicId,
                            stepNumber = stepIdx + 1,
                            title = genStep.title,
                            description = genStep.description.ifBlank { "Apply this concept in practice." }
                        )
                    }
                }
            }
        }

        val guidanceList = if (includeMentorGuidance) {
            plan.mentorGuidance.mapIndexed { idx, g ->
                RoadmapGuidanceEntity(
                    id = "guid-$id-${idx + 1}",
                    roadmapId = id,
                    title = g.title,
                    body = g.body,
                    iconType = if (idx % 2 == 0) "lightbulb" else "event_note"
                )
            }
        } else {
            emptyList()
        }

        val resourcesList = if (includeMentorGuidance) {
            plan.resources.mapIndexed { idx, r ->
                RoadmapResourceEntity(
                    id = "res-$id-${idx + 1}",
                    roadmapId = id,
                    title = r.title,
                    subtitle = r.subtitle,
                    iconType = if (idx % 2 == 0) "menu_book" else "open_in_new",
                    detailDescription = r.detailDescription.ifBlank { r.subtitle }
                )
            }
        } else {
            emptyList()
        }

        dao.insertRoadmaps(listOf(roadmap))
        dao.insertStages(stages)
        dao.insertTopics(topics)
        if (subtopics.isNotEmpty()) dao.insertSubtopics(subtopics)
        if (guidanceSteps.isNotEmpty()) dao.insertGuidanceSteps(guidanceSteps)
        if (guidanceList.isNotEmpty()) dao.insertRoadmapGuidance(guidanceList)
        if (resourcesList.isNotEmpty()) dao.insertRoadmapResources(resourcesList)
        dao.insertMilestone(
            MilestoneEntity(
                id = "mile-create-$id",
                title = cleanGoal,
                subtitle = "$badgeLabel • AI roadmap generated",
                dateLabel = "Today",
                iconType = "workspace_premium",
                createdAt = System.currentTimeMillis()
            )
        )
        prefsRepo.setSelectedRoadmapId(id)
        return id
    }

    private suspend fun recordMilestoneIfNeeded(topic: TopicEntity) {
        val roadmap = dao.getRoadmap(topic.roadmapId)
        val shortName = roadmap?.title?.split(" ")?.take(2)?.joinToString(" ") ?: "Roadmap"
        dao.insertMilestone(
            MilestoneEntity(
                id = "mile-${topic.id}",
                title = topic.title,
                subtitle = "$shortName • Topic mastered",
                dateLabel = "Today",
                iconType = "verified",
                createdAt = System.currentTimeMillis()
            )
        )
    }

    private fun computeSummary(roadmap: RoadmapEntity, topics: List<TopicEntity>): RoadmapSummary {
        val actualCompleted = topics.count { it.isCompleted }
        val total = maxOf(roadmap.declaredTotalTopics, topics.size)
        val completed = (actualCompleted + roadmap.baselineCompletedOffset).coerceIn(0, total)
        val percent = if (total > 0) ((completed.toFloat() / total.toFloat()) * 100f).roundToInt() else 0
        val nextTopic = topics.firstOrNull { !it.isCompleted }
        return RoadmapSummary(
            entity = roadmap,
            completedTopics = completed,
            totalTopics = total,
            progressPercent = percent,
            nextTopicTitle = nextTopic?.title ?: "All topics mastered!",
            nextTopicId = nextTopic?.id
        )
    }

    companion object {
        fun formatHours(hours: Float): String {
            return if (hours % 1f == 0f) {
                "${hours.toInt()} hrs"
            } else {
                String.format(Locale.US, "%.1f hrs", hours)
            }
        }
    }
}
