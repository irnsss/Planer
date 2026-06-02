package com.discipline.planner.domain

import com.discipline.planner.domain.model.DisciplineScore
import com.discipline.planner.domain.usecase.CalculateDisciplineScoreUseCase
import org.junit.Assert.assertEquals
import org.junit.Test

class DisciplineScoreTest {
    @Test
    fun percentIsZeroWhenThereAreNoPlannedItems() {
        val score = DisciplineScore(completedItems = 3, totalPlannedItems = 0)

        assertEquals(0, score.percent)
    }

    @Test
    fun percentUsesIntegerProgressFromCompletedAndPlannedItems() {
        val score = DisciplineScore(completedItems = 2, totalPlannedItems = 3)

        assertEquals(66, score.percent)
    }

    @Test
    fun useCaseReturnsScoreWithOriginalInputs() {
        val score = CalculateDisciplineScoreUseCase()(
            completedItems = 4,
            totalPlannedItems = 5
        )

        assertEquals(4, score.completedItems)
        assertEquals(5, score.totalPlannedItems)
        assertEquals(80, score.percent)
    }
}
