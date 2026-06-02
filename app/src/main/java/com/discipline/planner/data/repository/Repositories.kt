package com.discipline.planner.data.repository

import com.discipline.planner.data.dao.DailyReviewDao
import com.discipline.planner.data.dao.GoalDao
import com.discipline.planner.data.dao.HabitCompletionDao
import com.discipline.planner.data.dao.HabitDao
import com.discipline.planner.data.dao.ScheduleDao
import com.discipline.planner.data.dao.TaskDao
import com.discipline.planner.data.entity.DailyReviewEntity
import com.discipline.planner.data.entity.GoalEntity
import com.discipline.planner.data.entity.HabitCompletionEntity
import com.discipline.planner.data.entity.HabitEntity
import com.discipline.planner.data.entity.HabitStatus
import com.discipline.planner.data.entity.ItemStatus
import com.discipline.planner.data.entity.ScheduleItemEntity
import com.discipline.planner.data.entity.TaskEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.time.LocalDate

class TaskRepository(private val dao: TaskDao) {
    fun allTasks() = dao.observeAll()
    fun tasksFor(date: LocalDate) = dao.observeByDate(date)
    fun task(id: Long) = dao.observeById(id)
    fun overdue(today: LocalDate) = dao.observeOverdue(today)
    fun completed() = dao.observeCompleted()
    suspend fun save(task: TaskEntity) = dao.upsert(task)
    suspend fun delete(task: TaskEntity) = dao.delete(task)
    suspend fun complete(id: Long) = dao.updateStatus(id, ItemStatus.COMPLETED)
    suspend fun fail(id: Long) = dao.updateStatus(id, ItemStatus.FAILED)
    suspend fun move(id: Long, date: LocalDate) = dao.moveToDate(id, date)
}

class HabitRepository(
    private val habitDao: HabitDao,
    private val completionDao: HabitCompletionDao
) {
    fun activeHabits() = habitDao.observeActive()
    fun allHabits() = habitDao.observeAll()
    fun habit(id: Long) = habitDao.observeById(id)
    fun completionsFor(date: LocalDate) = completionDao.observeByDate(date)
    fun allCompletions() = completionDao.observeAll()

    suspend fun save(habit: HabitEntity) = habitDao.upsert(habit)
    suspend fun delete(habit: HabitEntity) = habitDao.delete(habit)

    suspend fun mark(habit: HabitEntity, date: LocalDate, status: HabitStatus) {
        completionDao.upsert(HabitCompletionEntity(habitId = habit.id, date = date, status = status))
        val newStreak = if (status == HabitStatus.COMPLETED) habit.currentStreak + 1 else 0
        habitDao.updateStreak(habit.id, newStreak, maxOf(habit.bestStreak, newStreak))
    }
}

class GoalRepository(private val goalDao: GoalDao, private val taskDao: TaskDao) {
    fun goals(): Flow<List<GoalEntity>> = goalDao.observeAll().combine(taskDao.observeAll()) { goals, tasks ->
        goals.map { goal ->
            val linked = tasks.filter { it.goalId == goal.id }
            val progress = if (linked.isEmpty()) 0 else linked.count { it.status == ItemStatus.COMPLETED } * 100 / linked.size
            goal.copy(progress = progress)
        }
    }

    fun goal(id: Long) = goalDao.observeById(id)
    suspend fun save(goal: GoalEntity) = goalDao.upsert(goal)
    suspend fun delete(goal: GoalEntity) = goalDao.delete(goal)
}

class ScheduleRepository(private val dao: ScheduleDao) {
    fun all() = dao.observeAll()
    fun forDate(date: LocalDate) = dao.observeByDate(date)
    suspend fun save(item: ScheduleItemEntity) = dao.upsert(item)
    suspend fun delete(item: ScheduleItemEntity) = dao.delete(item)
    suspend fun complete(id: Long) = dao.updateStatus(id, ItemStatus.COMPLETED)
}

data class TodayStats(
    val score: Int = 0,
    val completed: Int = 0,
    val remaining: Int = 0,
    val failed: Int = 0
)

data class StatisticsSnapshot(
    val todayScore: Int = 0,
    val weekScore: Int = 0,
    val completedTasks: Int = 0,
    val completedHabits: Int = 0,
    val failedTasks: Int = 0,
    val failedHabits: Int = 0,
    val bestHabitStreak: Int = 0,
    val weakestHabit: String = "Нет данных",
    val weeklyScores: List<Int> = List(7) { 0 }
)

class StatisticsRepository(
    private val taskRepository: TaskRepository,
    private val habitRepository: HabitRepository
) {
    fun todayStats(date: LocalDate): Flow<TodayStats> = combine(
        taskRepository.tasksFor(date),
        habitRepository.activeHabits(),
        habitRepository.completionsFor(date)
    ) { tasks, habits, completions ->
        val completedHabits = completions.count { it.status == HabitStatus.COMPLETED }
        val failedHabits = completions.count { it.status == HabitStatus.FAILED }
        val completedTasks = tasks.count { it.status == ItemStatus.COMPLETED }
        val failedTasks = tasks.count { it.status == ItemStatus.FAILED }
        val totalPlanned = tasks.size + habits.size
        val completed = completedTasks + completedHabits
        val failed = failedTasks + failedHabits
        TodayStats(
            score = if (totalPlanned == 0) 0 else completed * 100 / totalPlanned,
            completed = completed,
            remaining = (totalPlanned - completed - failed).coerceAtLeast(0),
            failed = failed
        )
    }

    fun statistics(today: LocalDate): Flow<StatisticsSnapshot> = combine(
        taskRepository.allTasks(),
        habitRepository.allHabits(),
        habitRepository.allCompletions()
    ) { tasks, habits, completions ->
        val week = (6 downTo 0).map { today.minusDays(it.toLong()) }
        val scores = week.map { day ->
            val dayTasks = tasks.filter { it.date == day }
            val dayCompletions = completions.filter { it.date == day }
            val activeHabits = habits.count { it.isActive }
            val planned = dayTasks.size + activeHabits
            val done = dayTasks.count { it.status == ItemStatus.COMPLETED } + dayCompletions.count { it.status == HabitStatus.COMPLETED }
            if (planned == 0) 0 else done * 100 / planned
        }
        val failedByHabit = habits.associateWith { habit ->
            completions.count { it.habitId == habit.id && it.status == HabitStatus.FAILED }
        }
        StatisticsSnapshot(
            todayScore = scores.lastOrNull() ?: 0,
            weekScore = scores.average().toInt(),
            completedTasks = tasks.count { it.status == ItemStatus.COMPLETED },
            completedHabits = completions.count { it.status == HabitStatus.COMPLETED },
            failedTasks = tasks.count { it.status == ItemStatus.FAILED },
            failedHabits = completions.count { it.status == HabitStatus.FAILED },
            bestHabitStreak = habits.maxOfOrNull { it.bestStreak } ?: 0,
            weakestHabit = failedByHabit.maxByOrNull { it.value }?.key?.title ?: "Нет данных",
            weeklyScores = scores
        )
    }
}

class DailyReviewRepository(private val dao: DailyReviewDao) {
    fun today(date: LocalDate) = dao.observeByDate(date)
    suspend fun save(review: DailyReviewEntity) = dao.upsert(review)
}
