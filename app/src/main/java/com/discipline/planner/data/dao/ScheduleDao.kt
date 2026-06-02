package com.discipline.planner.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.discipline.planner.data.entity.ItemStatus
import com.discipline.planner.data.entity.ScheduleItemEntity
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
interface ScheduleDao {
    @Query("SELECT * FROM schedule_items ORDER BY date ASC, startTime ASC")
    fun observeAll(): Flow<List<ScheduleItemEntity>>

    @Query("SELECT * FROM schedule_items WHERE date = :date ORDER BY startTime ASC")
    fun observeByDate(date: LocalDate): Flow<List<ScheduleItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: ScheduleItemEntity): Long

    @Update
    suspend fun update(item: ScheduleItemEntity)

    @Delete
    suspend fun delete(item: ScheduleItemEntity)

    @Query("UPDATE schedule_items SET status = :status WHERE id = :id")
    suspend fun updateStatus(id: Long, status: ItemStatus)
}
