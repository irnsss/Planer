package com.discipline.planner.data.converters

import androidx.room.TypeConverter
import com.discipline.planner.data.entity.FinanceType
import com.discipline.planner.data.entity.HabitStatus
import com.discipline.planner.data.entity.ItemStatus
import com.discipline.planner.data.entity.Priority
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

class DateTimeConverters {
    @TypeConverter fun fromLocalDate(value: LocalDate?): String? = value?.toString()
    @TypeConverter fun toLocalDate(value: String?): LocalDate? = value?.let(LocalDate::parse)
    @TypeConverter fun fromLocalTime(value: LocalTime?): String? = value?.toString()
    @TypeConverter fun toLocalTime(value: String?): LocalTime? = value?.let(LocalTime::parse)
    @TypeConverter fun fromLocalDateTime(value: LocalDateTime?): String? = value?.toString()
    @TypeConverter fun toLocalDateTime(value: String?): LocalDateTime? = value?.let(LocalDateTime::parse)
    @TypeConverter fun fromPriority(value: Priority): String = value.name
    @TypeConverter fun toPriority(value: String): Priority = Priority.valueOf(value)
    @TypeConverter fun fromItemStatus(value: ItemStatus): String = value.name
    @TypeConverter fun toItemStatus(value: String): ItemStatus = ItemStatus.valueOf(value)
    @TypeConverter fun fromHabitStatus(value: HabitStatus): String = value.name
    @TypeConverter fun toHabitStatus(value: String): HabitStatus = HabitStatus.valueOf(value)
    @TypeConverter fun fromFinanceType(value: FinanceType): String = value.name
    @TypeConverter fun toFinanceType(value: String): FinanceType = FinanceType.valueOf(value)
}
