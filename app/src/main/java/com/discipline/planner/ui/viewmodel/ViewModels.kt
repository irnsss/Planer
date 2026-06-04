package com.discipline.planner.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.discipline.planner.data.entity.DailyReviewEntity
import com.discipline.planner.data.entity.FinanceAccountEntity
import com.discipline.planner.data.entity.FinanceGoalEntity
import com.discipline.planner.data.entity.FinanceTransactionEntity
import com.discipline.planner.data.entity.FinanceType
import com.discipline.planner.data.entity.GoalEntity
import com.discipline.planner.data.entity.HabitEntity
import com.discipline.planner.data.entity.HabitStatus
import com.discipline.planner.data.entity.ItemStatus
import com.discipline.planner.data.entity.Priority
import com.discipline.planner.data.entity.ScheduleItemEntity
import com.discipline.planner.data.entity.TaskEntity
import com.discipline.planner.data.local.AppDatabase
import com.discipline.planner.data.repository.DailyReviewRepository
import com.discipline.planner.data.repository.FinanceRepository
import com.discipline.planner.data.repository.FinanceSnapshot
import com.discipline.planner.data.repository.GoalRepository
import com.discipline.planner.data.repository.HabitRepository
import com.discipline.planner.data.repository.ScheduleRepository
import com.discipline.planner.data.repository.StatisticsRepository
import com.discipline.planner.data.repository.StatisticsSnapshot
import com.discipline.planner.data.repository.TaskRepository
import com.discipline.planner.data.repository.TodayStats
import com.discipline.planner.notification.ReminderScheduler
import com.discipline.planner.settings.AppSettings
import com.discipline.planner.settings.SettingsRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.LocalDate
import java.time.LocalTime

private fun Application.taskRepository(): TaskRepository = TaskRepository(AppDatabase.get(this).taskDao())
private fun Application.habitRepository(): HabitRepository {
    val db = AppDatabase.get(this)
    return HabitRepository(db.habitDao(), db.habitCompletionDao())
}
private fun Application.goalRepository(): GoalRepository {
    val db = AppDatabase.get(this)
    return GoalRepository(db.goalDao(), db.taskDao())
}
private fun Application.scheduleRepository(): ScheduleRepository = ScheduleRepository(AppDatabase.get(this).scheduleDao())
private fun Application.financeRepository(): FinanceRepository {
    val db = AppDatabase.get(this)
    return FinanceRepository(db.financeTransactionDao(), db.financeGoalDao(), db.financeAccountDao())
}

private fun todayFlow() = flow {
    while (true) {
        emit(LocalDate.now())
        delay(60_000)
    }
}.distinctUntilChanged()

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class TodayViewModel(app: Application) : AndroidViewModel(app) {
    private val appContext = app
    private val tasks = app.taskRepository()
    private val habits = app.habitRepository()
    private val schedule = app.scheduleRepository()
    private val statsRepo = StatisticsRepository(tasks, habits)

    val uiState = todayFlow().flatMapLatest { today ->
        combine(
            tasks.tasksFor(today),
            habits.activeHabits(),
            habits.completionsFor(today),
            schedule.forDate(today),
            statsRepo.todayStats(today)
        ) { taskList, habitList, completionList, scheduleList, todayStats ->
            TodayUiState(
                tasks = taskList,
                habits = habitList.filter { it.isScheduledFor(today) },
                completions = completionList,
                schedule = scheduleList,
                stats = todayStats
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TodayUiState())

    fun completeTask(id: Long) = viewModelScope.launch {
        tasks.complete(id)
        ReminderScheduler.scheduleAll(appContext)
    }
    fun failTask(id: Long) = viewModelScope.launch {
        tasks.fail(id)
        ReminderScheduler.scheduleAll(appContext)
    }
    fun markHabit(habit: HabitEntity, status: HabitStatus) = viewModelScope.launch { habits.mark(habit, LocalDate.now(), status) }
}

data class TodayUiState(
    val tasks: List<TaskEntity> = emptyList(),
    val habits: List<HabitEntity> = emptyList(),
    val completions: List<com.discipline.planner.data.entity.HabitCompletionEntity> = emptyList(),
    val schedule: List<ScheduleItemEntity> = emptyList(),
    val stats: TodayStats = TodayStats()
)

enum class TaskFilter { TODAY, TOMORROW, OVERDUE, COMPLETED, ALL }
enum class HabitFilter { ACTIVE, ALL, ARCHIVE }

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class TasksViewModel(app: Application) : AndroidViewModel(app) {
    private val appContext = app
    private val repo = app.taskRepository()
    val filter = MutableStateFlow(TaskFilter.TODAY)
    val tasks: StateFlow<List<TaskEntity>> = combine(filter, todayFlow()) { current, today -> current to today }
        .flatMapLatest { (current, today) ->
            when (current) {
                TaskFilter.TODAY -> repo.tasksFor(today)
                TaskFilter.TOMORROW -> repo.tasksFor(today.plusDays(1))
                TaskFilter.OVERDUE -> repo.overdue(today)
                TaskFilter.COMPLETED -> repo.completed()
                TaskFilter.ALL -> repo.allTasks()
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun setFilter(value: TaskFilter) { filter.value = value }
    fun save(task: TaskEntity) = viewModelScope.launch {
        repo.save(task)
        ReminderScheduler.scheduleAll(appContext)
    }
    fun complete(id: Long) = viewModelScope.launch {
        repo.complete(id)
        ReminderScheduler.scheduleAll(appContext)
    }
    fun fail(id: Long) = viewModelScope.launch {
        repo.fail(id)
        ReminderScheduler.scheduleAll(appContext)
    }
    fun moveTomorrow(id: Long) = viewModelScope.launch {
        repo.move(id, LocalDate.now().plusDays(1))
        ReminderScheduler.scheduleAll(appContext)
    }
    fun delete(task: TaskEntity) = viewModelScope.launch {
        repo.delete(task)
        ReminderScheduler.scheduleAll(appContext)
    }
}

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class HabitsViewModel(app: Application) : AndroidViewModel(app) {
    private val appContext = app
    private val repo = app.habitRepository()
    val filter = MutableStateFlow(HabitFilter.ACTIVE)
    val habits = combine(repo.allHabits(), filter) { habitList, current ->
        when (current) {
            HabitFilter.ACTIVE -> habitList.filter { it.isActive }
            HabitFilter.ALL -> habitList
            HabitFilter.ARCHIVE -> habitList.filter { !it.isActive }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val completions = todayFlow().flatMapLatest { repo.completionsFor(it) }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    fun setFilter(value: HabitFilter) { filter.value = value }
    fun save(habit: HabitEntity) = viewModelScope.launch {
        repo.save(habit)
        ReminderScheduler.scheduleAll(appContext)
    }
    fun delete(habit: HabitEntity) = viewModelScope.launch {
        repo.delete(habit)
        ReminderScheduler.scheduleAll(appContext)
    }
    fun archive(habit: HabitEntity) = viewModelScope.launch {
        repo.archive(habit.id)
        ReminderScheduler.scheduleAll(appContext)
    }
    fun restore(habit: HabitEntity) = viewModelScope.launch {
        repo.restore(habit.id)
        ReminderScheduler.scheduleAll(appContext)
    }
    fun mark(habit: HabitEntity, status: HabitStatus) = viewModelScope.launch { repo.mark(habit, LocalDate.now(), status) }
}

class GoalsViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = app.goalRepository()
    private val tasks = app.taskRepository()
    val goals = combine(repo.goals(), tasks.allTasks()) { goalList, taskList ->
        val today = LocalDate.now()
        goalList.map { goal ->
            val linkedTasks = taskList.filter { it.goalId == goal.id }
            val completedTasks = linkedTasks.count { it.status == ItemStatus.COMPLETED }
            val nextTask = linkedTasks
                .filter { it.status == ItemStatus.PLANNED && it.date >= today }
                .sortedWith(compareBy<TaskEntity> { it.date }.thenBy { it.time ?: LocalTime.MAX })
                .firstOrNull()
            GoalUiItem(
                goal = goal,
                totalTasks = linkedTasks.size,
                completedTasks = completedTasks,
                nextTask = nextTask
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    fun save(goal: GoalEntity) = viewModelScope.launch { repo.save(goal) }
    fun delete(goal: GoalEntity) = viewModelScope.launch { repo.delete(goal) }
}

data class GoalUiItem(
    val goal: GoalEntity,
    val totalTasks: Int = 0,
    val completedTasks: Int = 0,
    val nextTask: TaskEntity? = null
)

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class ScheduleViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = app.scheduleRepository()
    val selectedDate = MutableStateFlow(LocalDate.now())
    val items = selectedDate.flatMapLatest { date ->
        repo.forDate(date)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    fun setDate(date: LocalDate) { selectedDate.value = date }
    fun save(item: ScheduleItemEntity) = viewModelScope.launch { repo.save(item) }
    fun complete(id: Long) = viewModelScope.launch { repo.complete(id) }
    fun delete(item: ScheduleItemEntity) = viewModelScope.launch { repo.delete(item) }
}

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class StatisticsViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = StatisticsRepository(app.taskRepository(), app.habitRepository())
    val stats = todayFlow().flatMapLatest { repo.statistics(it) }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), StatisticsSnapshot())
}

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class EveningReviewViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = DailyReviewRepository(AppDatabase.get(app).dailyReviewDao())
    val review = todayFlow().flatMapLatest { repo.today(it) }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
    fun save(rating: Int, completed: String, failed: String, reason: String, tomorrow: String, comment: String) = viewModelScope.launch {
        repo.save(DailyReviewEntity(date = LocalDate.now(), rating = rating, completedText = completed, failedText = failed, reasonText = reason, tomorrowText = tomorrow, comment = comment))
    }
}

class SettingsViewModel(app: Application) : AndroidViewModel(app) {
    private val appContext = app
    private val repo = SettingsRepository(app)
    val settings = repo.settings.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AppSettings())
    fun setDark() = viewModelScope.launch { repo.setTheme(com.discipline.planner.data.entity.ThemeMode.DARK) }
    fun setLight() = viewModelScope.launch { repo.setTheme(com.discipline.planner.data.entity.ThemeMode.LIGHT) }
    fun setSystem() = viewModelScope.launch { repo.setTheme(com.discipline.planner.data.entity.ThemeMode.SYSTEM) }
    fun setTaskReminders(value: Boolean) = viewModelScope.launch {
        repo.setTaskReminders(value)
        ReminderScheduler.scheduleAll(appContext)
    }
    fun setHabitReminders(value: Boolean) = viewModelScope.launch {
        repo.setHabitReminders(value)
        ReminderScheduler.scheduleAll(appContext)
    }
    fun setMorningPlan(value: Boolean) = viewModelScope.launch {
        repo.setMorningPlan(value)
        ReminderScheduler.scheduleAll(appContext)
    }
    fun setEveningReview(value: Boolean) = viewModelScope.launch {
        repo.setEveningReview(value)
        ReminderScheduler.scheduleAll(appContext)
    }
}

class FinanceViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = app.financeRepository()
    val snapshot = repo.snapshot().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), FinanceSnapshot())

    fun save(
        title: String,
        amountText: String,
        type: FinanceType,
        category: String,
        icon: String = "💳",
        accountId: Long? = null,
        date: LocalDate = LocalDate.now(),
        time: LocalTime = LocalTime.now()
    ) = viewModelScope.launch {
        val amount = amountText
            .replace(" ", "")
            .replace(',', '.')
            .toDoubleOrNull()
            ?.let { (it * 100).toLong() }
            ?: return@launch
        if (amount <= 0) return@launch
        repo.save(
            FinanceTransactionEntity(
                title = title.ifBlank { if (type == FinanceType.INCOME) "Доход" else "Расход" },
                amount = amount,
                type = type,
                category = category.ifBlank { "Общее" },
                icon = icon,
                accountId = accountId,
                date = date,
                createdAt = LocalDateTime.of(date, time)
            )
        )
    }

    fun delete(transaction: FinanceTransactionEntity) = viewModelScope.launch { repo.delete(transaction) }
    fun saveAccountOperation(
        accountId: Long,
        amountText: String,
        type: FinanceType,
        category: String,
        icon: String = "💳"
    ) = viewModelScope.launch {
        val amount = amountText.moneyTextToCents()
        if (amount <= 0) return@launch
        repo.save(
            FinanceTransactionEntity(
                title = if (type == FinanceType.INCOME) "Пополнение счета" else "Списание со счета",
                amount = amount,
                type = type,
                category = category.ifBlank { "Общее" },
                icon = icon,
                accountId = accountId
            )
        )
    }

    fun saveAccount(title: String, amountText: String, icon: String = "🏛") = viewModelScope.launch {
        val amount = amountText.moneyTextToCents().coerceAtLeast(0)
        val accountId = repo.saveAccount(
            FinanceAccountEntity(
                title = title.ifBlank { "Новый счёт" },
                amount = 0,
                icon = icon
            )
        )
        if (amount > 0) {
            repo.save(
                FinanceTransactionEntity(
                    title = "Начальный баланс",
                    amount = amount,
                    type = FinanceType.INCOME,
                    category = "Счета",
                    icon = icon,
                    accountId = accountId
                )
            )
        }
    }
    fun updateAccount(account: FinanceAccountEntity, title: String, amountText: String, icon: String) = viewModelScope.launch {
        repo.saveAccount(
            account.copy(
                title = title.ifBlank { account.title },
                amount = amountText.moneyTextToCents().coerceAtLeast(0),
                icon = icon
            )
        )
    }
    fun deleteAccount(account: FinanceAccountEntity) = viewModelScope.launch { repo.deleteAccount(account) }
    fun saveGoal(title: String, currentText: String, targetText: String, icon: String = "🏛") = viewModelScope.launch {
        val target = targetText.moneyTextToCents()
        if (target <= 0) return@launch
        repo.saveGoal(
            FinanceGoalEntity(
                title = title.ifBlank { "Новая цель" },
                currentAmount = currentText.moneyTextToCents().coerceAtLeast(0),
                targetAmount = target,
                icon = icon
            )
        )
    }
    fun updateGoal(goal: FinanceGoalEntity, title: String, currentText: String, targetText: String, icon: String) = viewModelScope.launch {
        val target = targetText.moneyTextToCents()
        if (target <= 0) return@launch
        repo.saveGoal(
            goal.copy(
                title = title.ifBlank { goal.title },
                currentAmount = currentText.moneyTextToCents().coerceIn(0, target),
                targetAmount = target,
                icon = icon
            )
        )
    }
    fun deleteGoal(goal: FinanceGoalEntity) = viewModelScope.launch { repo.deleteGoal(goal) }
    fun adjustGoal(goal: FinanceGoalEntity, amountText: String, add: Boolean) = viewModelScope.launch {
        val delta = amountText.moneyTextToCents()
        if (delta <= 0) return@launch
        val next = if (add) goal.currentAmount + delta else goal.currentAmount - delta
        repo.saveGoal(goal.copy(currentAmount = next.coerceIn(0, goal.targetAmount)))
    }
}

private fun String.moneyTextToCents(): Long =
    replace(" ", "")
        .replace(',', '.')
        .toDoubleOrNull()
        ?.let { (it * 100).toLong() }
        ?: 0L

fun quickTask(title: String, description: String = "", priority: Priority = Priority.MEDIUM): TaskEntity =
    TaskEntity(title = title.ifBlank { "Новая задача" }, description = description, date = LocalDate.now(), priority = priority)

fun quickHabit(title: String, description: String = "", icon: String = "📘"): HabitEntity =
    HabitEntity(title = title.ifBlank { "Новая привычка" }, description = description, icon = icon)

fun quickGoal(title: String, description: String = ""): GoalEntity =
    GoalEntity(title = title.ifBlank { "Новая цель" }, description = description, deadline = LocalDate.now().plusDays(30))

fun quickSchedule(title: String, description: String = ""): ScheduleItemEntity =
    ScheduleItemEntity(title = title.ifBlank { "Новое событие" }, description = description, date = LocalDate.now(), startTime = LocalTime.now().withMinute(0), endTime = LocalTime.now().plusHours(1).withMinute(0))

private fun HabitEntity.isScheduledFor(date: LocalDate): Boolean {
    val days = daysOfWeek.split(",").mapNotNull { it.toIntOrNull() }.toSet().ifEmpty { (1..7).toSet() }
    return date.dayOfWeek.value in days
}
