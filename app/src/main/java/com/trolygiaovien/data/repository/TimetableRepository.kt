package com.trolygiaovien.data.repository

import com.trolygiaovien.data.local.dao.ScheduleOverrideDao
import com.trolygiaovien.data.local.dao.TimetableDao
import com.trolygiaovien.data.local.entity.ScheduleOverrideEntity
import com.trolygiaovien.data.local.entity.TimetableEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

data class DailyPeriodItem(
    val session: String, // "MORNING" or "AFTERNOON"
    val periodIndex: Int,
    val periodTimeRange: String,
    val subjectName: String,
    val className: String,
    val topicName: String,
    val isCancelled: Boolean = false,
    val isSwapped: Boolean = false,
    val isCustom: Boolean = false,
    val note: String = ""
)

@Singleton
class TimetableRepository @Inject constructor(
    private val timetableDao: TimetableDao,
    private val scheduleOverrideDao: ScheduleOverrideDao,
    private val scheduleSettingsRepository: ScheduleSettingsRepository
) {
    fun getDailySchedule(date: LocalDate): Flow<List<DailyPeriodItem>> {
        val dayOfWeekInt = date.dayOfWeek.value + 1 // 1=Mon(2 in app), 2=Tue(3)...
        val formattedDate = date.toString() // YYYY-MM-DD

        return combine(
            timetableDao.getTimetableForDay(dayOfWeekInt),
            scheduleOverrideDao.getOverridesForDate(formattedDate),
            scheduleSettingsRepository.config
        ) { baseEntries, overrides, config ->
            mapDailySchedule(baseEntries, overrides, config)
        }
    }

    suspend fun saveOverride(override: ScheduleOverrideEntity) {
        scheduleOverrideDao.insertOrUpdateOverride(override)
    }

    suspend fun removeOverride(date: String, session: String, periodIndex: Int) {
        scheduleOverrideDao.removeOverride(date, session, periodIndex)
    }

    companion object {
        internal fun mapDailySchedule(
        baseEntries: List<TimetableEntity>,
        overrides: List<ScheduleOverrideEntity>,
        config: ScheduleSettingsConfig
    ): List<DailyPeriodItem> {
        val overrideMap = overrides.associateBy { "${it.session}_${it.periodIndex}" }
        val afternoonEntries = baseEntries.filter { it.session == "AFTERNOON" }
        val usesOneBasedAfternoon = afternoonEntries.any { it.periodIndex == 1 }

        val periods = mutableListOf<DailyPeriodItem>()

        // Morning periods (based on morningPeriodCount, e.g. 4)
        for (p in 1..config.morningPeriodCount) {
            val base = baseEntries.find { it.session == "MORNING" && it.periodIndex == p }
            val key = "MORNING_$p"
            val override = overrideMap[key]
            val timePair = config.morningTimes.getOrNull(p - 1) ?: ("07:30" to "08:10")
            val timeRange = "${timePair.first} - ${timePair.second}"

            periods.add(createPeriodItem("MORNING", p, timeRange, base, override))
        }

        // Afternoon periods (based on afternoonPeriodCount, e.g. 3, starting at Tiết 2)
        for (p in 1..config.afternoonPeriodCount) {
            val periodIndexInApp = p + 1
            val targetIndex = if (usesOneBasedAfternoon) p else periodIndexInApp
            val base = afternoonEntries.find { it.periodIndex == targetIndex }
            val key = "AFTERNOON_$periodIndexInApp"
            val override = overrideMap[key]
            val timePair = config.afternoonTimes.getOrNull(p - 1) ?: ("14:00" to "14:40")
            val timeRange = "${timePair.first} - ${timePair.second}"

            periods.add(createPeriodItem("AFTERNOON", periodIndexInApp, timeRange, base, override))
        }

        return periods
    }

    private fun createPeriodItem(
        session: String,
        periodIndex: Int,
        timeRange: String,
        base: TimetableEntity?,
        override: ScheduleOverrideEntity?
    ): DailyPeriodItem {
        if (override != null) {
            return when (override.overrideType) {
                "CANCELLED" -> DailyPeriodItem(
                    session = session,
                    periodIndex = periodIndex,
                    periodTimeRange = timeRange,
                    subjectName = base?.subjectName ?: "Nghỉ tiết",
                    className = base?.className ?: "Lớp 3A6",
                    topicName = "Nghỉ tiết (Đã báo)",
                    isCancelled = true,
                    note = override.note
                )
                "SWAPPED" -> DailyPeriodItem(
                    session = session,
                    periodIndex = periodIndex,
                    periodTimeRange = timeRange,
                    subjectName = override.customSubjectName.ifEmpty { base?.subjectName ?: "Đổi tiết" },
                    className = base?.className ?: "Lớp 3A6",
                    topicName = override.customTopicName.ifEmpty { "Đã đổi tiết / dạy bù" },
                    isSwapped = true,
                    note = override.note
                )
                else -> DailyPeriodItem(
                    session = session,
                    periodIndex = periodIndex,
                    periodTimeRange = timeRange,
                    subjectName = override.customSubjectName,
                    className = "Lớp 3A6",
                    topicName = override.customTopicName,
                    isCustom = true,
                    note = override.note
                )
            }
        }

        return DailyPeriodItem(
            session = session,
            periodIndex = periodIndex,
            periodTimeRange = timeRange,
            subjectName = base?.subjectName ?: "Chưa xếp TKB",
            className = base?.className ?: "Lớp 3A6",
            topicName = base?.topicName ?: ""
        )
    }
    }
}
