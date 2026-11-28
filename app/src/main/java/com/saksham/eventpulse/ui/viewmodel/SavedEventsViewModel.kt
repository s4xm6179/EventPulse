package com.saksham.eventpulse.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.saksham.eventpulse.domain.model.Event
import com.saksham.eventpulse.domain.repository.EventRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SavedEventsUiState(
    val savedEvents: List<Event> = emptyList(),
    val savedEventIds: Set<String> = emptySet(),
    val isLoading: Boolean = false
)

class SavedEventsViewModel(
    private val eventRepository: EventRepository
) : ViewModel() {

    val uiState: StateFlow<SavedEventsUiState> = combine(
        eventRepository.observeEvents(),
        eventRepository.observeSavedEventIds()
    ) { allEvents, savedIds ->
        val savedList = allEvents.filter { savedIds.contains(it.id) }
        SavedEventsUiState(
            savedEvents = savedList,
            savedEventIds = savedIds,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SavedEventsUiState(isLoading = true)
    )

    fun toggleSaveEvent(eventId: String) {
        viewModelScope.launch {
            eventRepository.toggleSaveEvent(eventId)
        }
    }
}
