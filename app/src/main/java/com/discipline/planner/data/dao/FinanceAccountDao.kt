package com.discipline.planner.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.discipline.planner.data.entity.FinanceAccountEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FinanceAccountDao {
    @Query("SELECT * FROM finance_accounts ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<FinanceAccountEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(account: FinanceAccountEntity): Long

    @Query("UPDATE finance_accounts SET amount = amount + :delta WHERE id = :id")
    suspend fun adjustAmount(id: Long, delta: Long)

    @Delete
    suspend fun delete(account: FinanceAccountEntity)
}
