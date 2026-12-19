package com.trolygiaovien.ui.screens.today

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.trolygiaovien.data.local.entity.ScheduleOverrideEntity
import com.trolygiaovien.data.repository.DailyPeriodItem
import com.trolygiaovien.data.repository.ScheduleSettingsConfig
import com.trolygiaovien.data.repository.ScheduleSettingsRepository
import com.trolygiaovien.data.repository.TimetableRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class TodayViewModel @Inject constructor(
    private val timetableRepository: TimetableRepository,
    private val scheduleSettingsRepository: ScheduleSettingsRepository
) : ViewModel() {

    private val _selectedDate = MutableStateFlow(LocalDate.now())
    val selectedDate: StateFlow<LocalDate> = _selectedDate.asStateFlow()

    val scheduleConfig: StateFlow<ScheduleSettingsConfig> = scheduleSettingsRepository.config

    val dailySchedule: StateFlow<List<DailyPeriodItem>> = _selectedDate
        .flatMapLatest { date -> timetableRepository.getDailySchedule(date) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun updateScheduleConfig(config: ScheduleSettingsConfig) {
        scheduleSettingsRepository.saveConfig(config)
    }

    fun selectDate(date: LocalDate) {
        _selectedDate.value = date
    }

    fun goToToday() {
        _selectedDate.value = LocalDate.now()
    }

    fun previousWeek() {
        _selectedDate.value = _selectedDate.value.minusWeeks(1)
    }

    fun nextWeek() {
        _selectedDate.value = _selectedDate.value.plusWeeks(1)
    }

    fun overridePeriod(
        session: String,
        periodIndex: Int,
        overrideType: String,
        customSubject: String = "",
        customTopic: String = "",
        note: String = ""
    ) {
        viewModelScope.launch {
            timetableRepository.saveOverride(
                ScheduleOverrideEntity(
                    date = _selectedDate.value.toString(),
                    session = session,
                    periodIndex = periodIndex,
                    overrideType = overrideType,
                    customSubjectName = customSubject,
                    customTopicName = customTopic,
                    note = note
                )
            )
        }
    }

    fun resetPeriod(session: String, periodIndex: Int) {
        viewModelScope.launch {
            timetableRepository.removeOverride(
                date = _selectedDate.value.toString(),
                session = session,
                periodIndex = periodIndex
            )
        }
    }
}
