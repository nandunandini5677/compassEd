package com.example

import com.example.data.local.RoadmapEntity
import com.example.data.local.StageEntity
import com.example.data.local.TopicEntity
import com.example.data.repository.CompassRepository
import com.example.data.repository.StageWithTopics
import com.example.ui.viewmodel.GoalBuilderUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun formatHours_handlesWholeAndFractionalHours() {
        assertEquals("8 hrs", CompassRepository.formatHours(8.0f))
        assertEquals("8.5 hrs", CompassRepository.formatHours(8.5f))
        assertEquals("42.5 hrs", CompassRepository.formatHours(42.5f))
    }

    @Test
    fun stageWithTopics_computesCompletionStateAccurately() {
        val stage = StageEntity("s1", "r1", 1, 1, "Stage 1", 4, 2)
        val t1 = TopicEntity("t1", "r1", "s1", 1, "C-1", "Topic 1", "", "", 2f, true, false, "", "", "")
        val t2 = TopicEntity("t2", "r1", "s1", 2, "C-2", "Topic 2", "", "", 2f, false, false, "", "", "")

        val inProgress = StageWithTopics(stage, listOf(t1, t2), completedCount = 1, totalCount = 2)
        assertTrue(inProgress.isInProgress)
        assertFalse(inProgress.isDone)

        val done = StageWithTopics(stage, listOf(t1, t2.copy(isCompleted = true)), completedCount = 2, totalCount = 2)
        assertTrue(done.isDone)
        assertFalse(done.isInProgress)
    }

    @Test
    fun goalBuilderUiState_sectorDisplayLabelMatchesSelection() {
        assertEquals("Both / Hybrid", GoalBuilderUiState(selectedSector = "HYBRID").sectorDisplayLabel)
        assertEquals("Government", GoalBuilderUiState(selectedSector = "GOVERNMENT").sectorDisplayLabel)
        assertEquals("Private Sector", GoalBuilderUiState(selectedSector = "PRIVATE").sectorDisplayLabel)
    }
}
