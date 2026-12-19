package com.trolygiaovien.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.trolygiaovien.domain.TeacherProfile
import com.trolygiaovien.ui.components.BottomNavBar
import com.trolygiaovien.ui.navigation.BottomTabRoute
import com.trolygiaovien.ui.screens.ClassroomScreen
import com.trolygiaovien.ui.screens.ProfileScreen
import com.trolygiaovien.ui.screens.TasksScreen
import com.trolygiaovien.ui.screens.TodayScreen
import com.trolygiaovien.ui.theme.AppColorPalette
import com.trolygiaovien.ui.theme.AppThemeMode

@Composable
fun MainScreen(
    currentThemeMode: AppThemeMode = AppThemeMode.SYSTEM,
    onThemeChanged: (AppThemeMode) -> Unit = {},
    currentColorPalette: AppColorPalette = AppColorPalette.PURPLE,
    onColorPaletteChanged: (AppColorPalette) -> Unit = {},
    teacherProfile: TeacherProfile = TeacherProfile(),
    onTeacherProfileChanged: (TeacherProfile) -> Unit = {}
) {
    var selectedTab by remember { mutableStateOf<BottomTabRoute>(BottomTabRoute.Today) }

    // Intercept Back button: return to Today tab if currently on Tasks, Classroom, or Profile
    BackHandler(enabled = selectedTab != BottomTabRoute.Today) {
        selectedTab = BottomTabRoute.Today
    }

    Scaffold(
        bottomBar = {
            BottomNavBar(
                currentRoute = selectedTab.route,
                onTabSelected = { selectedTab = it }
            )
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when (selectedTab) {
                BottomTabRoute.Today -> TodayScreen(teacherProfile = teacherProfile)
                BottomTabRoute.Tasks -> TasksScreen(teacherProfile = teacherProfile)
                BottomTabRoute.Classroom -> ClassroomScreen(teacherProfile = teacherProfile)
                BottomTabRoute.Profile -> ProfileScreen(
                    currentThemeMode = currentThemeMode,
                    onThemeChanged = onThemeChanged,
                    currentColorPalette = currentColorPalette,
                    onColorPaletteChanged = onColorPaletteChanged,
                    teacherProfile = teacherProfile,
                    onTeacherProfileChanged = onTeacherProfileChanged
                )
            }
        }
    }
}
