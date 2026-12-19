package com.trolygiaovien.data.repository

import android.content.Context
import com.trolygiaovien.domain.TeacherProfile
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TeacherProfileRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val prefs = context.getSharedPreferences("teacher_profile_prefs", Context.MODE_PRIVATE)

    private val _profile = MutableStateFlow(loadProfile())
    val profile: StateFlow<TeacherProfile> = _profile.asStateFlow()

    private fun loadProfile(): TeacherProfile {
        return TeacherProfile(
            teacherName = prefs.getString("teacherName", "Thầy Thế") ?: "Thầy Thế",
            className = prefs.getString("className", "Lớp 3A6") ?: "Lớp 3A6",
            schoolName = prefs.getString("schoolName", "Trường TH Long Phú Thuận") ?: "Trường TH Long Phú Thuận",
            schoolYear = prefs.getString("schoolYear", "2024 - 2025") ?: "2024 - 2025"
        )
    }

    fun saveProfile(newProfile: TeacherProfile) {
        prefs.edit()
            .putString("teacherName", newProfile.teacherName)
            .putString("className", newProfile.className)
            .putString("schoolName", newProfile.schoolName)
            .putString("schoolYear", newProfile.schoolYear)
            .apply()
        _profile.value = newProfile
    }
}
