package com.discipline.planner.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.discipline.planner.data.entity.FinanceTransactionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FinanceTransactionDao {
    @Query("SELECT * FROM finance_transactions ORDER BY date DESC, createdAt DESC")
    fun observeAll(): Flow<List<FinanceTransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(transaction: FinanceTransactionEntity): Long

    @Delete
    suspend fun delete(transaction: FinanceTransactionEntity)
}
