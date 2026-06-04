package com.discipline.planner.data.converters

import com.discipline.planner.data.entity.HabitStatus
import com.discipline.planner.data.entity.FinanceType
import com.discipline.planner.data.entity.ItemStatus
import com.discipline.planner.data.entity.Priority
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

class DateTimeConvertersTest {
    private val converters = DateTimeConverters()

    @Test
    fun convertsLocalDateValues() {
        val date = LocalDate.of(2026, 6, 2)

        assertEquals("2026-06-02", converters.fromLocalDate(date))
        assertEquals(date, converters.toLocalDate("2026-06-02"))
        assertNull(converters.fromLocalDate(null))
        assertNull(converters.toLocalDate(null))
    }

    @Test
    fun convertsLocalTimeValues() {
        val time = LocalTime.of(9, 30)

        assertEquals("09:30", converters.fromLocalTime(time))
        assertEquals(time, converters.toLocalTime("09:30"))
    }

    @Test
    fun convertsLocalDateTimeValues() {
        val dateTime = LocalDateTime.of(2026, 6, 2, 21, 30)

        assertEquals("2026-06-02T21:30", converters.fromLocalDateTime(dateTime))
        assertEquals(dateTime, converters.toLocalDateTime("2026-06-02T21:30"))
    }

    @Test
    fun convertsEnumValues() {
        assertEquals("HIGH", converters.fromPriority(Priority.HIGH))
        assertEquals(Priority.HIGH, converters.toPriority("HIGH"))
        assertEquals("COMPLETED", converters.fromItemStatus(ItemStatus.COMPLETED))
        assertEquals(ItemStatus.COMPLETED, converters.toItemStatus("COMPLETED"))
        assertEquals("FAILED", converters.fromHabitStatus(HabitStatus.FAILED))
        assertEquals(HabitStatus.FAILED, converters.toHabitStatus("FAILED"))
        assertEquals("INCOME", converters.fromFinanceType(FinanceType.INCOME))
        assertEquals(FinanceType.INCOME, converters.toFinanceType("INCOME"))
    }
}
