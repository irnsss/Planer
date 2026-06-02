package com.discipline.planner.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.discipline.planner.data.entity.DailyReviewEntity
import com.discipline.planner.data.entity.GoalEntity
import com.discipline.planner.data.entity.HabitEntity
import com.discipline.planner.data.entity.HabitStatus
import com.discipline.planner.data.entity.ItemStatus
import com.discipline.planner.data.entity.Priority
import com.discipline.planner.data.entity.ScheduleItemEntity
import com.discipline.planner.data.entity.TaskEntity
import com.discipline.planner.data.local.AppDatabase
import com.discipline.planner.data.repository.DailyReviewRepository
import com.discipline.planner.data.repository.GoalRepository
import com.discipline.planner.data.repository.HabitRepository
import com.discipline.planner.data.repository.ScheduleRepository
import com.discipline.planner.data.repository.StatisticsRepository
import com.discipline.planner.data.repository.StatisticsSnapshot
import com.discipline.planner.data.repository.TaskRepository
import com.discipline.planner.data.repository.TodayStats
import com.discipline.planner.settings.AppSettings
import com.discipline.planner.settings.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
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

class TodayViewModel(app: Application) : AndroidViewModel(app) {
    private val today = LocalDate.now()
    private val tasks = app.taskRepository()
    private val habits = app.habitRepository()
    private val schedule = app.scheduleRepository()
    private val statsRepo = StatisticsRepository(tasks, habits)

    val uiState = combine(
        tasks.tasksFor(today),
        habits.activeHabits(),
        habits.completionsFor(today),
        schedule.forDate(today),
        statsRepo.todayStats(today)
    ) { taskList, habitList, completionList, scheduleList, todayStats ->
        TodayUiState(
            tasks = taskList,
            habits = habitList,
            completions = completionList,
            schedule = scheduleList,
            stats = todayStats
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TodayUiState())

    fun completeTask(id: Long) = viewModelScope.launch { tasks.complete(id) }
    fun failTask(id: Long) = viewModelScope.launch { tasks.fail(id) }
    fun markHabit(habit: HabitEntity, status: HabitStatus) = viewModelScope.launch { habits.mark(habit, today, status) }
}

data class TodayUiState(
    val tasks: List<TaskEntity> = emptyList(),
    val habits: List<HabitEntity> = emptyList(),
    val completions: List<com.discipline.planner.data.entity.HabitCompletionEntity> = emptyList(),
    val schedule: List<ScheduleItemEntity> = emptyList(),
    val stats: TodayStats = TodayStats()
)

enum class TaskFilter { TODAY, TOMORROW, OVERDUE, COMPLETED, ALL }

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class TasksViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = app.taskRepository()
    val filter = MutableStateFlow(TaskFilter.TODAY)
    val tasks: StateFlow<List<TaskEntity>> = filter.flatMapLatest { current ->
        val today = LocalDate.now()
        when (current) {
            TaskFilter.TODAY -> repo.tasksFor(today)
            TaskFilter.TOMORROW -> repo.tasksFor(today.plusDays(1))
            TaskFilter.OVERDUE -> repo.overdue(today)
            TaskFilter.COMPLETED -> repo.completed()
            TaskFilter.ALL -> repo.allTasks()
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun setFilter(value: TaskFilter) { filter.value = value }
    fun save(task: TaskEntity) = viewModelScope.launch { repo.save(task) }
    fun complete(id: Long) = viewModelScope.launch { repo.complete(id) }
    fun fail(id: Long) = viewModelScope.launch { repo.fail(id) }
    fun moveTomorrow(id: Long) = viewModelScope.launch { repo.move(id, LocalDate.now().plusDays(1)) }
    fun delete(task: TaskEntity) = viewModelScope.launch { repo.delete(task) }
}

class HabitsViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = app.habitRepository()
    val habits = repo.activeHabits().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val completions = repo.completionsFor(LocalDate.now()).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    fun save(habit: HabitEntity) = viewModelScope.launch { repo.save(habit) }
    fun delete(habit: HabitEntity) = viewModelScope.launch { repo.delete(habit) }
    fun mark(habit: HabitEntity, status: HabitStatus) = viewModelScope.launch { repo.mark(habit, LocalDate.now(), status) }
}

class GoalsViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = app.goalRepository()
    val goals = repo.goals().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    fun save(goal: GoalEntity) = viewModelScope.launch { repo.save(goal) }
    fun delete(goal: GoalEntity) = viewModelScope.launch { repo.delete(goal) }
}

class ScheduleViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = app.scheduleRepository()
    val items = repo.forDate(LocalDate.now()).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    fun save(item: ScheduleItemEntity) = viewModelScope.launch { repo.save(item) }
    fun complete(id: Long) = viewModelScope.launch { repo.complete(id) }
    fun delete(item: ScheduleItemEntity) = viewModelScope.launch { repo.delete(item) }
}

class StatisticsViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = StatisticsRepository(app.taskRepository(), app.habitRepository())
    val stats = repo.statistics(LocalDate.now()).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), StatisticsSnapshot())
}

class EveningReviewViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = DailyReviewRepository(AppDatabase.get(app).dailyReviewDao())
    val review = repo.today(LocalDate.now()).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
    fun save(rating: Int, completed: String, failed: String, reason: String, tomorrow: String, comment: String) = viewModelScope.launch {
        repo.save(DailyReviewEntity(date = LocalDate.now(), rating = rating, completedText = completed, failedText = failed, reasonText = reason, tomorrowText = tomorrow, comment = comment))
    }
}

class SettingsViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = SettingsRepository(app)
    val settings = repo.settings.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AppSettings())
    fun setDark() = viewModelScope.launch { repo.setTheme(com.discipline.planner.data.entity.ThemeMode.DARK) }
    fun setLight() = viewModelScope.launch { repo.setTheme(com.discipline.planner.data.entity.ThemeMode.LIGHT) }
    fun setSystem() = viewModelScope.launch { repo.setTheme(com.discipline.planner.data.entity.ThemeMode.SYSTEM) }
    fun setTaskReminders(value: Boolean) = viewModelScope.launch { repo.setTaskReminders(value) }
    fun setHabitReminders(value: Boolean) = viewModelScope.launch { repo.setHabitReminders(value) }
    fun setMorningPlan(value: Boolean) = viewModelScope.launch { repo.setMorningPlan(value) }
    fun setEveningReview(value: Boolean) = viewModelScope.launch { repo.setEveningReview(value) }
}

fun quickTask(title: String, description: String = "", priority: Priority = Priority.MEDIUM): TaskEntity =
    TaskEntity(title = title.ifBlank { "Новая задача" }, description = description, date = LocalDate.now(), priority = priority)

fun quickHabit(title: String, description: String = ""): HabitEntity =
    HabitEntity(title = title.ifBlank { "Новая привычка" }, description = description)

fun quickGoal(title: String, description: String = ""): GoalEntity =
    GoalEntity(title = title.ifBlank { "Новая цель" }, description = description, deadline = LocalDate.now().plusDays(30))

fun quickSchedule(title: String, description: String = ""): ScheduleItemEntity =
    ScheduleItemEntity(title = title.ifBlank { "Новое событие" }, description = description, date = LocalDate.now(), startTime = LocalTime.now().withMinute(0), endTime = LocalTime.now().plusHours(1).withMinute(0))
