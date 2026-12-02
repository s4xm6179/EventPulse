package com.saksham.eventpulse

import com.saksham.eventpulse.core.Resource
import com.saksham.eventpulse.data.remote.api.ApiClient
import com.saksham.eventpulse.data.remote.api.NetworkConfig
import com.saksham.eventpulse.data.remote.dto.EventRegistrationDto
import com.saksham.eventpulse.data.remote.dto.UserDto
import com.saksham.eventpulse.data.remote.dto.mapRole
import com.saksham.eventpulse.data.remote.dto.parseIsoToEpochMillis
import com.saksham.eventpulse.data.remote.dto.toDomain
import com.saksham.eventpulse.data.repository.EventRepositoryImpl
import com.saksham.eventpulse.data.repository.UserRepositoryImpl
import com.saksham.eventpulse.domain.model.RegistrationStatus
import com.saksham.eventpulse.domain.model.UserRole
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class AuthAndSessionTest {

    @Before
    fun setUp() {
        ApiClient.setAuthToken(null)
        ApiClient.setServerUrl(NetworkConfig.DEFAULT_BASE_URL)
    }

    @Test
    fun testApiClientHostSelection() {
        assertEquals("http://10.0.2.2:5000/api/v1/", ApiClient.getServerUrl())

        val physicalPhoneUrl = "http://192.168.1.50:5000/api/v1/"
        ApiClient.setServerUrl(physicalPhoneUrl)
        assertEquals(physicalPhoneUrl, ApiClient.getServerUrl())
    }

    @Test
    fun testApiClientAuthTokenHandling() {
        assertNull(ApiClient.getAuthToken())

        val token = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.test_token"
        ApiClient.setAuthToken(token)
        assertEquals(token, ApiClient.getAuthToken())

        ApiClient.setAuthToken(null)
        assertNull(ApiClient.getAuthToken())
    }

    @Test
    fun testUserRepositoryInitialLoggedOutState() = runBlocking {
        val repository = UserRepositoryImpl(userPreferences = null)
        val isRestored = repository.restoreSession()
        assertFalse(isRestored)
        assertNull(ApiClient.getAuthToken())
    }

    @Test
    fun testUserRoleMapping() {
        assertEquals(UserRole.STUDENT, mapRole("STUDENT"))
        assertEquals(UserRole.ORGANIZER, mapRole("EVENT_ORGANIZER"))
        assertEquals(UserRole.ORGANIZER, mapRole("ORGANIZER"))
        assertEquals(UserRole.ADMIN, mapRole("SUPER_ADMIN"))
        assertEquals(UserRole.ADMIN, mapRole("UNIVERSITY_ADMIN"))
    }

    @Test
    fun testIsoToEpochMillisParsing() {
        val isoString = "2026-12-01T10:00:00.000Z"
        val epochMillis = parseIsoToEpochMillis(isoString)
        assertEquals(1796119200000L, epochMillis)
    }

    @Test
    fun testEventRegistrationDtoToDomainMapping() {
        val dto = EventRegistrationDto(
            id = "reg_123",
            eventId = "event_01",
            userId = "user_456",
            ticketCode = "EP-TECH-9988",
            status = "CONFIRMED",
            checkedIn = false,
            checkedInAt = null,
            registeredAt = "2026-12-01T10:00:00.000Z",
            user = UserDto(
                id = "user_456",
                fullName = "Jane Doe",
                email = "jane@university.edu"
            )
        )

        val domain = dto.toDomain()
        assertEquals("reg_123", domain.id)
        assertEquals("event_01", domain.eventId)
        assertEquals("user_456", domain.userId)
        assertEquals("EP-TECH-9988", domain.ticketCode)
        assertEquals("Jane Doe", domain.studentName)
        assertEquals("jane@university.edu", domain.studentEmail)
        assertEquals(RegistrationStatus.CONFIRMED, domain.status)
        assertFalse(domain.checkedIn)
        assertEquals(1796119200000L, domain.registeredAt)
    }

    @Test
    fun testUnauthenticatedRegistrationAttemptReturnsError() = runBlocking {
        val repository = EventRepositoryImpl()
        ApiClient.setAuthToken(null)

        val result = repository.registerForEvent("event_01", "user_123", "Test Student", "student@test.com")
        assertTrue(result is Resource.Error)
        assertEquals("Authentication required to register.", (result as Resource.Error).message)
    }

    @Test
    fun testUnauthenticatedCancellationAttemptReturnsError() = runBlocking {
        val repository = EventRepositoryImpl()
        ApiClient.setAuthToken(null)

        val result = repository.cancelRegistration("event_01", "user_123")
        assertTrue(result is Resource.Error)
        assertEquals("Authentication required to cancel registration.", (result as Resource.Error).message)
    }
}
