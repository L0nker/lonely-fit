package com.lonelyfit.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.util.Calendar

class WeightHistoryTest {
    @Test
    fun oneEntryPerCalendarMonthAndNewValueReplacesExisting() {
        val may = timestamp(2026, Calendar.MAY, 5)
        val mayLater = timestamp(2026, Calendar.MAY, 26)
        val june = timestamp(2026, Calendar.JUNE, 3)

        val afterFirst = WeightHistory.upsert(emptyList(), WeightEntry(may, 80.0))
        val afterUpdate = WeightHistory.upsert(afterFirst, WeightEntry(mayLater, 79.4))
        val afterJune = WeightHistory.upsert(afterUpdate, WeightEntry(june, 78.9))

        assertEquals(2, afterJune.size)
        assertEquals(79.4, afterJune[0].weightKg, 0.001)
        assertEquals(mayLater, afterJune[0].recordedAt)
        assertEquals(78.9, afterJune[1].weightKg, 0.001)
    }

    @Test
    fun changeFromFirstReturnsNullUntilThereAreTwoRecords() {
        assertNull(WeightHistory.changeFromFirst(emptyList()))
        assertNull(WeightHistory.changeFromFirst(listOf(WeightEntry(timestamp(2026, Calendar.MAY, 1), 80.0))))
    }

    @Test
    fun changeFromFirstUsesChronologicalOrder() {
        val newest = WeightEntry(timestamp(2026, Calendar.JUNE, 1), 78.5)
        val oldest = WeightEntry(timestamp(2026, Calendar.APRIL, 1), 81.0)
        assertEquals(-2.5, requireNotNull(WeightHistory.changeFromFirst(listOf(newest, oldest))), 0.001)
    }

    private fun timestamp(year: Int, month: Int, day: Int): Long = Calendar.getInstance().apply {
        set(Calendar.YEAR, year)
        set(Calendar.MONTH, month)
        set(Calendar.DAY_OF_MONTH, day)
        set(Calendar.HOUR_OF_DAY, 12)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis
}
