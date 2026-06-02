package com.discipline.planner.domain.usecase

import com.discipline.planner.domain.model.DisciplineScore

class CalculateDisciplineScoreUseCase {
    operator fun invoke(completedItems: Int, totalPlannedItems: Int): DisciplineScore =
        DisciplineScore(completedItems = completedItems, totalPlannedItems = totalPlannedItems)
}
