package com.trolygiaovien.ui.theme

import android.content.Context
import androidx.lifecycle.ViewModel
import com.trolygiaovien.data.repository.TeacherProfileRepository
import com.trolygiaovien.domain.TeacherProfile
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class ThemeViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val teacherProfileRepository: TeacherProfileRepository
) : ViewModel() {

    private val prefs = context.getSharedPreferences("app_theme_prefs", Context.MODE_PRIVATE)

    private val _themeMode = MutableStateFlow(loadThemeMode())
    val themeMode: StateFlow<AppThemeMode> = _themeMode.asStateFlow()

    private val _colorPalette = MutableStateFlow(loadColorPalette())
    val colorPalette: StateFlow<AppColorPalette> = _colorPalette.asStateFlow()

    val teacherProfile: StateFlow<TeacherProfile> = teacherProfileRepository.profile

    private fun loadThemeMode(): AppThemeMode {
        val name = prefs.getString("themeMode", AppThemeMode.SYSTEM.name)
        return try { AppThemeMode.valueOf(name!!) } catch (e: Exception) { AppThemeMode.SYSTEM }
    }

    private fun loadColorPalette(): AppColorPalette {
        val name = prefs.getString("colorPalette", AppColorPalette.PURPLE.name)
        return try { AppColorPalette.valueOf(name!!) } catch (e: Exception) { AppColorPalette.PURPLE }
    }

    fun setThemeMode(mode: AppThemeMode) {
        prefs.edit().putString("themeMode", mode.name).apply()
        _themeMode.value = mode
    }

    fun setColorPalette(palette: AppColorPalette) {
        prefs.edit().putString("colorPalette", palette.name).apply()
        _colorPalette.value = palette
    }

    fun updateTeacherProfile(profile: TeacherProfile) {
        teacherProfileRepository.saveProfile(profile)
    }
}
