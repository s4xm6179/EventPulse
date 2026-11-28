package com.saksham.eventpulse.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.saksham.eventpulse.core.UserPreferences
import com.saksham.eventpulse.data.remote.CloudSyncEngine
import com.saksham.eventpulse.domain.model.UserProfile
import com.saksham.eventpulse.domain.repository.EventRepository
import com.saksham.eventpulse.domain.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ProfileUiState(
    val userProfile: UserProfile? = null,
    val savedCount: Int = 0,
    val registeredCount: Int = 0,
    val isDarkMode: Boolean = false,
    val isEditModalOpen: Boolean = false,
    val isLoading: Boolean = false,
    val message: String? = null
)

class ProfileViewModel(
    private val userRepository: UserRepository,
    private val eventRepository: EventRepository,
    private val userPreferences: UserPreferences,
    private val cloudSyncEngine: CloudSyncEngine
) : ViewModel() {

    private val _isEditModalOpen = MutableStateFlow(false)

    val uiState: StateFlow<ProfileUiState> = combine(
        userRepository.observeCurrentUser(),
        eventRepository.observeSavedEventIds(),
        eventRepository.observeMyRegistrations(),
        userPreferences.isDarkMode,
        _isEditModalOpen
    ) { user, savedIds, registrations, darkMode, editOpen ->
        ProfileUiState(
            userProfile = user,
            savedCount = savedIds.size,
            registeredCount = registrations.count { it.status == com.saksham.eventpulse.domain.model.RegistrationStatus.CONFIRMED },
            isDarkMode = darkMode,
            isEditModalOpen = editOpen,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ProfileUiState(isLoading = true)
    )

    fun toggleDarkMode(enabled: Boolean) {
        viewModelScope.launch {
            userPreferences.setDarkMode(enabled)
        }
    }

    fun toggleEditModal(open: Boolean) {
        _isEditModalOpen.value = open
    }

    fun updateProfileDetails(name: String, university: String, department: String) {
        val current = uiState.value.userProfile ?: return
        viewModelScope.launch {
            val updated = current.copy(
                fullName = name,
                universityName = university,
                department = department
            )
            userRepository.updateProfile(updated)
            userPreferences.setUserDetails(
                name = name,
                email = current.email,
                university = university,
                department = department
            )
            cloudSyncEngine.updateAccountDetails(
                uid = current.uid,
                fullName = name,
                university = university,
                department = department
            )
            _isEditModalOpen.value = false
        }
    }

    fun signOut(onSignOutComplete: () -> Unit) {
        viewModelScope.launch {
            userPreferences.setLoggedIn(false)
            onSignOutComplete()
        }
    }
}
