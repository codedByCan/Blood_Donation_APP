package com.example.data.local

import android.content.Context
import com.example.data.model.AppSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SettingsRepository(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(readSettings())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    private fun readSettings(): AppSettings {
        val endpoint = prefs.getString(KEY_ENDPOINT, AppSettings.DEFAULT_WHATSAPP_ENDPOINT)
            ?.takeIf { it.isNotBlank() } ?: AppSettings.DEFAULT_WHATSAPP_ENDPOINT
        val template = prefs.getString(KEY_TEMPLATE, AppSettings.DEFAULT_THANK_YOU_TEMPLATE)
            ?.takeIf { it.isNotBlank() } ?: AppSettings.DEFAULT_THANK_YOU_TEMPLATE
        val dailyGoal = prefs.getInt(KEY_DAILY_GOAL, AppSettings.DEFAULT_DAILY_GOAL)
            .coerceIn(1, 500)
        return AppSettings(
            whatsappEndpoint = endpoint,
            thankYouTemplate = template,
            dailyGoal = dailyGoal
        )
    }

    fun updateSettings(endpoint: String, template: String, dailyGoal: Int) {
        val cleanEndpoint = endpoint.trim().ifBlank { AppSettings.DEFAULT_WHATSAPP_ENDPOINT }
        val cleanTemplate = template.trim().ifBlank { AppSettings.DEFAULT_THANK_YOU_TEMPLATE }
        val cleanGoal = dailyGoal.coerceIn(1, 500)

        prefs.edit()
            .putString(KEY_ENDPOINT, cleanEndpoint)
            .putString(KEY_TEMPLATE, cleanTemplate)
            .putInt(KEY_DAILY_GOAL, cleanGoal)
            .apply()

        _settings.value = AppSettings(
            whatsappEndpoint = cleanEndpoint,
            thankYouTemplate = cleanTemplate,
            dailyGoal = cleanGoal
        )
    }

    fun resetDefaults() {
        updateSettings(
            endpoint = AppSettings.DEFAULT_WHATSAPP_ENDPOINT,
            template = AppSettings.DEFAULT_THANK_YOU_TEMPLATE,
            dailyGoal = AppSettings.DEFAULT_DAILY_GOAL
        )
    }

    companion object {
        private const val PREFS_NAME = "kan_bagisi_settings"
        private const val KEY_ENDPOINT = "whatsapp_endpoint"
        private const val KEY_TEMPLATE = "thank_you_template"
        private const val KEY_DAILY_GOAL = "daily_goal"
    }
}
