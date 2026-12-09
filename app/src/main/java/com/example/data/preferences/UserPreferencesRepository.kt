package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "compass_preferences")

data class UserPreferences(
    val streakDays: Int = 12,
    val weeklyStudyHours: Float = 8.5f,
    val totalStudyHours: Float = 42.5f,
    val dailyFocusReminder: Boolean = true,
    val weeklyMentorDigest: Boolean = true,
    val selectedRoadmapId: String = "sas-2027"
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val STREAK_DAYS = intPreferencesKey("streak_days")
        val WEEKLY_STUDY_HOURS = floatPreferencesKey("weekly_study_hours")
        val TOTAL_STUDY_HOURS = floatPreferencesKey("total_study_hours")
        val DAILY_FOCUS_REMINDER = booleanPreferencesKey("daily_focus_reminder")
        val WEEKLY_MENTOR_DIGEST = booleanPreferencesKey("weekly_mentor_digest")
        val SELECTED_ROADMAP_ID = stringPreferencesKey("selected_roadmap_id")
    }

    val preferences: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            streakDays = prefs[Keys.STREAK_DAYS] ?: 12,
            weeklyStudyHours = prefs[Keys.WEEKLY_STUDY_HOURS] ?: 8.5f,
            totalStudyHours = prefs[Keys.TOTAL_STUDY_HOURS] ?: 42.5f,
            dailyFocusReminder = prefs[Keys.DAILY_FOCUS_REMINDER] ?: true,
            weeklyMentorDigest = prefs[Keys.WEEKLY_MENTOR_DIGEST] ?: true,
            selectedRoadmapId = prefs[Keys.SELECTED_ROADMAP_ID] ?: "sas-2027"
        )
    }

    suspend fun setDailyFocusReminder(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DAILY_FOCUS_REMINDER] = enabled }
    }

    suspend fun setWeeklyMentorDigest(enabled: Boolean) {
        context.dataStore.edit { it[Keys.WEEKLY_MENTOR_DIGEST] = enabled }
    }

    suspend fun setSelectedRoadmapId(roadmapId: String) {
        context.dataStore.edit { it[Keys.SELECTED_ROADMAP_ID] = roadmapId }
    }

    suspend fun adjustStudyHours(deltaHours: Float) {
        context.dataStore.edit { prefs ->
            val currentWeekly = prefs[Keys.WEEKLY_STUDY_HOURS] ?: 8.5f
            val currentTotal = prefs[Keys.TOTAL_STUDY_HOURS] ?: 42.5f
            prefs[Keys.WEEKLY_STUDY_HOURS] = (currentWeekly + deltaHours).coerceAtLeast(0f)
            prefs[Keys.TOTAL_STUDY_HOURS] = (currentTotal + deltaHours).coerceAtLeast(0f)
        }
    }
}
