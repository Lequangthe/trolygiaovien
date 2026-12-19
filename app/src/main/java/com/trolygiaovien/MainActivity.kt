package com.trolygiaovien

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.trolygiaovien.ui.MainScreen
import com.trolygiaovien.ui.theme.ThemeViewModel
import com.trolygiaovien.ui.theme.TroLyGiaoVienTheme
import com.trolygiaovien.util.ScreenMetricsLogger
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val themeViewModel: ThemeViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val themeMode by themeViewModel.themeMode.collectAsState()
            val colorPalette by themeViewModel.colorPalette.collectAsState()
            val teacherProfile by themeViewModel.teacherProfile.collectAsState()

            TroLyGiaoVienTheme(
                themeMode = themeMode,
                colorPalette = colorPalette
            ) {
                ScreenMetricsLogger.LogScreenMetrics()

                MainScreen(
                    currentThemeMode = themeMode,
                    onThemeChanged = { newMode ->
                        themeViewModel.setThemeMode(newMode)
                    },
                    currentColorPalette = colorPalette,
                    onColorPaletteChanged = { newPalette ->
                        themeViewModel.setColorPalette(newPalette)
                    },
                    teacherProfile = teacherProfile,
                    onTeacherProfileChanged = { newProfile ->
                        themeViewModel.updateTeacherProfile(newProfile)
                    }
                )
            }
        }
    }
}
