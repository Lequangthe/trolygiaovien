package com.trolygiaovien.data.repository

import com.trolygiaovien.data.local.entity.ScheduleOverrideEntity
import com.trolygiaovien.data.local.entity.TimetableEntity
import org.junit.Assert.assertEquals
import org.junit.Test

class TimetableRepositoryTest {

    @Test
    fun mapDailySchedule_twoBasedAfternoon_mapsAllThreePeriodsWithoutDuplication() {
        val baseEntries = listOf(
            TimetableEntity(dayOfWeek = 2, session = "MORNING", periodIndex = 1, subjectName = "HĐTN", className = "3A6", topicName = "S1"),
            TimetableEntity(dayOfWeek = 2, session = "AFTERNOON", periodIndex = 2, subjectName = "TC - TV", className = "3A6", topicName = "C2"),
            TimetableEntity(dayOfWeek = 2, session = "AFTERNOON", periodIndex = 3, subjectName = "TNXH", className = "3A6", topicName = "C3"),
            TimetableEntity(dayOfWeek = 2, session = "AFTERNOON", periodIndex = 4, subjectName = "TC - Toán", className = "3A6", topicName = "C4")
        )

        val result = TimetableRepository.mapDailySchedule(
            baseEntries = baseEntries,
            overrides = emptyList(),
            config = ScheduleSettingsConfig(morningPeriodCount = 1, afternoonPeriodCount = 3)
        )

        val afternoon = result.filter { it.session == "AFTERNOON" }
        assertEquals(listOf(2, 3, 4), afternoon.map { it.periodIndex })
        assertEquals(listOf("TC - TV", "TNXH", "TC - Toán"), afternoon.map { it.subjectName })
    }

    @Test
    fun mapDailySchedule_oneBasedAfternoon_mapsAllThreePeriodsWithoutDuplication() {
        val baseEntries = listOf(
            TimetableEntity(dayOfWeek = 2, session = "AFTERNOON", periodIndex = 1, subjectName = "Môn 1", className = "3A6", topicName = "T1"),
            TimetableEntity(dayOfWeek = 2, session = "AFTERNOON", periodIndex = 2, subjectName = "Môn 2", className = "3A6", topicName = "T2"),
            TimetableEntity(dayOfWeek = 2, session = "AFTERNOON", periodIndex = 3, subjectName = "Môn 3", className = "3A6", topicName = "T3")
        )

        val result = TimetableRepository.mapDailySchedule(
            baseEntries = baseEntries,
            overrides = emptyList(),
            config = ScheduleSettingsConfig(morningPeriodCount = 0, afternoonPeriodCount = 3)
        )

        assertEquals(listOf(2, 3, 4), result.map { it.periodIndex })
        assertEquals(listOf("Môn 1", "Môn 2", "Môn 3"), result.map { it.subjectName })
    }

    @Test
    fun mapDailySchedule_appliesOverrideBySessionAndPeriodIndex() {
        val baseEntries = listOf(
            TimetableEntity(dayOfWeek = 2, session = "AFTERNOON", periodIndex = 4, subjectName = "TC - Toán", className = "3A6", topicName = "C4")
        )
        val overrides = listOf(
            ScheduleOverrideEntity(date = "2026-12-31", session = "AFTERNOON", periodIndex = 4, overrideType = "CANCELLED", note = "Họp")
        )

        val result = TimetableRepository.mapDailySchedule(
            baseEntries = baseEntries,
            overrides = overrides,
            config = ScheduleSettingsConfig(morningPeriodCount = 0, afternoonPeriodCount = 3)
        )

        val period4 = result.first { it.periodIndex == 4 }
        assertEquals(true, period4.isCancelled)
        assertEquals("Họp", period4.note)
    }
}
