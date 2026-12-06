package com.saksham.eventpulse.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.saksham.eventpulse.domain.model.Event
import com.saksham.eventpulse.domain.model.EventCategory
import com.saksham.eventpulse.domain.repository.EventRepository
import com.saksham.eventpulse.domain.repository.UserRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ExploreUiState(
    val events: List<Event> = emptyList(),
    val query: String = "",
    val selectedCategory: EventCategory? = null,
    val isFreeOnly: Boolean = false,
    val savedEventIds: Set<String> = emptySet(),
    val isLoading: Boolean = false,
    val isFilterSheetVisible: Boolean = false
)

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
class ExploreViewModel(
    private val eventRepository: EventRepository,
    userRepository: UserRepository
) : ViewModel() {

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val _selectedCategory = MutableStateFlow<EventCategory?>(null)
    private val _isFreeOnly = MutableStateFlow(false)
    private val _isFilterSheetVisible = MutableStateFlow(false)

    val uiState: StateFlow<ExploreUiState> = userRepository.observeCurrentUser().flatMapLatest { user ->
        val collegeFilter = if (user.primaryCollegeId.isNotBlank()) user.primaryCollegeId else user.universityName.trim()
        combine(
            combine(
                eventRepository.observeEvents(if (collegeFilter.isEmpty()) null else collegeFilter),
                eventRepository.observeSavedEventIds(),
                _query
            ) { events, savedIds, rawQuery -> Triple(events, savedIds, rawQuery) },
            combine(
                _selectedCategory,
                _isFreeOnly,
                _isFilterSheetVisible
            ) { category, freeOnly, sheetVisible -> Triple(category, freeOnly, sheetVisible) }
        ) { (events, savedIds, rawQuery), (category, freeOnly, sheetVisible) ->
            val searchQuery = rawQuery.trim()
            val filtered = events.filter { event ->
                val matchesQuery = searchQuery.isBlank() ||
                        event.title.contains(searchQuery, ignoreCase = true) ||
                        event.organizerName.contains(searchQuery, ignoreCase = true) ||
                        event.venue.contains(searchQuery, ignoreCase = true) ||
                        event.tags.any { it.contains(searchQuery, ignoreCase = true) }

                val matchesCategory = category == null || category == EventCategory.ALL || event.category == category
                val matchesPrice = !freeOnly || event.isFree

                matchesQuery && matchesCategory && matchesPrice
            }

            ExploreUiState(
                events = filtered,
                query = rawQuery,
                selectedCategory = category,
                isFreeOnly = freeOnly,
                savedEventIds = savedIds,
                isLoading = false,
                isFilterSheetVisible = sheetVisible
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ExploreUiState(isLoading = true)
    )

    fun onQueryChange(newQuery: String) {
        _query.value = newQuery
    }

    fun onCategorySelect(category: EventCategory?) {
        _selectedCategory.value = category
    }

    fun onFreeOnlyToggle(freeOnly: Boolean) {
        _isFreeOnly.value = freeOnly
    }

    fun clearFilters() {
        _selectedCategory.value = null
        _isFreeOnly.value = false
        _query.value = ""
    }

    fun toggleFilterSheet(visible: Boolean) {
        _isFilterSheetVisible.value = visible
    }

    fun toggleSaveEvent(eventId: String) {
        viewModelScope.launch {
            eventRepository.toggleSaveEvent(eventId)
        }
    }
}
