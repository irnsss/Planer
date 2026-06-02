package com.discipline.planner.domain.model

data class DisciplineScore(
    val completedItems: Int,
    val totalPlannedItems: Int
) {
    val percent: Int = if (totalPlannedItems == 0) 0 else completedItems * 100 / totalPlannedItems
}
