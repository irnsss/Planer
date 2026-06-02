package com.discipline.planner.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.discipline.planner.data.entity.DailyReviewEntity
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
interface DailyReviewDao {
    @Query("SELECT * FROM daily_reviews ORDER BY date DESC")
    fun observeAll(): Flow<List<DailyReviewEntity>>

    @Query("SELECT * FROM daily_reviews WHERE date = :date LIMIT 1")
    fun observeByDate(date: LocalDate): Flow<DailyReviewEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(review: DailyReviewEntity): Long
}
