package com.saksham.eventpulse.core

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

class UserPreferences(private val context: Context) {

    companion object {
        private val KEY_ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        private val KEY_IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
        private val KEY_USER_EMAIL = stringPreferencesKey("user_email")
        private val KEY_USER_NAME = stringPreferencesKey("user_name")
        private val KEY_UNIVERSITY = stringPreferencesKey("university")
        private val KEY_DEPARTMENT = stringPreferencesKey("department")
        private val KEY_USER_ROLE = stringPreferencesKey("user_role")
        private val KEY_DARK_MODE = booleanPreferencesKey("dark_mode")
    }

    val isOnboardingCompleted: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[KEY_ONBOARDING_COMPLETED] ?: false
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[KEY_ONBOARDING_COMPLETED] = completed
        }
    }

    val isLoggedIn: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[KEY_IS_LOGGED_IN] ?: false
    }

    val userEmail: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[KEY_USER_EMAIL] ?: ""
    }

    val userName: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[KEY_USER_NAME] ?: ""
    }

    val university: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[KEY_UNIVERSITY] ?: ""
    }

    val department: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[KEY_DEPARTMENT] ?: ""
    }

    val userRole: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[KEY_USER_ROLE] ?: "STUDENT"
    }

    suspend fun setUserDetails(
        name: String,
        email: String,
        university: String,
        department: String,
        role: String = "STUDENT"
    ) {
        context.dataStore.edit { preferences ->
            preferences[KEY_USER_NAME] = name
            preferences[KEY_USER_EMAIL] = email
            preferences[KEY_UNIVERSITY] = university
            preferences[KEY_DEPARTMENT] = department
            preferences[KEY_USER_ROLE] = role
        }
    }

    suspend fun setLoggedIn(loggedIn: Boolean, email: String = "", name: String = "", university: String = "", department: String = "", role: String = "STUDENT") {
        context.dataStore.edit { preferences ->
            preferences[KEY_IS_LOGGED_IN] = loggedIn
            if (email.isNotEmpty()) preferences[KEY_USER_EMAIL] = email
            if (name.isNotEmpty()) preferences[KEY_USER_NAME] = name
            preferences[KEY_UNIVERSITY] = university
            if (department.isNotEmpty()) preferences[KEY_DEPARTMENT] = department
            preferences[KEY_USER_ROLE] = role
        }
    }

    val isDarkMode: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[KEY_DARK_MODE] ?: false
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[KEY_DARK_MODE] = enabled
        }
    }
}
