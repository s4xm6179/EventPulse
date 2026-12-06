package com.saksham.eventpulse.core

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.saksham.eventpulse.data.remote.api.NetworkConfig
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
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
        private val KEY_PHOTO_URL = stringPreferencesKey("photo_url")
        private val KEY_DARK_MODE = booleanPreferencesKey("dark_mode")
        private val KEY_ACCESS_TOKEN = stringPreferencesKey("access_token")
        private val KEY_REFRESH_TOKEN = stringPreferencesKey("refresh_token")
        private val KEY_USER_ID = stringPreferencesKey("user_id")
        private val KEY_SERVER_URL = stringPreferencesKey("server_url")
    }

    val serverUrl: Flow<String> = context.dataStore.data
        .catch { emit(emptyPreferences()) }
        .map { preferences ->
            preferences[KEY_SERVER_URL] ?: NetworkConfig.DEFAULT_BASE_URL
        }

    suspend fun setServerUrl(url: String) {
        context.dataStore.edit { preferences ->
            preferences[KEY_SERVER_URL] = url.trim()
        }
    }

    val accessToken: Flow<String> = context.dataStore.data
        .catch { emit(emptyPreferences()) }
        .map { preferences ->
            preferences[KEY_ACCESS_TOKEN] ?: ""
        }

    val refreshToken: Flow<String> = context.dataStore.data
        .catch { emit(emptyPreferences()) }
        .map { preferences ->
            preferences[KEY_REFRESH_TOKEN] ?: ""
        }

    val userId: Flow<String> = context.dataStore.data
        .catch { emit(emptyPreferences()) }
        .map { preferences ->
            preferences[KEY_USER_ID] ?: ""
        }

    val isOnboardingCompleted: Flow<Boolean> = context.dataStore.data
        .catch { emit(emptyPreferences()) }
        .map { preferences ->
            preferences[KEY_ONBOARDING_COMPLETED] ?: false
        }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[KEY_ONBOARDING_COMPLETED] = completed
        }
    }

    val isLoggedIn: Flow<Boolean> = context.dataStore.data
        .catch { emit(emptyPreferences()) }
        .map { preferences ->
            preferences[KEY_IS_LOGGED_IN] ?: false
        }

    val userEmail: Flow<String> = context.dataStore.data
        .catch { emit(emptyPreferences()) }
        .map { preferences ->
            preferences[KEY_USER_EMAIL] ?: ""
        }

    val userName: Flow<String> = context.dataStore.data
        .catch { emit(emptyPreferences()) }
        .map { preferences ->
            preferences[KEY_USER_NAME] ?: ""
        }

    val university: Flow<String> = context.dataStore.data
        .catch { emit(emptyPreferences()) }
        .map { preferences ->
            preferences[KEY_UNIVERSITY] ?: ""
        }

    val department: Flow<String> = context.dataStore.data
        .catch { emit(emptyPreferences()) }
        .map { preferences ->
            preferences[KEY_DEPARTMENT] ?: ""
        }

    val userRole: Flow<String> = context.dataStore.data
        .catch { emit(emptyPreferences()) }
        .map { preferences ->
            preferences[KEY_USER_ROLE] ?: "STUDENT"
        }

    val userPhotoUrl: Flow<String> = context.dataStore.data
        .catch { emit(emptyPreferences()) }
        .map { preferences ->
            preferences[KEY_PHOTO_URL] ?: ""
        }

    suspend fun setUserDetails(
        name: String,
        email: String,
        university: String,
        department: String,
        role: String = "STUDENT",
        photoUrl: String = ""
    ) {
        context.dataStore.edit { preferences ->
            preferences[KEY_USER_NAME] = name
            preferences[KEY_USER_EMAIL] = email
            preferences[KEY_UNIVERSITY] = university
            preferences[KEY_DEPARTMENT] = department
            preferences[KEY_USER_ROLE] = role
            if (photoUrl.isNotEmpty()) preferences[KEY_PHOTO_URL] = photoUrl
        }
    }

    suspend fun setLoggedIn(
        loggedIn: Boolean,
        email: String = "",
        name: String = "",
        university: String = "",
        department: String = "",
        role: String = "STUDENT",
        photoUrl: String = ""
    ) {
        context.dataStore.edit { preferences ->
            preferences[KEY_IS_LOGGED_IN] = loggedIn
            if (email.isNotEmpty()) preferences[KEY_USER_EMAIL] = email
            if (name.isNotEmpty()) preferences[KEY_USER_NAME] = name
            preferences[KEY_UNIVERSITY] = university
            if (department.isNotEmpty()) preferences[KEY_DEPARTMENT] = department
            preferences[KEY_USER_ROLE] = role
            if (photoUrl.isNotEmpty()) preferences[KEY_PHOTO_URL] = photoUrl
        }
    }

    suspend fun saveAuthTokens(accessToken: String, refreshToken: String, userId: String = "") {
        context.dataStore.edit { preferences ->
            preferences[KEY_ACCESS_TOKEN] = accessToken
            preferences[KEY_REFRESH_TOKEN] = refreshToken
            if (userId.isNotEmpty()) preferences[KEY_USER_ID] = userId
        }
    }

    suspend fun clearSession() {
        context.dataStore.edit { preferences ->
            preferences[KEY_IS_LOGGED_IN] = false
            preferences[KEY_ACCESS_TOKEN] = ""
            preferences[KEY_REFRESH_TOKEN] = ""
            preferences[KEY_USER_ID] = ""
            preferences[KEY_USER_EMAIL] = ""
            preferences[KEY_USER_NAME] = ""
            preferences[KEY_UNIVERSITY] = ""
            preferences[KEY_DEPARTMENT] = ""
            preferences[KEY_USER_ROLE] = "STUDENT"
            preferences[KEY_PHOTO_URL] = ""
        }
    }

    val isDarkMode: Flow<Boolean> = context.dataStore.data
        .catch { emit(emptyPreferences()) }
        .map { preferences ->
            preferences[KEY_DARK_MODE] ?: false
        }

    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[KEY_DARK_MODE] = enabled
        }
    }
}
