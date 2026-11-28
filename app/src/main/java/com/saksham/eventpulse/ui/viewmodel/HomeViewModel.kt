package com.saksham.eventpulse.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.saksham.eventpulse.domain.model.Event
import com.saksham.eventpulse.domain.model.EventCategory
import com.saksham.eventpulse.domain.model.UserProfile
import com.saksham.eventpulse.domain.repository.EventRepository
import com.saksham.eventpulse.domain.repository.UserRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HomeUiState(
    val currentUser: UserProfile? = null,
    val featuredEvents: List<Event> = emptyList(),
    val trendingEvents: List<Event> = emptyList(),
    val upcomingEvents: List<Event> = emptyList(),
    val savedEventIds: Set<String> = emptySet(),
    val selectedCategory: EventCategory = EventCategory.ALL,
    val unreadNotificationCount: Int = 1,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModel(
    private val eventRepository: EventRepository,
    userRepository: UserRepository
) : ViewModel() {

    private val _selectedCategory = MutableStateFlow(EventCategory.ALL)

    val uiState: StateFlow<HomeUiState> = userRepository.observeCurrentUser().flatMapLatest { user ->
        val uniName = user.universityName.trim()
        combine(
            eventRepository.observeEvents(uniName),
            eventRepository.observeFeaturedEvents(uniName),
            eventRepository.observeSavedEventIds(),
            userRepository.observeNotifications(),
            _selectedCategory
        ) { allEvents, featured, savedIds, notifs, category ->
            val filteredTrending = if (category == EventCategory.ALL) {
                allEvents
            } else {
                allEvents.filter { it.category == category }
            }

            HomeUiState(
                currentUser = user,
                featuredEvents = featured,
                trendingEvents = filteredTrending,
                upcomingEvents = allEvents.take(5),
                savedEventIds = savedIds,
                selectedCategory = category,
                unreadNotificationCount = notifs.count { !it.isRead },
                isLoading = false
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HomeUiState(isLoading = true)
    )

    fun onCategorySelected(category: EventCategory) {
        _selectedCategory.value = category
    }

    fun toggleSaveEvent(eventId: String) {
        viewModelScope.launch {
            eventRepository.toggleSaveEvent(eventId)
        }
    }
}
