package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CompassDao {

    @Query("SELECT * FROM roadmaps ORDER BY isPrimary DESC, isActive DESC, createdAt DESC")
    fun observeAllRoadmaps(): Flow<List<RoadmapEntity>>

    @Query("SELECT * FROM roadmaps WHERE id = :roadmapId LIMIT 1")
    fun observeRoadmap(roadmapId: String): Flow<RoadmapEntity?>

    @Query("SELECT * FROM roadmaps WHERE id = :roadmapId LIMIT 1")
    suspend fun getRoadmap(roadmapId: String): RoadmapEntity?

    @Query("SELECT COUNT(*) FROM roadmaps")
    suspend fun getRoadmapCount(): Int

    @Query("SELECT * FROM stages WHERE roadmapId = :roadmapId ORDER BY orderIndex ASC")
    fun observeStagesForRoadmap(roadmapId: String): Flow<List<StageEntity>>

    @Query("SELECT * FROM stages ORDER BY roadmapId, orderIndex ASC")
    fun observeAllStages(): Flow<List<StageEntity>>

    @Query("SELECT * FROM topics WHERE roadmapId = :roadmapId ORDER BY orderIndex ASC")
    fun observeTopicsForRoadmap(roadmapId: String): Flow<List<TopicEntity>>

    @Query("SELECT * FROM topics ORDER BY orderIndex ASC")
    fun observeAllTopics(): Flow<List<TopicEntity>>

    @Query("SELECT * FROM topics WHERE id = :topicId LIMIT 1")
    fun observeTopic(topicId: String): Flow<TopicEntity?>

    @Query("SELECT * FROM topics WHERE id = :topicId LIMIT 1")
    suspend fun getTopic(topicId: String): TopicEntity?

    @Query("SELECT * FROM subtopics WHERE topicId = :topicId ORDER BY orderIndex ASC")
    fun observeSubtopicsForTopic(topicId: String): Flow<List<SubtopicEntity>>

    @Query("SELECT * FROM guidance_steps WHERE topicId = :topicId ORDER BY stepNumber ASC")
    fun observeGuidanceStepsForTopic(topicId: String): Flow<List<GuidanceStepEntity>>

    @Query("SELECT * FROM roadmap_guidance WHERE roadmapId = :roadmapId")
    fun observeRoadmapGuidance(roadmapId: String): Flow<List<RoadmapGuidanceEntity>>

    @Query("SELECT * FROM roadmap_resources WHERE roadmapId = :roadmapId")
    fun observeRoadmapResources(roadmapId: String): Flow<List<RoadmapResourceEntity>>

    @Query("SELECT * FROM daily_focus_tasks ORDER BY orderIndex ASC")
    fun observeDailyFocusTasks(): Flow<List<DailyFocusTaskEntity>>

    @Query("SELECT * FROM milestones ORDER BY createdAt DESC")
    fun observeMilestones(): Flow<List<MilestoneEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoadmaps(items: List<RoadmapEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStages(items: List<StageEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTopics(items: List<TopicEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubtopics(items: List<SubtopicEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGuidanceSteps(items: List<GuidanceStepEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoadmapGuidance(items: List<RoadmapGuidanceEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoadmapResources(items: List<RoadmapResourceEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDailyFocusTasks(items: List<DailyFocusTaskEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMilestones(items: List<MilestoneEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMilestone(item: MilestoneEntity)

    @Query("UPDATE roadmaps SET isActive = :isActive WHERE id = :roadmapId")
    suspend fun updateRoadmapActive(roadmapId: String, isActive: Boolean)

    @Query("UPDATE topics SET isCompleted = :completed WHERE id = :topicId")
    suspend fun updateTopicCompleted(topicId: String, completed: Boolean)

    @Query("UPDATE topics SET isBookmarked = :bookmarked WHERE id = :topicId")
    suspend fun updateTopicBookmarked(topicId: String, bookmarked: Boolean)

    @Query("UPDATE topics SET userNotes = :notes WHERE id = :topicId")
    suspend fun updateTopicNotes(topicId: String, notes: String)

    @Query("UPDATE subtopics SET isCompleted = :completed WHERE id = :subtopicId")
    suspend fun updateSubtopicCompleted(subtopicId: String, completed: Boolean)

    @Query("UPDATE daily_focus_tasks SET isCompleted = :completed WHERE id = :taskId")
    suspend fun updateDailyTaskCompleted(taskId: String, completed: Boolean)
}
