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
    val searchQuery: String = "",
    val unreadNotificationCount: Int = 0,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModel(
    private val eventRepository: EventRepository,
    userRepository: UserRepository
) : ViewModel() {

    private val _selectedCategory = MutableStateFlow(EventCategory.ALL)
    private val _searchQuery = MutableStateFlow("")

    val uiState: StateFlow<HomeUiState> = userRepository.observeCurrentUser().flatMapLatest { user ->
        val collegeFilter = if (user.primaryCollegeId.isNotBlank()) user.primaryCollegeId else user.universityName.trim()
        combine(
            eventRepository.observeEvents(collegeFilter),
            eventRepository.observeFeaturedEvents(collegeFilter),
            eventRepository.observeSavedEventIds(),
            userRepository.observeNotifications(),
            combine(_selectedCategory, _searchQuery) { cat, query -> Pair(cat, query) }
        ) { allEvents, featured, savedIds, notifs, (category, query) ->
            val queryClean = query.trim()
            val filteredEvents = allEvents.filter { event ->
                val matchesCategory = (category == EventCategory.ALL || event.category == category)
                val matchesQuery = queryClean.isBlank() ||
                        event.title.contains(queryClean, ignoreCase = true) ||
                        event.description.contains(queryClean, ignoreCase = true) ||
                        event.organizerName.contains(queryClean, ignoreCase = true) ||
                        event.venue.contains(queryClean, ignoreCase = true)
                matchesCategory && matchesQuery
            }

            val filteredFeatured = featured.filter { event ->
                val matchesCategory = (category == EventCategory.ALL || event.category == category)
                val matchesQuery = queryClean.isBlank() || event.title.contains(queryClean, ignoreCase = true)
                matchesCategory && matchesQuery
            }

            HomeUiState(
                currentUser = user,
                featuredEvents = filteredFeatured,
                trendingEvents = filteredEvents,
                upcomingEvents = filteredEvents.take(5),
                savedEventIds = savedIds,
                selectedCategory = category,
                searchQuery = query,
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

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun toggleSaveEvent(eventId: String) {
        viewModelScope.launch {
            eventRepository.toggleSaveEvent(eventId)
        }
    }
}
