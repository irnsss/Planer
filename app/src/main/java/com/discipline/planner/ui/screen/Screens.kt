package com.discipline.planner.ui.screen

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.discipline.planner.data.entity.FinanceAccountEntity
import com.discipline.planner.data.entity.FinanceGoalEntity
import com.discipline.planner.data.entity.FinanceTransactionEntity
import com.discipline.planner.data.entity.FinanceType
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
import com.discipline.planner.ui.theme.FinancePlannerTheme
import com.discipline.planner.ui.viewmodel.FinanceViewModel
import com.discipline.planner.ui.viewmodel.GoalUiItem
import com.discipline.planner.ui.viewmodel.GoalsViewModel
import com.discipline.planner.ui.viewmodel.HabitFilter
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
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun WorkspaceSelectionScreen(
    nav: NavHostController,
    onRequestNotificationPermission: () -> Unit = {}
) {
    val disciplineAccent = Color(0xFF00E676)
    val financeAccent = Color(0xFF00DDE8)
    val pageBrush = Brush.verticalGradient(
        listOf(Color(0xFF020A07), Color(0xFF03130E), Color(0xFF020B08))
    )
    Scaffold(containerColor = Color.Transparent) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(pageBrush)
                .padding(padding)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(86.dp))
            Text(
                "Выбор",
                color = Color(0xFFF4FFF7),
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                "рабочего пространства",
                color = Color(0xFFF4FFF7),
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                "Выберите область для работы",
                color = Color(0xFF8D9991),
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(top = 10.dp)
            )

            Spacer(Modifier.height(56.dp))
            WorkspaceCard(
                type = WorkspaceIconType.Target,
                title = "Планер дисциплины",
                description = "Задачи, привычки, цели,\nпрогресс и аналитика",
                active = true,
                accent = disciplineAccent,
                modifier = Modifier.height(250.dp),
                onOpen = {
                    nav.navigate(Routes.Today) {
                        popUpTo(Routes.Workspace) { inclusive = false }
                        launchSingleTop = true
                    }
                }
            )
            Spacer(Modifier.height(16.dp))
            WorkspaceCard(
                type = WorkspaceIconType.Wallet,
                title = "Финансовый планер",
                description = "Доходы, расходы, бюджеты,\nсчета и аналитика",
                active = false,
                accent = financeAccent,
                modifier = Modifier.height(210.dp),
                onOpen = {
                    nav.navigate(Routes.FinanceOverview) {
                        popUpTo(Routes.Workspace) { inclusive = false }
                        launchSingleTop = true
                    }
                }
            )
            Spacer(Modifier.height(32.dp))
            Card(
                Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .clickable {
                        nav.navigate(Routes.Settings) {
                            launchSingleTop = true
                        }
                    },
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, Color(0xFF1A2B24)),
                colors = CardDefaults.cardColors(containerColor = Color(0x66101815))
            ) {
                Row(
                    Modifier.fillMaxSize().padding(horizontal = 28.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text("⚙", color = Color(0xFF9BA9A1), fontSize = 24.sp)
                    Text(
                        "Настройки и синхронизация",
                        color = Color(0xFF8F9C95),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun WorkspaceCard(
    type: WorkspaceIconType,
    title: String,
    description: String,
    active: Boolean,
    accent: Color,
    modifier: Modifier = Modifier,
    onOpen: () -> Unit
) {
    val cardBrush = Brush.linearGradient(
        listOf(
            accent.copy(alpha = if (active) 0.22f else 0.14f),
            Color(0xFF071914),
            Color(0xFF07120F)
        )
    )
    Card(
        modifier.fillMaxWidth().clickable(onClick = onOpen),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.5.dp, accent.copy(alpha = if (active) 0.72f else 0.58f)),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(Modifier.fillMaxSize().background(cardBrush)) {
            Box(
                modifier = Modifier
                    .padding(start = 38.dp, top = 38.dp)
                    .size(78.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(accent.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                WorkspaceIcon(type, accent)
            }
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 38.dp, end = 56.dp, bottom = if (active) 22.dp else 22.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(title, color = Color(0xFFF2FFF7), fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text(description, color = Color(0xFFABB6AF), fontSize = 15.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold)
            }
            Text(
                "›",
                color = Color(0xFF8E9993),
                fontSize = 36.sp,
                modifier = Modifier.align(Alignment.BottomEnd).padding(end = 38.dp, bottom = if (active) 32.dp else 28.dp)
            )
        }
    }
}

private enum class WorkspaceIconType {
    Target,
    Wallet
}

@Composable
private fun WorkspaceIcon(type: WorkspaceIconType, color: Color) {
    Canvas(Modifier.size(54.dp)) {
        val stroke = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
        when (type) {
            WorkspaceIconType.Target -> {
                drawCircle(color.copy(alpha = 0.22f), radius = size.minDimension * 0.48f, style = Stroke(width = 3.dp.toPx()))
                drawCircle(color, radius = size.minDimension * 0.34f, style = stroke)
                drawCircle(color, radius = size.minDimension * 0.16f, style = stroke)
                drawLine(color, start = center, end = androidx.compose.ui.geometry.Offset(size.width * 0.82f, size.height * 0.18f), strokeWidth = 4.dp.toPx(), cap = StrokeCap.Round)
                drawLine(color, start = androidx.compose.ui.geometry.Offset(size.width * 0.69f, size.height * 0.18f), end = androidx.compose.ui.geometry.Offset(size.width * 0.86f, size.height * 0.14f), strokeWidth = 4.dp.toPx(), cap = StrokeCap.Round)
                drawLine(color, start = androidx.compose.ui.geometry.Offset(size.width * 0.82f, size.height * 0.31f), end = androidx.compose.ui.geometry.Offset(size.width * 0.86f, size.height * 0.14f), strokeWidth = 4.dp.toPx(), cap = StrokeCap.Round)
            }
            WorkspaceIconType.Wallet -> {
                drawRoundRect(color, topLeft = androidx.compose.ui.geometry.Offset(size.width * 0.08f, size.height * 0.28f), size = androidx.compose.ui.geometry.Size(size.width * 0.84f, size.height * 0.54f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(8.dp.toPx()), style = stroke)
                drawLine(color, start = androidx.compose.ui.geometry.Offset(size.width * 0.22f, size.height * 0.28f), end = androidx.compose.ui.geometry.Offset(size.width * 0.38f, size.height * 0.14f), strokeWidth = 4.dp.toPx(), cap = StrokeCap.Round)
                drawLine(color, start = androidx.compose.ui.geometry.Offset(size.width * 0.38f, size.height * 0.14f), end = androidx.compose.ui.geometry.Offset(size.width * 0.58f, size.height * 0.28f), strokeWidth = 4.dp.toPx(), cap = StrokeCap.Round)
                drawRoundRect(color, topLeft = androidx.compose.ui.geometry.Offset(size.width * 0.62f, size.height * 0.45f), size = androidx.compose.ui.geometry.Size(size.width * 0.30f, size.height * 0.24f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(6.dp.toPx()), style = stroke)
            }
        }
    }
}

@Composable
private fun WorkspaceSettingsIcon(color: Color) {
    Canvas(Modifier.size(24.dp)) {
        val stroke = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
        drawCircle(color, radius = size.minDimension * 0.22f, style = stroke)
        repeat(8) { index ->
            val angle = Math.toRadians((index * 45).toDouble())
            val start = androidx.compose.ui.geometry.Offset(
                center.x + kotlin.math.cos(angle).toFloat() * size.minDimension * 0.34f,
                center.y + kotlin.math.sin(angle).toFloat() * size.minDimension * 0.34f
            )
            val end = androidx.compose.ui.geometry.Offset(
                center.x + kotlin.math.cos(angle).toFloat() * size.minDimension * 0.43f,
                center.y + kotlin.math.sin(angle).toFloat() * size.minDimension * 0.43f
            )
            drawLine(color, start = start, end = end, strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
        }
    }
}

@Composable
fun TodayScreen(
    nav: NavHostController,
    onRequestNotificationPermission: () -> Unit = {},
    vm: TodayViewModel = viewModel()
) {
    val state by vm.uiState.collectAsState()
    val today = LocalDate.now()
    val weekDay = today
        .format(DateTimeFormatter.ofPattern("EEEE", Locale("ru")))
        .replaceFirstChar { it.uppercase(Locale("ru")) }
    val dateText = "${today.format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))} • $weekDay"
    Scaffold(
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0.dp),
        floatingActionButton = { PremiumFab(onClick = { nav.navigate(Routes.AddTask) }) }
    ) { padding ->
        LazyColumn(
            Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color(0xFF020B08), Color(0xFF04150F), Color(0xFF020B08))))
                .padding(padding)
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                Row(
                    Modifier.fillMaxWidth().padding(top = 38.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                nav.navigate(Routes.Workspace) {
                                    popUpTo(Routes.Workspace) { inclusive = false }
                                    launchSingleTop = true
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("☰", color = Color(0xFFF3FFF7), fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    }
                    Text("Планер дисциплины", color = Color(0xFFF3FFF7), fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        TodayBellIcon(
                        color = Color(0xFFF3FFF7),
                        onClick = { nav.navigate(Routes.SettingsNotifications) { launchSingleTop = true } }
                    )
                }
                Spacer(Modifier.height(30.dp))
                Text(dateText, color = Color(0xFF9BA8A1), fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                Row(
                    Modifier.fillMaxWidth().padding(top = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TodayDisciplineScore(score = state.stats.score, modifier = Modifier.weight(1f))
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(0.86f)) {
                        TodayMetricCard(state.stats.completed.toString(), "Выполнено", "✓", Color(0xFF00E676))
                        TodayMetricCard(state.stats.remaining.toString(), "Осталось", "◷", Color(0xFF95A29B))
                        TodayMetricCard(state.stats.failed.toString(), "Провалено", "↯", Color(0xFF95A29B))
                    }
                }
                TodaySectionTitle("Сегодняшние задачи")
            }
            if (state.tasks.isEmpty()) item { EmptyState("Нет задач на сегодня") }
            items(state.tasks) { task ->
                TodayTaskCard(
                    task = task,
                    onComplete = vm::completeTask,
                    onFail = vm::failTask,
                    onEdit = { nav.navigate("edit_task/${task.id}") }
                )
            }
            item { TodaySectionTitle("Сегодняшние привычки") }
            if (state.habits.isEmpty()) item { EmptyState("Нет привычек на сегодня") }
            items(state.habits) { habit ->
                TodayHabitCard(
                    habit = habit,
                    completions = state.completions,
                    onComplete = { vm.markHabit(habit, HabitStatus.COMPLETED) },
                    onFail = { vm.markHabit(habit, HabitStatus.FAILED) },
                    onEdit = { nav.navigate("edit_habit/${habit.id}") }
                )
            }
            item {
                TodaySectionTitle("Расписание")
                CompactActionButton("Открыть расписание", { nav.navigate(Routes.Schedule) }, Modifier.fillMaxWidth())
            }
            if (state.schedule.isNotEmpty()) {
                items(state.schedule) { ScheduleCard(it) }
            }
        }
    }
}

@Composable
private fun TodaySectionTitle(text: String) {
    Text(
        text = text,
        color = Color(0xFFF1FFF6),
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(top = 24.dp, bottom = 8.dp)
    )
}

@Composable
private fun TodayDisciplineScore(score: Int, modifier: Modifier = Modifier) {
    Box(modifier = modifier.height(150.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(142.dp)) {
            val stroke = Stroke(width = 9.dp.toPx(), cap = StrokeCap.Round)
            drawArc(color = Color(0xFF09201A), startAngle = -90f, sweepAngle = 360f, useCenter = false, style = stroke)
            drawArc(
                color = Color(0xFF18D874),
                startAngle = -84f,
                sweepAngle = 360f * score.coerceIn(0, 100) / 100f,
                useCenter = false,
                style = stroke
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("$score%", color = Color(0xFFF6FFF8), fontSize = 29.sp, fontWeight = FontWeight.Bold)
            Text("Индекс дисциплины", color = Color(0xFFC9D4CD), fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun TodayMetricCard(value: String, label: String, icon: String, accent: Color) {
    Card(
        Modifier.fillMaxWidth().height(58.dp),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, Color(0xFF102B22)),
        colors = CardDefaults.cardColors(containerColor = Color(0xCC0B1D17))
    ) {
        Row(
            Modifier.fillMaxSize().padding(start = 12.dp, end = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(value, color = Color(0xFFF1FFF6), fontSize = 21.sp, fontWeight = FontWeight.Bold)
                Text(label, color = Color(0xFF9FADA5), fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
            Box(
                Modifier.size(24.dp).clip(RoundedCornerShape(100.dp)).background(accent.copy(alpha = 0.11f)),
                contentAlignment = Alignment.Center
            ) {
                TodayMetricIcon(icon = icon, color = accent)
            }
        }
    }
}

@Composable
private fun TodayMetricIcon(icon: String, color: Color) {
    Canvas(Modifier.size(14.dp)) {
        val stroke = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round)
        when (icon) {
            "✓" -> {
                drawLine(
                    color,
                    start = androidx.compose.ui.geometry.Offset(size.width * 0.22f, size.height * 0.54f),
                    end = androidx.compose.ui.geometry.Offset(size.width * 0.43f, size.height * 0.74f),
                    strokeWidth = 1.8.dp.toPx(),
                    cap = StrokeCap.Round
                )
                drawLine(
                    color,
                    start = androidx.compose.ui.geometry.Offset(size.width * 0.43f, size.height * 0.74f),
                    end = androidx.compose.ui.geometry.Offset(size.width * 0.80f, size.height * 0.28f),
                    strokeWidth = 1.8.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
            "◷" -> {
                drawCircle(color, radius = size.minDimension * 0.38f, style = stroke)
                drawLine(
                    color,
                    start = androidx.compose.ui.geometry.Offset(size.width * 0.50f, size.height * 0.50f),
                    end = androidx.compose.ui.geometry.Offset(size.width * 0.50f, size.height * 0.28f),
                    strokeWidth = 1.8.dp.toPx(),
                    cap = StrokeCap.Round
                )
                drawLine(
                    color,
                    start = androidx.compose.ui.geometry.Offset(size.width * 0.50f, size.height * 0.50f),
                    end = androidx.compose.ui.geometry.Offset(size.width * 0.68f, size.height * 0.60f),
                    strokeWidth = 1.8.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
            else -> {
                val path = Path().apply {
                    moveTo(size.width * 0.56f, size.height * 0.12f)
                    lineTo(size.width * 0.34f, size.height * 0.56f)
                    lineTo(size.width * 0.55f, size.height * 0.56f)
                    lineTo(size.width * 0.42f, size.height * 0.88f)
                }
                drawPath(path, color = color, style = stroke)
            }
        }
    }
}

@Composable
private fun TodayBellIcon(color: Color, onClick: () -> Unit) {
    Box(
        Modifier
            .size(44.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.size(26.dp)) {
            val stroke = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round)
            drawArc(
                color = color,
                startAngle = 200f,
                sweepAngle = 140f,
                useCenter = false,
                topLeft = androidx.compose.ui.geometry.Offset(size.width * 0.18f, size.height * 0.12f),
                size = androidx.compose.ui.geometry.Size(size.width * 0.64f, size.height * 0.68f),
                style = stroke
            )
            drawLine(color, androidx.compose.ui.geometry.Offset(size.width * 0.24f, size.height * 0.67f), androidx.compose.ui.geometry.Offset(size.width * 0.76f, size.height * 0.67f), strokeWidth = 2.2.dp.toPx(), cap = StrokeCap.Round)
            drawLine(color, androidx.compose.ui.geometry.Offset(size.width * 0.18f, size.height * 0.80f), androidx.compose.ui.geometry.Offset(size.width * 0.82f, size.height * 0.80f), strokeWidth = 2.2.dp.toPx(), cap = StrokeCap.Round)
            drawCircle(color, radius = 1.6.dp.toPx(), center = androidx.compose.ui.geometry.Offset(size.width * 0.50f, size.height * 0.90f))
        }
    }
}

@Composable
private fun TodayTaskCard(
    task: TaskEntity,
    onComplete: (Long) -> Unit,
    onFail: (Long) -> Unit,
    onEdit: () -> Unit
) {
    Card(
        Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, Color(0xFF102B22)),
        colors = CardDefaults.cardColors(containerColor = Color(0xCC0B1D17))
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(task.title, color = Color(0xFFF2FFF7), fontSize = 15.sp, fontWeight = FontWeight.Bold)
            if (task.description.isNotBlank()) {
                Text(task.description, color = Color(0xFF9FADA5), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                StatusText(task.status)
                PriorityText(task.priority)
                Tag(task.date.format(DateTimeFormatter.ofPattern("dd.MM.yyyy")))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CompactActionButton("Выполнено", { onComplete(task.id) }, Modifier.weight(1f))
                CompactActionButton("Провалено", { onFail(task.id) }, Modifier.weight(1f))
                CompactActionButton("Изм.", onEdit, Modifier.width(72.dp))
            }
        }
    }
}

@Composable
private fun TodayHabitCard(
    habit: HabitEntity,
    completions: List<HabitCompletionEntity>,
    onComplete: () -> Unit,
    onFail: () -> Unit,
    onEdit: () -> Unit
) {
    val todayStatus = completions.firstOrNull { it.habitId == habit.id }?.status
    val markedToday = todayStatus != null
    Card(
        Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, Color(0xFF102B22)),
        colors = CardDefaults.cardColors(containerColor = Color(0xCC0B1D17))
    ) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    HabitIconBox(habit.icon)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(habit.title, color = Color(0xFFF2FFF7), fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        if (habit.description.isNotBlank()) {
                            Text(habit.description, color = Color(0xFFABB6AF), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        }
                        Tag(
                            "Сегодня: ${todayStatus?.displayText() ?: "нет"}",
                            emphasized = todayStatus == HabitStatus.COMPLETED,
                            danger = todayStatus == HabitStatus.FAILED
                        )
                    }
                }
                StreakBadge(habit.currentStreak, "серия")
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CompactActionButton(if (markedToday) "Отмечено" else "Выполнить", { if (!markedToday) onComplete() }, Modifier.weight(1f))
                CompactActionButton("Провалено", { if (!markedToday) onFail() }, Modifier.weight(1f))
                CompactActionButton("Изм.", onEdit, Modifier.width(72.dp))
            }
        }
    }
}

@Composable
private fun HabitIconBox(icon: String) {
    Box(
        modifier = Modifier
            .size(52.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF0E3A2D)),
        contentAlignment = Alignment.Center
    ) {
        Text(icon, fontSize = 26.sp)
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
        TaskFilter.COMPLETED to "Выполненные",
        TaskFilter.ALL to "Все"
    )
    val today = LocalDate.now()
    val groups = tasks
        .sortedWith(compareBy<TaskEntity> { it.date }.thenBy { it.time ?: java.time.LocalTime.MAX })
        .groupBy { it.date }
    Scaffold(
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0.dp),
        floatingActionButton = { PremiumFab(onClick = { nav.navigate(Routes.AddTask) }) }
    ) { padding ->
        LazyColumn(
            Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color(0xFF020B08), Color(0xFF04150F), Color(0xFF020B08))))
                .padding(padding)
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                Row(
                    Modifier.fillMaxWidth().padding(top = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Задачи", color = Color(0xFFF3FFF7), fontSize = 24.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(24.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(end = 8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(filters) { (value, label) ->
                        TaskFilterPill(
                            text = label,
                            selected = filter == value,
                            onClick = { vm.setFilter(value) }
                        )
                    }
                }
                Spacer(Modifier.height(18.dp))
            }
            if (tasks.isEmpty()) {
                item { EmptyState("Нет задач") }
            } else {
                groups.forEach { (date, dayTasks) ->
                    item {
                        Text(
                            text = taskGroupTitle(date, today),
                            color = Color(0xFFF1FFF6),
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 10.dp, bottom = 6.dp)
                        )
                    }
                    items(dayTasks) { task ->
                        TaskListRow(
                            task = task,
                            onComplete = { vm.complete(task.id) },
                            onMoveTomorrow = { vm.moveTomorrow(task.id) },
                            onOpen = { nav.navigate("edit_task/${task.id}") }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TaskFilterPill(text: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(18.dp))
            .background(if (selected) Color(0xFF008A58) else Color(0xCC0B1D17))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 9.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text,
            color = if (selected) Color(0xFFEFFFF5) else Color(0xFFC2CBC5),
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun TaskListRow(task: TaskEntity, onComplete: () -> Unit, onMoveTomorrow: () -> Unit, onOpen: () -> Unit) {
    val completed = task.status == ItemStatus.COMPLETED
    var expanded by remember(task.id) { mutableStateOf(false) }
    Card(
        Modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded },
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, Color(0xFF102B22)),
        colors = CardDefaults.cardColors(containerColor = Color(0xCC0B1D17))
    ) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                Modifier.fillMaxWidth().height(50.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier
                        .width(54.dp)
                        .height(34.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0x55101F1A)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        task.time?.format(DateTimeFormatter.ofPattern("HH:mm")) ?: "—",
                        color = Color(0xFFD9E4DE),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Column(
                    Modifier.weight(1f).padding(start = 14.dp),
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(task.title, color = Color(0xFFF2FFF7), fontSize = 16.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    Text(taskSubtitle(task), color = Color(0xFFABB6AF), fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                }
                TaskStatusCircle(completed = completed, onClick = onComplete)
            }
            if (expanded) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CompactActionButton("Открыть", onOpen, Modifier.weight(1f))
                    if (!completed) CompactActionButton("Завтра", onMoveTomorrow, Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun TaskStatusCircle(completed: Boolean, onClick: () -> Unit) {
    Box(
        Modifier
            .size(32.dp)
            .clip(RoundedCornerShape(100.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.size(28.dp)) {
            val accent = Color(0xFF00E676)
            drawCircle(
                color = if (completed) accent.copy(alpha = 0.16f) else Color.Transparent,
                radius = size.minDimension * 0.48f
            )
            drawCircle(
                color = if (completed) accent else Color(0xFF8E9993),
                radius = size.minDimension * 0.42f,
                style = Stroke(width = 2.2.dp.toPx())
            )
            if (completed) {
                drawLine(
                    accent,
                    start = androidx.compose.ui.geometry.Offset(size.width * 0.30f, size.height * 0.52f),
                    end = androidx.compose.ui.geometry.Offset(size.width * 0.45f, size.height * 0.66f),
                    strokeWidth = 2.6.dp.toPx(),
                    cap = StrokeCap.Round
                )
                drawLine(
                    accent,
                    start = androidx.compose.ui.geometry.Offset(size.width * 0.45f, size.height * 0.66f),
                    end = androidx.compose.ui.geometry.Offset(size.width * 0.72f, size.height * 0.34f),
                    strokeWidth = 2.6.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }
    }
}

private fun taskGroupTitle(date: LocalDate, today: LocalDate): String {
    val formatted = date.format(DateTimeFormatter.ofPattern("dd MMMM", Locale("ru")))
    return when (date) {
        today -> "Сегодня • $formatted"
        today.plusDays(1) -> "Завтра • $formatted"
        else -> formatted.replaceFirstChar { it.uppercase(Locale("ru")) }
    }
}

private fun taskSubtitle(task: TaskEntity): String {
    if (task.description.isNotBlank()) return task.description
    return when (task.priority) {
        Priority.LOW -> "Низкий приоритет"
        Priority.MEDIUM -> "Средний приоритет"
        Priority.HIGH -> "Высокий приоритет"
    }
}

@Composable
fun HabitsScreen(nav: NavHostController, vm: HabitsViewModel = viewModel()) {
    val habits by vm.habits.collectAsState()
    val completions by vm.completions.collectAsState()
    val filter by vm.filter.collectAsState()
    Scaffold(
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0.dp),
        floatingActionButton = { PremiumFab(onClick = { nav.navigate(Routes.AddHabit) }) }
    ) { padding ->
        LazyColumn(
            Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color(0xFF020B08), Color(0xFF04150F), Color(0xFF020B08))))
                .padding(padding)
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                Row(
                    Modifier.fillMaxWidth().padding(top = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Привычки", color = Color(0xFFF3FFF7), fontSize = 24.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(24.dp))
                HabitFilterTabs(
                    selected = filter,
                    onSelect = vm::setFilter
                )
                Spacer(Modifier.height(14.dp))
            }
            if (habits.isEmpty()) {
                item { EmptyState("Нет привычек") }
            }
            items(habits) { habit ->
                HabitListRow(
                    habit = habit,
                    completions = completions,
                    onComplete = { vm.mark(habit, HabitStatus.COMPLETED) },
                    onSwipeRight = {
                        if (habit.isActive) vm.archive(habit) else vm.restore(habit)
                    },
                    onSwipeLeft = { vm.delete(habit) },
                    onOpen = { nav.navigate("edit_habit/${habit.id}") }
                )
            }
        }
    }
}

@Composable
private fun HabitFilterTabs(selected: HabitFilter, onSelect: (HabitFilter) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .height(44.dp)
            .clip(RoundedCornerShape(15.dp))
            .background(Color(0xCC0B1D17)),
        verticalAlignment = Alignment.CenterVertically
    ) {
        HabitFilterSegment("Активные", selected == HabitFilter.ACTIVE, Modifier.weight(1f)) { onSelect(HabitFilter.ACTIVE) }
        HabitFilterSegment("Все", selected == HabitFilter.ALL, Modifier.weight(1f)) { onSelect(HabitFilter.ALL) }
        HabitFilterSegment("Архив", selected == HabitFilter.ARCHIVE, Modifier.weight(1f)) { onSelect(HabitFilter.ARCHIVE) }
    }
}

@Composable
private fun HabitFilterSegment(text: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(15.dp))
            .background(if (selected) Color(0xFF008A58) else Color.Transparent)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text,
            color = if (selected) Color(0xFFEFFFF5) else Color(0xFFC2CBC5),
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun HabitListRow(
    habit: HabitEntity,
    completions: List<HabitCompletionEntity>,
    onComplete: () -> Unit,
    onSwipeRight: () -> Unit,
    onSwipeLeft: () -> Unit,
    onOpen: () -> Unit
) {
    val todayStatus = completions.firstOrNull { it.habitId == habit.id }?.status
    val completedToday = todayStatus == HabitStatus.COMPLETED
    var dragX by remember(habit.id) { mutableFloatStateOf(0f) }
    val swipeThreshold = 92f
    val swipeColor = when {
        dragX > 8f -> if (habit.isActive) Color(0xFF087A4D) else Color(0xFF008A78)
        dragX < -8f -> Color(0xFF7A2020)
        else -> Color.Transparent
    }
    val swipeLabel = if (dragX >= 0f) {
        if (habit.isActive) "↗  В архив" else "↩  Активировать"
    } else {
        "✕  Удалить"
    }
    Box(Modifier.fillMaxWidth()) {
        if (swipeColor != Color.Transparent) {
            Box(
                Modifier
                    .matchParentSize()
                    .clip(RoundedCornerShape(14.dp))
                    .background(swipeColor.copy(alpha = 0.72f))
                    .padding(horizontal = 22.dp),
                contentAlignment = if (dragX > 0f) Alignment.CenterStart else Alignment.CenterEnd
            ) {
                Text(
                    swipeLabel,
                    color = Color(0xFFF3FFF7),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    Card(
        Modifier
            .fillMaxWidth()
            .height(78.dp)
            .offset { IntOffset(dragX.roundToInt(), 0) }
            .pointerInput(habit.id, habit.isActive) {
                awaitPointerEventScope {
                    while (true) {
                        val down = awaitPointerEvent().changes.firstOrNull { it.pressed } ?: continue
                        var totalX = 0f
                        while (down.pressed) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull() ?: break
                            totalX += change.positionChange().x
                            dragX = totalX.coerceIn(-160f, 160f)
                            if (kotlin.math.abs(totalX) > 4f) change.consume()
                            if (!change.pressed) break
                        }
                        when {
                            totalX > swipeThreshold -> onSwipeRight()
                            totalX < -swipeThreshold -> onSwipeLeft()
                        }
                        dragX = 0f
                    }
                }
            }
            .clickable(onClick = onOpen),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, Color(0xFF102B22)),
        colors = CardDefaults.cardColors(containerColor = Color(0xCC0B1D17))
    ) {
        Row(
            Modifier.fillMaxSize().padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HabitListIconBox(habit.icon)
            Column(
                Modifier.weight(1f).padding(start = 14.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Text(habit.title, color = Color(0xFFF2FFF7), fontSize = 15.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                if (habit.description.isNotBlank()) {
                    Text(habit.description, color = Color(0xFFABB6AF), fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                }
                Spacer(Modifier.height(4.dp))
                Tag(
                    text = "Сегодня: ${todayStatus?.displayText() ?: "нет"}",
                    emphasized = todayStatus == HabitStatus.COMPLETED,
                    danger = todayStatus == HabitStatus.FAILED
                )
            }
            Column(
                modifier = Modifier.width(88.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Column(
                    modifier = Modifier
                        .size(width = 50.dp, height = 42.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xAA10251D)),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(habit.currentStreak.toString(), color = Color(0xFF60F5D0), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text("серия", color = Color(0xFFD4DED8), fontSize = 9.sp, fontWeight = FontWeight.SemiBold)
                }
                HabitCompleteButton(
                    completed = completedToday,
                    enabled = habit.isActive && !completedToday,
                    onClick = onComplete
                )
            }
        }
    }
    }
}

@Composable
private fun HabitCompleteButton(completed: Boolean, enabled: Boolean, onClick: () -> Unit) {
    val background = when {
        completed -> Color(0xFF0C3B2A)
        enabled -> Color(0xFF008A58)
        else -> Color(0xFF17231F)
    }
    val textColor = when {
        completed -> Color(0xFF7AF2B3)
        enabled -> Color(0xFFEFFFF5)
        else -> Color(0xFF7E8B85)
    }
    Box(
        Modifier
            .fillMaxWidth()
            .height(28.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(background)
            .clickable { if (enabled) onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            if (completed) "Готово" else "Выполнить",
            color = textColor,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}

@Composable
private fun HabitListIconBox(icon: String) {
    Box(
        modifier = Modifier
            .size(52.dp)
            .clip(RoundedCornerShape(15.dp))
            .background(habitIconBackground(icon)),
        contentAlignment = Alignment.Center
    ) {
        Text(icon, fontSize = 24.sp)
    }
}

private fun habitIconBackground(icon: String): Color = when (icon) {
    "🏋" -> Color(0xFF342A08)
    "🧘" -> Color(0xFF082B3E)
    "💧" -> Color(0xFF063D3C)
    "🌙" -> Color(0xFF251B45)
    else -> Color(0xFF0E3A2D)
}

@Composable
fun GoalsScreen(nav: NavHostController, vm: GoalsViewModel = viewModel()) {
    val goals by vm.goals.collectAsState()
    val activeGoals = goals.count { it.goal.progress < 100 }
    val averageProgress = goals.takeIf { it.isNotEmpty() }?.map { it.goal.progress }?.average()?.toInt() ?: 0
    val highPriority = goals.count { it.goal.priority == Priority.HIGH && it.goal.progress < 100 }
    Scaffold(
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0.dp),
        floatingActionButton = { PremiumFab(onClick = { nav.navigate(Routes.AddGoal) }) }
    ) { padding ->
        LazyColumn(
            Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color(0xFF020B08), Color(0xFF04150F), Color(0xFF020B08))))
                .padding(padding)
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                Text(
                    "Цели",
                    color = Color(0xFFF3FFF7),
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 8.dp, bottom = 12.dp)
                )
            }
            if (goals.isNotEmpty()) {
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MetricCard("Активные", activeGoals.toString(), Modifier.weight(1f))
                        MetricCard("Средний прогресс", "$averageProgress%", Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(8.dp))
                    MetricCard("Высокий приоритет", highPriority.toString())
                }
            }
            if (goals.isEmpty()) item { EmptyState("Нет целей. Создайте цель и добавьте к ней задачи.") }
            items(goals) { item ->
                GoalWorkCard(
                    item = item,
                    onAddTask = { nav.navigate("add_task_goal/${item.goal.id}") },
                    onEdit = { nav.navigate("edit_goal/${item.goal.id}") },
                    onDelete = { vm.delete(item.goal) }
                )
            }
        }
    }
}

@Composable
private fun GoalWorkCard(
    item: GoalUiItem,
    onAddTask: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val goal = item.goal
    var confirmDelete by remember(goal.id) { mutableStateOf(false) }
    Card(
        Modifier.fillMaxWidth().padding(vertical = 5.dp),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, Color(0xFF102B22)),
        colors = CardDefaults.cardColors(containerColor = Color(0xCC0B1D17))
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(goal.title, color = Color(0xFFF2FFF7), fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    if (goal.description.isNotBlank()) {
                        Text(goal.description, color = Color(0xFFABB6AF), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
                Tag(
                    if (goal.progress >= 100 && item.totalTasks > 0) "Достигнута" else "${goal.progress}%",
                    emphasized = goal.progress >= 70
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Tag("Приоритет: ${goal.priority.displayName()}", emphasized = goal.priority == Priority.HIGH)
                Tag("Задач: ${item.completedTasks}/${item.totalTasks}")
            }
            LinearProgressIndicator(
                progress = { goal.progress.coerceIn(0, 100) / 100f },
                modifier = Modifier.fillMaxWidth().height(8.dp),
                color = Color(0xFF00E676),
                trackColor = Color(0xFF183129)
            )
            GoalResultStatus(item)
            GoalNextStep(item)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CompactActionButton("Добавить задачу", onAddTask, Modifier.weight(1f))
                CompactActionButton("Изм.", onEdit, Modifier.width(82.dp))
            }
            CompactActionButton(
                if (confirmDelete) "Подтвердить удаление" else "Удалить цель",
                {
                    if (confirmDelete) onDelete() else confirmDelete = true
                },
                Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun GoalResultStatus(item: GoalUiItem) {
    val remaining = (item.totalTasks - item.completedTasks).coerceAtLeast(0)
    val completed = item.totalTasks > 0 && remaining == 0
    val title = if (completed) "Итог: цель достигнута" else "Итог: до завершения"
    val subtitle = when {
        item.totalTasks == 0 -> "Создайте задачи внутри цели. Когда все будут выполнены, цель станет 100%."
        completed -> "Все ${item.totalTasks} задач выполнены. Можно оставить цель как завершенную или добавить новый этап."
        else -> "Осталось выполнить $remaining из ${item.totalTasks} задач."
    }
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(if (completed) Color(0x3313C978) else Color(0x33183129))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(title, color = Color(0xFFF2FFF7), fontSize = 13.sp, fontWeight = FontWeight.Bold)
        Text(subtitle, color = Color(0xFFC7D4CD), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun GoalNextStep(item: GoalUiItem) {
    val text = when {
        item.goal.progress >= 100 && item.totalTasks > 0 -> "Следующий шаг: зафиксируйте результат или добавьте новый этап"
        item.totalTasks == 0 -> "Добавьте первую задачу, чтобы цель начала двигаться"
        item.nextTask != null -> "Следующий шаг: ${item.nextTask.title}"
        else -> "Нет будущих задач. Добавьте следующий шаг"
    }
    Text(text, color = Color(0xFFC7D4CD), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
}

@Composable
fun ScheduleScreen(nav: NavHostController, vm: ScheduleViewModel = viewModel()) {
    val items by vm.items.collectAsState()
    val selectedDate by vm.selectedDate.collectAsState()
    var editingItem by remember { mutableStateOf<ScheduleItemEntity?>(null) }
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var dateText by remember { mutableStateOf(selectedDate.format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))) }
    var startTime by remember { mutableStateOf("") }
    var endTime by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(selectedDate, editingItem) {
        if (editingItem == null) dateText = selectedDate.format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))
    }

    fun resetEditor() {
        editingItem = null
        title = ""
        description = ""
        dateText = selectedDate.format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))
        startTime = ""
        endTime = ""
        errorText = null
    }

    fun saveScheduleItem() {
        val date = dateText.toLocalDateOrNull()
        val start = startTime.toLocalTimeOrNull()
        val end = endTime.toLocalTimeOrNull()
        errorText = when {
            date == null -> "Дата должна быть в формате 02.06.2026"
            start == null -> "Начало должно быть в формате 09:00"
            end == null -> "Конец должен быть в формате 10:00"
            !end.isAfter(start) -> "Конец должен быть позже начала"
            else -> null
        }
        if (errorText != null) return
        val current = editingItem
        vm.save(
            current?.copy(
                title = title.ifBlank { "Новое событие" },
                description = description,
                date = date ?: selectedDate,
                startTime = start ?: LocalTime.now(),
                endTime = end ?: LocalTime.now().plusHours(1)
            ) ?: quickSchedule(title, description).copy(date = date ?: selectedDate, startTime = start ?: LocalTime.now(), endTime = end ?: LocalTime.now().plusHours(1))
        )
        vm.setDate(date ?: selectedDate)
        resetEditor()
    }

    ScreenList("") {
        item {
            Row(
                Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .clickable {
                            if (!nav.popBackStack()) {
                                nav.navigate(Routes.Today) {
                                    launchSingleTop = true
                                }
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text("‹", color = MaterialTheme.colorScheme.onSurface, fontSize = 30.sp, fontWeight = FontWeight.Bold)
                }
                Text("Расписание", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CompactActionButton("Сегодня", { vm.setDate(LocalDate.now()); resetEditor() }, Modifier.weight(1f))
                CompactActionButton("Завтра", { vm.setDate(LocalDate.now().plusDays(1)); resetEditor() }, Modifier.weight(1f))
            }
            Text(
                "Дата: ${selectedDate.format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))}",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.SemiBold
            )
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SimpleTextField(title, { title = it }, "Название")
                SimpleTextField(description, { description = it }, "Описание")
                SimpleTextField(
                    value = dateText,
                    onValueChange = { dateText = it.take(10) },
                    label = "Дата, например 02.06.2026"
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SimpleTextField(
                        value = startTime,
                        onValueChange = { startTime = it.take(5) },
                        label = "Начало, 09:00",
                        modifier = Modifier.weight(1f)
                    )
                    SimpleTextField(
                        value = endTime,
                        onValueChange = { endTime = it.take(5) },
                        label = "Конец, 10:00",
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CompactActionButton(
                        if (editingItem == null) "Добавить" else "Обновить",
                        onClick = ::saveScheduleItem,
                        modifier = Modifier.weight(1f)
                    )
                    if (editingItem != null) {
                        CompactActionButton("Отмена", onClick = ::resetEditor, modifier = Modifier.weight(1f))
                    }
                }
                if (errorText != null) {
                    Text(errorText ?: "", color = Color(0xFFFF6B5F), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        if (items.isEmpty()) item { EmptyState("Расписание пустое") }
        items(items) { item ->
            ScheduleCard(
                item = item,
                onComplete = { vm.complete(item.id) },
                onEdit = {
                    editingItem = item
                    title = item.title
                    description = item.description
                    dateText = item.date.format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))
                    startTime = item.startTime.format(DateTimeFormatter.ofPattern("HH:mm"))
                    endTime = item.endTime.format(DateTimeFormatter.ofPattern("HH:mm"))
                },
                onDelete = {
                    if (editingItem?.id == item.id) resetEditor()
                    vm.delete(item)
                }
            )
        }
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
fun FinanceOverviewScreen(nav: NavHostController, vm: FinanceViewModel = viewModel()) {
    val snapshot by vm.snapshot.collectAsState()
    val balance = snapshot.balance
    val periods = listOf("Неделя", "Месяц", "Год")
    var periodIndex by remember { mutableIntStateOf(0) }
    val period = periods[periodIndex]
    val periodTransactions = remember(snapshot.transactions, period) {
        snapshot.transactions.filter { it.date >= financePeriodStart(period) }
    }
    val income = periodTransactions.filter { it.type == FinanceType.INCOME }.sumOf { it.amount }
    val expenses = periodTransactions.filter { it.type == FinanceType.EXPENSE }.sumOf { it.amount }
    FinancePlannerTheme {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0.dp)
        ) { padding ->
            LazyColumn(
                Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(Color(0xFF020B08), Color(0xFF04120F), Color(0xFF020806))))
                    .padding(padding)
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                item {
                    FinanceOverviewHeader(
                        onMenu = {
                            nav.navigate(Routes.Workspace) {
                                popUpTo(Routes.Workspace) { inclusive = false }
                                launchSingleTop = true
                            }
                        },
                        onNotifications = { nav.navigate(Routes.SettingsNotifications) { launchSingleTop = true } }
                    )
                }
                item {
                    FinanceBalanceCard(balance = balance, income = income, expenses = expenses)
                }
                item {
                    Row(
                        Modifier.fillMaxWidth().padding(top = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            when (period) {
                                "Неделя" -> "Обзор за неделю"
                                "Год" -> "Обзор за год"
                                else -> "Обзор за июнь"
                            },
                            color = Color(0xFFE8F0EC),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        FinancePeriodChip(period) { periodIndex = (periodIndex + 1) % periods.size }
                    }
                    Spacer(Modifier.height(10.dp))
                    FinanceOverviewLineChart(transactions = periodTransactions, period = period)
                }
                item {
                    Text("Категории расходов", color = Color(0xFFE8F0EC), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(14.dp))
                    FinanceExpenseCategories(periodTransactions)
                }
            }
        }
    }
}

@Composable
private fun FinanceOverviewHeader(onMenu: () -> Unit, onNotifications: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(top = 36.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(42.dp).clip(RoundedCornerShape(14.dp)).clickable(onClick = onMenu), contentAlignment = Alignment.Center) {
            Text("☰", color = Color(0xFFF3FFF7), fontSize = 24.sp, fontWeight = FontWeight.Bold)
        }
        Text("Финансовый планер", color = Color(0xFFF3FFF7), fontSize = 20.sp, fontWeight = FontWeight.Bold)
        TodayBellIcon(color = Color(0xFFF3FFF7), onClick = onNotifications)
    }
}

@Composable
private fun FinanceBalanceCard(balance: Long, income: Long, expenses: Long) {
    Card(
        Modifier.fillMaxWidth().height(166.dp),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, Color(0xFF132922)),
        colors = CardDefaults.cardColors(containerColor = Color(0xD00B1D17))
    ) {
        Column(Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 16.dp)) {
            Text("Общий баланс", color = Color(0xFF9BA9A1), fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(formatMoney(balance), color = Color(0xFFF7FFF9), fontSize = 31.sp, fontWeight = FontWeight.Bold)
                Text("◉", color = Color(0xFF9BA9A1), fontSize = 18.sp)
            }
            Spacer(Modifier.height(14.dp))
            Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0xFF173027)))
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth()) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Доходы", color = Color(0xFF9BA9A1), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text(formatMoney(income), color = Color(0xFF00E676), fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }
                Box(Modifier.width(1.dp).height(48.dp).background(Color(0xFF173027)))
                Column(Modifier.weight(1f).padding(start = 18.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Расходы", color = Color(0xFF9BA9A1), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text(formatMoney(expenses), color = Color(0xFFFF453A), fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun FinancePeriodChip(text: String, onClick: () -> Unit) {
    Box(
        Modifier
            .height(36.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xCC0B1D17))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Text("$text⌄", color = Color(0xFFD5DED9), fontSize = 13.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun FinanceOverviewLineChart(transactions: List<FinanceTransactionEntity>, period: String) {
    val points = financeDailyPoints(transactions, period)
    val incomeValues = points.map { it.income }
    val expenseValues = points.map { it.expense }
    val maxValue = (incomeValues + expenseValues).maxOrNull()?.takeIf { it > 0 } ?: 1L
    Canvas(Modifier.fillMaxWidth().height(190.dp)) {
        val left = 48.dp.toPx()
        val right = size.width - 8.dp.toPx()
        val top = 10.dp.toPx()
        val bottom = size.height - 34.dp.toPx()
        val chartHeight = bottom - top
        val chartWidth = right - left
        val grid = Color(0xFF173027)
        listOf(0f, 0.25f, 0.5f, 0.75f, 1f).forEach { step ->
            val y = bottom - chartHeight * step
            drawLine(grid, androidx.compose.ui.geometry.Offset(left, y), androidx.compose.ui.geometry.Offset(right, y), strokeWidth = 1.dp.toPx())
        }
        listOf(1, 8, 15, 22, 29).forEachIndexed { index, label ->
            val x = left + chartWidth * index / 4f
            drawLine(grid.copy(alpha = 0.55f), androidx.compose.ui.geometry.Offset(x, top), androidx.compose.ui.geometry.Offset(x, bottom), strokeWidth = 1.dp.toPx())
        }
        fun pathFor(values: List<Int>): Path {
            val path = Path()
            values.forEachIndexed { index, value ->
                val x = left + chartWidth * index / (values.lastIndex.coerceAtLeast(1)).toFloat()
                val y = bottom - chartHeight * value.coerceAtLeast(0) / 100f
                if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            return path
        }
        val incomePercents = incomeValues.map { ((it * 100f / maxValue).roundToInt()).coerceIn(0, 100) }
        val expensePercents = expenseValues.map { ((it * 100f / maxValue).roundToInt()).coerceIn(0, 100) }
        drawPath(pathFor(incomePercents), Color(0xFF00D982), style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round))
        drawPath(pathFor(expensePercents), Color(0xFFFF453A), style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round))
        incomePercents.forEachIndexed { index, value ->
            val x = left + chartWidth * index / (incomePercents.lastIndex.coerceAtLeast(1)).toFloat()
            val y = bottom - chartHeight * value / 100f
            drawCircle(Color(0xFF00E676), radius = 2.2.dp.toPx(), center = androidx.compose.ui.geometry.Offset(x, y))
        }
        expensePercents.forEachIndexed { index, value ->
            val x = left + chartWidth * index / (expensePercents.lastIndex.coerceAtLeast(1)).toFloat()
            val y = bottom - chartHeight * value / 100f
            drawCircle(Color(0xFFFF453A), radius = 2.dp.toPx(), center = androidx.compose.ui.geometry.Offset(x, y))
        }
    }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
        FinanceLegendItem(Color(0xFF00E676), "Доходы")
        Spacer(Modifier.width(54.dp))
        FinanceLegendItem(Color(0xFFFF453A), "Расходы")
    }
}

@Composable
private fun FinanceLegendItem(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(Modifier.size(12.dp).clip(RoundedCornerShape(100.dp)).background(color))
        Text(label, color = Color(0xFFB9C5BE), fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun FinanceExpenseCategories(transactions: List<FinanceTransactionEntity>) {
    val categories = financeExpenseCategories(transactions)
    if (categories.isEmpty()) {
        FinanceEmptyState("Расходов пока нет", "Добавьте расход, и категории появятся здесь.")
        return
    }
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(18.dp)) {
        Canvas(Modifier.size(126.dp)) {
            val stroke = Stroke(width = 18.dp.toPx(), cap = StrokeCap.Butt)
            var start = -90f
            categories.forEach { item ->
                val sweep = 360f * item.percent / 100f
                drawArc(item.color, startAngle = start, sweepAngle = sweep, useCenter = false, style = stroke)
                start += sweep
            }
            drawCircle(Color(0xFF020B08), radius = size.minDimension * 0.28f)
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            categories.forEach { item -> FinanceCategoryLegendRow(item) }
        }
    }
}

private data class FinanceCategorySlice(val title: String, val amount: Long, val percent: Int, val color: Color)

private data class FinanceDayPoint(val income: Long, val expense: Long)

private fun financeDailyPoints(transactions: List<FinanceTransactionEntity>, period: String = "Месяц"): List<FinanceDayPoint> {
    val today = LocalDate.now()
    val days = when (period) {
        "Неделя" -> 7
        "Год" -> 365
        else -> today.lengthOfMonth()
    }
    return (days - 1 downTo 0).map { offset ->
        val date = today.minusDays(offset.toLong())
        val daily = transactions.filter { it.date == date }
        FinanceDayPoint(
            income = daily.filter { it.type == FinanceType.INCOME }.sumOf { it.amount },
            expense = daily.filter { it.type == FinanceType.EXPENSE }.sumOf { it.amount }
        )
    }
}

private fun financeExpenseCategories(transactions: List<FinanceTransactionEntity>): List<FinanceCategorySlice> {
    val colors = listOf(Color(0xFF27D6D8), Color(0xFFFF453A), Color(0xFF52D6CF), Color(0xFF299CC5), Color(0xFFFF9F5A), Color(0xFF00E676))
    val grouped = transactions
        .filter { it.type == FinanceType.EXPENSE }
        .groupBy { it.category.ifBlank { "Общее" } }
        .mapValues { (_, values) -> values.sumOf { it.amount } }
        .toList()
        .sortedByDescending { it.second }
    val total = grouped.sumOf { it.second }
    if (total <= 0) return emptyList()
    return grouped.mapIndexed { index, (title, amount) ->
        FinanceCategorySlice(
            title = title,
            amount = amount,
            percent = ((amount * 100f / total).roundToInt()).coerceIn(0, 100),
            color = colors[index % colors.size]
        )
    }
}

private fun financePeriodStart(period: String): LocalDate {
    val today = LocalDate.now()
    return when (period) {
        "Неделя" -> today.minusDays(6)
        "Год" -> today.minusYears(1).plusDays(1)
        else -> today.withDayOfMonth(1)
    }
}

@Composable
private fun FinanceCategoryLegendRow(item: FinanceCategorySlice) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(Modifier.size(10.dp).clip(RoundedCornerShape(100.dp)).background(item.color))
        Text(item.title, color = Color(0xFFD7E0DB), fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), maxLines = 1)
        Text(formatMoney(item.amount), color = Color(0xFFD7E0DB), fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Text("${item.percent}%", color = Color(0xFF9BA9A1), fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun FinanceEmptyState(title: String, body: String) {
    Card(
        Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, Color(0xFF132922)),
        colors = CardDefaults.cardColors(containerColor = Color(0x990B1D17))
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, color = Color(0xFFE8F0EC), fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Text(body, color = Color(0xFF9BA9A1), fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun FinanceOperationsScreen(nav: NavHostController, vm: FinanceViewModel = viewModel()) {
    val snapshot by vm.snapshot.collectAsState()
    var filter by remember { mutableStateOf<FinanceType?>(null) }
    val transactions = snapshot.transactions.filter { filter == null || it.type == filter }
    val grouped = transactions.groupBy { it.date }
    val accountsById = remember(snapshot.accounts) { snapshot.accounts.associateBy { it.id } }

    FinancePlannerTheme {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0.dp),
            floatingActionButton = { PremiumFab(onClick = { nav.navigate(Routes.FinanceAddOperation) }) }
        ) { padding ->
            LazyColumn(
                Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(Color(0xFF020B08), Color(0xFF04120F), Color(0xFF020806))))
                    .padding(padding)
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                item {
                    Row(
                        Modifier.fillMaxWidth().padding(top = 36.dp, bottom = 18.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Операции", color = Color(0xFFF3FFF7), fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        Box(Modifier.size(42.dp))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                        FinanceOperationFilterChip("Все", filter == null) { filter = null }
                        FinanceOperationFilterChip("Доходы", filter == FinanceType.INCOME) { filter = FinanceType.INCOME }
                        FinanceOperationFilterChip("Расходы", filter == FinanceType.EXPENSE) { filter = FinanceType.EXPENSE }
                    }
                }
                grouped.toSortedMap(compareByDescending { it }).forEach { (date, itemsForDate) ->
                    item {
                        Text(
                            financeDateTitle(date),
                            color = Color(0xFFE8F0EC),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 6.dp, bottom = 2.dp)
                        )
                    }
                    items(itemsForDate) { transaction ->
                        FinanceOperationRow(
                            transaction = transaction,
                            accountName = transaction.accountId?.let { accountsById[it]?.title },
                            onDelete = {
                                if (transaction.id != 0L) vm.delete(transaction)
                            }
                        )
                    }
                }
                if (transactions.isEmpty()) {
                    item {
                        FinanceEmptyState(
                            title = "Операций пока нет",
                            body = "Добавьте доход или расход, чтобы появились баланс, графики и аналитика."
                        )
                    }
                }
                item { Spacer(Modifier.height(90.dp)) }
            }
        }
    }
}

@Composable
fun FinanceAddOperationScreen(nav: NavHostController, vm: FinanceViewModel = viewModel()) {
    val snapshot by vm.snapshot.collectAsState()
    var title by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("") }
    var type by remember { mutableStateOf(FinanceType.EXPENSE) }
    var icon by remember { mutableStateOf("🛒") }
    var accountId by remember { mutableStateOf<Long?>(null) }
    var dateText by remember { mutableStateOf(LocalDate.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))) }
    var timeText by remember { mutableStateOf(LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"))) }
    var errorText by remember { mutableStateOf<String?>(null) }
    val categoryOptions = remember(snapshot.transactions) {
        (listOf("Продукты", "Транспорт", "Зарплата", "Кафе", "Здоровье", "Дом", "Развлечения", "Подарки", "Общее") +
            snapshot.transactions.map { it.category }.filter { it.isNotBlank() })
            .distinct()
    }
    LaunchedEffect(snapshot.accounts) {
        if (accountId == null) accountId = snapshot.accounts.firstOrNull()?.id
    }

    FinancePlannerTheme {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0.dp)
        ) { padding ->
            LazyColumn(
                Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(Color(0xFF020B08), Color(0xFF04120F), Color(0xFF020806))))
                    .padding(padding)
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Row(
                        Modifier.fillMaxWidth().padding(top = 36.dp, bottom = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0xBB0B1D17))
                                .clickable { nav.popBackStack() },
                            contentAlignment = Alignment.Center
                        ) {
                            Text("‹", color = Color(0xFFF3FFF7), fontSize = 28.sp, fontWeight = FontWeight.Bold)
                        }
                        Text("Новая операция", color = Color(0xFFF3FFF7), fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    }
                }
                item {
                    FinanceOperationEditor(
                        title = title,
                        onTitle = { title = it },
                        amount = amount,
                        onAmount = { amount = it },
                        category = category,
                        onCategory = { category = it },
                        categoryOptions = categoryOptions,
                        accounts = snapshot.accounts,
                        accountId = accountId,
                        onAccount = { accountId = it },
                        dateText = dateText,
                        onDate = { dateText = it },
                        timeText = timeText,
                        onTime = { timeText = it },
                        icon = icon,
                        onIcon = { icon = it },
                        type = type,
                        onType = { type = it },
                        errorText = errorText,
                        onSave = {
                            val parsedAmount = amount.financeInputToCentsOrNull()
                            val parsedDate = dateText.toFinanceDateOrNull()
                            val parsedTime = timeText.toFinanceTimeOrNull()
                            errorText = when {
                                parsedAmount == null || parsedAmount <= 0 -> "Введите сумму больше нуля"
                                parsedDate == null -> "Дата должна быть в формате 02.06.2026"
                                parsedTime == null -> "Время должно быть в формате 09:00"
                                snapshot.accounts.isEmpty() -> "Сначала добавьте счет на вкладке «Счета»"
                                accountId == null -> "Выберите счет"
                                else -> null
                            }
                            if (errorText == null) {
                                vm.save(title, amount, type, category, icon, accountId, parsedDate ?: LocalDate.now(), parsedTime ?: LocalTime.now())
                                nav.popBackStack()
                            }
                        },
                        onCancel = { nav.popBackStack() }
                    )
                    Spacer(Modifier.height(90.dp))
                }
            }
        }
    }
}

@Composable
private fun FinanceOperationFilterChip(text: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        Modifier
            .height(46.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) Color(0xFF007A65) else Color(0xCC0B1D17))
            .clickable(onClick = onClick)
            .padding(horizontal = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = if (selected) Color(0xFFEFFFFB) else Color(0xFFB8C3BE), fontSize = 13.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun FinanceOperationRow(transaction: FinanceTransactionEntity, accountName: String?, onDelete: () -> Unit) {
    val isIncome = transaction.type == FinanceType.INCOME
    val accent = if (isIncome) Color(0xFF00E676) else Color(0xFFFF453A)
    var expanded by remember { mutableStateOf(false) }
    Card(
        Modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded },
        shape = RoundedCornerShape(13.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xCC0B1D17))
    ) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                Modifier.fillMaxWidth().height(56.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(transaction.icon.financeIconBackground()),
                    contentAlignment = Alignment.Center
                ) {
                    Text(transaction.icon, fontSize = 22.sp)
                }
                Column(Modifier.weight(1f).padding(start = 14.dp), verticalArrangement = Arrangement.Center) {
                    Text(transaction.title, color = Color(0xFFF2FFF7), fontSize = 15.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    Text(
                        listOfNotNull(transaction.category, accountName).joinToString(" • "),
                        color = Color(0xFFA8B5AE),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }
                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.Center) {
                    Text(
                        "${if (isIncome) "+" else "-"}${formatMoney(transaction.amount)}",
                        color = accent,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        transaction.createdAt.toLocalTime().format(DateTimeFormatter.ofPattern("HH:mm")),
                        color = Color(0xFF9BA9A1),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            if (expanded) {
                CompactActionButton("Удалить операцию", onDelete, Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
private fun FinanceOperationEditor(
    title: String,
    onTitle: (String) -> Unit,
    amount: String,
    onAmount: (String) -> Unit,
    category: String,
    onCategory: (String) -> Unit,
    categoryOptions: List<String>,
    accounts: List<FinanceAccountEntity>,
    accountId: Long?,
    onAccount: (Long?) -> Unit,
    dateText: String,
    onDate: (String) -> Unit,
    timeText: String,
    onTime: (String) -> Unit,
    icon: String,
    onIcon: (String) -> Unit,
    type: FinanceType,
    onType: (FinanceType) -> Unit,
    errorText: String?,
    onSave: () -> Unit,
    onCancel: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FinanceOperationFilterChip("Расход", type == FinanceType.EXPENSE) { onType(FinanceType.EXPENSE) }
            FinanceOperationFilterChip("Доход", type == FinanceType.INCOME) { onType(FinanceType.INCOME) }
        }
        SimpleTextField(title, onTitle, "Название")
        SimpleTextField(amount, onAmount, "Сумма")
        FinanceCategoryField(category, onCategory, categoryOptions)
        FinanceAccountSelector(accounts = accounts, selectedId = accountId, onSelect = onAccount)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SimpleTextField(dateText, onDate, "Дата", Modifier.weight(1f))
            SimpleTextField(timeText, onTime, "Время", Modifier.weight(1f))
        }
        Text("Иконка операции", color = Color(0xFFD7E0DB), fontSize = 13.sp, fontWeight = FontWeight.Bold)
        FinanceIconPicker(selected = icon, onSelect = onIcon)
        if (errorText != null) {
            Text(errorText, color = Color(0xFFFF6B5F), fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CompactActionButton("Сохранить", onSave, Modifier.weight(1f))
            CompactActionButton("Отмена", onCancel, Modifier.weight(1f))
        }
    }
}

@Composable
private fun FinanceCategoryField(value: String, onValueChange: (String) -> Unit, options: List<String>) {
    var expanded by remember { mutableStateOf(false) }
    val filtered = remember(value, options) {
        options
            .filter { option -> value.isBlank() || option.contains(value, ignoreCase = true) }
            .take(6)
    }
    Box {
        SimpleTextField(
            value = value,
            onValueChange = {
                onValueChange(it)
                expanded = true
            },
            label = "Категория"
        )
        DropdownMenu(expanded = expanded && filtered.isNotEmpty(), onDismissRequest = { expanded = false }) {
            filtered.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        onValueChange(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun FinanceAccountSelector(accounts: List<FinanceAccountEntity>, selectedId: Long?, onSelect: (Long?) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val selected = accounts.firstOrNull { it.id == selectedId }
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("Счет", color = Color(0xFFD7E0DB), fontSize = 13.sp, fontWeight = FontWeight.Bold)
        Box {
            Card(
                Modifier.fillMaxWidth().height(54.dp).clickable(enabled = accounts.isNotEmpty()) { expanded = true },
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, Color(0xFF19362D)),
                colors = CardDefaults.cardColors(containerColor = Color(0xCC0B1D17))
            ) {
                Row(
                    Modifier.fillMaxSize().padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        selected?.let { "${it.icon} ${it.title}" } ?: "Сначала добавьте счет",
                        color = if (selected != null) Color(0xFFE8F0EC) else Color(0xFF9BA9A1),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text("⌄", color = Color(0xFF00DDE8), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                accounts.forEach { account ->
                    DropdownMenuItem(
                        text = { Text("${account.icon} ${account.title} • ${formatMoney(account.amount)}") },
                        onClick = {
                            onSelect(account.id)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun FinanceIconPicker(selected: String, onSelect: (String) -> Unit) {
    val icons = listOf("🛒", "🚌", "💼", "🍽", "🚕", "💻", "🏠", "🎁", "💊", "🎬", "✈", "💳", "☕", "🏦")
    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(vertical = 4.dp)) {
        items(icons) { value ->
            val isSelected = selected == value
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(if (isSelected) Color(0xFF06363A) else value.financeIconBackground())
                    .clickable { onSelect(value) },
                contentAlignment = Alignment.Center
            ) {
                Text(value, fontSize = 24.sp)
            }
        }
    }
}

private fun financeDateTitle(date: LocalDate): String {
    val today = LocalDate.now()
    val formatted = date.format(DateTimeFormatter.ofPattern("dd MMMM", Locale("ru")))
    return when (date) {
        today -> "Сегодня • $formatted"
        today.minusDays(1) -> "Вчера • $formatted"
        else -> formatted.replaceFirstChar { it.uppercase(Locale("ru")) }
    }
}

private fun String.financeInputToCentsOrNull(): Long? =
    replace(" ", "")
        .replace(',', '.')
        .toDoubleOrNull()
        ?.let { (it * 100).toLong() }

private fun String.toFinanceDateOrNull(): LocalDate? =
    runCatching { LocalDate.parse(trim(), DateTimeFormatter.ofPattern("dd.MM.yyyy")) }.getOrNull()
        ?: runCatching { LocalDate.parse(trim()) }.getOrNull()

private fun String.toFinanceTimeOrNull(): LocalTime? =
    runCatching { LocalTime.parse(trim(), DateTimeFormatter.ofPattern("HH:mm")) }.getOrNull()

private fun Long.financeCentsToInput(): String =
    if (this % 100L == 0L) (this / 100L).toString() else "%.2f".format(Locale.US, this / 100.0)

private fun String.financeIconBackground(): Color = when (this) {
    "💼", "💻", "🏦" -> Color(0xFF063C30)
    "🚌", "🚕", "✈" -> Color(0xFF082B3E)
    "🛒", "🍽", "☕" -> Color(0xFF321817)
    "💊" -> Color(0xFF173626)
    "🎁", "🎬" -> Color(0xFF2D2038)
    else -> Color(0xFF10251D)
}

@Composable
fun FinanceBudgetScreen(vm: FinanceViewModel = viewModel()) {
    FinanceAnalyticsScreen(vm)
}

@Composable
fun FinanceAnalyticsScreen(vm: FinanceViewModel = viewModel()) {
    val snapshot by vm.snapshot.collectAsState()
    val budgetPeriods = listOf("Неделя", "Месяц", "Год")
    var selectedPeriod by remember { mutableStateOf("Неделя") }
    val periodTransactions = remember(snapshot.transactions, selectedPeriod) {
        snapshot.transactions.filter { it.date >= financePeriodStart(selectedPeriod) }
    }
    val expenses = periodTransactions.filter { it.type == FinanceType.EXPENSE }.sumOf { it.amount }
    val budget = periodTransactions.filter { it.type == FinanceType.INCOME }.sumOf { it.amount }
    val categories = financeExpenseCategories(periodTransactions)
    var showBudgetInfo by remember { mutableStateOf(false) }
    FinancePlannerTheme {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0.dp)
        ) { padding ->
            LazyColumn(
                Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(Color(0xFF020B08), Color(0xFF04120F), Color(0xFF020806))))
                    .padding(padding)
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Row(
                        Modifier.fillMaxWidth().padding(top = 36.dp, bottom = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Бюджет", color = Color(0xFFF3FFF7), fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        Text(
                            "⋯",
                            color = Color(0xFFD7E0DB),
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { showBudgetInfo = !showBudgetInfo }
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                    FinanceBudgetPeriodTabs(selected = selectedPeriod, periods = budgetPeriods, onSelect = { selectedPeriod = it })
                    if (showBudgetInfo) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Период: $selectedPeriod. Бюджет считается по вашим операциям.",
                            color = Color(0xFFB8C3BE),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                item { FinanceBudgetSummaryCard(expenses = expenses, budget = budget) }
                item {
                    Text("По категориям", color = Color(0xFFE8F0EC), fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    FinanceBudgetCategoryBars(categories)
                }
                item {
                    Spacer(Modifier.height(6.dp))
                    Text("Динамика расходов", color = Color(0xFFE8F0EC), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(10.dp))
                    FinanceExpenseDynamicsChart(periodTransactions, selectedPeriod)
                    Spacer(Modifier.height(18.dp))
                }
            }
        }
    }
}

@Composable
private fun FinanceBudgetPeriodTabs(selected: String, periods: List<String>, onSelect: (String) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .height(44.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xCC0B1D17)),
        verticalAlignment = Alignment.CenterVertically
    ) {
        periods.forEachIndexed { index, label ->
            val isSelected = label == selected
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxSize()
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isSelected) Color(0xFF007A65) else Color.Transparent)
                    .clickable { onSelect(label) },
                contentAlignment = Alignment.Center
            ) {
                Text(label, color = if (isSelected) Color(0xFFEFFFFB) else Color(0xFFB8C3BE), fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
            if (index < 2) Box(Modifier.width(1.dp).height(24.dp).background(Color(0xFF183129)))
        }
    }
}

@Composable
private fun FinanceBudgetSummaryCard(expenses: Long, budget: Long) {
    val remaining = (budget - expenses).coerceAtLeast(0)
    Card(
        Modifier.fillMaxWidth().height(138.dp),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, Color(0xFF132922)),
        colors = CardDefaults.cardColors(containerColor = Color(0xD00B1D17))
    ) {
        Column(Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 14.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Text("Бюджет периода", color = Color(0xFF9BA9A1), fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text(formatMoney(budget), color = Color(0xFFF7FFF9), fontSize = 25.sp, fontWeight = FontWeight.Bold)
            LinearProgressIndicator(
                progress = { if (budget > 0) (expenses / budget.toFloat()).coerceIn(0f, 1f) else 0f },
                modifier = Modifier.fillMaxWidth().height(7.dp),
                color = Color(0xFF64E8D3),
                trackColor = Color(0xFF183129)
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("Использовано", color = Color(0xFF9BA9A1), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text(formatMoney(expenses), color = Color(0xFFF2FFF7), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Осталось", color = Color(0xFF9BA9A1), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text(formatMoney(remaining), color = Color(0xFFF2FFF7), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun FinanceBudgetCategoryBars(categories: List<FinanceCategorySlice>) {
    if (categories.isEmpty()) {
        FinanceEmptyState("Категорий пока нет", "Добавьте расход, чтобы аналитика начала заполняться.")
        return
    }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        categories.forEach { FinanceBudgetCategoryRow(it) }
    }
}

@Composable
private fun FinanceBudgetCategoryRow(item: FinanceCategorySlice) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Box(Modifier.size(26.dp).clip(RoundedCornerShape(8.dp)).background(Color(0xCC0B1D17)), contentAlignment = Alignment.Center) {
            Text("•", color = item.color, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(item.title, color = Color(0xFFE8F0EC), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text("${formatMoney(item.amount)}   ${item.percent}%", color = Color(0xFFC7D4CD), fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
            LinearProgressIndicator(
                progress = { item.percent / 100f },
                modifier = Modifier.fillMaxWidth().height(5.dp),
                color = item.color,
                trackColor = Color(0xFF183129)
            )
        }
    }
}

@Composable
private fun FinanceExpenseDynamicsChart(transactions: List<FinanceTransactionEntity>, period: String) {
    val values = financeDailyPoints(transactions, period).map { it.expense }
    val maxValue = values.maxOrNull()?.takeIf { it > 0 } ?: 1L
    Canvas(Modifier.fillMaxWidth().height(184.dp)) {
        val left = 42.dp.toPx()
        val right = size.width - 8.dp.toPx()
        val top = 8.dp.toPx()
        val bottom = size.height - 30.dp.toPx()
        val chartHeight = bottom - top
        val chartWidth = right - left
        val grid = Color(0xFF173027)
        listOf(0f, 0.33f, 0.66f, 1f).forEach { step ->
            val y = bottom - chartHeight * step
            drawLine(grid, androidx.compose.ui.geometry.Offset(left, y), androidx.compose.ui.geometry.Offset(right, y), strokeWidth = 1.dp.toPx())
        }
        listOf(0, 7, 14, 21, 28).forEachIndexed { index, _ ->
            val x = left + chartWidth * index / 4f
            drawLine(grid.copy(alpha = 0.55f), androidx.compose.ui.geometry.Offset(x, top), androidx.compose.ui.geometry.Offset(x, bottom), strokeWidth = 1.dp.toPx())
        }
        val path = Path()
        values.forEachIndexed { index, value ->
            val x = left + chartWidth * index / values.lastIndex.coerceAtLeast(1).toFloat()
            val percent = ((value * 100f / maxValue).roundToInt()).coerceIn(0, 100)
            val y = bottom - chartHeight * percent / 100f
            if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        val fillPath = Path().apply {
            addPath(path)
            lineTo(right, bottom)
            lineTo(left, bottom)
            close()
        }
        drawPath(fillPath, Brush.verticalGradient(listOf(Color(0x6637F1DF), Color.Transparent), startY = top, endY = bottom))
        drawPath(path, Color(0xFF00DDE8), style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round))
        values.forEachIndexed { index, value ->
            val x = left + chartWidth * index / values.lastIndex.coerceAtLeast(1).toFloat()
            val percent = ((value * 100f / maxValue).roundToInt()).coerceIn(0, 100)
            val y = bottom - chartHeight * percent / 100f
            drawCircle(Color(0xFF00DDE8), radius = 1.8.dp.toPx(), center = androidx.compose.ui.geometry.Offset(x, y))
        }
    }
}

@Composable
fun FinanceAccountsScreen(vm: FinanceViewModel = viewModel()) {
    val snapshot by vm.snapshot.collectAsState()
    var selectedAccount by remember { mutableStateOf<FinanceAccountUi?>(null) }
    var selectedGoal by remember { mutableStateOf<FinanceGoalUi?>(null) }
    var showAccountEditor by remember { mutableStateOf(false) }
    var showGoalEditor by remember { mutableStateOf(false) }
    var newAccountTitle by remember { mutableStateOf("") }
    var newAccountAmount by remember { mutableStateOf("") }
    var newAccountIcon by remember { mutableStateOf("🏛") }
    var newGoalTitle by remember { mutableStateOf("") }
    var newGoalCurrent by remember { mutableStateOf("") }
    var newGoalTarget by remember { mutableStateOf("") }
    var newGoalIcon by remember { mutableStateOf("🏛") }
    var goalAdjustAmount by remember { mutableStateOf("") }
    val accounts = snapshot.accounts.map { it.toFinanceAccountUi() }
    val goals = snapshot.goals.map { it.toFinanceGoalUi() }
    val categoryOptions = remember(snapshot.transactions) {
        (listOf("Зарплата", "Перевод", "Пополнение", "Продукты", "Транспорт", "Кафе", "Здоровье", "Развлечения", "Общее") +
            snapshot.transactions.map { it.category }.filter { it.isNotBlank() })
            .distinct()
    }
    FinancePlannerTheme {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0.dp)
        ) { padding ->
            LazyColumn(
                Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(Color(0xFF020B08), Color(0xFF04120F), Color(0xFF020806))))
                    .padding(padding)
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text(
                        "Счета и кошельки",
                        color = Color(0xFFF3FFF7),
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 38.dp, bottom = 12.dp)
                    )
                }
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (accounts.isEmpty()) {
                            FinanceEmptyState("Счетов пока нет", "Добавьте счет или кошелек, чтобы видеть его здесь.")
                        } else {
                            accounts.forEach { account ->
                                FinanceAccountReferenceRow(account) {
                                    selectedAccount = account
                                    selectedGoal = null
                                    showGoalEditor = false
                                    showAccountEditor = false
                                }
                            }
                        }
                        FinanceNewAccountButton {
                            showAccountEditor = !showAccountEditor
                            selectedAccount = null
                            selectedGoal = null
                            showGoalEditor = false
                        }
                    }
                }
                if (showAccountEditor) {
                    item {
                        FinanceAccountInlineEditor(
                            title = newAccountTitle,
                            onTitle = { newAccountTitle = it },
                            amount = newAccountAmount,
                            onAmount = { newAccountAmount = it },
                            icon = newAccountIcon,
                            onIcon = { newAccountIcon = it },
                            onSave = {
                                vm.saveAccount(newAccountTitle, newAccountAmount, newAccountIcon)
                                newAccountTitle = ""
                                newAccountAmount = ""
                                newAccountIcon = "🏛"
                                showAccountEditor = false
                            },
                            onCancel = { showAccountEditor = false }
                        )
                    }
                }
                selectedAccount?.let { account ->
                    val entity = snapshot.accounts.firstOrNull { it.id == account.id }
                    val currentAccount = accounts.firstOrNull { it.id == account.id } ?: account
                    item {
                        if (entity != null) {
                            FinanceAccountDetailCard(
                                account = currentAccount,
                                categoryOptions = categoryOptions,
                                onSave = { title, icon ->
                                    vm.updateAccount(entity, title, currentAccount.amount.financeCentsToInput(), icon)
                                    selectedAccount = null
                                },
                                onOperation = { amount, type, category, icon ->
                                    vm.saveAccountOperation(entity.id, amount, type, category, icon)
                                },
                                onDelete = {
                                    vm.deleteAccount(entity)
                                    selectedAccount = null
                                }
                            )
                        }
                    }
                }
                item {
                    Spacer(Modifier.height(8.dp))
                    Text("Финансовые цели", color = Color(0xFFE8F0EC), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
                item {
                    Card(
                        Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, Color(0xFF132922)),
                        colors = CardDefaults.cardColors(containerColor = Color(0xCC0B1D17))
                    ) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            if (goals.isEmpty()) {
                                FinanceEmptyState("Финансовых целей пока нет", "Нажмите «Новая цель», чтобы начать копить.")
                            } else {
                                goals.forEach { goal ->
                                    FinanceGoalReferenceRow(goal) {
                                    selectedGoal = goal
                                    selectedAccount = null
                                    showAccountEditor = false
                                    showGoalEditor = false
                                }
                                }
                            }
                            FinanceNewGoalButton {
                                showGoalEditor = !showGoalEditor
                                selectedAccount = null
                                selectedGoal = null
                                showAccountEditor = false
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                }
                selectedGoal?.let { goal ->
                    val entity = snapshot.goals.firstOrNull { it.id == goal.id }
                    item {
                        if (entity != null) {
                            FinanceGoalDetailCard(
                                goal = goal,
                                amount = goalAdjustAmount,
                                onAmount = { goalAdjustAmount = it },
                                onSave = { title, current, target, icon ->
                                    vm.updateGoal(entity, title, current, target, icon)
                                    selectedGoal = null
                                },
                                onAdd = {
                                    vm.adjustGoal(entity, goalAdjustAmount, add = true)
                                    goalAdjustAmount = ""
                                },
                                onSubtract = {
                                    vm.adjustGoal(entity, goalAdjustAmount, add = false)
                                    goalAdjustAmount = ""
                                },
                                onDelete = {
                                    vm.deleteGoal(entity)
                                    selectedGoal = null
                                }
                            )
                        }
                    }
                }
                if (showGoalEditor) {
                    item {
                        FinanceGoalInlineEditor(
                            title = newGoalTitle,
                            onTitle = { newGoalTitle = it },
                            current = newGoalCurrent,
                            onCurrent = { newGoalCurrent = it },
                            target = newGoalTarget,
                            onTarget = { newGoalTarget = it },
                            icon = newGoalIcon,
                            onIcon = { newGoalIcon = it },
                            onSave = {
                                vm.saveGoal(newGoalTitle, newGoalCurrent, newGoalTarget, newGoalIcon)
                                newGoalTitle = ""
                                newGoalCurrent = ""
                                newGoalTarget = ""
                                newGoalIcon = "🏛"
                                showGoalEditor = false
                            },
                            onCancel = { showGoalEditor = false }
                        )
                    }
                }
            }
        }
    }
}

private data class FinanceAccountUi(val id: Long, val icon: String, val title: String, val amount: Long, val iconBg: Color)

private data class FinanceGoalUi(val id: Long, val icon: String, val title: String, val current: Long, val target: Long, val iconBg: Color) {
    val percent: Int get() = if (target <= 0) 0 else ((current * 100f / target).roundToInt()).coerceIn(0, 100)
}

private fun FinanceGoalEntity.toFinanceGoalUi(): FinanceGoalUi =
    FinanceGoalUi(
        id = id,
        icon = icon,
        title = title,
        current = currentAmount,
        target = targetAmount,
        iconBg = if (icon == "🧳") Color(0xFF342A08) else Color(0xFF0B3A31)
    )

private fun FinanceAccountEntity.toFinanceAccountUi(): FinanceAccountUi =
    FinanceAccountUi(
        id = id,
        icon = icon,
        title = title,
        amount = amount,
        iconBg = if (icon == "💳") Color(0xFF342A08) else Color(0xFF0B3A31)
    )

@Composable
private fun FinanceAccountReferenceRow(account: FinanceAccountUi, onClick: () -> Unit) {
    Card(
        Modifier.fillMaxWidth().height(58.dp).clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, Color(0xFF10251F)),
        colors = CardDefaults.cardColors(containerColor = Color(0xCC0B1D17))
    ) {
        Row(
            Modifier.fillMaxSize().padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.size(38.dp).clip(RoundedCornerShape(11.dp)).background(account.iconBg), contentAlignment = Alignment.Center) {
                Text(account.icon, fontSize = 20.sp)
            }
            Column(Modifier.weight(1f).padding(start = 12.dp), verticalArrangement = Arrangement.Center) {
                Text(account.title, color = Color(0xFFE8F0EC), fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                Text(formatMoney(account.amount), color = Color(0xFFF3FFF7), fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }
            Text("›", color = Color(0xFFB8C3BE), fontSize = 25.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun FinanceGoalReferenceRow(goal: FinanceGoalUi, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable(onClick = onClick).padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(Modifier.size(42.dp).clip(RoundedCornerShape(12.dp)).background(goal.iconBg), contentAlignment = Alignment.Center) {
            Text(goal.icon, fontSize = 20.sp)
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(goal.title, color = Color(0xFFE8F0EC), fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                Text("${goal.percent}%", color = Color(0xFFD7E0DB), fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
            Text("${formatMoney(goal.current)} из ${formatMoney(goal.target)}", color = Color(0xFFB8C3BE), fontSize = 11.sp, fontWeight = FontWeight.Bold)
            LinearProgressIndicator(
                progress = { goal.percent / 100f },
                modifier = Modifier.fillMaxWidth().height(5.dp),
                color = Color(0xFF3CE3D2),
                trackColor = Color(0xFF183129)
            )
        }
    }
}

@Composable
private fun FinanceNewGoalButton(onClick: () -> Unit) {
    Box(
        Modifier
            .fillMaxWidth()
            .height(46.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.matchParentSize()) {
            drawRoundRect(
                color = Color(0xFF00DDE8),
                style = Stroke(width = 1.4.dp.toPx()),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(12.dp.toPx(), 12.dp.toPx())
            )
        }
        Text("+  Новая цель", color = Color(0xFF00DDE8), fontSize = 14.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun FinanceNewAccountButton(onClick: () -> Unit) {
    Box(
        Modifier
            .fillMaxWidth()
            .height(46.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.matchParentSize()) {
            drawRoundRect(
                color = Color(0xFF00DDE8),
                style = Stroke(width = 1.4.dp.toPx()),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(12.dp.toPx(), 12.dp.toPx())
            )
        }
        Text("+  Новый счёт", color = Color(0xFF00DDE8), fontSize = 14.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun FinanceAccountInlineEditor(
    title: String,
    onTitle: (String) -> Unit,
    amount: String,
    onAmount: (String) -> Unit,
    icon: String,
    onIcon: (String) -> Unit,
    onSave: () -> Unit,
    onCancel: () -> Unit
) {
    Card(
        Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, Color(0xFF00DDE8)),
        colors = CardDefaults.cardColors(containerColor = Color(0xDD0B1D17))
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Text("Новый счёт", color = Color(0xFFF3FFF7), fontSize = 16.sp, fontWeight = FontWeight.Bold)
            SimpleTextField(title, onTitle, "Название счёта")
            SimpleTextField(amount, onAmount, "Баланс")
            FinanceIconPicker(selected = icon, onSelect = onIcon)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CompactActionButton("Сохранить", onSave, Modifier.weight(1f))
                CompactActionButton("Отмена", onCancel, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun FinanceAccountDetailCard(
    account: FinanceAccountUi,
    categoryOptions: List<String>,
    onSave: (String, String) -> Unit,
    onOperation: (String, FinanceType, String, String) -> Unit,
    onDelete: () -> Unit
) {
    var title by remember(account.id) { mutableStateOf(account.title) }
    var icon by remember(account.id) { mutableStateOf(account.icon) }
    var operationAmount by remember(account.id) { mutableStateOf("") }
    var operationCategory by remember(account.id) { mutableStateOf("") }
    var operationType by remember(account.id) { mutableStateOf(FinanceType.INCOME) }
    var operationIcon by remember(account.id) { mutableStateOf("💳") }
    var errorText by remember(account.id) { mutableStateOf<String?>(null) }
    Card(
        Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, Color(0xFF132922)),
        colors = CardDefaults.cardColors(containerColor = Color(0xCC0B1D17))
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(account.title, color = Color(0xFFF3FFF7), fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Text("Баланс: ${formatMoney(account.amount)}", color = Color(0xFFB8C3BE), fontSize = 12.sp, fontWeight = FontWeight.Bold)
            SimpleTextField(title, { title = it }, "Название счёта")
            FinanceIconPicker(selected = icon, onSelect = { icon = it })
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CompactActionButton("Сохранить", { onSave(title, icon) }, Modifier.weight(1f))
                CompactActionButton("Удалить", onDelete, Modifier.weight(1f))
            }
            Spacer(Modifier.height(6.dp))
            Text("Операция по счету", color = Color(0xFFF3FFF7), fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FinanceOperationFilterChip("Пополнение", operationType == FinanceType.INCOME) { operationType = FinanceType.INCOME }
                FinanceOperationFilterChip("Списание", operationType == FinanceType.EXPENSE) { operationType = FinanceType.EXPENSE }
            }
            SimpleTextField(operationAmount, { operationAmount = it }, "Сумма")
            FinanceCategoryField(operationCategory, { operationCategory = it }, categoryOptions)
            Text("Иконка операции", color = Color(0xFFD7E0DB), fontSize = 13.sp, fontWeight = FontWeight.Bold)
            FinanceIconPicker(selected = operationIcon, onSelect = { operationIcon = it })
            if (errorText != null) {
                Text(errorText ?: "", color = Color(0xFFFF6B5F), fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
            CompactActionButton(
                if (operationType == FinanceType.INCOME) "+ Добавить деньги" else "- Списать деньги",
                {
                    val parsed = operationAmount.financeInputToCentsOrNull()
                    errorText = when {
                        parsed == null || parsed <= 0 -> "Введите сумму больше нуля"
                        operationCategory.isBlank() -> "Выберите или введите категорию"
                        else -> null
                    }
                    if (errorText == null) {
                        onOperation(operationAmount, operationType, operationCategory, operationIcon)
                        operationAmount = ""
                        operationCategory = ""
                        operationIcon = "💳"
                    }
                },
                Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun FinanceGoalDetailCard(
    goal: FinanceGoalUi,
    amount: String,
    onAmount: (String) -> Unit,
    onSave: (String, String, String, String) -> Unit,
    onAdd: () -> Unit,
    onSubtract: () -> Unit,
    onDelete: () -> Unit
) {
    var title by remember(goal.id) { mutableStateOf(goal.title) }
    var current by remember(goal.id) { mutableStateOf(goal.current.financeCentsToInput()) }
    var target by remember(goal.id) { mutableStateOf(goal.target.financeCentsToInput()) }
    var icon by remember(goal.id) { mutableStateOf(goal.icon) }
    Card(
        Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, Color(0xFF132922)),
        colors = CardDefaults.cardColors(containerColor = Color(0xCC0B1D17))
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Text(goal.title, color = Color(0xFFF3FFF7), fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Text(
                "Прогресс: ${goal.percent}%. Осталось накопить ${formatMoney((goal.target - goal.current).coerceAtLeast(0))}.",
                color = Color(0xFFB8C3BE),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
            SimpleTextField(title, { title = it }, "Название цели")
            SimpleTextField(current, { current = it }, "Уже накоплено")
            SimpleTextField(target, { target = it }, "Нужно накопить")
            FinanceIconPicker(selected = icon, onSelect = { icon = it })
            CompactActionButton("Сохранить изменения", { onSave(title, current, target, icon) }, Modifier.fillMaxWidth())
            SimpleTextField(amount, onAmount, "Сумма изменения")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CompactActionButton("+ Пополнить", onAdd, Modifier.weight(1f))
                CompactActionButton("- Убрать", onSubtract, Modifier.weight(1f))
            }
            CompactActionButton("Удалить цель", onDelete, Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun FinanceGoalInlineEditor(
    title: String,
    onTitle: (String) -> Unit,
    current: String,
    onCurrent: (String) -> Unit,
    target: String,
    onTarget: (String) -> Unit,
    icon: String,
    onIcon: (String) -> Unit,
    onSave: () -> Unit,
    onCancel: () -> Unit
) {
    Card(
        Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, Color(0xFF00DDE8)),
        colors = CardDefaults.cardColors(containerColor = Color(0xDD0B1D17))
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Text("Новая финансовая цель", color = Color(0xFFF3FFF7), fontSize = 16.sp, fontWeight = FontWeight.Bold)
            SimpleTextField(title, onTitle, "Название цели")
            SimpleTextField(current, onCurrent, "Уже накоплено")
            SimpleTextField(target, onTarget, "Нужно накопить")
            FinanceIconPicker(selected = icon, onSelect = onIcon)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CompactActionButton("Сохранить", onSave, Modifier.weight(1f))
                CompactActionButton("Отмена", onCancel, Modifier.weight(1f))
            }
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
private fun FinanceTransactionCard(transaction: FinanceTransactionEntity, onDelete: () -> Unit) {
    val isIncome = transaction.type == FinanceType.INCOME
    Card(
        Modifier.fillMaxWidth().padding(vertical = 3.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Text(if (isIncome) "▣" else "▥", color = if (isIncome) MaterialTheme.colorScheme.primary else androidx.compose.ui.graphics.Color(0xFFFF6B5F))
                Column {
                    Text(transaction.title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                    Text(transaction.category, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelMedium)
                }
            }
            Text(
                text = "${if (isIncome) "+" else "-"}${formatMoney(transaction.amount)}",
                color = if (isIncome) MaterialTheme.colorScheme.primary else androidx.compose.ui.graphics.Color(0xFFFF6B5F),
                fontWeight = FontWeight.Bold
            )
        }
    }
}

private fun formatMoney(value: Long): String {
    val sign = if (value < 0) "-" else ""
    val absolute = kotlin.math.abs(value)
    val major = absolute / 100
    val minor = absolute % 100
    val grouped = major.toString().reversed().chunked(3).joinToString(" ").reversed()
    return if (minor == 0L) {
        "$sign$grouped ₽"
    } else {
        "$sign$grouped.${minor.toString().padStart(2, '0')} ₽"
    }
}

@Composable
private fun FinanceLineChart(income: Long, expenses: Long) {
    val values = if (income == 0L && expenses == 0L) {
        listOf(18, 28, 22, 34, 30, 42, 38)
    } else {
        val base = maxOf(income, expenses, 1L)
        listOf(
            (income * 30 / base).toInt(),
            (expenses * 45 / base).toInt(),
            (income * 55 / base).toInt(),
            (expenses * 35 / base).toInt(),
            (income * 70 / base).toInt(),
            (expenses * 50 / base).toInt(),
            ((income - expenses).coerceAtLeast(0) * 100 / base).toInt()
        )
    }
    WeeklyBarChart(values)
}

@Composable
private fun FinanceCategoryRow(title: String, used: Long, budget: Long, progress: Float) {
    Card(
        Modifier.fillMaxWidth().padding(vertical = 3.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(Modifier.padding(horizontal = 12.dp, vertical = 9.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(title, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
                Text("${formatMoney(used)} / ${formatMoney(budget)}", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelMedium)
            }
            LinearProgressIndicator(
                progress = { progress.coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth().height(7.dp),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.outlineVariant
            )
        }
    }
}

@Composable
private fun FinanceAccountCard(title: String, amount: Long, icon: String) {
    Card(
        Modifier.fillMaxWidth().padding(vertical = 3.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(icon, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.titleMedium)
                Column {
                    Text(title, fontWeight = FontWeight.SemiBold)
                    Text(formatMoney(amount), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Text("›", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun FinanceGoalCard(title: String, current: Long, target: Long) {
    val progress = if (target == 0L) 0f else current.toFloat() / target.toFloat()
    Card(
        Modifier.fillMaxWidth().padding(vertical = 3.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(Modifier.padding(horizontal = 12.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(title, fontWeight = FontWeight.SemiBold)
                Text("${(progress * 100).toInt()}%", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text("${formatMoney(current)} из ${formatMoney(target)}", color = MaterialTheme.colorScheme.onSurfaceVariant)
            LinearProgressIndicator(
                progress = { progress.coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth().height(7.dp),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.outlineVariant
            )
        }
    }
}

@Composable
fun SettingsScreen(
    nav: NavHostController,
    onRequestNotificationPermission: () -> Unit = {},
    initialTab: String = "general",
    vm: SettingsViewModel = viewModel()
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val settings by vm.settings.collectAsState()
    var selectedTab by remember(initialTab) { mutableStateOf(initialTab) }
    var notificationsGranted by remember { mutableStateOf(areNotificationsAllowed(context)) }
    val versionName = remember {
        runCatching {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "1.0"
        }.getOrDefault("1.0")
    }
    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                notificationsGranted = areNotificationsAllowed(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    ScreenList("") {
        item {
            Row(
                Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .clickable {
                            if (!nav.popBackStack()) {
                                nav.navigate(Routes.Workspace) {
                                    launchSingleTop = true
                                }
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text("‹", color = MaterialTheme.colorScheme.onSurface, fontSize = 30.sp, fontWeight = FontWeight.Bold)
                }
                Text("Настройки", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
        }
        item {
            SettingsTabs(selected = selectedTab, onSelect = { selectedTab = it })
        }
        if (selectedTab == "general") {
            item {
                SectionTitle("Тема")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AssistChip(onClick = vm::setDark, label = { Text("Тёмная") })
                    AssistChip(onClick = vm::setLight, label = { Text("Светлая") })
                    AssistChip(onClick = vm::setSystem, label = { Text("Системная") })
                }
            }
            item {
                SectionTitle("О приложении")
                Card(
                    Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SettingsInfoRow("Версия приложения", versionName)
                        SettingsInfoRow("Техническая поддержка", "planer.team@mail.ru")
                        Text(
                            "Разработчик открыт к предложениям: если у вас есть идеи, замечания или пожелания по улучшению приложения, напишите на почту поддержки.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 14.sp,
                            lineHeight = 20.sp
                        )
                    }
                }
            }
        } else {
            item {
                SectionTitle("Уведомления")
                NotificationPermissionButton(
                    granted = notificationsGranted,
                    onRequest = {
                        onRequestNotificationPermission()
                        notificationsGranted = areNotificationsAllowed(context)
                    }
                )
                SettingToggle("Напоминания задач", settings.taskReminders, vm::setTaskReminders)
                SettingToggle("Напоминания привычек", settings.habitReminders, vm::setHabitReminders)
                SettingToggle("Утренний план", settings.morningPlan, vm::setMorningPlan)
                SettingToggle("Вечерний отчёт", settings.eveningReview, vm::setEveningReview)
                Text("Утренний план: ${settings.morningPlanTime}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("Вечерний отчёт: ${settings.eveningReviewTime}", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun SettingsTabs(selected: String, onSelect: (String) -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        SettingsTabChip("Общие", selected == "general", Modifier.weight(1f)) { onSelect("general") }
        SettingsTabChip("Уведомления", selected == "notifications", Modifier.weight(1f)) { onSelect("notifications") }
    }
}

@Composable
private fun SettingsTabChip(text: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = modifier.height(42.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
            contentColor = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
        )
    ) {
        Text(text, maxLines = 1, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun NotificationPermissionButton(granted: Boolean, onRequest: () -> Unit) {
    Button(
        onClick = onRequest,
        enabled = !granted,
        modifier = Modifier.fillMaxWidth().height(48.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
    ) {
        Text(if (granted) "Уведомления разрешены" else "Разрешить уведомления", fontWeight = FontWeight.Bold)
    }
}

private fun areNotificationsAllowed(context: Context): Boolean {
    return Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
}

@Composable
private fun SettingsInfoRow(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        Text(value, color = MaterialTheme.colorScheme.onSurface, fontSize = 16.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun TaskEditorScreen(
    taskId: Long? = null,
    nav: NavHostController,
    initialGoalId: Long? = null,
    vm: TasksViewModel = viewModel()
) {
    val context = LocalContext.current
    val existing by remember(taskId) {
        if (taskId == null) kotlinx.coroutines.flow.flowOf(null) else AppDatabase.get(context).taskDao().observeById(taskId)
    }.collectAsState(initial = null)
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var dateText by remember { mutableStateOf(LocalDate.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))) }
    var timeText by remember { mutableStateOf("") }
    var priority by remember { mutableStateOf(Priority.MEDIUM) }
    var priorityExpanded by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(existing) {
        existing?.let {
            title = it.title
            description = it.description
            dateText = it.date.format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))
            timeText = it.time?.format(DateTimeFormatter.ofPattern("HH:mm")).orEmpty()
            priority = it.priority
        }
    }
    ScreenList("") {
        item {
            BackHeader(
                title = if (taskId == null) "Новая задача" else "Редактировать задачу",
                nav = nav
            )
        }
        item {
            SimpleTextField(title, { title = it }, "Название")
            SimpleTextField(description, { description = it }, "Описание")
            SimpleTextField(
                value = dateText,
                onValueChange = { value -> dateText = value.take(10) },
                label = "Дата, например 02.06.2026"
            )
            SimpleTextField(
                value = timeText,
                onValueChange = { value -> timeText = value.take(5) },
                label = "Время, например 09:00"
            )
            if (initialGoalId != null && existing == null) {
                Tag(
                    "Задача будет привязана к цели",
                    emphasized = true,
                    modifier = Modifier.padding(top = 8.dp, bottom = 10.dp)
                )
            }
            Box(Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = { priorityExpanded = true },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Приоритет: ${priority.displayName()}  ▾")
                }
                DropdownMenu(
                    expanded = priorityExpanded,
                    onDismissRequest = { priorityExpanded = false }
                ) {
                    Priority.entries.forEach { value ->
                        DropdownMenuItem(
                            text = { Text(value.displayName()) },
                            onClick = {
                                priority = value
                                priorityExpanded = false
                            }
                        )
                    }
                }
            }
            if (errorText != null) {
                Text(errorText ?: "", color = Color(0xFFFF6B5F), fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
            ActionRow(onSave = {
                val parsedDate = dateText.toLocalDateOrNull()
                val parsedTime = timeText.toLocalTimeOrNull()
                errorText = when {
                    parsedDate == null -> "Дата должна быть в формате 02.06.2026"
                    timeText.isNotBlank() && parsedTime == null -> "Время должно быть в формате 09:00"
                    else -> null
                }
                if (errorText != null) return@ActionRow
                vm.save(
                    existing?.copy(
                        title = title.ifBlank { "Новая задача" },
                        description = description,
                        date = parsedDate ?: LocalDate.now(),
                        time = parsedTime,
                        priority = priority
                    ) ?: quickTask(title, description, priority).copy(date = parsedDate ?: LocalDate.now(), time = parsedTime)
                        .copy(goalId = initialGoalId)
                )
                nav.popBackStack()
            }, onDelete = existing?.let { task -> { vm.delete(task); nav.popBackStack() } })
        }
    }
}

private fun Priority.displayName(): String = when (this) {
    Priority.LOW -> "Низкий"
    Priority.MEDIUM -> "Средний"
    Priority.HIGH -> "Высокий"
}

private fun String.toLocalTimeOrNull(): LocalTime? {
    val cleaned = trim()
    if (cleaned.isBlank()) return null
    return runCatching { LocalTime.parse(cleaned, DateTimeFormatter.ofPattern("HH:mm")) }.getOrNull()
}

private fun String.toLocalDateOrNull(): LocalDate? {
    val cleaned = trim()
    if (cleaned.isBlank()) return null
    return runCatching { LocalDate.parse(cleaned, DateTimeFormatter.ofPattern("dd.MM.yyyy")) }.getOrNull()
        ?: runCatching { LocalDate.parse(cleaned) }.getOrNull()
}

@Composable
fun HabitEditorScreen(habitId: Long? = null, nav: NavHostController, vm: HabitsViewModel = viewModel()) {
    val context = LocalContext.current
    val existing by remember(habitId) {
        if (habitId == null) kotlinx.coroutines.flow.flowOf(null) else AppDatabase.get(context).habitDao().observeById(habitId)
    }.collectAsState(initial = null)
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var icon by remember { mutableStateOf("📘") }
    var selectedDays by remember { mutableStateOf((1..7).toSet()) }
    var reminderText by remember { mutableStateOf("08:00") }
    var errorText by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(existing) {
        existing?.let {
            title = it.title
            description = it.description
            icon = it.icon
            selectedDays = it.daysOfWeek.split(",").mapNotNull { day -> day.toIntOrNull() }.toSet().ifEmpty { (1..7).toSet() }
            reminderText = it.reminderTime?.format(DateTimeFormatter.ofPattern("HH:mm")).orEmpty()
        }
    }
    ScreenList("") {
        item {
            BackHeader(
                title = if (habitId == null) "Новая привычка" else "Редактировать привычку",
                nav = nav
            )
        }
        item {
            SimpleTextField(title, { title = it }, "Название")
            SimpleTextField(description, { description = it }, "Описание")
            SectionTitle("Иконка")
            HabitIconPicker(selected = icon, onSelect = { icon = it })
            SectionTitle("Дни недели")
            HabitDaySelector(selectedDays = selectedDays, onToggle = { day ->
                selectedDays = if (day in selectedDays) selectedDays - day else selectedDays + day
            })
            SimpleTextField(
                value = reminderText,
                onValueChange = { reminderText = it.take(5) },
                label = "Напоминание, например 08:00"
            )
            if (errorText != null) {
                Text(errorText ?: "", color = Color(0xFFFF6B5F), fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
            ActionRow({
                val reminder = reminderText.toLocalTimeOrNull()
                errorText = when {
                    selectedDays.isEmpty() -> "Выберите хотя бы один день недели"
                    reminderText.isNotBlank() && reminder == null -> "Время напоминания должно быть в формате 08:00"
                    else -> null
                }
                if (errorText != null) return@ActionRow
                val daysText = selectedDays.sorted().joinToString(",")
                vm.save(
                    existing?.copy(
                        title = title.ifBlank { "Новая привычка" },
                        description = description,
                        icon = icon,
                        daysOfWeek = daysText,
                        reminderTime = reminder
                    ) ?: quickHabit(title, description, icon).copy(daysOfWeek = daysText, reminderTime = reminder)
                )
                nav.popBackStack()
            }, existing?.let { habit -> { vm.delete(habit); nav.popBackStack() } })
        }
    }
}

@Composable
private fun HabitDaySelector(selectedDays: Set<Int>, onToggle: (Int) -> Unit) {
    val labels = listOf(1 to "Пн", 2 to "Вт", 3 to "Ср", 4 to "Чт", 5 to "Пт", 6 to "Сб", 7 to "Вс")
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(vertical = 4.dp)) {
        items(labels) { (day, label) ->
            val selected = day in selectedDays
            Box(
                Modifier
                    .size(width = 46.dp, height = 38.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
                    .clickable { onToggle(day) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    label,
                    color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun HabitIconPicker(selected: String, onSelect: (String) -> Unit) {
    val icons = listOf("📖", "🏋", "🧘", "💧", "🌙", "🎯", "✍", "🥗", "🚶", "🎧", "🧠", "☕")
    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(vertical = 4.dp)) {
        items(icons) { value ->
            val isSelected = selected == value
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant)
                    .clickable { onSelect(value) },
                contentAlignment = Alignment.Center
            ) {
                Text(value, fontSize = 26.sp)
            }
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
    var deadlineText by remember { mutableStateOf(LocalDate.now().plusDays(30).format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))) }
    var priority by remember { mutableStateOf(Priority.MEDIUM) }
    var priorityExpanded by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(existing) {
        existing?.let {
            title = it.title
            description = it.description
            deadlineText = it.deadline?.format(DateTimeFormatter.ofPattern("dd.MM.yyyy")).orEmpty()
            priority = it.priority
        }
    }
    ScreenList("") {
        item {
            BackHeader(
                title = if (goalId == null) "Новая цель" else "Редактировать цель",
                nav = nav
            )
        }
        item {
            SimpleTextField(title, { title = it }, "Название")
            SimpleTextField(description, { description = it }, "Описание")
            SimpleTextField(
                value = deadlineText,
                onValueChange = { deadlineText = it.take(10) },
                label = "Дедлайн, например 02.07.2026"
            )
            Box(Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = { priorityExpanded = true },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Приоритет цели: ${priority.displayName()}  ▾")
                }
                DropdownMenu(
                    expanded = priorityExpanded,
                    onDismissRequest = { priorityExpanded = false }
                ) {
                    Priority.entries.forEach { value ->
                        DropdownMenuItem(
                            text = { Text(value.displayName()) },
                            onClick = {
                                priority = value
                                priorityExpanded = false
                            }
                        )
                    }
                }
            }
            if (errorText != null) {
                Text(errorText ?: "", color = Color(0xFFFF6B5F), fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
            ActionRow(
                {
                    val deadline = if (deadlineText.isBlank()) null else deadlineText.toLocalDateOrNull()
                    errorText = if (deadlineText.isNotBlank() && deadline == null) {
                        "Дедлайн должен быть в формате 02.07.2026"
                    } else {
                        null
                    }
                    if (errorText != null) return@ActionRow
                    vm.save(
                        existing?.copy(title = title, description = description, deadline = deadline, priority = priority)
                            ?: quickGoal(title, description).copy(deadline = deadline ?: LocalDate.now().plusDays(30), priority = priority)
                    )
                    nav.popBackStack()
                },
                existing?.let { goal -> { vm.delete(goal); nav.popBackStack() } }
            )
        }
    }
}

@Composable
private fun BackHeader(title: String, nav: NavHostController, fallbackRoute: String = Routes.Today) {
    Row(
        Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .clickable {
                    if (!nav.popBackStack()) {
                        nav.navigate(fallbackRoute) {
                            launchSingleTop = true
                        }
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Text("‹", color = MaterialTheme.colorScheme.onSurface, fontSize = 30.sp, fontWeight = FontWeight.Bold)
        }
        Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun ScreenList(title: String, actionText: String? = null, onAction: (() -> Unit)? = null, content: androidx.compose.foundation.lazy.LazyListScope.() -> Unit) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = { if (actionText != null && onAction != null) PremiumFab(onClick = onAction) }
    ) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding).padding(horizontal = 14.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            if (title.isNotBlank()) {
                item { Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold) }
            }
            content()
        }
    }
}

@Composable
private fun TaskCard(task: TaskEntity, onComplete: (Long) -> Unit, onFail: (Long) -> Unit, onEdit: () -> Unit, onMove: (() -> Unit)? = null, onDelete: (() -> Unit)? = null) {
    Card(
        Modifier.fillMaxWidth().padding(vertical = 3.dp),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(task.title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge)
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
        Modifier.fillMaxWidth().padding(vertical = 3.dp),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    HabitIconBox(habit.icon)
                    Column {
                        Text(habit.title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                        if (habit.description.isNotBlank()) Text(habit.description, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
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
private fun ScheduleCard(
    item: ScheduleItemEntity,
    onComplete: (() -> Unit)? = null,
    onEdit: (() -> Unit)? = null,
    onDelete: (() -> Unit)? = null
) {
    Card(
        Modifier.fillMaxWidth().padding(vertical = 3.dp),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Tag("${item.startTime} - ${item.endTime}", emphasized = item.status == ItemStatus.COMPLETED)
            Text(item.title, fontWeight = FontWeight.Bold)
            if (item.description.isNotBlank()) Text(item.description, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (onComplete != null) CompactActionButton("Выполнено", onComplete, Modifier.weight(1f))
                if (onEdit != null) CompactActionButton("Изм.", onEdit, Modifier.weight(1f))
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
        modifier = modifier.height(38.dp),
        shape = RoundedCornerShape(14.dp),
        colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary)
    ) {
        Text(text, maxLines = 1)
    }
}

@Composable
private fun PremiumFab(onClick: () -> Unit) {
    FloatingActionButton(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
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
