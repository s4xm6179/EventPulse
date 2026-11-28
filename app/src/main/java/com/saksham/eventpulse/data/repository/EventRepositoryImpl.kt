package com.saksham.eventpulse.data.repository

import com.saksham.eventpulse.core.Resource
import com.saksham.eventpulse.data.sample.SampleData
import com.saksham.eventpulse.domain.model.Event
import com.saksham.eventpulse.domain.model.EventCategory
import com.saksham.eventpulse.domain.model.EventRegistration
import com.saksham.eventpulse.domain.model.RegistrationStatus
import com.saksham.eventpulse.domain.repository.EventRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import java.util.UUID

class EventRepositoryImpl : EventRepository {

    private val _events = MutableStateFlow(SampleData.sampleEvents)
    private val _savedEventIds = MutableStateFlow(SampleData.sampleSavedEventIds.toSet())
    private val _registrations = MutableStateFlow(SampleData.sampleRegistrations.toList())

    override fun observeEvents(universityName: String?): Flow<List<Event>> = _events.map { list ->
        if (universityName.isNullOrEmpty() || universityName == "All Universities") list
        else list.filter { it.universityName.equals(universityName, ignoreCase = true) || it.universityName == "Tech University" }
    }

    override fun observeFeaturedEvents(universityName: String?): Flow<List<Event>> = observeEvents(universityName).map { list ->
        list.filter { it.isFeatured }
    }

    override fun observeEventsByCategory(category: EventCategory, universityName: String?): Flow<List<Event>> = observeEvents(universityName).map { list ->
        if (category == EventCategory.ALL) list
        else list.filter { it.category == category }
    }

    override fun searchEvents(query: String, category: EventCategory?, universityName: String?): Flow<List<Event>> = observeEvents(universityName).map { list ->
        list.filter { event ->
            val matchesQuery = query.isBlank() ||
                    event.title.contains(query, ignoreCase = true) ||
                    event.organizerName.contains(query, ignoreCase = true) ||
                    event.venue.contains(query, ignoreCase = true) ||
                    event.tags.any { it.contains(query, ignoreCase = true) }
            val matchesCategory = category == null || category == EventCategory.ALL || event.category == category
            matchesQuery && matchesCategory
        }
    }

    override suspend fun getEventById(eventId: String): Event? {
        return _events.value.find { it.id == eventId }
    }

    override suspend fun createEvent(event: Event): Resource<Event> {
        val newId = if (event.id.isBlank()) "event_${UUID.randomUUID().toString().take(8)}" else event.id
        val newEvent = event.copy(
            id = newId,
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )
        val updatedList = _events.value.toMutableList()
        updatedList.add(0, newEvent)
        _events.value = updatedList
        return Resource.Success(newEvent)
    }

    override suspend fun updateEvent(event: Event): Resource<Event> {
        val updatedList = _events.value.map { e ->
            if (e.id == event.id) event.copy(updatedAt = System.currentTimeMillis())
            else e
        }
        _events.value = updatedList
        return Resource.Success(event)
    }

    override fun observeSavedEventIds(): Flow<Set<String>> = _savedEventIds.asStateFlow()

    override suspend fun toggleSaveEvent(eventId: String): Boolean {
        val currentSet = _savedEventIds.value.toMutableSet()
        val isNowSaved = if (currentSet.contains(eventId)) {
            currentSet.remove(eventId)
            false
        } else {
            currentSet.add(eventId)
            true
        }
        _savedEventIds.value = currentSet
        return isNowSaved
    }

    override fun observeMyRegistrations(): Flow<List<EventRegistration>> = _registrations.asStateFlow()

    override suspend fun registerForEvent(
        eventId: String,
        userId: String,
        name: String,
        email: String
    ): Resource<EventRegistration> {
        val event = getEventById(eventId) ?: return Resource.Error("Event not found.")

        val existing = _registrations.value.find {
            it.eventId == eventId && it.userId == userId && it.status == RegistrationStatus.CONFIRMED
        }
        if (existing != null) {
            return Resource.Error("You are already registered for this event.")
        }

        if (event.isFull) {
            return Resource.Error("Registration is full for this event.")
        }

        if (event.registrationDeadline != null && System.currentTimeMillis() > event.registrationDeadline) {
            return Resource.Error("Registration deadline has passed.")
        }

        val newRegistration = EventRegistration(
            id = "reg_${UUID.randomUUID().toString().take(8)}",
            eventId = eventId,
            userId = userId,
            studentName = name,
            studentEmail = email,
            registeredAt = System.currentTimeMillis(),
            ticketCode = "EP-${event.category.name.take(4)}-${(1000..9999).random()}",
            status = RegistrationStatus.CONFIRMED,
            checkedIn = false
        )

        val updatedRegistrations = _registrations.value.toMutableList()
        updatedRegistrations.add(0, newRegistration)
        _registrations.value = updatedRegistrations

        // Increment event registration count
        val updatedEvents = _events.value.map { e ->
            if (e.id == eventId) e.copy(registrationCount = e.registrationCount + 1)
            else e
        }
        _events.value = updatedEvents

        return Resource.Success(newRegistration)
    }

    override suspend fun cancelRegistration(eventId: String, userId: String): Resource<Unit> {
        val registration = _registrations.value.find {
            it.eventId == eventId && it.userId == userId && it.status == RegistrationStatus.CONFIRMED
        } ?: return Resource.Error("No active registration found.")

        val updatedRegistrations = _registrations.value.map { reg ->
            if (reg.id == registration.id) reg.copy(status = RegistrationStatus.CANCELLED)
            else reg
        }
        _registrations.value = updatedRegistrations

        // Decrement event registration count
        val updatedEvents = _events.value.map { e ->
            if (e.id == eventId) e.copy(registrationCount = (e.registrationCount - 1).coerceAtLeast(0))
            else e
        }
        _events.value = updatedEvents

        return Resource.Success(Unit)
    }

    override suspend fun getRegistrationForEvent(eventId: String, userId: String): EventRegistration? {
        return _registrations.value.find {
            it.eventId == eventId && it.userId == userId && it.status == RegistrationStatus.CONFIRMED
        }
    }

    override suspend fun getRegistrationsForEvent(eventId: String): List<EventRegistration> {
        return _registrations.value.filter { it.eventId == eventId }
    }

    override suspend fun checkInAttendee(registrationId: String): Resource<Unit> {
        val index = _registrations.value.indexOfFirst { it.id == registrationId || it.ticketCode == registrationId }
        if (index == -1) return Resource.Error("Invalid ticket or registration not found.")

        val reg = _registrations.value[index]
        if (reg.checkedIn) return Resource.Error("Ticket already checked in at ${reg.checkedInAt}")

        val updated = reg.copy(
            checkedIn = true,
            checkedInAt = System.currentTimeMillis()
        )
        val list = _registrations.value.toMutableList()
        list[index] = updated
        _registrations.value = list
        return Resource.Success(Unit)
    }
}
