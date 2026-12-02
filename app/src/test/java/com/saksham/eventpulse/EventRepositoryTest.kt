package com.saksham.eventpulse

import com.saksham.eventpulse.core.Resource
import com.saksham.eventpulse.data.remote.api.ApiClient
import com.saksham.eventpulse.data.repository.EventRepositoryImpl
import com.saksham.eventpulse.domain.model.EventCategory
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class EventRepositoryTest {

    private lateinit var repository: EventRepositoryImpl

    @Before
    fun setUp() {
        ApiClient.setAuthToken(null)
        repository = EventRepositoryImpl()
    }

    @Test
    fun observeEvents_returnsSampleData() = runBlocking {
        val events = repository.observeEvents().first()
        assertTrue(events.isNotEmpty())
    }

    @Test
    fun searchEvents_filtersByTitleAndCategory() = runBlocking {
        val results = repository.searchEvents(query = "Quantum", category = EventCategory.TECHNOLOGY).first()
        assertEquals(1, results.size)
        assertEquals("ev_lpu_01", results.first().id)
    }

    @Test
    fun toggleSaveEvent_updatesSavedState() = runBlocking {
        val eventId = "ev_lpu_02"
        val isSavedInitial = repository.observeSavedEventIds().first().contains(eventId)

        val newState = repository.toggleSaveEvent(eventId)
        assertEquals(!isSavedInitial, newState)

        val updatedSet = repository.observeSavedEventIds().first()
        assertEquals(!isSavedInitial, updatedSet.contains(eventId))
    }

    @Test
    fun registerForEvent_unauthenticated_returnsAuthError() = runBlocking {
        val eventId = "ev_lpu_02"
        val userId = "user_test_99"

        val result = repository.registerForEvent(eventId, userId, "Test Student", "test@univ.edu")
        assertTrue(result is Resource.Error)
        assertEquals("Authentication required to register.", (result as Resource.Error).message)
    }

    @Test
    fun cancelRegistration_unauthenticated_returnsAuthError() = runBlocking {
        val eventId = "ev_lpu_01"
        val userId = "user_001"

        val cancelResult = repository.cancelRegistration(eventId, userId)
        assertTrue(cancelResult is Resource.Error)
        assertEquals("Authentication required to cancel registration.", (cancelResult as Resource.Error).message)
    }
}
