package com.discipline.planner.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.discipline.planner.data.entity.FinanceGoalEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FinanceGoalDao {
    @Query("SELECT * FROM finance_goals ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<FinanceGoalEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(goal: FinanceGoalEntity): Long

    @Delete
    suspend fun delete(goal: FinanceGoalEntity)
}
