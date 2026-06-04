package com.discipline.planner.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.discipline.planner.data.converters.DateTimeConverters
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
import com.discipline.planner.data.entity.GoalEntity
import com.discipline.planner.data.entity.HabitCompletionEntity
import com.discipline.planner.data.entity.HabitEntity
import com.discipline.planner.data.entity.ScheduleItemEntity
import com.discipline.planner.data.entity.TaskEntity

@Database(
    entities = [
        TaskEntity::class,
        HabitEntity::class,
        HabitCompletionEntity::class,
        GoalEntity::class,
        ScheduleItemEntity::class,
        DailyReviewEntity::class,
        FinanceTransactionEntity::class,
        FinanceGoalEntity::class,
        FinanceAccountEntity::class
    ],
    version = 7,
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
    abstract fun financeTransactionDao(): FinanceTransactionDao
    abstract fun financeGoalDao(): FinanceGoalDao
    abstract fun financeAccountDao(): FinanceAccountDao

    companion object {
        @Volatile private var instance: AppDatabase? = null

        fun get(context: Context): AppDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(context, AppDatabase::class.java, "discipline_planner.db")
                .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7)
                .addCallback(seedCallback)
                .build()
                .also { instance = it }
        }

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS finance_transactions (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        title TEXT NOT NULL,
                        amount INTEGER NOT NULL,
                        type TEXT NOT NULL,
                        category TEXT NOT NULL,
                        date TEXT NOT NULL,
                        createdAt TEXT NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_finance_transactions_date ON finance_transactions(date)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_finance_transactions_type ON finance_transactions(type)")
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE habits ADD COLUMN icon TEXT NOT NULL DEFAULT '📘'")
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE finance_transactions ADD COLUMN icon TEXT NOT NULL DEFAULT '💳'")
            }
        }

        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS finance_goals (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        title TEXT NOT NULL,
                        currentAmount INTEGER NOT NULL,
                        targetAmount INTEGER NOT NULL,
                        icon TEXT NOT NULL,
                        createdAt TEXT NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS finance_accounts (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        title TEXT NOT NULL,
                        amount INTEGER NOT NULL,
                        icon TEXT NOT NULL,
                        createdAt TEXT NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE finance_transactions ADD COLUMN accountId INTEGER")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_finance_transactions_accountId ON finance_transactions(accountId)")
            }
        }

        private val seedCallback = object : Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
            }
        }
    }
}
