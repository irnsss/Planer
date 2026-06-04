package com.discipline.planner.data.repository

import com.discipline.planner.data.dao.DailyReviewDao
import com.discipline.planner.data.dao.FinanceAccountDao
import com.discipline.planner.data.dao.FinanceGoalDao
import com.discipline.planner.data.dao.FinanceTransactionDao
import com.discipline.planner.data.dao.GoalDao
import com.discipline.planner.data.dao.HabitCompletionDao
import com.discipline.planner.data.dao.HabitDao
import com.discipline.planner.data.dao.ScheduleDao
import com.discipline.planner.data.dao.TaskDao
import com.discipline.planner.data.entity.DailyReviewEntity
import com.discipline.planner.data.entity.FinanceAccountEntity
import com.discipline.planner.data.entity.FinanceGoalEntity
import com.discipline.planner.data.entity.FinanceTransactionEntity
import com.discipline.planner.data.entity.FinanceType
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
    suspend fun archive(id: Long) = habitDao.updateActive(id, false)
    suspend fun restore(id: Long) = habitDao.updateActive(id, true)

    suspend fun mark(habit: HabitEntity, date: LocalDate, status: HabitStatus) {
        if (completionDao.statusForDate(habit.id, date) != null) return
        val previousCompletedDate = completionDao.lastCompletedDateBefore(habit.id, date)
        completionDao.upsert(HabitCompletionEntity(habitId = habit.id, date = date, status = status))
        val newStreak = if (status == HabitStatus.COMPLETED) {
            if (previousCompletedDate == date.minusDays(1)) habit.currentStreak + 1 else 1
        } else {
            0
        }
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
        val plannedHabits = habits.filter { it.isScheduledFor(date) }
        val completedHabits = completions.count { it.status == HabitStatus.COMPLETED }
        val failedHabits = completions.count { it.status == HabitStatus.FAILED }
        val completedTasks = tasks.count { it.status == ItemStatus.COMPLETED }
        val failedTasks = tasks.count { it.status == ItemStatus.FAILED }
        val totalPlanned = tasks.size + plannedHabits.size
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
        val weekStart = today.minusDays((today.dayOfWeek.value - 1).toLong())
        val week = (0..6).map { weekStart.plusDays(it.toLong()) }
        val scores = week.map { day ->
            val dayTasks = tasks.filter { it.date == day }
            val dayCompletions = completions.filter { it.date == day }
            val activeHabits = habits.count { it.isActive && it.isScheduledFor(day) }
            val planned = dayTasks.size + activeHabits
            val done = dayTasks.count { it.status == ItemStatus.COMPLETED } + dayCompletions.count { it.status == HabitStatus.COMPLETED }
            if (planned == 0) 0 else done * 100 / planned
        }
        val elapsedScores = week.zip(scores).filter { it.first <= today }.map { it.second }
        val weakestHabit = weakestHabitStatus(habits, completions, today)
        StatisticsSnapshot(
            todayScore = scores.getOrElse(today.dayOfWeek.value - 1) { 0 },
            weekScore = if (elapsedScores.isEmpty()) 0 else elapsedScores.average().toInt(),
            completedTasks = tasks.count { it.status == ItemStatus.COMPLETED },
            completedHabits = completions.count { it.status == HabitStatus.COMPLETED },
            failedTasks = tasks.count { it.status == ItemStatus.FAILED },
            failedHabits = completions.count { it.status == HabitStatus.FAILED },
            bestHabitStreak = habits.maxOfOrNull { it.bestStreak } ?: 0,
            weakestHabit = weakestHabit,
            weeklyScores = scores
        )
    }

    private fun weakestHabitStatus(
        habits: List<HabitEntity>,
        completions: List<HabitCompletionEntity>,
        today: LocalDate
    ): String {
        val windowStart = today.minusDays(13)
        val candidates = habits
            .filter { it.isActive }
            .mapNotNull { habit ->
                val days = habit.daysOfWeek.split(",").mapNotNull { it.toIntOrNull() }.toSet().ifEmpty { (1..7).toSet() }
                val start = maxOf(windowStart, habit.createdAt.toLocalDate())
                val plannedDates = generateSequence(start) { date ->
                    date.plusDays(1).takeIf { it <= today }
                }.filter { it.dayOfWeek.value in days }.toList()
                if (plannedDates.size < 3) return@mapNotNull null
                val completed = completions.count { completion ->
                    completion.habitId == habit.id &&
                        completion.status == HabitStatus.COMPLETED &&
                        completion.date in plannedDates
                }
                habit to (completed * 100 / plannedDates.size)
            }

        val weakest = candidates.minByOrNull { it.second } ?: return "Недостаточно данных"
        val label = when {
            weakest.second >= 80 -> "Стабильно"
            weakest.second >= 55 -> "Нужно внимание"
            else -> "Слабая зона"
        }
        return "$label: ${weakest.first.title} (${weakest.second}%)"
    }
}

private fun HabitEntity.isScheduledFor(date: LocalDate): Boolean {
    val days = daysOfWeek.split(",").mapNotNull { it.toIntOrNull() }.toSet().ifEmpty { (1..7).toSet() }
    return date.dayOfWeek.value in days
}

class DailyReviewRepository(private val dao: DailyReviewDao) {
    fun today(date: LocalDate) = dao.observeByDate(date)
    suspend fun save(review: DailyReviewEntity) = dao.upsert(review)
}

data class FinanceSnapshot(
    val balance: Long = 0,
    val income: Long = 0,
    val expenses: Long = 0,
    val transactions: List<FinanceTransactionEntity> = emptyList(),
    val goals: List<FinanceGoalEntity> = emptyList(),
    val accounts: List<FinanceAccountEntity> = emptyList()
)

class FinanceRepository(
    private val dao: FinanceTransactionDao,
    private val goalDao: FinanceGoalDao,
    private val accountDao: FinanceAccountDao
) {
    fun snapshot(): Flow<FinanceSnapshot> = combine(dao.observeAll(), goalDao.observeAll(), accountDao.observeAll()) { transactions, goals, accounts ->
        val income = transactions
            .filter { it.type == FinanceType.INCOME }
            .sumOf { it.amount }
        val expenses = transactions
            .filter { it.type == FinanceType.EXPENSE }
            .sumOf { it.amount }
        FinanceSnapshot(
            balance = accounts.takeIf { it.isNotEmpty() }?.sumOf { it.amount } ?: (income - expenses),
            income = income,
            expenses = expenses,
            transactions = transactions,
            goals = goals,
            accounts = accounts
        )
    }

    suspend fun save(transaction: FinanceTransactionEntity) {
        dao.upsert(transaction)
        transaction.accountId?.let { accountId ->
            accountDao.adjustAmount(accountId, transaction.accountDelta())
        }
    }

    suspend fun delete(transaction: FinanceTransactionEntity) {
        dao.delete(transaction)
        transaction.accountId?.let { accountId ->
            accountDao.adjustAmount(accountId, -transaction.accountDelta())
        }
    }
    suspend fun saveGoal(goal: FinanceGoalEntity) = goalDao.upsert(goal)
    suspend fun deleteGoal(goal: FinanceGoalEntity) = goalDao.delete(goal)
    suspend fun saveAccount(account: FinanceAccountEntity) = accountDao.upsert(account)
    suspend fun deleteAccount(account: FinanceAccountEntity) = accountDao.delete(account)

    private fun FinanceTransactionEntity.accountDelta(): Long =
        if (type == FinanceType.INCOME) amount else -amount
}
