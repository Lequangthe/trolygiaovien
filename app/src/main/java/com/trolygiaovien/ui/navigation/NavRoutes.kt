package com.trolygiaovien.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Class
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Task
import androidx.compose.ui.graphics.vector.ImageVector

sealed class BottomTabRoute(
    val route: String,
    val title: String,
    val icon: ImageVector
) {
    data object Today : BottomTabRoute("today", "Hôm nay", Icons.Default.CalendarToday)
    data object Tasks : BottomTabRoute("tasks", "Công việc", Icons.Default.Task)
    data object Classroom : BottomTabRoute("classroom", "Lớp học", Icons.Default.Class)
    data object Profile : BottomTabRoute("profile", "Cá nhân", Icons.Default.Person)

    companion object {
        val items get() = listOf(Today, Tasks, Classroom, Profile)
    }
}
