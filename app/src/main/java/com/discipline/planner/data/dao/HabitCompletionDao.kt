package com.discipline.planner.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.discipline.planner.data.entity.HabitCompletionEntity
import com.discipline.planner.data.entity.HabitStatus
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
interface HabitCompletionDao {
    @Query("SELECT * FROM habit_completions WHERE date = :date")
    fun observeByDate(date: LocalDate): Flow<List<HabitCompletionEntity>>

    @Query("SELECT * FROM habit_completions WHERE habitId = :habitId ORDER BY date DESC")
    fun observeByHabit(habitId: Long): Flow<List<HabitCompletionEntity>>

    @Query("SELECT * FROM habit_completions")
    fun observeAll(): Flow<List<HabitCompletionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(completion: HabitCompletionEntity): Long

    @Query("SELECT status FROM habit_completions WHERE habitId = :habitId AND date = :date LIMIT 1")
    suspend fun statusForDate(habitId: Long, date: LocalDate): HabitStatus?

    @Query("SELECT date FROM habit_completions WHERE habitId = :habitId AND status = 'COMPLETED' AND date < :date ORDER BY date DESC LIMIT 1")
    suspend fun lastCompletedDateBefore(habitId: Long, date: LocalDate): LocalDate?
}
