package com.discipline.planner.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import com.discipline.planner.data.converters.DateTimeConverters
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
import com.discipline.planner.data.entity.ScheduleItemEntity
import com.discipline.planner.data.entity.TaskEntity
import java.time.LocalDate

@Database(
    entities = [
        TaskEntity::class,
        HabitEntity::class,
        HabitCompletionEntity::class,
        GoalEntity::class,
        ScheduleItemEntity::class,
        DailyReviewEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(DateTimeConverters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao
    abstract fun habitDao(): HabitDao
    abstract fun habitCompletionDao(): HabitCompletionDao
    abstract fun goalDao(): GoalDao
    abstract fun scheduleDao(): ScheduleDao
    abstract fun dailyReviewDao(): DailyReviewDao

    companion object {
        @Volatile private var instance: AppDatabase? = null

        fun get(context: Context): AppDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(context, AppDatabase::class.java, "discipline_planner.db")
                .addCallback(seedCallback)
                .build()
                .also { instance = it }
        }

        private val seedCallback = object : Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                val today = LocalDate.now().toString()
                val now = java.time.LocalDateTime.now().toString()
                db.execSQL("INSERT INTO goals(title, description, deadline, priority, progress, createdAt) VALUES('Стабильный режим', 'Вернуть контроль над днем', ?, 'MEDIUM', 0, ?)", arrayOf(LocalDate.now().plusDays(30).toString(), now))
                db.execSQL("INSERT INTO tasks(title, description, date, time, deadline, priority, status, goalId, reminderEnabled, createdAt, updatedAt) VALUES('Спланировать три главные задачи', '', ?, '09:00', NULL, 'MEDIUM', 'PLANNED', 1, 0, ?, ?)", arrayOf(today, now, now))
                db.execSQL("INSERT INTO tasks(title, description, date, time, deadline, priority, status, goalId, reminderEnabled, createdAt, updatedAt) VALUES('30 минут глубокого фокуса', '', ?, '11:00', NULL, 'HIGH', 'PLANNED', 1, 0, ?, ?)", arrayOf(today, now, now))
                db.execSQL("INSERT INTO habits(title, description, daysOfWeek, reminderTime, currentStreak, bestStreak, isActive, createdAt) VALUES('Утренняя зарядка', '10 минут движения', '1,2,3,4,5,6,7', '08:00', 0, 0, 1, ?)", arrayOf(now))
                db.execSQL("INSERT INTO habits(title, description, daysOfWeek, reminderTime, currentStreak, bestStreak, isActive, createdAt) VALUES('Чтение', '20 страниц без телефона', '1,2,3,4,5,6,7', '21:00', 0, 0, 1, ?)", arrayOf(now))
                db.execSQL("INSERT INTO schedule_items(title, description, date, startTime, endTime, status, createdAt) VALUES('План дня', '', ?, '08:30', '08:45', 'PLANNED', ?)", arrayOf(today, now))
                db.execSQL("INSERT INTO schedule_items(title, description, date, startTime, endTime, status, createdAt) VALUES('Вечерний отчёт', '', ?, '21:30', '21:45', 'PLANNED', ?)", arrayOf(today, now))
            }
        }
    }
}
