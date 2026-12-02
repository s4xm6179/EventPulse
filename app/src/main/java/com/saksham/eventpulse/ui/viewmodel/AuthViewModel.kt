package com.saksham.eventpulse.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.saksham.eventpulse.core.Resource
import com.saksham.eventpulse.core.UserPreferences
import com.saksham.eventpulse.data.remote.CloudSyncEngine
import com.saksham.eventpulse.data.remote.api.ApiClient
import com.saksham.eventpulse.domain.model.UserRole
import com.saksham.eventpulse.domain.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class AuthUiState(
    val email: String = "",
    val password: String = "",
    val fullName: String = "",
    val university: String = "",
    val department: String = "",
    val role: UserRole = UserRole.STUDENT,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isLoggedIn: Boolean = false,
    val isOnboardingCompleted: Boolean = false
)

class AuthViewModel(
    private val userPreferences: UserPreferences,
    private val userRepository: UserRepository,
    private val cloudSyncEngine: CloudSyncEngine? = null
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val loggedIn = userPreferences.isLoggedIn.first()
            val onboardingCompleted = userPreferences.isOnboardingCompleted.first()
            val name = userPreferences.userName.first()
            val email = userPreferences.userEmail.first()
            val uni = userPreferences.university.first()
            val dept = userPreferences.department.first()

            _uiState.value = _uiState.value.copy(
                isLoggedIn = loggedIn,
                isOnboardingCompleted = onboardingCompleted,
                fullName = name,
                email = email,
                university = uni,
                department = dept
            )
        }
    }

    fun onEmailChange(email: String) {
        _uiState.value = _uiState.value.copy(email = email, errorMessage = null)
    }

    fun onPasswordChange(password: String) {
        _uiState.value = _uiState.value.copy(password = password, errorMessage = null)
    }

    fun onFullNameChange(name: String) {
        _uiState.value = _uiState.value.copy(fullName = name, errorMessage = null)
    }

    fun onUniversityChange(university: String) {
        _uiState.value = _uiState.value.copy(university = university, errorMessage = null)
    }

    fun onDepartmentChange(department: String) {
        _uiState.value = _uiState.value.copy(department = department, errorMessage = null)
    }

    fun onRoleChange(role: UserRole) {
        _uiState.value = _uiState.value.copy(role = role, errorMessage = null)
    }

    fun resetForm() {
        _uiState.value = _uiState.value.copy(
            email = "",
            password = "",
            fullName = "",
            university = "",
            department = "",
            errorMessage = null
        )
    }

    fun completeOnboarding(onSuccess: () -> Unit) {
        viewModelScope.launch {
            userPreferences.setOnboardingCompleted(true)
            _uiState.value = _uiState.value.copy(isOnboardingCompleted = true)
            onSuccess()
        }
    }

    fun updateServerUrl(url: String) {
        viewModelScope.launch {
            userPreferences.setServerUrl(url)
            ApiClient.setServerUrl(url)
            _uiState.value = _uiState.value.copy(errorMessage = null)
        }
    }

    fun signIn(onSuccess: () -> Unit) {
        val email = _uiState.value.email.trim()
        val password = _uiState.value.password.trim()

        if (email.isEmpty() || !email.contains("@")) {
            _uiState.value = _uiState.value.copy(errorMessage = "Please enter a valid university email.")
            return
        }
        if (password.length < 6) {
            _uiState.value = _uiState.value.copy(errorMessage = "Password must be at least 6 characters.")
            return
        }

        _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
        viewModelScope.launch {
            when (val result = userRepository.signIn(email, password)) {
                is Resource.Success -> {
                    _uiState.value = _uiState.value.copy(isLoading = false, isLoggedIn = true)
                    onSuccess()
                }
                is Resource.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = result.message ?: "Authentication failed."
                    )
                }
                is Resource.Loading -> {}
            }
        }
    }

    fun signUp(onSuccess: () -> Unit) {
        val fullName = _uiState.value.fullName.trim()
        val email = _uiState.value.email.trim()
        val password = _uiState.value.password.trim()
        val university = _uiState.value.university.trim()
        val department = _uiState.value.department.trim()

        if (fullName.isEmpty()) {
            _uiState.value = _uiState.value.copy(errorMessage = "Please enter your full name.")
            return
        }
        if (email.isEmpty() || !email.contains("@")) {
            _uiState.value = _uiState.value.copy(errorMessage = "Please enter a valid university email.")
            return
        }
        if (password.length < 6) {
            _uiState.value = _uiState.value.copy(errorMessage = "Password must be at least 6 characters.")
            return
        }

        _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
        viewModelScope.launch {
            when (val result = userRepository.signUp(fullName, email, password, university, department, _uiState.value.role)) {
                is Resource.Success -> {
                    _uiState.value = _uiState.value.copy(isLoading = false, isLoggedIn = true)
                    onSuccess()
                }
                is Resource.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = result.message ?: "Registration failed."
                    )
                }
                is Resource.Loading -> {}
            }
        }
    }

    fun signOut(onSuccess: () -> Unit) {
        viewModelScope.launch {
            userRepository.signOut()
            _uiState.value = _uiState.value.copy(isLoggedIn = false)
            onSuccess()
        }
    }
}
