package com.trolygiaovien.data.repository

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

data class ScheduleSettingsConfig(
    val isPersistentNotificationEnabled: Boolean = true,
    val startDate: String = "07/09/2026",
    val endDate: String = "09/05/2027",
    val week1AnchorDate: String = "07/09/2026",
    val morningPeriodCount: Int = 4,
    val afternoonPeriodCount: Int = 3,
    val morningTimes: List<Pair<String, String>> = listOf(
        "07:30" to "08:10",
        "08:10" to "08:50",
        "08:50" to "09:30",
        "09:50" to "10:25"
    ),
    val afternoonTimes: List<Pair<String, String>> = listOf(
        "14:00" to "14:40",
        "14:40" to "15:20",
        "15:35" to "16:10"
    )
)

@Singleton
class ScheduleSettingsRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val prefs = context.getSharedPreferences("schedule_settings_prefs", Context.MODE_PRIVATE)

    private val _config = MutableStateFlow(loadConfig())
    val config: StateFlow<ScheduleSettingsConfig> = _config.asStateFlow()

    private fun loadConfig(): ScheduleSettingsConfig {
        val isPersistent = prefs.getBoolean("isPersistent", true)
        val startDate = prefs.getString("startDate", "07/09/2026") ?: "07/09/2026"
        val endDate = prefs.getString("endDate", "09/05/2027") ?: "09/05/2027"
        val week1Anchor = prefs.getString("week1Anchor", "07/09/2026") ?: "07/09/2026"
        val morningCount = prefs.getInt("morningCount", 4)
        val afternoonCount = prefs.getInt("afternoonCount", 3)
        val defaults = ScheduleSettingsConfig()
        val morningTimes = decodeTimes(prefs.getString("morningTimes", null)) ?: defaults.morningTimes
        val afternoonTimes = decodeTimes(prefs.getString("afternoonTimes", null)) ?: defaults.afternoonTimes

        return ScheduleSettingsConfig(
            isPersistentNotificationEnabled = isPersistent,
            startDate = startDate,
            endDate = endDate,
            week1AnchorDate = week1Anchor,
            morningPeriodCount = morningCount,
            afternoonPeriodCount = afternoonCount,
            morningTimes = morningTimes,
            afternoonTimes = afternoonTimes
        )
    }

    fun saveConfig(newConfig: ScheduleSettingsConfig) {
        prefs.edit()
            .putBoolean("isPersistent", newConfig.isPersistentNotificationEnabled)
            .putString("startDate", newConfig.startDate)
            .putString("endDate", newConfig.endDate)
            .putString("week1Anchor", newConfig.week1AnchorDate)
            .putInt("morningCount", newConfig.morningPeriodCount)
            .putInt("afternoonCount", newConfig.afternoonPeriodCount)
            .putString("morningTimes", encodeTimes(newConfig.morningTimes))
            .putString("afternoonTimes", encodeTimes(newConfig.afternoonTimes))
            .apply()
        _config.value = newConfig
    }

    private fun encodeTimes(times: List<Pair<String, String>>): String =
        times.joinToString("|") { "${it.first}-${it.second}" }

    private fun decodeTimes(raw: String?): List<Pair<String, String>>? {
        if (raw.isNullOrBlank()) return null
        val parsed = raw.split("|").mapNotNull { entry ->
            val parts = entry.split("-")
            if (parts.size == 2 && parts[0].isNotBlank() && parts[1].isNotBlank()) {
                parts[0] to parts[1]
            } else {
                null
            }
        }
        return parsed.ifEmpty { null }
    }
}
