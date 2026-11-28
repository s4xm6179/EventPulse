package com.saksham.eventpulse

import com.saksham.eventpulse.core.Resource
import com.saksham.eventpulse.data.repository.EventRepositoryImpl
import com.saksham.eventpulse.domain.model.EventCategory
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class EventRepositoryTest {

    private lateinit var repository: EventRepositoryImpl

    @Before
    fun setUp() {
        repository = EventRepositoryImpl()
    }

    @Test
    fun observeEvents_returnsSampleData() = runBlocking {
        val events = repository.observeEvents().first()
        assertTrue(events.isNotEmpty())
    }

    @Test
    fun searchEvents_filtersByTitleAndCategory() = runBlocking {
        val results = repository.searchEvents(query = "PulseHack", category = EventCategory.TECHNOLOGY).first()
        assertEquals(1, results.size)
        assertEquals("event_01", results.first().id)
    }

    @Test
    fun toggleSaveEvent_updatesSavedState() = runBlocking {
        val eventId = "event_02"
        val isSavedInitial = repository.observeSavedEventIds().first().contains(eventId)

        val newState = repository.toggleSaveEvent(eventId)
        assertEquals(!isSavedInitial, newState)

        val updatedSet = repository.observeSavedEventIds().first()
        assertEquals(!isSavedInitial, updatedSet.contains(eventId))
    }

    @Test
    fun registerForEvent_createsConfirmedRegistration() = runBlocking {
        val eventId = "event_02"
        val userId = "user_test_99"

        val result = repository.registerForEvent(eventId, userId, "Test Student", "test@univ.edu")
        assertTrue(result is Resource.Success)
        val registration = (result as Resource.Success).data
        assertNotNull(registration)
        assertEquals(eventId, registration?.eventId)

        // Duplicate registration check
        val duplicateResult = repository.registerForEvent(eventId, userId, "Test Student", "test@univ.edu")
        assertTrue(duplicateResult is Resource.Error)
        assertEquals("You are already registered for this event.", duplicateResult.message)
    }

    @Test
    fun cancelRegistration_removesActiveRegistration() = runBlocking {
        val eventId = "event_01"
        val userId = "user_001"

        val cancelResult = repository.cancelRegistration(eventId, userId)
        assertTrue(cancelResult is Resource.Success)

        val activeReg = repository.getRegistrationForEvent(eventId, userId)
        assertEquals(null, activeReg)
    }
}
