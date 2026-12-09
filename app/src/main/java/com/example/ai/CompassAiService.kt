package com.example.ai

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "CompassAiService"
private const val PRIMARY_MODEL = "gemini-4-hydrogen"
private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

data class GeneratedSubtopic(
    val title: String,
    val subtitle: String
)

data class GeneratedGuidanceStep(
    val title: String,
    val description: String
)

data class GeneratedTopic(
    val title: String,
    val subtitle: String,
    val description: String,
    val estimatedHours: Float,
    val studyMaterialTitle: String,
    val studyMaterialSubtitle: String,
    val subtopics: List<GeneratedSubtopic>,
    val guidanceSteps: List<GeneratedGuidanceStep>
)

data class GeneratedStage(
    val title: String,
    val estimatedWeeks: Int,
    val topics: List<GeneratedTopic>
)

data class GeneratedRoadmapGuidance(
    val title: String,
    val body: String
)

data class GeneratedResource(
    val title: String,
    val subtitle: String,
    val detailDescription: String
)

data class GeneratedRoadmapPlan(
    val description: String,
    val stages: List<GeneratedStage>,
    val mentorGuidance: List<GeneratedRoadmapGuidance>,
    val resources: List<GeneratedResource>
)

class CompassAiService {

    private val roadmapPlanSchema: Schema by lazy {
        Schema.obj(
            properties = mapOf(
                "description" to Schema.string(
                    description = "Concise 1-2 sentence overview of the career roadmap."
                ),
                "stages" to Schema.array(
                    description = "Exactly 3 progressive learning stages.",
                    items = Schema.obj(
                        properties = mapOf(
                            "title" to Schema.string(description = "Stage title without prefix number"),
                            "estimatedWeeks" to Schema.integer(description = "Estimated weeks for this stage"),
                            "topics" to Schema.array(
                                description = "2 to 3 concrete study topics in this stage",
                                items = Schema.obj(
                                    properties = mapOf(
                                        "title" to Schema.string(description = "Concise topic title"),
                                        "subtitle" to Schema.string(description = "Short topic context and hours, e.g. 'Core Mechanics • 3 hrs'"),
                                        "description" to Schema.string(description = "1-2 sentence study objective for this topic"),
                                        "estimatedHours" to Schema.double(description = "Estimated study hours (1.5 to 6.0)"),
                                        "studyMaterialTitle" to Schema.string(description = "Recommended textbook chapter, syllabus module, or guide"),
                                        "studyMaterialSubtitle" to Schema.string(description = "Short format label, e.g. 'Reference Chapter • Practice Set'"),
                                        "subtopics" to Schema.array(
                                            description = "Exactly 3 sub-concepts to check off",
                                            items = Schema.obj(
                                                properties = mapOf(
                                                    "title" to Schema.string(description = "Sub-concept name"),
                                                    "subtitle" to Schema.string(description = "Short description of what to master")
                                                )
                                            )
                                        ),
                                        "guidanceSteps" to Schema.array(
                                            description = "Exactly 3 sequential mentor study steps",
                                            items = Schema.obj(
                                                properties = mapOf(
                                                    "title" to Schema.string(description = "Actionable step title"),
                                                    "description" to Schema.string(description = "1 sentence practical study instruction")
                                                )
                                            )
                                        )
                                    )
                                )
                            )
                        )
                    )
                ),
                "mentorGuidance" to Schema.array(
                    description = "2 practical weekly strategy or checkpoint notes",
                    items = Schema.obj(
                        properties = mapOf(
                            "title" to Schema.string(description = "Short guidance heading"),
                            "body" to Schema.string(description = "2 sentence mentor tip tailored to the weekly hours and timeline")
                        )
                    )
                ),
                "resources" to Schema.array(
                    description = "2 recommended books, archives, or study portals",
                    items = Schema.obj(
                        properties = mapOf(
                            "title" to Schema.string(description = "Resource title"),
                            "subtitle" to Schema.string(description = "Short category and format"),
                            "detailDescription" to Schema.string(description = "1-2 sentence explanation of how to use this resource")
                        )
                    )
                )
            )
        )
    }

    private val roadmapSystemInstruction: Content by lazy {
        content {
            text(
                "You are an academic and career mentor for CompassEd, helping students build structured, " +
                    "realistic learning roadmaps for government, private-sector, and hybrid careers. " +
                    "Be concrete, well-paced, and syllabus-accurate. Keep titles crisp and descriptions concise."
            )
        }
    }

    private val coachSystemInstruction: Content by lazy {
        content {
            text(
                "You are CompassEd's academic study coach helping a student master a specific roadmap topic. " +
                    "Give clear, structured, encouraging explanations in plain text with short paragraphs or " +
                    "numbered steps. Keep responses focused, practical, and under 220 words unless asked for more detail."
            )
        }
    }

    private fun roadmapGenerationConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = roadmapPlanSchema
        maxOutputTokens = 8192
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private fun coachGenerationConfig(level: ThinkingLevel) = generationConfig {
        maxOutputTokens = 2048
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryRoadmapModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = PRIMARY_MODEL,
            generationConfig = roadmapGenerationConfig(ThinkingLevel.LOW),
            systemInstruction = roadmapSystemInstruction
        )
    }

    private val fallbackRoadmapModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = FALLBACK_MODEL,
            generationConfig = roadmapGenerationConfig(ThinkingLevel.MINIMAL),
            systemInstruction = roadmapSystemInstruction
        )
    }

    private val primaryCoachModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = PRIMARY_MODEL,
            generationConfig = coachGenerationConfig(ThinkingLevel.LOW),
            systemInstruction = coachSystemInstruction
        )
    }

    private val fallbackCoachModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = FALLBACK_MODEL,
            generationConfig = coachGenerationConfig(ThinkingLevel.MINIMAL),
            systemInstruction = coachSystemInstruction
        )
    }

    suspend fun generateRoadmapPlan(
        goalTitle: String,
        sectorLabel: String,
        timelineLabel: String,
        weeklyHours: Int,
        topicsInput: List<String>,
        includeMentorGuidance: Boolean
    ): GeneratedRoadmapPlan {
        val topicsSummary = if (topicsInput.isEmpty()) {
            "Core foundations, applied skills, and interview/exam readiness"
        } else {
            topicsInput.joinToString(", ")
        }
        val prompt = buildString {
            appendLine("Create a personalized 3-stage career learning roadmap for a student.")
            appendLine("Target career goal: $goalTitle")
            appendLine("Target sector: $sectorLabel")
            appendLine("Target timeline: $timelineLabel")
            appendLine("Weekly study pace: $weeklyHours hours per week")
            appendLine("Student's requested focus topics: $topicsSummary")
            appendLine("Include mentor guidance and curated resources: $includeMentorGuidance")
            appendLine("Requirements:")
            appendLine("- Produce exactly 3 progressive stages (Foundations, Applied Depth, Mastery & Readiness).")
            appendLine("- Each stage must have 2 to 3 specific topics incorporating the student's focus topics.")
            appendLine("- Each topic must have 3 subtopics and 3 actionable mentor guidance steps.")
            appendLine("- Keep every field concise and tailored to $goalTitle in the $sectorLabel.")
        }

        val jsonString = runWithFallback(
            primary = primaryRoadmapModel,
            fallback = fallbackRoadmapModel
        ) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                }
            }
            buffer.toString()
        }

        if (jsonString.isBlank()) {
            throw IllegalStateException("AI returned an empty roadmap response.")
        }

        return parseRoadmapJson(jsonString)
    }

    suspend fun streamTopicCoach(
        topicTitle: String,
        stageTitle: String,
        topicDescription: String,
        subtopics: List<String>,
        userQuestion: String,
        onReset: () -> Unit,
        onChunk: (String) -> Unit
    ): String {
        val subtopicsBlock = if (subtopics.isEmpty()) {
            "None listed"
        } else {
            subtopics.joinToString("; ")
        }
        val prompt = buildString {
            appendLine("Topic: $topicTitle")
            appendLine("Stage: $stageTitle")
            appendLine("Overview: $topicDescription")
            appendLine("Sub-concepts: $subtopicsBlock")
            appendLine()
            appendLine("Student request: $userQuestion")
        }

        val fullReply = runWithFallback(
            primary = primaryCoachModel,
            fallback = fallbackCoachModel
        ) { model ->
            onReset()
            val accumulated = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    onChunk(accumulated.toString())
                }
            }
            accumulated.toString()
        }

        if (fullReply.isBlank()) {
            throw IllegalStateException("AI Study Coach returned an empty response.")
        }
        return fullReply
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    companion object {
        fun parseRoadmapJson(jsonString: String): GeneratedRoadmapPlan {
            val root = JSONObject(jsonString)
            val description = root.optString("description").trim()
            val stagesArray = root.getJSONArray("stages")
            val stages = buildList {
                for (i in 0 until stagesArray.length()) {
                    val stageObj = stagesArray.getJSONObject(i)
                    val topicsArray = stageObj.getJSONArray("topics")
                    val topics = buildList {
                        for (j in 0 until topicsArray.length()) {
                            val topicObj = topicsArray.getJSONObject(j)
                            val subtopicsArray = topicObj.optJSONArray("subtopics")
                            val subtopics = buildList {
                                if (subtopicsArray != null) {
                                    for (k in 0 until subtopicsArray.length()) {
                                        val subObj = subtopicsArray.getJSONObject(k)
                                        add(
                                            GeneratedSubtopic(
                                                title = subObj.optString("title").trim(),
                                                subtitle = subObj.optString("subtitle").trim()
                                            )
                                        )
                                    }
                                }
                            }
                            val stepsArray = topicObj.optJSONArray("guidanceSteps")
                            val steps = buildList {
                                if (stepsArray != null) {
                                    for (k in 0 until stepsArray.length()) {
                                        val stepObj = stepsArray.getJSONObject(k)
                                        add(
                                            GeneratedGuidanceStep(
                                                title = stepObj.optString("title").trim(),
                                                description = stepObj.optString("description").trim()
                                            )
                                        )
                                    }
                                }
                            }
                            val rawHours = topicObj.optDouble("estimatedHours", 3.0)
                                .toFloat()
                                .coerceIn(1f, 12f)
                            add(
                                GeneratedTopic(
                                    title = topicObj.optString("title").trim(),
                                    subtitle = topicObj.optString("subtitle").trim(),
                                    description = topicObj.optString("description").trim(),
                                    estimatedHours = rawHours,
                                    studyMaterialTitle = topicObj.optString("studyMaterialTitle").trim(),
                                    studyMaterialSubtitle = topicObj.optString("studyMaterialSubtitle").trim(),
                                    subtopics = subtopics,
                                    guidanceSteps = steps
                                )
                            )
                        }
                    }
                    add(
                        GeneratedStage(
                            title = stageObj.optString("title").trim(),
                            estimatedWeeks = stageObj.optInt("estimatedWeeks", 4).coerceAtLeast(1),
                            topics = topics
                        )
                    )
                }
            }

            if (stages.isEmpty() || stages.all { it.topics.isEmpty() }) {
                throw IllegalStateException("AI roadmap response contained no stages or topics.")
            }

            val guidanceArray = root.optJSONArray("mentorGuidance")
            val guidance = buildList {
                if (guidanceArray != null) {
                    for (i in 0 until guidanceArray.length()) {
                        val gObj = guidanceArray.getJSONObject(i)
                        val gTitle = gObj.optString("title").trim()
                        val gBody = gObj.optString("body").trim()
                        if (gTitle.isNotEmpty() && gBody.isNotEmpty()) {
                            add(GeneratedRoadmapGuidance(title = gTitle, body = gBody))
                        }
                    }
                }
            }

            val resourcesArray = root.optJSONArray("resources")
            val resources = buildList {
                if (resourcesArray != null) {
                    for (i in 0 until resourcesArray.length()) {
                        val rObj = resourcesArray.getJSONObject(i)
                        val rTitle = rObj.optString("title").trim()
                        val rSubtitle = rObj.optString("subtitle").trim()
                        val rDetail = rObj.optString("detailDescription").trim()
                        if (rTitle.isNotEmpty()) {
                            add(
                                GeneratedResource(
                                    title = rTitle,
                                    subtitle = rSubtitle.ifEmpty { "Curated Reference" },
                                    detailDescription = rDetail
                                )
                            )
                        }
                    }
                }
            }

            return GeneratedRoadmapPlan(
                description = description,
                stages = stages,
                mentorGuidance = guidance,
                resources = resources
            )
        }
    }
}
