package com.discipline.planner.ui.screen

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.discipline.planner.data.entity.HabitCompletionEntity
import com.discipline.planner.data.entity.HabitEntity
import com.discipline.planner.data.entity.HabitStatus
import com.discipline.planner.data.entity.ItemStatus
import com.discipline.planner.data.entity.Priority
import com.discipline.planner.data.entity.ScheduleItemEntity
import com.discipline.planner.data.entity.TaskEntity
import com.discipline.planner.data.local.AppDatabase
import com.discipline.planner.navigation.Routes
import com.discipline.planner.ui.component.ActionRow
import com.discipline.planner.ui.component.DisciplineScore
import com.discipline.planner.ui.component.EmptyState
import com.discipline.planner.ui.component.MetricCard
import com.discipline.planner.ui.component.PriorityText
import com.discipline.planner.ui.component.SectionTitle
import com.discipline.planner.ui.component.SimpleTextField
import com.discipline.planner.ui.component.StatusText
import com.discipline.planner.ui.component.StreakBadge
import com.discipline.planner.ui.component.Tag
import com.discipline.planner.ui.component.WeeklyBarChart
import com.discipline.planner.ui.viewmodel.EveningReviewViewModel
import com.discipline.planner.ui.viewmodel.GoalsViewModel
import com.discipline.planner.ui.viewmodel.HabitsViewModel
import com.discipline.planner.ui.viewmodel.ScheduleViewModel
import com.discipline.planner.ui.viewmodel.SettingsViewModel
import com.discipline.planner.ui.viewmodel.StatisticsViewModel
import com.discipline.planner.ui.viewmodel.TaskFilter
import com.discipline.planner.ui.viewmodel.TasksViewModel
import com.discipline.planner.ui.viewmodel.TodayViewModel
import com.discipline.planner.ui.viewmodel.quickGoal
import com.discipline.planner.ui.viewmodel.quickHabit
import com.discipline.planner.ui.viewmodel.quickSchedule
import com.discipline.planner.ui.viewmodel.quickTask
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun TodayScreen(nav: NavHostController, vm: TodayViewModel = viewModel()) {
    val state by vm.uiState.collectAsState()
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = { PremiumFab(onClick = { nav.navigate(Routes.AddTask) }) }
    ) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding).padding(horizontal = 18.dp, vertical = 14.dp)) {
            item {
                Text("План дня", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold)
                Text(LocalDate.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy")), color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(Modifier.fillMaxWidth().padding(top = 20.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    DisciplineScore(state.stats.score)
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f).padding(start = 18.dp)) {
                        MetricCard("Выполнено", state.stats.completed.toString())
                        MetricCard("Осталось", state.stats.remaining.toString())
                        MetricCard("Провалено", state.stats.failed.toString())
                    }
                }
                SectionTitle("Сегодняшние задачи")
            }
            items(state.tasks) { TaskCard(it, onComplete = vm::completeTask, onFail = vm::failTask, onEdit = { nav.navigate("edit_task/${it.id}") }) }
            item { SectionTitle("Сегодняшние привычки") }
            items(state.habits) { habit -> HabitCard(habit, state.completions, onComplete = { vm.markHabit(habit, HabitStatus.COMPLETED) }, onFail = { vm.markHabit(habit, HabitStatus.FAILED) }, onEdit = { nav.navigate("edit_habit/${habit.id}") }) }
            item { SectionTitle("Расписание") }
            items(state.schedule) { ScheduleCard(it) }
        }
    }
}

@Composable
fun TasksScreen(nav: NavHostController, vm: TasksViewModel = viewModel()) {
    val tasks by vm.tasks.collectAsState()
    val filter by vm.filter.collectAsState()
    val filters = listOf(
        TaskFilter.TODAY to "Сегодня",
        TaskFilter.TOMORROW to "Завтра",
        TaskFilter.OVERDUE to "Просроченные",
        TaskFilter.COMPLETED to "Выполнено",
        TaskFilter.ALL to "Все"
    )
    ScreenList(title = "Задачи", actionText = "Новая задача", onAction = { nav.navigate(Routes.AddTask) }) {
        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(end = 28.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(filters) { (value, label) ->
                    AssistChip(
                        onClick = { vm.setFilter(value) },
                        label = { Text(if (filter == value) "✓ $label" else label) }
                    )
                }
            }
        }
        if (tasks.isEmpty()) item { EmptyState("Нет задач") }
        items(tasks) { task ->
            TaskCard(
                task = task,
                onComplete = vm::complete,
                onFail = vm::fail,
                onEdit = { nav.navigate("edit_task/${task.id}") },
                onMove = { vm.moveTomorrow(task.id) },
                onDelete = { vm.delete(task) }
            )
        }
    }
}

@Composable
fun HabitsScreen(nav: NavHostController, vm: HabitsViewModel = viewModel()) {
    val habits by vm.habits.collectAsState()
    val completions by vm.completions.collectAsState()
    ScreenList("Привычки", "Новая привычка", { nav.navigate(Routes.AddHabit) }) {
        if (habits.isEmpty()) item { EmptyState("Нет активных привычек") }
        items(habits) { habit ->
            HabitCard(habit, completions, { vm.mark(habit, HabitStatus.COMPLETED) }, { vm.mark(habit, HabitStatus.FAILED) }, { nav.navigate("edit_habit/${habit.id}") }, { vm.delete(habit) })
        }
    }
}

@Composable
fun GoalsScreen(nav: NavHostController, vm: GoalsViewModel = viewModel()) {
    val goals by vm.goals.collectAsState()
    ScreenList("Цели", "Новая цель", { nav.navigate(Routes.AddGoal) }) {
        if (goals.isEmpty()) item { EmptyState("Нет целей") }
        items(goals) { goal ->
            Card(
                Modifier.fillMaxWidth().padding(vertical = 5.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(goal.title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                        Tag("${goal.progress}%", emphasized = goal.progress >= 70)
                    }
                    if (goal.description.isNotBlank()) Text(goal.description, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    LinearProgressIndicator(
                        progress = { goal.progress.coerceIn(0, 100) / 100f },
                        modifier = Modifier.fillMaxWidth().height(8.dp),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.outlineVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CompactActionButton("Редактировать", onClick = { nav.navigate("edit_goal/${goal.id}") }, modifier = Modifier.weight(1f))
                        CompactActionButton("Удалить", onClick = { vm.delete(goal) }, modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
fun ScheduleScreen(vm: ScheduleViewModel = viewModel()) {
    val items by vm.items.collectAsState()
    var title by remember { mutableStateOf("") }
    ScreenList("Расписание", "Добавить", { vm.save(quickSchedule(title)); title = "" }) {
        item { SimpleTextField(title, { title = it }, "Новый пункт расписания") }
        if (items.isEmpty()) item { EmptyState("Расписание пустое") }
        items(items) { item -> ScheduleCard(item, onComplete = { vm.complete(item.id) }, onDelete = { vm.delete(item) }) }
    }
}

@Composable
fun StatisticsScreen(vm: StatisticsViewModel = viewModel()) {
    val stats by vm.stats.collectAsState()
    ScreenList("Статистика") {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MetricCard("Индекс сегодня", "${stats.todayScore}%", Modifier.weight(1f))
                MetricCard("Индекс недели", "${stats.weekScore}%", Modifier.weight(1f))
            }
            SectionTitle("Неделя")
            WeeklyBarChart(stats.weeklyScores)
            SectionTitle("Итоги")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MetricCard("Задач", stats.completedTasks.toString(), Modifier.weight(1f))
                MetricCard("Привычек", stats.completedHabits.toString(), Modifier.weight(1f))
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MetricCard("Провалов", (stats.failedTasks + stats.failedHabits).toString(), Modifier.weight(1f))
                MetricCard("Лучшая серия", stats.bestHabitStreak.toString(), Modifier.weight(1f))
            }
            Spacer(Modifier.height(8.dp))
            MetricCard("Слабая привычка", stats.weakestHabit)
        }
    }
}

@Composable
fun EveningReviewScreen(vm: EveningReviewViewModel = viewModel()) {
    var rating by remember { mutableIntStateOf(5) }
    var completed by remember { mutableStateOf("") }
    var failed by remember { mutableStateOf("") }
    var reason by remember { mutableStateOf("") }
    var tomorrow by remember { mutableStateOf("") }
    var comment by remember { mutableStateOf("") }
    ScreenList("Вечерний отчёт") {
        item {
            Text("Как прошёл день?", style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                (1..5).forEach { value -> AssistChip(onClick = { rating = value }, label = { Text(if (rating == value) "✓ $value" else "$value") }) }
            }
            SimpleTextField(completed, { completed = it }, "Что удалось?")
            SimpleTextField(failed, { failed = it }, "Что не удалось?")
            SimpleTextField(reason, { reason = it }, "Почему?")
            SimpleTextField(tomorrow, { tomorrow = it }, "Что перенести на завтра?")
            SimpleTextField(comment, { comment = it }, "Комментарий")
            ActionRow(onSave = { vm.save(rating, completed, failed, reason, tomorrow, comment) })
        }
    }
}

@Composable
fun SettingsScreen(vm: SettingsViewModel = viewModel()) {
    val settings by vm.settings.collectAsState()
    ScreenList("Настройки") {
        item {
            SectionTitle("Тема")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AssistChip(onClick = vm::setDark, label = { Text("Тёмная") })
                AssistChip(onClick = vm::setLight, label = { Text("Светлая") })
                AssistChip(onClick = vm::setSystem, label = { Text("Системная") })
            }
            SettingToggle("Напоминания задач", settings.taskReminders, vm::setTaskReminders)
            SettingToggle("Напоминания привычек", settings.habitReminders, vm::setHabitReminders)
            SettingToggle("Утренний план", settings.morningPlan, vm::setMorningPlan)
            SettingToggle("Вечерний отчёт", settings.eveningReview, vm::setEveningReview)
            Text("Утренний план: ${settings.morningPlanTime}")
            Text("Вечерний отчёт: ${settings.eveningReviewTime}")
        }
    }
}

@Composable
fun TaskEditorScreen(taskId: Long? = null, nav: NavHostController, vm: TasksViewModel = viewModel()) {
    val context = LocalContext.current
    val existing by remember(taskId) {
        if (taskId == null) kotlinx.coroutines.flow.flowOf(null) else AppDatabase.get(context).taskDao().observeById(taskId)
    }.collectAsState(initial = null)
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    LaunchedEffect(existing) {
        existing?.let { title = it.title; description = it.description }
    }
    ScreenList(if (taskId == null) "Новая задача" else "Редактировать задачу") {
        item {
            SimpleTextField(title, { title = it }, "Название")
            SimpleTextField(description, { description = it }, "Описание")
            ActionRow(onSave = {
                vm.save(existing?.copy(title = title, description = description) ?: quickTask(title, description))
                nav.popBackStack()
            }, onDelete = existing?.let { task -> { vm.delete(task); nav.popBackStack() } })
        }
    }
}

@Composable
fun HabitEditorScreen(habitId: Long? = null, nav: NavHostController, vm: HabitsViewModel = viewModel()) {
    val context = LocalContext.current
    val existing by remember(habitId) {
        if (habitId == null) kotlinx.coroutines.flow.flowOf(null) else AppDatabase.get(context).habitDao().observeById(habitId)
    }.collectAsState(initial = null)
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    LaunchedEffect(existing) { existing?.let { title = it.title; description = it.description } }
    ScreenList(if (habitId == null) "Новая привычка" else "Редактировать привычку") {
        item {
            SimpleTextField(title, { title = it }, "Название")
            SimpleTextField(description, { description = it }, "Описание")
            Text("Дни недели: каждый день")
            Text("Напоминание: 08:00")
            ActionRow({ vm.save(existing?.copy(title = title, description = description) ?: quickHabit(title, description)); nav.popBackStack() }, existing?.let { habit -> { vm.delete(habit); nav.popBackStack() } })
        }
    }
}

@Composable
fun GoalEditorScreen(goalId: Long? = null, nav: NavHostController, vm: GoalsViewModel = viewModel()) {
    val context = LocalContext.current
    val existing by remember(goalId) {
        if (goalId == null) kotlinx.coroutines.flow.flowOf(null) else AppDatabase.get(context).goalDao().observeById(goalId)
    }.collectAsState(initial = null)
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    LaunchedEffect(existing) { existing?.let { title = it.title; description = it.description } }
    ScreenList(if (goalId == null) "Новая цель" else "Редактировать цель") {
        item {
            SimpleTextField(title, { title = it }, "Название")
            SimpleTextField(description, { description = it }, "Описание")
            Text("Дедлайн: ${LocalDate.now().plusDays(30)}")
            Text("Приоритет: ${Priority.MEDIUM}")
            ActionRow({ vm.save(existing?.copy(title = title, description = description) ?: quickGoal(title, description)); nav.popBackStack() }, existing?.let { goal -> { vm.delete(goal); nav.popBackStack() } })
        }
    }
}

@Composable
private fun ScreenList(title: String, actionText: String? = null, onAction: (() -> Unit)? = null, content: androidx.compose.foundation.lazy.LazyListScope.() -> Unit) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = { if (actionText != null && onAction != null) PremiumFab(onClick = onAction) }
    ) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding).padding(horizontal = 18.dp, vertical = 14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item { Text(title, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold) }
            content()
        }
    }
}

@Composable
private fun TaskCard(task: TaskEntity, onComplete: (Long) -> Unit, onFail: (Long) -> Unit, onEdit: () -> Unit, onMove: (() -> Unit)? = null, onDelete: (() -> Unit)? = null) {
    Card(
        Modifier.fillMaxWidth().padding(vertical = 4.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(task.title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
            if (task.description.isNotBlank()) Text(task.description, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatusText(task.status)
                PriorityText(task.priority)
                Tag(task.date.toString())
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CompactActionButton("Выполнено", { onComplete(task.id) }, Modifier.weight(1f))
                CompactActionButton("Провалено", { onFail(task.id) }, Modifier.weight(1f))
                CompactActionButton("Изм.", onEdit)
            }
            if (onMove != null || onDelete != null) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (onMove != null) CompactActionButton("Завтра", onMove, Modifier.weight(1f))
                    if (onDelete != null) CompactActionButton("Удалить", onDelete, Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun HabitCard(habit: HabitEntity, completions: List<HabitCompletionEntity>, onComplete: () -> Unit, onFail: () -> Unit, onEdit: () -> Unit, onDelete: (() -> Unit)? = null) {
    val todayStatus = completions.firstOrNull { it.habitId == habit.id }?.status
    Card(
        Modifier.fillMaxWidth().padding(vertical = 4.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column(Modifier.weight(1f)) {
                    Text(habit.title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                    if (habit.description.isNotBlank()) Text(habit.description, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Spacer(Modifier.width(10.dp))
                StreakBadge(habit.currentStreak, "серия")
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StreakBadge(habit.bestStreak, "рекорд")
                Tag("Сегодня: ${todayStatus?.displayText() ?: "нет"}", emphasized = todayStatus == HabitStatus.COMPLETED, danger = todayStatus == HabitStatus.FAILED)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CompactActionButton("Выполнено", onComplete, Modifier.weight(1f))
                CompactActionButton("Провалено", onFail, Modifier.weight(1f))
                CompactActionButton("Изм.", onEdit)
            }
            if (onDelete != null) {
                CompactActionButton("Удалить", onDelete, Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
private fun ScheduleCard(item: ScheduleItemEntity, onComplete: (() -> Unit)? = null, onDelete: (() -> Unit)? = null) {
    Card(
        Modifier.fillMaxWidth().padding(vertical = 4.dp),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Tag("${item.startTime} - ${item.endTime}", emphasized = item.status == ItemStatus.COMPLETED)
            Text(item.title, fontWeight = FontWeight.Bold)
            if (item.description.isNotBlank()) Text(item.description, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (onComplete != null) CompactActionButton("Выполнено", onComplete, Modifier.weight(1f))
                if (onDelete != null) CompactActionButton("Удалить", onDelete, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun SettingToggle(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, modifier = Modifier.padding(top = 12.dp))
        Checkbox(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
private fun CompactActionButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(42.dp),
        shape = RoundedCornerShape(16.dp),
        colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary)
    ) {
        Text(text, maxLines = 1)
    }
}

@Composable
private fun PremiumFab(onClick: () -> Unit) {
    FloatingActionButton(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary
    ) {
        Text("+", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
    }
}

private fun HabitStatus.displayText(): String = when (this) {
    HabitStatus.COMPLETED -> "выполнено"
    HabitStatus.FAILED -> "провалено"
    HabitStatus.MISSED -> "пропущено"
}
