package com.saksham.eventpulse.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.saksham.eventpulse.domain.model.Event
import com.saksham.eventpulse.domain.model.EventRegistration
import com.saksham.eventpulse.domain.model.RegistrationStatus
import com.saksham.eventpulse.domain.repository.EventRepository
import com.saksham.eventpulse.domain.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class MyEventsTab {
    UPCOMING,
    PAST,
    CANCELLED
}

data class RegistrationWithEvent(
    val registration: EventRegistration,
    val event: Event
)

data class MyEventsUiState(
    val registrations: List<RegistrationWithEvent> = emptyList(),
    val selectedTab: MyEventsTab = MyEventsTab.UPCOMING,
    val isLoading: Boolean = false,
    val selectedTicket: RegistrationWithEvent? = null
)

class MyEventsViewModel(
    private val eventRepository: EventRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _selectedTab = MutableStateFlow(MyEventsTab.UPCOMING)
    private val _selectedTicket = MutableStateFlow<RegistrationWithEvent?>(null)

    val uiState: StateFlow<MyEventsUiState> = combine(
        eventRepository.observeMyRegistrations(),
        eventRepository.observeEvents(),
        _selectedTab,
        _selectedTicket
    ) { registrations, events, tab, ticket ->
        val currentTime = System.currentTimeMillis()
        val combined = registrations.mapNotNull { reg ->
            val event = events.find { it.id == reg.eventId } ?: return@mapNotNull null
            RegistrationWithEvent(reg, event)
        }

        val filtered = combined.filter { item ->
            when (tab) {
                MyEventsTab.UPCOMING -> item.registration.status == RegistrationStatus.CONFIRMED && item.event.endTime >= currentTime
                MyEventsTab.PAST -> item.registration.status == RegistrationStatus.CONFIRMED && item.event.endTime < currentTime
                MyEventsTab.CANCELLED -> item.registration.status == RegistrationStatus.CANCELLED
            }
        }

        MyEventsUiState(
            registrations = filtered,
            selectedTab = tab,
            isLoading = false,
            selectedTicket = ticket
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MyEventsUiState(isLoading = true)
    )

    fun onTabSelected(tab: MyEventsTab) {
        _selectedTab.value = tab
    }

    fun openTicket(item: RegistrationWithEvent) {
        _selectedTicket.value = item
    }

    fun closeTicket() {
        _selectedTicket.value = null
    }

    fun cancelRegistration(eventId: String) {
        viewModelScope.launch {
            val user = userRepository.observeCurrentUser().first()
            eventRepository.cancelRegistration(eventId, user.uid)
        }
    }
}
