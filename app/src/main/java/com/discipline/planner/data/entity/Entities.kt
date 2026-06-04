package com.discipline.planner.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

@Entity(tableName = "tasks", indices = [Index("date"), Index("goalId")])
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String = "",
    val date: LocalDate,
    val time: LocalTime? = null,
    val deadline: LocalDateTime? = null,
    val priority: Priority = Priority.MEDIUM,
    val status: ItemStatus = ItemStatus.PLANNED,
    val goalId: Long? = null,
    val reminderEnabled: Boolean = false,
    val createdAt: LocalDateTime = LocalDateTime.now(),
    val updatedAt: LocalDateTime = LocalDateTime.now()
)

@Entity(tableName = "habits")
data class HabitEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String = "",
    val icon: String = "📘",
    val daysOfWeek: String = "1,2,3,4,5,6,7",
    val reminderTime: LocalTime? = null,
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val isActive: Boolean = true,
    val createdAt: LocalDateTime = LocalDateTime.now()
)

@Entity(
    tableName = "habit_completions",
    foreignKeys = [
        ForeignKey(
            entity = HabitEntity::class,
            parentColumns = ["id"],
            childColumns = ["habitId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("habitId"), Index(value = ["habitId", "date"], unique = true)]
)
data class HabitCompletionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val habitId: Long,
    val date: LocalDate,
    val status: HabitStatus
)

@Entity(tableName = "goals")
data class GoalEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String = "",
    val deadline: LocalDate? = null,
    val priority: Priority = Priority.MEDIUM,
    val progress: Int = 0,
    val createdAt: LocalDateTime = LocalDateTime.now()
)

@Entity(tableName = "schedule_items", indices = [Index("date")])
data class ScheduleItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String = "",
    val date: LocalDate,
    val startTime: LocalTime,
    val endTime: LocalTime,
    val status: ItemStatus = ItemStatus.PLANNED,
    val createdAt: LocalDateTime = LocalDateTime.now()
)

@Entity(tableName = "daily_reviews", indices = [Index(value = ["date"], unique = true)])
data class DailyReviewEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: LocalDate,
    val rating: Int,
    val completedText: String,
    val failedText: String,
    val reasonText: String,
    val tomorrowText: String,
    val comment: String
)

@Entity(tableName = "finance_transactions", indices = [Index("date"), Index("type"), Index("accountId")])
data class FinanceTransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val amount: Long,
    val type: FinanceType,
    val category: String = "Общее",
    val icon: String = "💳",
    val accountId: Long? = null,
    val date: LocalDate = LocalDate.now(),
    val createdAt: LocalDateTime = LocalDateTime.now()
)

@Entity(tableName = "finance_goals")
data class FinanceGoalEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val currentAmount: Long = 0,
    val targetAmount: Long,
    val icon: String = "🏛",
    val createdAt: LocalDateTime = LocalDateTime.now()
)

@Entity(tableName = "finance_accounts")
data class FinanceAccountEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val amount: Long = 0,
    val icon: String = "🏛",
    val createdAt: LocalDateTime = LocalDateTime.now()
)
