package com.saksham.eventpulse.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.saksham.eventpulse.core.UserPreferences
import com.saksham.eventpulse.data.remote.CloudSyncEngine
import com.saksham.eventpulse.data.remote.api.ApiClient
import com.saksham.eventpulse.domain.model.UserProfile
import com.saksham.eventpulse.domain.model.UserRole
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
    val serverUrl: String = ApiClient.getServerUrl(),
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
        combine(
            userRepository.observeCurrentUser(),
            eventRepository.observeSavedEventIds(),
            eventRepository.observeMyRegistrations()
        ) { user, savedIds, registrations -> Triple(user, savedIds, registrations) },
        combine(
            userPreferences.isDarkMode,
            userPreferences.serverUrl,
            _isEditModalOpen
        ) { darkMode, serverUrl, editOpen -> Triple(darkMode, serverUrl, editOpen) }
    ) { (user, savedIds, registrations), (darkMode, serverUrl, editOpen) ->
        ProfileUiState(
            userProfile = user,
            savedCount = savedIds.size,
            registeredCount = registrations.count { it.status == com.saksham.eventpulse.domain.model.RegistrationStatus.CONFIRMED },
            isDarkMode = darkMode,
            isEditModalOpen = editOpen,
            serverUrl = serverUrl,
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

    fun updateServerUrl(url: String) {
        viewModelScope.launch {
            userPreferences.setServerUrl(url)
            ApiClient.setServerUrl(url)
            eventRepository.refreshEvents()
        }
    }

    fun updateUserRole(role: UserRole) {
        val current = uiState.value.userProfile ?: return
        viewModelScope.launch {
            userRepository.setUserSession(
                name = current.fullName,
                email = current.email,
                university = current.universityName,
                department = current.department ?: "",
                role = role
            )
            userPreferences.setUserDetails(
                name = current.fullName,
                email = current.email,
                university = current.universityName,
                department = current.department ?: "",
                role = role.name
            )
        }
    }

    fun followCollege(collegeId: String, collegeName: String) {
        val current = uiState.value.userProfile ?: return
        if (current.followedCollegeIds.contains(collegeId)) return
        val updatedIds = current.followedCollegeIds + collegeId
        val updatedNames = current.followedCollegeNames + collegeName
        val updated = current.copy(
            followedCollegeIds = updatedIds,
            followedCollegeNames = updatedNames
        )
        viewModelScope.launch {
            userRepository.updateProfile(updated)
        }
    }

    fun unfollowCollege(collegeId: String) {
        val current = uiState.value.userProfile ?: return
        if (collegeId == current.primaryCollegeId) return
        val updatedIds = current.followedCollegeIds.filterNot { it == collegeId }
        val updatedNames = current.followedCollegeNames.filterIndexed { index, _ -> current.followedCollegeIds.getOrNull(index) != collegeId }
        val updated = current.copy(
            followedCollegeIds = updatedIds,
            followedCollegeNames = updatedNames
        )
        viewModelScope.launch {
            userRepository.updateProfile(updated)
        }
    }

    fun updateProfileDetails(name: String, university: String, department: String, photoUrl: String? = null) {
        val current = uiState.value.userProfile ?: return
        viewModelScope.launch {
            val cleanUni = university.trim()
            val newCollegeId = if (cleanUni.contains("Lovely Professional University", ignoreCase = true) || cleanUni.equals("LPU", ignoreCase = true)) {
                "col_lpu"
            } else if (cleanUni.contains("IIT Bombay", ignoreCase = true) || cleanUni.equals("IITB", ignoreCase = true)) {
                "col_iit_bombay"
            } else {
                "col_" + cleanUni.lowercase().replace(" ", "_").replace("[^a-z0-9_]".toRegex(), "")
            }

            val updated = current.copy(
                fullName = name.trim(),
                primaryCollegeId = newCollegeId,
                primaryCollegeName = cleanUni,
                universityId = newCollegeId,
                universityName = cleanUni,
                department = department.trim(),
                photoUrl = photoUrl ?: current.photoUrl
            )
            userRepository.updateProfile(updated)
            userPreferences.setUserDetails(
                name = updated.fullName,
                email = current.email,
                university = cleanUni,
                department = updated.department ?: "",
                role = current.role.name,
                photoUrl = updated.photoUrl ?: ""
            )
            cloudSyncEngine.updateAccountDetails(
                uid = current.uid,
                fullName = updated.fullName,
                university = cleanUni,
                department = updated.department ?: ""
            )
            _isEditModalOpen.value = false
        }
    }

    fun signOut(onSignOutComplete: () -> Unit) {
        viewModelScope.launch {
            userRepository.signOut()
            onSignOutComplete()
        }
    }
}
