package com.saksham.eventpulse

import com.saksham.eventpulse.core.Resource
import com.saksham.eventpulse.data.remote.api.ApiClient
import com.saksham.eventpulse.data.remote.api.NetworkConfig
import com.saksham.eventpulse.data.remote.dto.CreateEventRequestDto
import com.saksham.eventpulse.data.remote.dto.EventDto
import com.saksham.eventpulse.data.remote.dto.OrganizerDto
import com.saksham.eventpulse.data.remote.dto.toDomain
import com.saksham.eventpulse.data.repository.EventRepositoryImpl
import com.saksham.eventpulse.data.repository.formatEpochToIso
import com.saksham.eventpulse.domain.model.Event
import com.saksham.eventpulse.domain.model.EventCategory
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class OrganizerTest {

    @Before
    fun setUp() {
        ApiClient.setAuthToken(null)
        ApiClient.setServerUrl(NetworkConfig.DEFAULT_BASE_URL)
    }

    @Test
    fun testCreateEventRequestDtoConstruction() {
        val now = System.currentTimeMillis()
        val startTimeIso = formatEpochToIso(now)
        val endTimeIso = formatEpochToIso(now + 3600000L)

        val dto = CreateEventRequestDto(
            title = "Tech Summit '26",
            description = "Annual Tech Summit",
            posterUrl = "https://example.com/poster.jpg",
            category = "TECHNOLOGY",
            venue = "Main Auditorium",
            startTime = startTimeIso,
            endTime = endTimeIso,
            capacity = 150,
            price = 0.0,
            visibility = "COLLEGE_ONLY",
            requirements = listOf("Student ID"),
            rules = "Code of Conduct"
        )

        assertEquals("Tech Summit '26", dto.title)
        assertEquals("TECHNOLOGY", dto.category)
        assertEquals(150, dto.capacity)
    }

    @Test
    fun testEventDtoToDomainOrganizerMapping() {
        val eventDto = EventDto(
            id = "ev_org_01",
            title = "Robotics Workshop",
            description = "Hands-on robotics",
            posterUrl = "https://example.com/img.jpg",
            category = "WORKSHOP",
            organizerId = "org_100",
            universityId = "uni_50",
            venue = "Lab 3",
            startTime = "2026-12-05T10:00:00.000Z",
            endTime = "2026-12-05T13:00:00.000Z",
            capacity = 50,
            registrationCount = 10,
            organizer = OrganizerDto(id = "org_100", fullName = "Robotics Society")
        )

        val domain = eventDto.toDomain()
        assertEquals("ev_org_01", domain.id)
        assertEquals("Robotics Society", domain.organizerName)
        assertEquals(50, domain.capacity)
        assertEquals(10, domain.registrationCount)
        assertEquals(40, domain.seatsRemaining)
    }

    @Test
    fun testUnauthenticatedCreateEventFails() = runBlocking {
        val repository = EventRepositoryImpl()
        ApiClient.setAuthToken(null)

        val newEvent = Event(
            title = "Hackathon",
            venue = "Hall A",
            description = "Coding contest",
            category = EventCategory.TECHNOLOGY
        )

        val result = repository.createEvent(newEvent)
        assertTrue(result is Resource.Error)
        assertEquals("Authentication required to create event.", (result as Resource.Error).message)
    }

    @Test
    fun testUnauthenticatedGetAttendeesFails() = runBlocking {
        val repository = EventRepositoryImpl()
        ApiClient.setAuthToken(null)

        val result = repository.getRegistrationsForEvent("ev_01")
        assertTrue(result is Resource.Error)
        assertEquals("Authentication required to view attendees.", (result as Resource.Error).message)
    }

    @Test
    fun testUnauthenticatedCheckInFails() = runBlocking {
        val repository = EventRepositoryImpl()
        ApiClient.setAuthToken(null)

        val result = repository.checkInAttendee("EP-TECH-1234")
        assertTrue(result is Resource.Error)
        assertEquals("Authentication required to check in attendee.", (result as Resource.Error).message)
    }

    @Test
    fun testDashboardMetricsCalculation() {
        val mockEvents = listOf(
            Event(id = "1", title = "A", capacity = 100, registrationCount = 20),
            Event(id = "2", title = "B", capacity = 50, registrationCount = 50)
        )

        val totalEvents = mockEvents.size
        val totalRegistrations = mockEvents.sumOf { it.registrationCount }
        val remainingCapacity = mockEvents.mapNotNull { it.seatsRemaining }.sum()

        assertEquals(2, totalEvents)
        assertEquals(70, totalRegistrations)
        assertEquals(80, remainingCapacity)
    }
}
