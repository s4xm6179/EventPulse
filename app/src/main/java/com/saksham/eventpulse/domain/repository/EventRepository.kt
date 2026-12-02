package com.saksham.eventpulse.domain.repository

import com.saksham.eventpulse.core.Resource
import com.saksham.eventpulse.domain.model.College
import com.saksham.eventpulse.domain.model.Event
import com.saksham.eventpulse.domain.model.EventCategory
import com.saksham.eventpulse.domain.model.EventRegistration
import com.saksham.eventpulse.domain.model.FormResponse
import kotlinx.coroutines.flow.Flow

interface EventRepository {
    fun observeEvents(universityName: String? = null): Flow<List<Event>>
    suspend fun refreshEvents(universityName: String? = null): Resource<List<Event>>
    fun observeFeaturedEvents(universityName: String? = null): Flow<List<Event>>
    fun observeEventsByCategory(category: EventCategory, universityName: String? = null): Flow<List<Event>>
    fun searchEvents(query: String, category: EventCategory? = null, universityName: String? = null): Flow<List<Event>>
    suspend fun getEventById(eventId: String): Event?

    suspend fun createEvent(event: Event): Resource<Event>
    suspend fun updateEvent(event: Event): Resource<Event>
    suspend fun deleteEvent(eventId: String): Resource<Unit>

    fun observeSavedEventIds(): Flow<Set<String>>
    suspend fun refreshSavedEvents(): Resource<Set<String>>
    suspend fun toggleSaveEvent(eventId: String): Boolean

    fun observeMyRegistrations(): Flow<List<EventRegistration>>
    suspend fun refreshMyRegistrations(): Resource<List<EventRegistration>>
    suspend fun registerForEvent(
        eventId: String,
        userId: String,
        name: String,
        email: String,
        formResponses: List<FormResponse> = emptyList()
    ): Resource<EventRegistration>
    suspend fun cancelRegistration(eventId: String, userId: String): Resource<Unit>
    suspend fun getRegistrationForEvent(eventId: String, userId: String): EventRegistration?

    suspend fun getRegistrationsForEvent(eventId: String): Resource<List<EventRegistration>>
    suspend fun checkInAttendee(ticketCode: String): Resource<EventRegistration>

    suspend fun getColleges(): Resource<List<College>>
}
