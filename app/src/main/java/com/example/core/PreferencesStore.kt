package com.example.core

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "deepfind_prefs")

data class DeepfindPreferences(
    val themeMode: ThemeMode = ThemeMode.LIGHT,
    val preferFastModel: Boolean = false,
    val emergencyAiHalt: Boolean = false,
    val ttsEnabled: Boolean = true,
    val ttsSpeechRate: Float = 1.0f,
    val aiCallsThisDevice: Int = 0,
    val onboardingCompleted: Boolean = false,
    val assistantVoiceStyle: AssistantVoiceStyle = AssistantVoiceStyle.WARM_EXECUTIVE,
    val userDisplayName: String = "",
    val termsAccepted: Boolean = false,
    val language: String = "English"
)

class PreferencesStore(private val context: Context) {
    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val PREFER_FAST_MODEL = booleanPreferencesKey("prefer_fast_model")
        val EMERGENCY_AI_HALT = booleanPreferencesKey("emergency_ai_halt")
        val TTS_ENABLED = booleanPreferencesKey("tts_enabled")
        val TTS_SPEECH_RATE = floatPreferencesKey("tts_speech_rate")
        val AI_CALLS_COUNT = intPreferencesKey("ai_calls_count")
        val MCP_SERVERS_JSON = stringPreferencesKey("mcp_servers_json")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val ASSISTANT_VOICE_STYLE = stringPreferencesKey("assistant_voice_style")
        val USER_DISPLAY_NAME = stringPreferencesKey("user_display_name")
        val LANGUAGE = stringPreferencesKey("language")
        val TERMS_ACCEPTED = booleanPreferencesKey("terms_accepted")
    }

    val preferencesFlow: Flow<DeepfindPreferences> = context.dataStore.data.map { prefs ->
        val rawTheme = prefs[Keys.THEME_MODE]
        val theme = ThemeMode.entries.firstOrNull { it.name == rawTheme } ?: ThemeMode.LIGHT
        DeepfindPreferences(
            themeMode = theme,
            preferFastModel = prefs[Keys.PREFER_FAST_MODEL] ?: false,
            emergencyAiHalt = prefs[Keys.EMERGENCY_AI_HALT] ?: false,
            ttsEnabled = prefs[Keys.TTS_ENABLED] ?: true,
            ttsSpeechRate = prefs[Keys.TTS_SPEECH_RATE] ?: 1.0f,
            aiCallsThisDevice = prefs[Keys.AI_CALLS_COUNT] ?: 0,
            onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
            assistantVoiceStyle = AssistantVoiceStyle.entries.firstOrNull { it.name == prefs[Keys.ASSISTANT_VOICE_STYLE] }
                ?: AssistantVoiceStyle.WARM_EXECUTIVE,
            userDisplayName = prefs[Keys.USER_DISPLAY_NAME] ?: "",
            termsAccepted = prefs[Keys.TERMS_ACCEPTED] ?: false,
            language = prefs[Keys.LANGUAGE] ?: "English"
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setPreferFastModel(enabled: Boolean) {
        context.dataStore.edit { it[Keys.PREFER_FAST_MODEL] = enabled }
    }

    suspend fun setEmergencyAiHalt(halted: Boolean) {
        context.dataStore.edit { it[Keys.EMERGENCY_AI_HALT] = halted }
    }

    suspend fun setTtsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.TTS_ENABLED] = enabled }
    }

    suspend fun setTtsSpeechRate(rate: Float) {
        context.dataStore.edit { it[Keys.TTS_SPEECH_RATE] = rate.coerceIn(0.6f, 1.8f) }
    }

    val mcpServersFlow: Flow<List<McpServerConfig>> = context.dataStore.data.map { prefs ->
        McpClientManager.deserializeConfigs(prefs[Keys.MCP_SERVERS_JSON])
    }

    suspend fun saveMcpServers(servers: List<McpServerConfig>) {
        context.dataStore.edit { it[Keys.MCP_SERVERS_JSON] = McpClientManager.serializeConfigs(servers) }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.dataStore.edit { it[Keys.ONBOARDING_COMPLETED] = completed }
    }

    suspend fun setUserProfileOnboarding(displayName: String, termsAccepted: Boolean) {
        context.dataStore.edit {
            it[Keys.USER_DISPLAY_NAME] = displayName.trim()
            it[Keys.TERMS_ACCEPTED] = termsAccepted
        }
    }

    suspend fun setLanguage(language: String) {
        context.dataStore.edit { it[Keys.LANGUAGE] = language }
    }

    suspend fun setAssistantVoiceStyle(style: AssistantVoiceStyle) {
        context.dataStore.edit { it[Keys.ASSISTANT_VOICE_STYLE] = style.name }
    }

    suspend fun incrementAiCalls() {
        context.dataStore.edit {
            val current = it[Keys.AI_CALLS_COUNT] ?: 0
            it[Keys.AI_CALLS_COUNT] = current + 1
        }
    }
}
