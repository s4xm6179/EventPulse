package com.saksham.eventpulse.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.saksham.eventpulse.core.Resource
import com.saksham.eventpulse.domain.model.Event
import com.saksham.eventpulse.domain.model.EventRegistration
import com.saksham.eventpulse.domain.model.FormResponse
import com.saksham.eventpulse.domain.repository.EventRepository
import com.saksham.eventpulse.domain.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class EventDetailUiState(
    val event: Event? = null,
    val isSaved: Boolean = false,
    val registration: EventRegistration? = null,
    val isLoading: Boolean = false,
    val isRegistering: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class EventDetailViewModel(
    private val eventRepository: EventRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(EventDetailUiState(isLoading = true))
    val uiState: StateFlow<EventDetailUiState> = _uiState.asStateFlow()

    fun loadEvent(eventId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            val event = eventRepository.getEventById(eventId)
            if (event == null) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Event not found"
                )
                return@launch
            }

            val currentUser = userRepository.observeCurrentUser().first()
            val savedIds = eventRepository.observeSavedEventIds().first()
            val registration = eventRepository.getRegistrationForEvent(eventId, currentUser.uid)

            _uiState.value = EventDetailUiState(
                event = event,
                isSaved = savedIds.contains(eventId),
                registration = registration,
                isLoading = false
            )
        }
    }

    fun toggleSaveEvent() {
        val eventId = _uiState.value.event?.id ?: return
        viewModelScope.launch {
            val isSaved = eventRepository.toggleSaveEvent(eventId)
            _uiState.value = _uiState.value.copy(isSaved = isSaved)
        }
    }

    fun registerForEvent(formResponses: List<FormResponse> = emptyList()) {
        val event = _uiState.value.event ?: return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isRegistering = true, errorMessage = null)
            val user = userRepository.observeCurrentUser().first()

            when (val result = eventRepository.registerForEvent(event.id, user.uid, user.fullName, user.email, formResponses)) {
                is Resource.Success -> {
                    val updatedEvent = eventRepository.getEventById(event.id)
                    _uiState.value = _uiState.value.copy(
                        event = updatedEvent ?: event,
                        registration = result.data,
                        isRegistering = false,
                        successMessage = "Successfully registered for ${event.title}!"
                    )
                }
                is Resource.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isRegistering = false,
                        errorMessage = result.message ?: "Registration failed."
                    )
                }
                is Resource.Loading -> {}
            }
        }
    }

    fun cancelRegistration() {
        val event = _uiState.value.event ?: return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isRegistering = true, errorMessage = null)
            val user = userRepository.observeCurrentUser().first()

            when (val result = eventRepository.cancelRegistration(event.id, user.uid)) {
                is Resource.Success -> {
                    val updatedEvent = eventRepository.getEventById(event.id)
                    _uiState.value = _uiState.value.copy(
                        event = updatedEvent ?: event,
                        registration = null,
                        isRegistering = false,
                        successMessage = "Registration cancelled."
                    )
                }
                is Resource.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isRegistering = false,
                        errorMessage = result.message ?: "Failed to cancel registration."
                    )
                }
                is Resource.Loading -> {}
            }
        }
    }

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(errorMessage = null, successMessage = null)
    }
}
