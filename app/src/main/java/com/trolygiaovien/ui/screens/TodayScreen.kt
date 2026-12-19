package com.trolygiaovien.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.trolygiaovien.data.repository.DailyPeriodItem
import com.trolygiaovien.domain.TeacherProfile
import com.trolygiaovien.ui.screens.today.TodayViewModel
import com.trolygiaovien.ui.screens.today.components.PeriodActionDialog
import com.trolygiaovien.ui.screens.today.components.PeriodCard
import com.trolygiaovien.ui.screens.today.components.QuickActionFab
import com.trolygiaovien.ui.screens.today.components.ScheduleSettingsDialog
import com.trolygiaovien.ui.screens.today.components.TodayHeader
import com.trolygiaovien.ui.screens.today.components.WeekDateSelector

@Composable
fun TodayScreen(
    teacherProfile: TeacherProfile = TeacherProfile(),
    viewModel: TodayViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val selectedDate by viewModel.selectedDate.collectAsState()
    val schedule by viewModel.dailySchedule.collectAsState()
    val scheduleConfig by viewModel.scheduleConfig.collectAsState()

    var activePeriodItem by remember { mutableStateOf<DailyPeriodItem?>(null) }
    var showSettingsDialog by remember { mutableStateOf(false) }

    val morningPeriods = schedule.filter { it.session == "MORNING" }
    val afternoonPeriods = schedule.filter { it.session == "AFTERNOON" }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // T1.1 Header (stretches to top edge under status bar)
            TodayHeader(
                teacherProfile = teacherProfile,
                onSettingsClick = { showSettingsDialog = true }
            )

            // T1.2 Date & Week Selector
            WeekDateSelector(
                selectedDate = selectedDate,
                onDateSelected = { viewModel.selectDate(it) },
                onPrevWeek = { viewModel.previousWeek() },
                onNextWeek = { viewModel.nextWeek() },
                onGoToToday = { viewModel.goToToday() }
            )

            // T1.3 Morning & Afternoon Period Card List
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 0.dp, end = 0.dp, top = 0.dp, bottom = 80.dp)
            ) {
                if (morningPeriods.isNotEmpty()) {
                    item {
                        SessionDivider(title = "☀️ BUỔI SÁNG (${morningPeriods.size} Tiết)")
                    }

                    items(morningPeriods) { item ->
                        PeriodCard(
                            item = item,
                            onClick = { activePeriodItem = item }
                        )
                    }
                }

                if (afternoonPeriods.isNotEmpty()) {
                    item {
                        Spacer(modifier = Modifier.height(12.dp))
                        SessionDivider(title = "🌆 BUỔI CHIỀU (${afternoonPeriods.size} Tiết)")
                    }

                    items(afternoonPeriods) { item ->
                        PeriodCard(
                            item = item,
                            onClick = { activePeriodItem = item }
                        )
                    }
                }
            }
        }

        // Quick Action FAB (+) positioned cleanly at bottom right
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = 12.dp, end = 12.dp)
        ) {
            QuickActionFab(
                onAttendanceClick = {
                    Toast.makeText(context, "Mở Điểm danh chuyên cần (Lớp 3A6)", Toast.LENGTH_SHORT).show()
                },
                onReportTeachingClick = {
                    Toast.makeText(context, "Mở Lịch báo giảng & PPCT", Toast.LENGTH_SHORT).show()
                },
                onTimetableClick = {
                    Toast.makeText(context, "Mở Thời khóa biểu", Toast.LENGTH_SHORT).show()
                }
            )
        }
    }

    // Period Action Dialog
    activePeriodItem?.let { item ->
        PeriodActionDialog(
            item = item,
            onDismiss = { activePeriodItem = null },
            onEditTopic = { newTopic ->
                viewModel.overridePeriod(
                    session = item.session,
                    periodIndex = item.periodIndex,
                    overrideType = "CUSTOM",
                    customSubject = item.subjectName,
                    customTopic = newTopic
                )
            },
            onMarkCancelled = {
                viewModel.overridePeriod(
                    session = item.session,
                    periodIndex = item.periodIndex,
                    overrideType = "CANCELLED"
                )
            },
            onSwapPeriod = { customSubject, customTopic ->
                viewModel.overridePeriod(
                    session = item.session,
                    periodIndex = item.periodIndex,
                    overrideType = "SWAPPED",
                    customSubject = customSubject,
                    customTopic = customTopic
                )
            },
            onResetOriginal = {
                viewModel.resetPeriod(
                    session = item.session,
                    periodIndex = item.periodIndex
                )
            }
        )
    }

    // Schedule Settings Dialog (Scrollable 3-Section Settings)
    if (showSettingsDialog) {
        ScheduleSettingsDialog(
            initialConfig = scheduleConfig,
            onDismiss = { showSettingsDialog = false },
            onSaveConfig = { newConfig ->
                viewModel.updateScheduleConfig(newConfig)
            }
        )
    }
}

@Composable
fun SessionDivider(title: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
    }
}
